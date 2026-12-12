package com.example.myresumeapp.domain.usecase

import com.example.myresumeapp.data.model.*
import com.example.myresumeapp.navigation.Routes
import javax.inject.Inject

class ClearResumeSectionUseCase @Inject constructor() {
    operator fun invoke(currentResume: ResumeData, route: String): ResumeData {
        return when (route) {
            Routes.PERSONAL -> currentResume.copy(personal = PersonalDetails())
            Routes.CAREER -> currentResume.copy(career = CareerObjective())
            Routes.SKILLS -> currentResume.copy(skills = listOf(Skills()))
            Routes.HIGHEREDUCATION -> currentResume.copy(higherEducation = listOf(HigherEducation()))
            Routes.SCHOOL10EDUCATION -> currentResume.copy(school10Education = School10Education())
            Routes.SCHOOL12EDUCATION -> currentResume.copy(school12Education = School12Education())
            Routes.EXPERIENCE -> currentResume.copy(experience = listOf(Experience()))
            Routes.PROJECT -> currentResume.copy(projects = listOf(Project()))
            Routes.CERTIFICATES -> currentResume.copy(certificate = listOf(Certificates()))
            Routes.ACHIEVEMENTS -> currentResume.copy(achievements = listOf(Achievements()))
            Routes.LANGUAGE -> currentResume.copy(language = listOf(Language()))
            else -> currentResume
        }
    }
}