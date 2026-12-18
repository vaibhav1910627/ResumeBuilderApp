package com.example.myresumeapp.feature.viewmodel

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.SavedStateHandle
import com.example.myresumeapp.core.di.DispatcherProvider
import com.example.myresumeapp.data.local.ResumeEntity
import com.example.myresumeapp.data.model.PersonalDetails
import com.example.myresumeapp.data.model.ResumeData
import com.example.myresumeapp.data.repository.ResumeRepository
import com.example.myresumeapp.domain.usecase.BackupResumeUseCase
import com.example.myresumeapp.domain.usecase.ClearResumeSectionUseCase
import com.example.myresumeapp.domain.usecase.ManageProfileUseCase
import com.example.myresumeapp.navigation.Routes
import com.google.gson.Gson
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
//import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.test.advanceUntilIdle
@OptIn(ExperimentalCoroutinesApi::class)
class ResumeViewModelTest  {
    private lateinit var application: Application
    private lateinit var resumeRepository: ResumeRepository
    private lateinit var clearResumeSectionUseCase: ClearResumeSectionUseCase
    private lateinit var backupResumeUseCase: BackupResumeUseCase
    private lateinit var manageProfileUseCase: ManageProfileUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: ResumeViewModel

    private lateinit var testScheduler: TestCoroutineScheduler

    private lateinit var testDispatcher: TestDispatcher

    @Before
    fun setUp() {

        //i am using this mockkstatic and mockkconstructor because when i was making these tests i didnt connect to android device but this is running on jvm

        mockkStatic(Looper::class)
        every { Looper.getMainLooper() } returns mockk(relaxed = true)
//
//        mockkConstructor(Handler::class)
//        every { any<Handler>().post(any()) } answers {
//            (arg<Runnable>(0)).run()
//            true
//        }

//        testScheduler = TestCoroutineScheduler()
        testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        application = mockk(relaxed = true)
        resumeRepository = mockk(relaxed = true)
        clearResumeSectionUseCase = mockk(relaxed = true)
        backupResumeUseCase = mockk(relaxed = true)
        manageProfileUseCase = mockk(relaxed = true)
        savedStateHandle = SavedStateHandle()

        coEvery { manageProfileUseCase.getProfileList() } returns emptyList()
        coEvery { resumeRepository.getAllProfiles() } returns emptyList()
        coEvery { resumeRepository.createOrUpdate(any(), any()) } answers { firstArg() }

        val testDispatcherProvider = object : DispatcherProvider {
            override val main: CoroutineDispatcher get() = testDispatcher
            override val io: CoroutineDispatcher get() = testDispatcher
            override val default: CoroutineDispatcher get() = testDispatcher
        }
        viewModel = ResumeViewModel(
            application,
            resumeRepository,
            clearResumeSectionUseCase,
            backupResumeUseCase,
            savedStateHandle,
            manageProfileUseCase,
            testDispatcherProvider
        )

    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkStatic(Looper::class)
    }

    @Test
    fun `updatePersonal update personal details state correctly`() {
        viewModel.updatePersonal(
            firstName = "John",
            middleName = "Doe",
            lastName = "Smith",
            email = "john@example.com",
            phone = "1234567890",
            githublink = "github.com/johndoe",
            linkedlink = "linkedin.com/in/johndoe",
            location = "New York, NY"
        )

        val personal = viewModel.uiState.resume.personal
        assertEquals("John Doe Smith", personal.name)
        assertEquals("john@example.com", personal.email)
        assertEquals("1234567890", personal.phone)
        assertEquals("github.com/johndoe", personal.githublink)
        assertEquals("linkedin.com/in/johndoe", personal.linkedinlink)
        assertEquals("New York, NY", personal.location)

    }

    @Test
    fun `updateCareerObjective updates career description state`() {
        viewModel.updateCareerObjective("Experienced software engineer with a passion for Android.")

        assertEquals(
            "Experienced software engineer with a passion for Android.",
            viewModel.uiState.resume.career.careerDescription
        )
    }

    @Test
    fun `addExperience and removeExperience modify experience list correctly`() {
        val initialSize = viewModel.uiState.resume.experience.size

        viewModel.addExperience()
        assertEquals(initialSize + 1, viewModel.uiState.resume.experience.size)

        viewModel.removeExperience(0)
        assertEquals(initialSize, viewModel.uiState.resume.experience.size)
    }

    @Test
    fun `addSkill and removeSkill modify skills list correctly`() {
        viewModel.addSkill("Kotlin")
        assertTrue(viewModel.uiState.resume.skills.any { it.skill == "Kotlin" })

        val indexToTake = viewModel.uiState.resume.skills.indexOfFirst { it.skill == "Kotlin" }
        if (indexToTake != -1 && viewModel.uiState.resume.skills.size > 1) {
            viewModel.removeSkill(indexToTake)
            assertFalse(viewModel.uiState.resume.skills.any {it.skill == "Kotlin"})
        }

    }

    @Test
    fun `clearCurrentSection resets specified route section data`() {
        viewModel.updatePersonal(firstName = "Jane",
            middleName = "Doe", lastName = "Smith", email = "jane@example.com")
        assertEquals("Jane Doe Smith", viewModel.uiState.resume.personal.name)

        viewModel.clearCurrentSection(Routes.PERSONAL)
        assertEquals("", viewModel.uiState.resume.personal.name)
        assertEquals("", viewModel.uiState.resume.personal.email)
        assertEquals("Section Cleared", viewModel.uiState.message)
    }

    @Test
    fun `autofillSampleData populates sample details`() {
        viewModel.autofillSampleData()

        val resume = viewModel.uiState.resume
        assertEquals("Alex Smith Vance", resume.personal.name)
        assertEquals("alex.vance@example.com", resume.personal.email)
        assertTrue(resume.skills.isNotEmpty())
        assertTrue(resume.experience.isNotEmpty())
    }
    @Test
    fun `createNewProfile creates a profile and updates state`() = runTest {
        val newResume = ResumeData(id = "profile_1", personal = PersonalDetails(firstName = "New Profile"))
        coEvery { manageProfileUseCase.createProfile("New Profile") } returns newResume
        coEvery { manageProfileUseCase.getProfileList() } returns emptyList()

        var createdCalled = false
        viewModel.createNewProfile("New Profile") {
            createdCalled = true
        }

        advanceUntilIdle()

        assertTrue(createdCalled)
        assertEquals("profile_1", viewModel.uiState.resume.id)
        coVerify(exactly = 1) { manageProfileUseCase.createProfile("New Profile") }
    }

    @Test
    fun `switchProfile updates active resume when profile exists`() = runTest {
        val profileData = ResumeData(id = "profile_99", personal = PersonalDetails(firstName = "Switched Profile"))
        val json = Gson().toJson(profileData)
        val entity = ResumeEntity(id = "profile_99", resumeJson = json)

        coEvery { manageProfileUseCase.getProfile("profile_99") } returns profileData
        coEvery { manageProfileUseCase.getProfileList() } returns emptyList()

        viewModel.switchProfile("profile_99")
        advanceUntilIdle()

        assertEquals("profile_99", viewModel.uiState.resume.id)
        assertEquals("Switched Profile", viewModel.uiState.resume.personal.name)
    }

    @Test
    fun `deleteProfile calls repository delete and reloads profiles`() = runTest {
        coEvery { resumeRepository.deleteProfile("profile_1") } returns Unit
        coEvery { resumeRepository.getAllProfiles() } returns emptyList()

        viewModel.deleteProfile("profile_1")
        advanceUntilIdle()

        coVerify(exactly = 1) { resumeRepository.deleteProfile("profile_1") }
    }

    @Test
    fun `atsScoreResult calculates ATS score based on current resume state`() {
        viewModel.autofillSampleData()

        val atsResult = viewModel.atsScoreResult
        assertNotNull(atsResult)
        assertTrue(atsResult.overallScore >= 70)

    }
}