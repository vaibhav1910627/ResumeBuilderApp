package com.example.myresumeapp.feature.preview

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myresumeapp.components.ResumeCard
import com.example.myresumeapp.components.ResumeTopAppBar
import com.example.myresumeapp.core.theme.md_theme_light_onPrimary
import com.example.myresumeapp.core.theme.md_theme_light_onSecondary
import com.example.myresumeapp.core.theme.md_theme_light_onSecondaryContainer
import com.example.myresumeapp.core.theme.md_theme_light_onTertiary
import com.example.myresumeapp.core.theme.md_theme_light_primary
import com.example.myresumeapp.core.theme.md_theme_light_secondary
import com.example.myresumeapp.core.theme.md_theme_light_secondaryContainer
import com.example.myresumeapp.core.theme.md_theme_light_tertiary
import com.example.myresumeapp.core.utils.JsonBackupUtils.toFormattedPlainText
import com.example.myresumeapp.data.model.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    uiState: UiState,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSaveDatabase: () -> Unit,
    onDownloadPDF: (Uri?) -> Unit,
    onDownloadImage: (Uri?) -> Unit,
    onImportBackup: (Uri?) -> Unit,
    onExportBackup: (Uri?) -> Unit,
    onUpdateResumeStyle: (String) -> Unit

) {

    val textColor = MaterialTheme.colorScheme.onBackground
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = textColor,
        unfocusedTextColor = textColor,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    val clipboardManager = LocalClipboardManager.current
    val createJson =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) onExportBackup(uri)
        }

    val openJson =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportBackup(uri)
        }
    val context = androidx.compose.ui.platform.LocalContext.current
    val createPDF =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) {
                onDownloadPDF(uri)
                sharePdfFile(context, uri)
            }
        }
    val createImage =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
            onDownloadImage(uri)
        }

    Scaffold(
        topBar = {
            ResumeTopAppBar(
                title = "Preview & Export",
                onEdit
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Resume Preview", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Classic", "Modern", "Executive", "Minimal").forEach { styleName ->
                    FilterChip(
                        selected = uiState.resume.resumeStyle == styleName,
                        onClick = { onUpdateResumeStyle(styleName) },
                        label = { Text(styleName) }
                    )
                }
            }
            //resume card

            ResumeCard(resume = uiState.resume, modifier = Modifier.fillMaxWidth())


            Button(
                onClick = {
                    createPDF.launch("Resume_${uiState.resume.personal.name.ifBlank { "My" }}.pdf")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = md_theme_light_primary,
                    contentColor = md_theme_light_onPrimary,
                ),
                elevation = ButtonDefaults.buttonElevation(4.dp)
            ) {
                Text(
                    "Download PDF Resume",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSaveDatabase,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = md_theme_light_secondary,
                            contentColor = md_theme_light_onSecondary
                        )
                    ) {
                        Text(if (uiState.isSaving) "Saving..." else "Save")
                    }

                    Button(
                        onClick = { onDownloadPDF(null) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = md_theme_light_tertiary,
                            contentColor = md_theme_light_onTertiary
                        )
                    ) {
                        Text("Save to Práce Folder")
                    }

                    Button(
                        onClick = {
                            createImage.launch("Resume_${uiState.resume.personal.name.ifBlank { "My" }}.png")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = md_theme_light_secondaryContainer,
                            contentColor = md_theme_light_onSecondaryContainer
                        )
                    ) {
                        Text("As Image")
                    }
                }

                Spacer(Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = { createJson.launch("Resume_Backup_${uiState.resume.personal.name.ifBlank { "Data" }}.json") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Export JSON", style = MaterialTheme.typography.bodySmall)
                        }

                        OutlinedButton(
                            onClick = { openJson.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Import JSON", style = MaterialTheme.typography.bodySmall)
                        }

                        OutlinedButton(
                            onClick = {
                                val text = uiState.resume.toFormattedPlainText()
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(
                                    context,
                                    "Copied to clipboard!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy Plain Text",
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Text")
                        }
                    }


                    uiState.message?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        fun sharePdfFile(context: android.content.Context, uri: Uri) {
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = android.content.Intent.createChooser(intent, "Share Resume PDF")
            chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }