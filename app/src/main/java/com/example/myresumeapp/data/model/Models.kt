package com.example.myresumeapp.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import java.io.Serializable
import com.google.gson.annotations.SerializedName
import com.google.firebase.database.PropertyName
import okhttp3.internal.http2.Header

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

//this section is for templates

enum class LayoutStructure(val displayName: String) {
    SINGLE_COLUMN("Single Column"),
    TWO_COLUMN_LEFT_SIDEBAR("Left Sidebar"),
    TWO_COLUMN_RIGHT_SIDEBAR("Right Sidebar"),
    TOP_BANNER("Top Banner"),
    COMPACT_GRID("Compact Grid")
}

enum class HeaderStyle(val displayName: String) {
    CLASSIC_CENTERED("Classic Centered"),
    DARK_BANNER("Dark Banner"),
    AVATAR_LEFT("Avatar Left"),
    LEFT_ACCENT_LINE("Left Accent Line"),
    MINIMAL("Minimal")
}

enum class ColorTheme(
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val backgroundColor: Color,
    val textColor: Color,
    val accentColor: Color
) {
    NAVY("Navy", Color(0xFF18365D), Color(0xFF4A777A), Color(0xFFFFFFFF), Color(0xFF1A1A1A), Color(0xFF2B547E)),
    SLATE("Slate", Color(0xFF334155), Color(0xFF64748B), Color(0xFFF8FAFC), Color(0xFF0F172A), Color(0xFF475569)),
    EMERALD("Emerald", Color(0xFF065F46), Color(0xFF10B981), Color(0xFFF0FDF4), Color(0xFF064E3B), Color(0xFF059669)),
    CRIMSON("Crimson", Color(0xFF991B1B), Color(0xFFEF4444), Color(0xFFFEF2F2), Color(0xFF7F1D1D), Color(0xFFDC2626)),
    CORPORATE_BLUE("Corporate Blue", Color(0xFF0D47A1), Color(0xFF1976D2), Color(0xFFFAFAFA), Color(0xFF212121), Color(0xFF42A5F5)),
    MONOCHROME_DARK("Monochrome Dark", Color(0xFF18181B), Color(0xFF3F3F46), Color(0xFFFFFFFF), Color(0xFF09090B), Color(0xFF71717A))
}

enum class DividerStyle(val displayName: String) {
    SOLID_LINE("Solid Line"),
    DoUBLE_LINE("Double Line"),
    PILL_HEADER("Pill Header"),
    LEFT_ACCENT_STRIP("Left Accent Strip")
}

@Immutable
data class PresetTemplate(
    val name: String,
    val config: TemplateConfig
): Serializable

@Immutable
data class TemplateConfig(
    val layoutStructure: LayoutStructure = LayoutStructure.SINGLE_COLUMN,
    val headerStyle: HeaderStyle = HeaderStyle.CLASSIC_CENTERED,
    val colorTheme: ColorTheme = ColorTheme.CORPORATE_BLUE,
    val dividerStyle: DividerStyle = DividerStyle.SOLID_LINE
): Serializable {

    fun toStyleString(): String{
        return "${layoutStructure.name}|${headerStyle.name}|${colorTheme.name}|${dividerStyle.name}"
    }

    companion object {
        val PRESETS = listOf(
            PresetTemplate("Classic", TemplateConfig(LayoutStructure.SINGLE_COLUMN, HeaderStyle.CLASSIC_CENTERED, ColorTheme.CORPORATE_BLUE, DividerStyle.SOLID_LINE)),
            PresetTemplate("Modern", TemplateConfig(LayoutStructure.SINGLE_COLUMN, HeaderStyle.LEFT_ACCENT_LINE, ColorTheme.SLATE, DividerStyle.LEFT_ACCENT_STRIP)),
            PresetTemplate("Executive", TemplateConfig(LayoutStructure.TOP_BANNER, HeaderStyle.DARK_BANNER, ColorTheme.NAVY, DividerStyle.DoUBLE_LINE)),
            PresetTemplate("Minimal", TemplateConfig(LayoutStructure.SINGLE_COLUMN, HeaderStyle.MINIMAL, ColorTheme.MONOCHROME_DARK, DividerStyle.SOLID_LINE)),
            PresetTemplate("Emerald Sidebar", TemplateConfig(LayoutStructure.TWO_COLUMN_LEFT_SIDEBAR, HeaderStyle.AVATAR_LEFT, ColorTheme.EMERALD, DividerStyle.PILL_HEADER)),
            PresetTemplate("Crimson Banner", TemplateConfig(LayoutStructure.TOP_BANNER, HeaderStyle.DARK_BANNER, ColorTheme.CRIMSON, DividerStyle.SOLID_LINE)),
            PresetTemplate("Tech Right Sidebar", TemplateConfig(LayoutStructure.TWO_COLUMN_RIGHT_SIDEBAR, HeaderStyle.LEFT_ACCENT_LINE, ColorTheme.CORPORATE_BLUE, DividerStyle.LEFT_ACCENT_STRIP)),
            PresetTemplate("Compact Grid", TemplateConfig(LayoutStructure.COMPACT_GRID, HeaderStyle.CLASSIC_CENTERED, ColorTheme.SLATE, DividerStyle.PILL_HEADER))

        )

        fun fromStyleString(style: String): TemplateConfig {
            if (style.isBlank()) return PRESETS[0].config

            PRESETS.firstOrNull { it.name.equals(style, ignoreCase = true) }?.let {return it.config }

            val parts = style.split("|")
            if (parts.size == 4) {
                return try {
                    TemplateConfig(
                        layoutStructure = LayoutStructure.valueOf(parts[0]),
                        headerStyle = HeaderStyle.valueOf(parts[1]),
                        colorTheme = ColorTheme.valueOf(parts[2]),
                        dividerStyle = DividerStyle.valueOf(parts[3])
                    )
                } catch (e: Exception) {
                    PRESETS[0].config
                }
            }
            return PRESETS[0].config
        }
    }
}