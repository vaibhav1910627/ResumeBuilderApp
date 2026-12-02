package com.example.myresumeapp.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myresumeapp.data.local.ResumeDao
import com.example.myresumeapp.data.model.ResumeData
//import com.google.firebase.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await
import com.example.myresumeapp.BuildConfig
@HiltWorker
class SyncResumeWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val resumeDao: ResumeDao
): CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val resumeId = inputData.getString("RESUME_ID")
            val entity = if (resumeId != null) {
                resumeDao.getProfileById(resumeId)
            }else
             {
                resumeDao.getResume()
            }
                ?: return Result.success()



            val currentUser = Firebase.auth.currentUser
            if (currentUser == null) {
//                val syncedEntity = entity.copy(isSynced = true)
////                resumeDao.updateSyncStatus(entity.id, true)
//                resumeDao.insertResume(syncedEntity)
                return Result.success()

            }
            val resume = Gson().fromJson(entity.resumeJson, ResumeData::class.java)
            val userID = currentUser.uid
            val dbUrl = BuildConfig.FIREBASE_DB_URL
            val firebaseDatabase = if (dbUrl.isNotBlank()) {
                Firebase.database(dbUrl).reference
            } else {
                Firebase.database.reference
            }

            firebaseDatabase.child("users/$userID/resumes/${entity.id}").setValue(resume).await()

            val syncedEntity = entity.copy(isSynced = true)
            resumeDao.insertResume(syncedEntity)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
//            resumeDao.updateSyncStatus(entity.id, false)
            Result.retry()
        }
    }
}