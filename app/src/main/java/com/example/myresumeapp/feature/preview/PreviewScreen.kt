package com.example.myresumeapp.feature.preview

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.net.Uri
import android.view.RoundedCorner
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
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
import com.example.myresumeapp.core.utils.generateResumeImageToURI
import com.example.myresumeapp.core.utils.generateResumePDFToURI
import com.example.myresumeapp.data.model.ResumeData
import com.example.myresumeapp.data.model.UiState
import com.google.firebase.database.core.RepoManager.resume
import java.io.File
import java.io.FileOutputStream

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
    onUpdateResumeStyle: (String) -> Unit,
    onUpdateResume: (ResumeData) -> Unit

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

    var showDownloadMenu by remember { mutableStateOf(false) }
    var showCopyMenu by remember { mutableStateOf(false) }
    val openJson =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onImportBackup(uri)
        }
    val context = androidx.compose.ui.platform.LocalContext.current
    var showSuccessOverlay by remember { mutableStateOf(false) }
    val createPDF =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) {
                onDownloadPDF(uri)
                sharePdfFile(context, uri)
                showSuccessOverlay = true
            }
        }
    val createImage =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
            onDownloadImage(uri)
        }

    var isCardEditing by remember { mutableStateOf(false) }
    Scaffold(
//        topBar = {
//            ResumeTopAppBar(
//                title = "Preview & Export",
//                onEdit
//            )
//        }
    ) { paddingValues ->
        Column(
            Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Preview",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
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

            ResumeCard(
                resume = uiState.resume,
                modifier = Modifier.fillMaxWidth(),
                isEditing = isCardEditing,
                onEditToggle = { isCardEditing = !isCardEditing },
                onUpdateResume = onUpdateResume
            )

//            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1.5f)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        tonalElevation = 4.dp
                    ) {

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
//                    createPDF.launch("Resume_${uiState.resume.personal.name.ifBlank { "My" }}.pdf")
                                        onDownloadPDF(null)
                                        showSuccessOverlay = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Download",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            VerticalDivider(
                                modifier = Modifier
                                    .fillMaxHeight(0.5f)
                                    .width(1.dp),
                                color = MaterialTheme.colorScheme.onPrimary.copy(0.4f)
                            )

                            Box(
                                modifier = Modifier
                                    .width(32.dp)
                                    .fillMaxHeight()
                                    .clickable { showDownloadMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "More Options",
                                )
                            }
                        }
                    }


//                    Box(modifier = Modifier.fillMaxWidth()
//                        .wrapContentSize(Alignment.Center))
                    DropdownMenu(
                        expanded = showDownloadMenu,
                        onDismissRequest = { showDownloadMenu = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        offset = DpOffset(x = 400.dp, y = 4.dp)

                    ) {
                        DropdownMenuItem(
                            text = { Text("PDF") },
                            onClick = {
                                showDownloadMenu = false
                                onDownloadPDF(null)
                                showSuccessOverlay = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Image") },
                            onClick = {
                                showDownloadMenu = false
                                onDownloadImage(null)
                            }
                        )
                    }
                }


                //COpy Button

            }

//            Spacer(Modifier.height(2.dp))

//            Row(
//                horizontalArrangement = Arrangement.spacedBy(12.dp),
//            ) {
//                OutlinedButton(
//                    onClick = { createJson.launch("Resume_Backup_${uiState.resume.personal.name.ifBlank { "Data" }}.json") },
//                    modifier = Modifier.width(200.dp)
//                ) {
//                    Text("Export JSON", style = MaterialTheme.typography.bodySmall)
//                }
//
//            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
//                        border = BorderStroke(
//                            1.dp,
//                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
//                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        val text = uiState.resume.toFormattedPlainText()
                                        clipboardManager.setText(AnnotatedString(text))
                                        Toast.makeText(
                                            context,
                                            "Copied to clipboard!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {

                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Plain Text",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Copy",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            VerticalDivider(
                                modifier = Modifier
                                    .fillMaxHeight(0.5f)
                                    .width(1.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .fillMaxHeight()
                                    .clickable { showCopyMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "More Copy Options"
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = showCopyMenu,
                        onDismissRequest = { showCopyMenu = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Copy Plain Text") },
                            onClick = {
                                showCopyMenu = false
                                val text = uiState.resume.toFormattedPlainText()
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied plain text!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Image") },
                            onClick = {
                                showCopyMenu = false
                                copyResumeImageToClipboard(context, uiState.resume)
                                Toast.makeText(
                                    context,
                                    "Saved PDF directly to folder!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
//                        border = BorderStroke(
//                            1.dp,
//                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
//                        )
                    ) {
                        Box(
                            modifier = Modifier
//                                .fillMaxSize()
                                .clickable {
                                    createJson.launch("Resume_Backup_${uiState.resume.personal.name.ifBlank { "Data" }}.json")
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Export JSON",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
//                    border = BorderStroke(
//                        1.dp,
//                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
//                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
//                                createPDF.launch("Resume_${uiState.resume.personal.name.ifBlank { "My" }}.pdf")
                                shareResumePdfDirectly(context, uiState)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Share"/*, fontWeight = FontWeight.Bold*/)
                        }
                    }
                }
            }
            Spacer(Modifier.height(100.dp))


            uiState.message?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (showSuccessOverlay) {
            SuccessCelebrationOverlay(
                message = "Your professional resume PDF has been saved successfully!",
                onDismiss = { showSuccessOverlay = false }
            )
        }
    }
}

fun sharePdfFile(context: Context, uri: Uri) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(android.content.Intent.EXTRA_STREAM, uri)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = android.content.Intent.createChooser(intent, "Share Resume PDF")
    chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(chooser)
}

fun shareResumePdfDirectly(context: Context, uiState: UiState) {
    try {
        val cachePath = File(context.cacheDir, "pdf")
        cachePath.mkdirs()
        val file = File(cachePath, "Resume_${uiState.resume.personal.name.ifBlank { "My" }}.pdf")

        val uri = Uri.fromFile(file)
        generateResumePDFToURI(context, uiState.resume, null, uri)

        val pdfUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "Share Resume via")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to share: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SuccessCelebrationOverlay(
    message: String,
    onDismiss: () -> Unit
) {
    val scaleAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = "Resume Downloaded!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        "Awesome",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun copyResumeImageToClipboard(context: Context, resume: ResumeData) {
    try {
        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val file = File(cachePath, "resume_image.png")

        val imageUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        generateResumeImageToURI(context, resume, null, imageUri)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newUri(context.contentResolver, "Resume Image", imageUri)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(context, "Resume copied to clipboard as image!", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to copy image: ${e.message}", Toast.LENGTH_SHORT).show()

    }
}