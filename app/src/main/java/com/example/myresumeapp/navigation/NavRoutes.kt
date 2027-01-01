package com.example.myresumeapp.navigation

import android.R
import android.R.attr.id
import android.R.attr.onClick
import android.widget.Toast
import androidx.activity.compose.LocalActivityResultRegistryOwner.provides
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons.Default as Default
import com.example.myresumeapp.feature.editor.AchievementScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics

import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myresumeapp.components.AtsScoreBottomSheet
import com.example.myresumeapp.components.LocalAtsScore
import com.example.myresumeapp.components.LocalCoroutineScope
import com.example.myresumeapp.components.LocalCurrentStepIndex
import com.example.myresumeapp.components.LocalDrawerState
import com.example.myresumeapp.components.LocalIsSynced
import com.example.myresumeapp.components.LocalOnAtsClick
import com.example.myresumeapp.components.LocalOnStepSelected
import com.example.myresumeapp.components.LocalStepProgress
import com.example.myresumeapp.feature.editor.CareerObjectiveScreen
import com.example.myresumeapp.feature.editor.CertificateScreen
import com.example.myresumeapp.feature.editor.ExperienceScreen
import com.example.myresumeapp.feature.editor.HigherEducationScreen
import com.example.myresumeapp.feature.editor.LanguageScreen
import com.example.myresumeapp.feature.auth.LoginScreen
import com.example.myresumeapp.feature.editor.PersonalScreen
import com.example.myresumeapp.feature.preview.PreviewScreen
import com.example.myresumeapp.feature.editor.ProjectScreen
import com.example.myresumeapp.feature.editor.SchoolEducation10Screen
import com.example.myresumeapp.feature.editor.SchoolEducation12Screen
import com.example.myresumeapp.feature.auth.SignupScreen
import com.example.myresumeapp.feature.editor.AchievementScreen
import com.example.myresumeapp.feature.editor.SkillScreen
import com.example.myresumeapp.feature.viewmodel.ResumeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import com.google.firebase.auth.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.IconButton
import com.example.myresumeapp.components.LocalCurrentProfileId
import com.example.myresumeapp.components.LocalOnCreateProfile
import com.example.myresumeapp.components.LocalOnDeleteProfile
import com.example.myresumeapp.components.LocalOnSettingsClick
import com.example.myresumeapp.components.LocalOnSignOutClick
import com.example.myresumeapp.components.LocalOnSwitchProfile
import com.example.myresumeapp.components.LocalProfiles
import com.example.myresumeapp.components.LocalResumeViewModel
import com.example.myresumeapp.components.LocalUse3DCarousel
import com.example.myresumeapp.feature.editor.CustomSectionScreen
import com.example.myresumeapp.feature.latex.BuildModeSelectionScreen
import com.example.myresumeapp.feature.latex.LateXEditorScreen
import com.example.myresumeapp.feature.settings.SettingsScreen

object Routes {

    const val SETTINGS = "settings"
    const val SIGNUP = "signup"


    const val LOGIN = "login"
    const val PERSONAL = "personal"

    const val CAREER = "CAREER"

    const val SCHOOL10EDUCATION = "school10Education"

    const val SCHOOL12EDUCATION = "school12Education"

    const val HIGHEREDUCATION = "higherEducation"

    const val SKILLS = "skills"
    const val EXPERIENCE = "experience"

    const val LANGUAGE = "language"
    const val PROJECT = "project"
    const val CERTIFICATES = "certificates"
    const val ACHIEVEMENTS = "achievements"

    const val PREVIEW = "PREVIEW"

    const val CUSTOM_SECTION = "custom_section"

    const val BUILD_MODE_SELECTION = "build_mode_selection"

    const val LATEX_EDITOR = "latex_editor"
}

val editorRoutes = listOf(
    Routes.PERSONAL,
    Routes.CAREER,
    Routes.SKILLS,
    Routes.SCHOOL10EDUCATION,
    Routes.SCHOOL12EDUCATION,
    Routes.HIGHEREDUCATION,
    Routes.EXPERIENCE,
    Routes.PROJECT,
    Routes.ACHIEVEMENTS,
    Routes.CERTIFICATES,
    Routes.LANGUAGE,
    Routes.CUSTOM_SECTION,
    Routes.PREVIEW


)

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController(),
                  themeMode: Int = 0,
                  onThemeModeChange: (Int) -> Unit = {}
) {
    val resumeViewModel: ResumeViewModel = hiltViewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    //to be erased in future mb
    var showAtsSheet by remember { mutableStateOf(false) }
    val atsResult = resumeViewModel.atsScoreResult
    var profileToDelete by remember { mutableStateOf<Pair<String, String>?>(null) }

    var use3DCarousel by remember { mutableStateOf(true) }
    var saveToRezumeFolder by remember { mutableStateOf(true) }
    var enableHaptics by remember { mutableStateOf(true) }

    profileToDelete?.let { (id, title) ->
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = { Text("Delete Resume Profile") },
            text = { Text("Are you sure you want to delete '$title'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        resumeViewModel.deleteProfile(id)
                        profileToDelete = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )

                }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showAtsSheet) {
        com.example.myresumeapp.components.AtsScoreBottomSheet(
            atsResult = atsResult,
            onDismiss = { showAtsSheet = false },
            onNavigateToSection = { route ->
                showAtsSheet = false
                navController.navigate(route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
//                    restoreState = true
                }
            }
        )
    }


    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showDrawer = currentRoute != Routes.SIGNUP && currentRoute != Routes.LOGIN

    val drawerContent: @Composable () -> Unit = {
        AppDrawerContent(
            currentRoute = currentRoute,
            drawerState = drawerState,
            scope = scope,
            atsResult = atsResult,
            resumeViewModel = resumeViewModel,
            navController = navController,
            onShowAtSheet = { showAtsSheet = true },
            onDeleteProfile = { profileToDelete = it }
        )
    }


    val rawStepIndex = editorRoutes.indexOf(currentRoute)
    val currentStepIndex = if (rawStepIndex != -1) rawStepIndex else null
    val currentProgress =
        if (currentStepIndex != null) (currentStepIndex + 1).toFloat() / editorRoutes.size else 0f
    val profiles = resumeViewModel.profilesList.value
    val currentProfileId = resumeViewModel.currentProfileId.value
    val isSynced by resumeViewModel.isSynced.collectAsState(initial = true)
//    if (showDrawer) {
    CompositionLocalProvider(
        LocalDrawerState provides drawerState,
        LocalCoroutineScope provides scope,
        LocalAtsScore provides atsResult.overallScore,
        LocalOnAtsClick provides { showAtsSheet = true },
        LocalIsSynced provides isSynced,
        LocalStepProgress provides currentProgress,
        LocalUse3DCarousel provides use3DCarousel,
        LocalCurrentStepIndex provides currentStepIndex,
        LocalOnStepSelected provides { targetIndex ->
            val targetRoute = editorRoutes.getOrNull(targetIndex)
            if (targetRoute != null && targetRoute != currentRoute) {
                navController.navigate(targetRoute) {
                    popUpTo(Routes.PERSONAL) { inclusive = false }
                    launchSingleTop = true
                }
            }
        },

        LocalProfiles provides profiles,
        LocalCurrentProfileId provides currentProfileId,
        LocalOnSwitchProfile provides { id -> resumeViewModel.switchProfile(id) },
        LocalOnCreateProfile provides { title -> resumeViewModel.createNewProfile(title) {} },
        LocalOnDeleteProfile provides { id -> resumeViewModel.deleteProfile(id) },
        LocalOnSettingsClick provides { navController.navigate(Routes.SETTINGS) },
        LocalOnSignOutClick provides {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        },
        LocalResumeViewModel provides resumeViewModel
    ) {
        if (showDrawer) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = drawerContent
            ) {
                ResumeNavHost(
                    navController = navController,
                    resumeViewModel = resumeViewModel,
                    use3DCarousel = use3DCarousel,
                    on3DCarouselChange = { use3DCarousel = it },
                    saveToRezumeFolder = saveToRezumeFolder,
                    onSaveToRezumeFolderChange = { saveToRezumeFolder = it },
                    enableHaptics = enableHaptics,
                    onEnableHapticsChange = { enableHaptics = it },
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
            }

        } else {
            ResumeNavHost(
                navController = navController,
                resumeViewModel = resumeViewModel,
                use3DCarousel = use3DCarousel,
                on3DCarouselChange = { use3DCarousel = it },
                saveToRezumeFolder = saveToRezumeFolder,
                onSaveToRezumeFolderChange = { saveToRezumeFolder = it },
                enableHaptics = enableHaptics,
                onEnableHapticsChange = { enableHaptics = it }
            )

        }
    }
}

@Composable
fun ResumeNavHost(
    navController: NavHostController,
    resumeViewModel: ResumeViewModel,
    use3DCarousel: Boolean,
    on3DCarouselChange: (Boolean) -> Unit,
    saveToRezumeFolder: Boolean,
    onSaveToRezumeFolderChange: (Boolean) -> Unit,
    enableHaptics: Boolean,
    onEnableHapticsChange: (Boolean) -> Unit,
    themeMode: Int = 0,
    onThemeModeChange: (Int) -> Unit = {}

) {
    var showAtsSheet by remember { mutableStateOf(false) }
    val atsResult = resumeViewModel.atsScoreResult

//    if (showAtsSheet) {
//        var use3DCarousel by remember { mutableStateOf(true) }
//        var saveToRezumeFolder by remember { mutableStateOf(true) }
//        var enableHaptics by remember { mutableStateOf(true) }

    if (showAtsSheet) {
        AtsScoreBottomSheet(
            atsResult = atsResult,
            onDismiss = {
                showAtsSheet = false
            },
            onNavigateToSection = { route ->
                showAtsSheet = false
                navController.navigate(route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
//                    restoreState = true
                }
            }
        )

    }
    CompositionLocalProvider(
        LocalAtsScore provides atsResult.overallScore,
        LocalOnAtsClick provides { showAtsSheet = true }
    ) {
        NavHost(
            navController, startDestination = Routes.SIGNUP,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) },
            popEnterTransition = { fadeIn(animationSpec = tween(300)) },
            popExitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            composable(Routes.BUILD_MODE_SELECTION) {
                BuildModeSelectionScreen(
                    onSelectFormBuilder = {
                        resumeViewModel.updateBuildMode(false)
                        navController.navigate(Routes.PERSONAL)
                    },
                    onSelectLatex = {
                        resumeViewModel.updateBuildMode(true)
                        navController.navigate(Routes.LATEX_EDITOR)
                    },
                    onImportJson = { uri ->
                        resumeViewModel.importBackupJson(uri)
                        navController.navigate(Routes.PREVIEW)
                    }
                )
            }

            composable(Routes.LATEX_EDITOR) {
                LateXEditorScreen(
                    uiState = resumeViewModel.uiState,
                    onBack = { navController.popBackStack() },
                    onUpdateLatexSource = { source -> resumeViewModel.updateLatexSource(source) }
                )
            }
            composable(Routes.SIGNUP) {
                SignupScreen(
                    onSignUp = { email, password, onSuccess, onError ->

                        resumeViewModel.signUp(
                            email, password,
                            onSuccess = {
                                resumeViewModel.isGuestMode = false


                                navController.navigate(Routes.BUILD_MODE_SELECTION) {
                                    popUpTo(Routes.SIGNUP) { inclusive = true }
                                }
                            },
                            onError = { error ->
//                                Toast.makeText("Something went wrong")
                            }
                        )
                    },
                    onNavigateToLogin = { navController.navigate(Routes.LOGIN) },
                    onGuestLogin = {
                        resumeViewModel.isGuestMode = true
                        navController.navigate(Routes.BUILD_MODE_SELECTION)
                    }
                )
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        resumeViewModel.isGuestMode = false
                        resumeViewModel.syncAllGuestProfilesToCloud()
                        navController.navigate(Routes.BUILD_MODE_SELECTION)
                    },
                    onNavigateToSignup = { navController.navigate(Routes.SIGNUP) },
                    onGuestLogin = {
                        resumeViewModel.isGuestMode = true
                        navController.navigate(Routes.BUILD_MODE_SELECTION)
                    }
                )
            }

            composable(Routes.PERSONAL) {
                PersonalScreen(
                    uiState = resumeViewModel.uiState,
                    onNext = { navController.navigate(Routes.CAREER) },
                    onPhotoPicked = resumeViewModel::setPhotoUri,
                    onFieldChange = resumeViewModel::updatePersonal
                )
            }
            composable(Routes.CAREER) {
                CareerObjectiveScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.SKILLS) },
                    onFieldChange = resumeViewModel::updateCareerObjective
                )
            }

            composable(Routes.SKILLS) {
                SkillScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.SCHOOL10EDUCATION) },
                    onAdd = resumeViewModel::addSkill,
                    onRemove = resumeViewModel::removeSkill,
                    onFieldChange = resumeViewModel::updateSkill
                )
            }

            composable(Routes.SCHOOL10EDUCATION) {
                SchoolEducation10Screen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.SCHOOL12EDUCATION) },
                    onFieldChange = resumeViewModel::updateSchool10Education
                )
            }
            composable(Routes.SCHOOL12EDUCATION) {
                SchoolEducation12Screen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.HIGHEREDUCATION) },
                    onFieldChange = resumeViewModel::updateSchool12Education
                )
            }
            composable(Routes.HIGHEREDUCATION) {
                HigherEducationScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.EXPERIENCE) },
                    onAdd = resumeViewModel::addHigherEducation,
                    onRemove = resumeViewModel::removeHigherEducation,
                    onFieldChange = resumeViewModel::updateHigherEducation
                )
            }

            composable(Routes.EXPERIENCE) {

                ExperienceScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.PROJECT) },
                    onAdd = resumeViewModel::addExperience,
                    onRemove = resumeViewModel::removeExperience,
                    onClearSection = { resumeViewModel.clearCurrentSection(Routes.EXPERIENCE) },
                    onFieldChange = resumeViewModel::updateExperience
                )

            }

            composable(Routes.PROJECT) {
                ProjectScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.ACHIEVEMENTS) },
                    onAdd = resumeViewModel::addProject,
                    onRemove = resumeViewModel::removeProject,
                    onFieldChange = resumeViewModel::updateProject
                )
            }

            composable(Routes.ACHIEVEMENTS) {
                AchievementScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.CERTIFICATES) },
                    onAdd = resumeViewModel::addAchievement,
                    onRemove = resumeViewModel::removeAchievement,
                    onFieldChange = resumeViewModel::updateAchievement
                )
            }

            composable(Routes.CERTIFICATES) {
                CertificateScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.LANGUAGE) },
                    onAdd = resumeViewModel::addCertificate,
                    onRemove = resumeViewModel::removeCertificate,
                    onFieldChange = resumeViewModel::updateCertificate
                )
            }


            composable(Routes.LANGUAGE) {
                LanguageScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.PREVIEW) },
                    onAdd = resumeViewModel::addLanguage,
                    onRemove = resumeViewModel::removeLanguage,
                    onFieldChange = resumeViewModel::updateLanguage
                )
            }

            //this is to add custom sections
            composable(Routes.CUSTOM_SECTION) {
                CustomSectionScreen(
                    uiState = resumeViewModel.uiState,
                    onPrev = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.PREVIEW) },
                    onUpdateSections = { sections -> resumeViewModel.updateCustomSections(sections) }
                )
            }

            //Preview
            composable(Routes.PREVIEW) {
                PreviewScreen(
                    uiState = resumeViewModel.uiState,
                    onEdit = {
                        navController.navigate(Routes.PERSONAL) {
                            popUpTo(Routes.PERSONAL) { inclusive = true }
                        }
                    },
                    onDelete = {
                        resumeViewModel.deleteAll {
                            navController.popBackStack(Routes.PERSONAL, inclusive = false)
                        }
                    },
                    onSaveDatabase = { resumeViewModel.saveFirebase() },
                    onDownloadPDF = { resumeViewModel.downloadPdfToRezumeFolder() },
                    onDownloadImage = { uri -> resumeViewModel.downloadImage(uri) },
                    onImportBackup = { uri -> resumeViewModel.importBackupJson(uri) },
                    onExportBackup = { uri -> resumeViewModel.exportBackupJson(uri) },
                    onUpdateResumeStyle = { style -> resumeViewModel.updateResumeStyle(style) },
                    onUpdateResume = { updated -> resumeViewModel.updateResume(updated) }
//                        navController.navigate(Routes.PERSONAL)
//
                )
            }


            composable(Routes.SETTINGS) {
                SettingsScreen(
                    use3DCarousel = use3DCarousel,
                    on3DCarouselChange = on3DCarouselChange,
                    saveToRezumeFolder = saveToRezumeFolder,
                    onSaveToRezumeFolderChange = onSaveToRezumeFolderChange,
                    enableHaptics = enableHaptics,
                    onEnableHapticsChange = onEnableHapticsChange,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
            }
        }
    }
}
