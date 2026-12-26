package com.example.myresumeapp.domain.usecase

import com.example.myresumeapp.data.local.ResumeEntity
import com.example.myresumeapp.data.model.ResumeData
import com.example.myresumeapp.data.repository.ResumeRepository
import com.google.gson.Gson
import javax.inject.Inject

class ManageProfileUseCase @Inject constructor(
    private val repository: ResumeRepository
) {
    suspend fun getProfileList(): List<Triple<String, String, Long>> {
        return repository.getAllProfiles().map { (id, resume) ->
            Triple(id, resume.personal.name.ifBlank { "Untitled Resume" }, resume.updatedAt)
        }
    }

    suspend fun createProfile(title: String): ResumeData {
        return repository.createNewProfile(title)
    }

    suspend fun getProfile(id: String): ResumeData? {
        val entity: ResumeEntity? = repository.getProfileById(id)
        return entity?.let { Gson().fromJson(it.resumeJson, ResumeData::class.java) }
    }

    suspend fun deleteProfile(id: String) {
        repository.deleteProfile(id)
    }
}