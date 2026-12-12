package com.example.myresumeapp.domain.usecase

import android.content.Context
import android.net.Uri
import com.example.myresumeapp.core.utils.JsonBackupUtils
import com.example.myresumeapp.data.model.ResumeData
import javax.inject.Inject

class BackupResumeUseCase @Inject constructor() {
    suspend fun exportToJson(context: Context, resume: ResumeData, uri: Uri): Boolean {
        return JsonBackupUtils.exportResumeToJson(context,resume,uri)
    }

    suspend fun importFromJson(context: Context, uri: Uri): ResumeData? {
        return JsonBackupUtils.importResumeFromJson(context, uri)
    }
}