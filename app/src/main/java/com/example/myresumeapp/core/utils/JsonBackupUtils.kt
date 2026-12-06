package com.example.myresumeapp.core.utils

import android.content.Context
import android.net.Uri
import com.example.myresumeapp.data.local.ResumeDao
import com.example.myresumeapp.data.model.ResumeData
import com.google.gson.GsonBuilder
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object JsonBackupUtils {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    fun exportResumeToJson(context: Context, resume: ResumeData, uri: Uri): Boolean {
        return runCatching {
            val jsonString = gson.toJson(resume)
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    writer.write(jsonString)
                }
            }
            true
        }.getOrDefault(false)
    }

    fun importResumeFromJson(context: Context, uri: Uri): ResumeData? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    val jsonString = reader.readText()
                    gson.fromJson(jsonString, ResumeData::class.java)
                }
            }
        }.getOrNull()
    }

    fun ResumeData.toFormattedPlainText(): String {
        val sb = StringBuilder()

        val nameStr = personal.name.ifBlank { "My Resume" }.uppercase()
        sb.appendLine("===========================================")
        sb.appendLine(nameStr)

        val contactDetails = listOfNotNull(
            personal.email.takeIf { it.isNotBlank() },
            personal.phone.takeIf { it.isNotBlank() },
            personal.location.takeIf { it.isNotBlank() }
        ).joinToString(" | ")

        if (contactDetails.isNotBlank()) {
            sb.appendLine(contactDetails)
        }

        val socialLinks = listOfNotNull(
            personal.githublink.takeIf { it.isNotBlank() },
            personal.linkedinlink.takeIf { it.isNotBlank() }
        ).joinToString(" | ")

        if (socialLinks.isNotBlank()) {
            sb.appendLine(contactDetails)
        }
        sb.appendLine("==================================================")
        sb.appendLine()



        if (career.careerDescription.isNotBlank()) {
            sb.appendLine("CAREER OBJECTIVE")
            sb.appendLine("--------------------------------------------------")
            sb.appendLine(career.careerDescription)
            sb.appendLine()
        }

        val techSkills = skills.map { it.skill }.filter { it.isNotBlank() }
        val spokenLangs = language.map { it.language }.filter { it.isNotBlank() }
        if (techSkills.isNotEmpty() || spokenLangs.isNotEmpty()) {
            sb.appendLine("TECHNICAL SKILLS & LANGUAGES")
            sb.appendLine("--------------------------------------------------")
            if (techSkills.isNotEmpty()) {
                sb.appendLine("Skills: ${techSkills.joinToString(", ")}")
            }
            if (spokenLangs.isNotEmpty()) {
                sb.appendLine("Languages: ${spokenLangs.joinToString(", ")}")

            }
            sb.appendLine()
        }
        val validExp = experience.filter { it.company.isNotBlank() }
        if (validExp.isNotEmpty()) {
            sb.appendLine("WORK EXPERIENCE")
            sb.appendLine("--------------------------------------------------")
            validExp.forEach { exp ->
                val dateRange = listOfNotNull(
                    exp.startMonthYear.takeIf { it.isNotBlank() },
                    exp.endMonthYear.takeIf { it.isNotBlank() }
                ).joinToString(" - ")
                sb.appendLine("• ${exp.company} — ${exp.role} (${dateRange})")
                if (exp.responsibilities.isNotBlank()) {
                    sb.appendLine("  ${exp.responsibilities}")
                }
                sb.appendLine()
            }
        }

        // 5. Projects
        val validProjects = projects.filter { it.projectName.isNotBlank() }
        if (validProjects.isNotEmpty()) {
            sb.appendLine("PROJECTS")
            sb.appendLine("--------------------------------------------------")
            validProjects.forEach { proj ->
                val tech = if (proj.technology.isNotBlank()) " [${proj.technology}]" else ""
                sb.appendLine("• ${proj.projectName}$tech")
                if (proj.description.isNotBlank()) {
                    sb.appendLine("  ${proj.description}")
                }
                sb.appendLine()
            }
        }

        // 6. Education
        val validEducation = higherEducation.filter { it.degree.isNotBlank() }
        if (validEducation.isNotEmpty()) {
            sb.appendLine("EDUCATION")
            sb.appendLine("--------------------------------------------------")
            validEducation.forEach { edu ->
                val yearRange = listOfNotNull(
                    edu.startYear.takeIf { it.isNotBlank() },
                    edu.endYear.takeIf { it.isNotBlank() }
                ).joinToString(" - ")
                sb.appendLine("• ${edu.degree}, ${edu.institution} (${yearRange})")
                if (edu.CGPA.isNotBlank()) {
                    sb.appendLine("  CGPA: ${edu.CGPA}")
                }
                sb.appendLine()
            }
        }

        // 7. Certifications
        val validCerts = certificate.filter { it.topic.isNotBlank() }
        if (validCerts.isNotEmpty()) {
            sb.appendLine("CERTIFICATIONS")
            sb.appendLine("--------------------------------------------------")
            validCerts.forEach { cert ->
                sb.appendLine("• ${cert.topic} — ${cert.association}")
            }
            sb.appendLine()
        }

        return sb.toString()
    }
}
