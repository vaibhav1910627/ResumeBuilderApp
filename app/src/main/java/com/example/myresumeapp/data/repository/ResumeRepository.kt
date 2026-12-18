package com.example.myresumeapp.data.repository

import android.graphics.Bitmap
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.myresumeapp.data.local.ResumeDao
import com.example.myresumeapp.data.local.ResumeEntity
import com.example.myresumeapp.data.model.ResumeData
import com.example.myresumeapp.data.worker.SyncResumeWorker
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.core.RepoManager.resume
import com.google.firebase.database.database
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.storage
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.inject.Inject
import kotlin.to
import com.example.myresumeapp.BuildConfig
class ResumeRepository @Inject constructor(
    private val resumeDao: ResumeDao,
    private val workManager: WorkManager
) {
    private val firebaseDatabase: DatabaseReference by lazy {
        val dbUrl = BuildConfig.FIREBASE_DB_URL
        if (dbUrl.isNotBlank()) {
            Firebase.database(dbUrl).reference
        } else {
            Firebase.database.reference
        }
    }
    private val firebaseStorage: StorageReference by lazy { Firebase.storage.reference }

    /* these two above while creating mockk caused problem why??
        well resumerepo was trying to initialise firebase(specifically firebase.database.reference)
        the exact moment the repo object was created in the last setup. Since firebase relied
        on Android Os processes, it wasnt fully mocked during local unit tests of jvm..
        we initialized by lazy to delay the initialization until a method actually uses it...*/
    private val userID: String
        get() = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: "guest"

    suspend fun getLocalResume(): ResumeData? {
        return resumeDao.getResume()?.let { entity ->
            Gson().fromJson(entity.resumeJson, ResumeData::class.java)
        }
    }

    fun getResumeFlow(): Flow<ResumeEntity?> {
        return resumeDao.getResumeFlow()
    }

    fun getProfileFlow(id: String): Flow<ResumeEntity?> {
        return resumeDao.getProfileFlow(id)
    }


    suspend fun getAllProfiles(): List<Pair<String, ResumeData>> {
        return resumeDao.getAllProfiles().map { entity ->
            val data = Gson().fromJson(entity.resumeJson, ResumeData::class.java)
            entity.id to data
        }
    }

    suspend fun getProfileById(id: String): ResumeEntity? {
        return resumeDao.getProfileById(id)
    }


    // Save locally and trigger background sync
    suspend fun saveResumeLocally(resume: ResumeData, localPhotoBitmap: Bitmap?): ResumeData {
        val id = resume.id.ifEmpty { UUID.randomUUID().toString() }
        val updatedResume = resume.copy(id = id)

        val isUserLoggedIn = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)
        var initialSynced = false
        if (isUserLoggedIn) {
            // Try an immediate write to Firebase if online for instant UI feedback
            try {
                val userID = runCatching { Firebase.auth.currentUser!!.uid }.getOrNull()
                if (userID != null) {
                    Firebase.database.reference.child("users/$userID/resumes/$id")
                        .setValue(updatedResume).await()
                    initialSynced = true // Successfully synced instantly!
                }
            } catch (e: Exception) {
                // Offline or network error: leave as pending, WorkManager will retry later
                android.util.Log.e("ResumeRepository", "Instant Firebase sync failed", e)
                initialSynced = false
            }
        }
        val entity = ResumeEntity(
            id = id,
            resumeJson = Gson().toJson(updatedResume),
            isSynced = !isUserLoggedIn,
            lastUpdated = System.currentTimeMillis()
        )
        resumeDao.insertResume(entity)

        if (!initialSynced) {
            enqueueSyncWorker(id)
        }
        return updatedResume
    }

    fun enqueueSyncWorker(id: String) {
        val syncRequest = OneTimeWorkRequestBuilder<SyncResumeWorker>()
            .setInputData(workDataOf("RESUME_ID" to id))
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()

        workManager.enqueueUniqueWork(
            "sync_resume_$id",
            androidx.work.ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    suspend fun createNewProfile(title: String): ResumeData {
        val newId = UUID.randomUUID().toString()
        val newResume = ResumeData(
            id = newId,
            personal = com.example.myresumeapp.data.model.PersonalDetails(firstName = title)
        )
        val entity =
            ResumeEntity(id = newId, profileTitle = title, resumeJson = Gson().toJson(newResume))
        resumeDao.insertResume(entity)
        return newResume
    }

    suspend fun deleteProfile(id: String) {
        resumeDao.deleteProfile(id)
        delete(id)
    }

    suspend fun createOrUpdate(resume: ResumeData, localPhotoBitmap: Bitmap?): ResumeData {
        val currentUser = Firebase.auth.currentUser
        val id = resume.id.ifEmpty {
            if (currentUser != null) {
                runCatching {
                    firebaseDatabase.child("users/${currentUser.uid}/resumes").push().key
                }.getOrNull() ?: UUID.randomUUID().toString()
            } else {
                UUID.randomUUID().toString()
            }
        }

        var photoUrl = resume.personal.photoUrl
        if (localPhotoBitmap != null) {
            val bytes = ByteArrayOutputStream().use { out ->
                localPhotoBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                out.toByteArray()
            }
            val photoPath = "users/$userID/$id/photo.jpg"
            val photoStorage = firebaseStorage.child(photoPath)
            photoStorage.putBytes(bytes).await()
            photoUrl = photoStorage.downloadUrl.await().toString()
        }

        val updated = resume.copy(
            id = id,
            personal = resume.personal.copy(photoUrl = photoUrl)
        )
        saveResumeLocally(updated, null)
        return updated
    }


    suspend fun syncAllGuestProfilesToCloud() {
        val isUserLoggedIn = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)
        if (!isUserLoggedIn) return
        val allLocal = resumeDao.getAllProfiles()
        allLocal.forEach { entity ->
            resumeDao.updateSyncStatus(entity.id, false)
            enqueueSyncWorker(entity.id)
        }
    }

    suspend fun delete(id: String) {
        val currentUser = Firebase.auth.currentUser ?: return
        val userID = currentUser.uid
        try {
            firebaseDatabase.child("users/$userID/resumes/$id").removeValue().await()
        } catch (e: Exception) {
            android.util.Log.e("ResumeRepository", "Database delete failed", e)
        }
        runCatching {
            firebaseStorage.child("users/$userID/$id/photo.jpg").delete().await()
        }.onFailure {
            android.util.Log.e("ResumeRepository", "Storage delete failed", it)
        }
    }
}