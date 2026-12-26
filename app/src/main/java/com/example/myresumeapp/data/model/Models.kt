package com.example.myresumeapp.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import java.io.Serializable
import com.google.gson.annotations.SerializedName
import com.google.firebase.database.PropertyName

@Immutable
data class Signup(
        val email: String = "",
        val password: String = ""
        ) : Serializable

@Immutable
data class Login(
    val email: String = "",
    val password: String = ""
): Serializable

@Immutable
data class PersonalDetails(
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val country: String = "",
    val countryCode: String = "+91",
    val location: String = "",
    val photoUrl: String = "",
    val githublink: String = "",
    val linkedinlink: String = "",
    val portfolioLink: String = ""
): Serializable {
    val name: String
        get() = listOf(firstName, middleName, lastName).filter {it.isNotBlank() }.joinToString(" ")
}


@Immutable
data class CareerObjective(
    val careerDescription: String = ""
): Serializable

@Immutable
data class HigherEducation(
    val degree: String = "",
    val institution: String = "",
    val startYear: String = "",
    val endYear: String = "",
    val CGPA: String =  "",

) : Serializable

@Immutable
data class Language(
    val language: String = "",
    val proficiency: String = ""
) : Serializable

@Immutable
data class Skills(
    val skill: String = ""
): Serializable

@Immutable
data class Skills2(
    val skill2: String = ""
) : Serializable

@Immutable
data class Skills3(
    val skill3: String = ""
): Serializable

@Immutable
data class Experience(
    val company: String = "",
    val role: String = "",
    val startMonthYear: String = "",
    val endMonthYear: String = "",
    val responsibilities: String = "",
): Serializable

@Immutable
data class Achievements(
    val achievements: String = "",
    val description: String = ""
): Serializable

@Immutable
data class Project(
    val projectName: String = "",
    val technology: String = "",
    val description: String = ""
): Serializable

@Immutable
data class School10Education(
    val school10: String = "",
    val board10: String = "",
    val startYear10: String = "",
    val endYear10: String = "",
    val percentage10: String =  ""
): Serializable

@Immutable
data class Certificates(
    val association: String = "",
    val startMonthYear: String= "",
    val endMonthYear: String = "",
    val topic: String = ""
): Serializable

@Immutable
data class School12Education(
    val school12: String = "",
    val board12: String = "",
    val startYear12: String = "",
    val endYear12: String = "",
    val percentage12: String =  ""
): Serializable


@Immutable
data class ResumeData(
    @get:PropertyName("00_id")
    @SerializedName("00_id")
    val id: String = "",

    @get:PropertyName("01_personal")
    @SerializedName("01_personal")
    val personal: PersonalDetails = PersonalDetails(),

    @get:PropertyName("02_career")
    @SerializedName("02_career")
    val career: CareerObjective = CareerObjective(),

    @get:PropertyName("03_skills")
    @SerializedName("03_skills")
    val skills: List<Skills> = listOf(Skills()),

    @get:PropertyName("04_skills2")
    @SerializedName("04_skills2")
    val skills2: List<Skills2> = listOf(Skills2()),

    @get:PropertyName("05_skills3")
    @SerializedName("03_skills3")
    val skills3: List<Skills3> = listOf(Skills3()),

    @get:PropertyName("06_higherEducation")
    @SerializedName("06_higherEducation")
    val higherEducation: List<HigherEducation> = listOf(HigherEducation()),

    @get:PropertyName("07_school10Education")
    @SerializedName("07_school10Education")
    val school10Education: School10Education = School10Education(),

    @get:PropertyName("08_school12Education")
    @SerializedName("08_school12Education")
    val school12Education: School12Education = School12Education(),

    @get:PropertyName("09_experience")
    @SerializedName("09_experience")
    val experience: List<Experience> = listOf(Experience()),

    @get:PropertyName("10_projects")
    @SerializedName("10_projects")
    val projects: List<Project> = listOf(Project()),

    @get:PropertyName("11_achievements")
    @SerializedName("11_achievements")
    val achievements: List<Achievements> = listOf(Achievements()),

    @get:PropertyName("12_certificate")
    @SerializedName("12_certificate")
    val certificate: List<Certificates> = listOf(Certificates()),

    @get:PropertyName("13_language")
    @SerializedName("13_language")
    val language: List<Language> = listOf(Language()),

    @get:PropertyName("14_customSections")
    @SerializedName("14_customSections")
    val customSections: List<CustomSection> = emptyList(),

    @get:PropertyName("15_resumeStyle")
    @SerializedName("15_resumeStyle")
    val resumeStyle: String = "Classic",

    @get:PropertyName("16_isLatexMode")
    @SerializedName("16_isLatexMode")
    val isLatexMode: Boolean = false,

    @get:PropertyName("17_latexSourceCode")
    @SerializedName("17_latexSourceCode")
    val latexSourceCode: String = """
        \documentclass{article}
        \begin{document}
        \section*{My Resume}
        \textbf{Name:} John Doe \\
        \textbf{Email:} john@example.com
        \end{document}
    """.trimIndent(),

    @get:PropertyName("18_updatedAt")
    @SerializedName("18_updatedAt")
    val updatedAt: Long = System.currentTimeMillis()

): Serializable



@Immutable
data class UiState(
    val resume: ResumeData = ResumeData(),
    val localPhotoUri: Uri? = null,
    val isSaving: Boolean = false,
    val lastSaveId: String? = null,
    val message: String? = null
)

@Immutable
data class CustomField(
    val label: String = "",
    val value: String = ""
): Serializable

@Immutable
data class CustomSection(
    val sectionTitle: String = "",
    val fields: List<CustomField> = listOf(CustomField())
): Serializable

fun formatRelativeTime(timeStamp: Long): String {
    if (timeStamp <= 0L) return "Edited recently"
    val diff = System.currentTimeMillis() - timeStamp
    val seconds = diff/1000
    val minutes = seconds/60
    val hours = minutes/60
    val days = hours / 24

    return when {
        seconds < 30 -> "Edited just now"
        minutes < 1 -> "Edited ${seconds}s ago"
        minutes < 60 -> "Edited ${minutes}m ago"
        hours < 60 -> "Edited ${hours}h ago"
        else -> "Edited ${days}d ago"
    }
}