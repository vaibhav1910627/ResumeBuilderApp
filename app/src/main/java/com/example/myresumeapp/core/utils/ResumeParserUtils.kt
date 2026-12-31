package com.example.myresumeapp.core.utils

import android.content.Context
import android.net.Uri
import androidx.room.util.splitToIntList
import com.example.myresumeapp.data.model.*
import com.itextpdf.text.pdf.PdfReader
import com.itextpdf.text.pdf.parser.PdfTextExtractor
import java.io.InputStream
import java.util.regex.Pattern

object ResumeParserUtils{
    fun extractTextFromPdf(context: Context, uri: Uri): String {
        val stringBuilder = StringBuilder()

        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val reader = PdfReader(inputStream)
                val numberOfPages = reader.numberOfPages

                for(i in 1..numberOfPages) {
                    val pageText = PdfTextExtractor.getTextFromPage(reader, i)
                    stringBuilder.append(pageText).append("\n")
                }
                reader.close()
                inputStream.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return stringBuilder.toString()
    }

    fun parseResumeText(rawText: String): ResumeData {
        if (rawText.isBlank()) return ResumeData()

        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }

        val emailRegex = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        val phoneRegex = Pattern.compile("(\\+?\\d{1,4}[-.\\s]?)?\\(?\\d{3}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{4}")
        val githubRegex = Pattern.compile("(github\\.com/[a-zA-Z0-9_-]+)")
        val linkedinRegex = Pattern.compile("(linkedin\\.com/in/[a-zA-Z0-9_-]+)")

        var foundEmail = ""
        var foundPhone = ""
        var foundGithub = ""
        var foundLinkedin = ""
        var fullName = ""

        for (line in lines) {
            val emailMatcher = emailRegex.matcher(line)
            if (emailMatcher.find() && foundEmail.isEmpty()) {
                foundEmail = emailMatcher.group()
            }

            val phoneMatcher = phoneRegex.matcher(line)
            if (phoneMatcher.find() && foundPhone.isEmpty()) {
                foundPhone = phoneMatcher.group()
            }

            val githubMatcher = githubRegex.matcher(line)
            if (githubMatcher.find() && foundPhone.isEmpty()) {
                foundGithub = githubMatcher.group()
            }

            val linkedinMatcher = linkedinRegex.matcher(line)
            if (linkedinMatcher.find() && foundLinkedin.isEmpty()) {
                foundLinkedin = linkedinMatcher.group()
            }

        }

        for (line in lines.take(5)) {
            if (!line.contains("@") && !line.contains("github", ignoreCase = true) && !line.contains("Linkedin", ignoreCase = true) && line.length in 3..35) {
                fullName = line
                break
            }
        }

        val nameParts = fullName.split(" ")
        val firstName = nameParts.firstOrNull() ?: ""
        val lastName = if (nameParts.size > 1) nameParts.last() else ""
        val middleName = if (nameParts.size > 2) nameParts.subList(1, nameParts.size - 1).joinToString(" ") else ""

        val personal = PersonalDetails(
            firstName = firstName,
            middleName = middleName,
            lastName = lastName,
            email = foundEmail,
            phone = foundPhone,
            githublink =  foundGithub,
            linkedinlink = foundLinkedin
        )

        val sections = splitIntoSections(rawText)
    val careerDesc = sections["CAREER"] ?: sections["OBJECTIVE"] ?: sections["SUMMARY"] ?: ""
    val career = CareerObjective(careerDescription = careerDesc.trim())

    val skillsText = sections["SKILLS"] ?: sections["TECHNICAL SKILLS"] ?: ""
    val extractedSkills = parseSkills(skillsText)

    val expText = sections["EXPERIENCE"] ?: sections["WORK EXPERIENCE"] ?: sections["EMPLOYMENT"] ?: ""
    val extractedExp = parseExperience(expText)

    val eduText = sections["EDUCATION"] ?: sections["ACADEMIC"] ?: ""
    val extractedEdu = parseEducation(eduText)

    val projText = sections["PROJECTS"] ?: ""
    val extractedProjects = parseProjects(projText)

    return ResumeData(
    personal = personal,
    career = career,
    skills = extractedSkills.first,
    skills2 = extractedSkills.second,
    skills3 = extractedSkills.third,
    experience = extractedExp.ifEmpty { listOf(Experience()) },
    higherEducation = extractedEdu.ifEmpty { listOf(HigherEducation()) },
    projects = extractedProjects.ifEmpty { listOf(Project()) }
    )
}

private fun splitIntoSections(text: String): Map<String, String> {
    val sectionMap = mutableMapOf<String, StringBuilder>()
    var currentSection = "HEADER"
    sectionMap[currentSection] = StringBuilder()

    val knownHeaders = listOf(
        "OBJECTIVE", "CAREER OBJECTIVE", "SUMMARY", "PROFESSIONAL SUMMARY",
        "SKILLS", "TECHNICAL SKILLS", "EXPERIENCE", "WORK EXPERIENCE", "EMPLOYMENT HISTORY",
        "EDUCATION", "ACADEMIC BACKGROUND", "PROJECTS", "CERTIFICATIONS", "LANGUAGES"
    )

    for (line in text.lines()) {
        val trimmedLine = line.trim()
        val upperLine = trimmedLine.uppercase()

        val matchedHeader = knownHeaders.firstOrNull { header ->
            upperLine == header || upperLine.startsWith("$header:") || (upperLine.endsWith(":") && upperLine.contains(header))
        }

        if (matchedHeader != null) {
            currentSection = when {
                matchedHeader.contains("SKILL") -> "SKILLS"
                matchedHeader.contains("EXPERIENCE") || matchedHeader.contains("EMPLOYMENT") -> "EXPERIENCE"
                matchedHeader.contains("EDUCATION") || matchedHeader.contains("ACADEMIC") -> "EDUCATION"
                matchedHeader.contains("PROJECT") -> "PROJECTS"
                matchedHeader.contains("OBJECTIVE") || matchedHeader.contains("SUMMARY") -> "CAREER"
                else -> matchedHeader
            }
            if (!sectionMap.containsKey(currentSection)) {
                sectionMap[currentSection] = StringBuilder()
            }
        } else {
            sectionMap[currentSection]?.append(trimmedLine)?.append("\n")
        }
    }

    return sectionMap.mapValues { it.value.toString().trim() }
}

private fun parseSkills(skillsText: String): Triple<List<Skills>, List<Skills2>, List<Skills3>> {
    if (skillsText.isBlank()) return Triple(listOf(Skills()), listOf(Skills2()), listOf(Skills3()))

    val allSkills = skillsText.split(Regex("[,•|\\n]"))
        .map { it.trim() }
        .filter { it.isNotBlank() && it.length < 30 }

    val progLangs = mutableListOf<Skills>()
    val frameworks = mutableListOf<Skills2>()
    val tools = mutableListOf<Skills3>()

    val knownLangs = setOf("kotlin", "java", "python", "javascript", "typescript", "c++", "c#", "swift", "go", "sql", "html", "css")
    val knownFrameworks = setOf("jetpack compose", "react", "flutter", "spring", "android sdk", "node.js", "express", "ktor", "room")

    for (skill in allSkills) {
        val lower = skill.lowercase()
        when {
            knownLangs.any { lower.contains(it) } -> progLangs.add(Skills(skill))
            knownFrameworks.any { lower.contains(it) } -> frameworks.add(Skills2(skill))
            else -> tools.add(Skills3(skill))
        }
    }

    return Triple(
        progLangs.ifEmpty { listOf(Skills()) },
        frameworks.ifEmpty { listOf(Skills2()) },
        tools.ifEmpty { listOf(Skills3()) }
    )
}

private fun parseExperience(expText: String): List<Experience> {
    if (expText.isBlank()) return emptyList()
    val blocks = expText.split("\n\n").filter { it.isNotBlank() }
    return blocks.map { block ->
        val lines = block.lines().map { it.trim() }
        val company = lines.firstOrNull() ?: ""
        val role = lines.getOrNull(1) ?: ""
        val responsibilities = lines.drop(2).joinToString("\n")
        Experience(company = company, role = role, responsibilities = responsibilities)
    }
}

private fun parseEducation(eduText: String): List<HigherEducation> {
    if (eduText.isBlank()) return emptyList()
    val lines = eduText.lines().map { it.trim() }.filter { it.isNotBlank() }
    return lines.map { line ->
        val parts = line.split(Regex("[-–|,]"))
        val degree = parts.firstOrNull()?.trim() ?: line
        val institution = parts.getOrNull(1)?.trim() ?: ""
        HigherEducation(degree = degree, institution = institution)
    }
}

private fun parseProjects(projText: String): List<Project> {
    if (projText.isBlank()) return emptyList()
    val lines = projText.lines().map { it.trim() }.filter { it.isNotBlank() }
    return lines.map { line ->
        Project(projectName = line)
    }
}
}