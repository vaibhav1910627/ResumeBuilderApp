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
import androidx.compose.material3.ButtonDefaults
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
    ModalDrawerSheet(
        drawerContainerColor =
            MaterialTheme.colorScheme.surface, // Change to your preferred color (e.g., surface, primaryContainer, etc.)
        drawerContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = androidx.compose.ui.Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))

            Card(
                onClick = {
                    scope.launch { drawerState.close() }
                    onShowAtSheet()
                },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()

//                        .background(md_theme_light_surfaceContainer,
//                            shape = RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
//                    Row(modifier = Modifier.background(md_theme_dark_onSecondaryContainer, shape = RoundedCornerShape(16.dp))
//                        .padding(16.dp)) {
                    Column(modifier = Modifier,
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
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
//                Triple("Settings", Routes.SETTINGS, Icons.Outlined.Settings)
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
        }
    }
}