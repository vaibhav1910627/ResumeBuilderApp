package com.example.myresumeapp.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.Icons.Default
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.myresumeapp.core.theme.md_theme_dark_onPrimary
import com.example.myresumeapp.core.theme.md_theme_dark_onSecondaryContainer
import com.example.myresumeapp.core.theme.md_theme_light_surfaceContainer
import com.example.myresumeapp.core.utils.AtsScoreResult
import com.example.myresumeapp.data.model.ResumeData
import com.example.myresumeapp.feature.viewmodel.ResumeViewModel
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun AppDrawerContent(
    currentRoute: String?,
    drawerState: DrawerState,
    scope: CoroutineScope,
    atsResult: AtsScoreResult,
    resumeViewModel: ResumeViewModel,
    navController: NavHostController,
    onShowAtSheet: () -> Unit,
    onDeleteProfile: (Pair<String, String>) -> Unit
) {
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = androidx.compose.ui.Modifier.height(24.dp))
            Text(
                "Práce",
                modifier = androidx.compose.ui.Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = androidx.compose.ui.Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))

            Card(
                onClick = {
                    scope.launch { drawerState.close() }
                    onShowAtSheet()
                },
                colors = CardDefaults.cardColors(containerColor = md_theme_light_surfaceContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()

//                        .background(md_theme_light_surfaceContainer,
//                            shape = RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
//                    Row(modifier = Modifier.background(md_theme_dark_onSecondaryContainer, shape = RoundedCornerShape(16.dp))
//                        .padding(16.dp)) {
                    Column(modifier = Modifier) {
                        Text("ATS Completeness", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${atsResult.overallScore}% • ${atsResult.grade}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "ATS Score"
                    )
//                    }
                    TextButton(
                        onClick = {
                            scope.launch { drawerState.close() }
                            resumeViewModel.autofillSampleData()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp)
                            .background(md_theme_dark_onSecondaryContainer,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            "Autofill",
//                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))

            val navItems = listOf(
                Triple("Build Mode", Routes.BUILD_MODE_SELECTION, Default.Build),
                Triple("Personal Details", Routes.PERSONAL, Default.Person),
                Triple("Career Objective", Routes.CAREER, Default.Star),
                Triple("Skills", Routes.SKILLS, Default.Build),
                Triple("Higher Education", Routes.HIGHEREDUCATION, Default.School),
                Triple("Experience", Routes.EXPERIENCE, Default.Work),
                Triple("Projects", Routes.PROJECT, Default.Code),
                Triple("Achievements", Routes.ACHIEVEMENTS, Default.CheckCircle),
                Triple("Certificates", Routes.CERTIFICATES, Default.Check),
                Triple("Languages", Routes.LANGUAGE, Default.Info),
                Triple("Custom Section", Routes.CUSTOM_SECTION, Default.DashboardCustomize),
                Triple("Preview & Export", Routes.PREVIEW, Default.Share),
                Triple("Settings", Routes.SETTINGS, Icons.Outlined.Settings)
            )

            navItems.forEach { (title, route, icon) ->
                val isSelected = currentRoute == route
                NavigationDrawerItem(
                    icon = {
                        Icon(icon, contentDescription = title)
                    },
                    label = { Text(title) },
                    selected = isSelected,
                    onClick = {
                        scope.launch { drawerState.close() }
                        if (!isSelected) {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
//                                restoreState = true
                            }
                        }
                    },
                    modifier = androidx.compose.ui.Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Resume Profiles",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            resumeViewModel.profilesList.value.forEach { (id, title) ->
                val isSelected = resumeViewModel.uiState.resume.id == id
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text(title, maxLines = 1) },
                    badge = {
                        IconButton(
                            onClick = {
                                onDeleteProfile(id to title)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete Profile",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    selected = resumeViewModel.uiState.resume.id == id,
                    onClick = {
                        scope.launch { drawerState.close() }
                        resumeViewModel.switchProfile(id)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            if (!resumeViewModel.isGuestMode) {
                NavigationDrawerItem(
                    icon = {
                        Icon(
                            Icons.Default.ExitToApp,
                            contentDescription = "Sign Out"
                        )
                    },
                    label = {
                        Text(
                            "Sign Out",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }

                        com.google.firebase.Firebase.auth.signOut()
                        navController.navigate(Routes.SIGNUP) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = {
                    scope.launch { drawerState.close() }
                    resumeViewModel.createNewProfile("New Resume Profile") {
                        navController.navigate(Routes.PERSONAL) {
                            popUpTo(Routes.PERSONAL) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Profile", fontWeight = FontWeight.Bold)
            }


        }
    }
}