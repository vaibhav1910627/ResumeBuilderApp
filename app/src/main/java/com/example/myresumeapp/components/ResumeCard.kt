package com.example.myresumeapp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myresumeapp.data.model.*

@Composable
fun ResumeCard(
    resume: ResumeData,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    onEditToggle: () -> Unit = {},
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    Box(modifier = modifier) {
        val config = TemplateConfig.fromStyleString(resume.resumeStyle)

        DynamicResumeLayout(
            resume = resume,
            config = config,
            modifier = Modifier.fillMaxWidth(),
            isEditing = isEditing,
            onUpdateResume = onUpdateResume
        )

        IconButton(
            onClick = onEditToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Icon(
                imageVector = if (isEditing) Icons.Default.Check else Icons.Outlined.Edit,
                contentDescription = if (isEditing) "Done" else "Edit",
                tint = config.colorTheme.primaryColor
            )
        }
    }
}


// engine like that render dynamic resume
@Composable
fun DynamicResumeLayout(
    resume: ResumeData,
    config: TemplateConfig,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    isMiniature: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    val theme = config.colorTheme
    val contentPadding = if (isMiniature) 6.dp else 16.dp
    val sidebarPadding = if (isMiniature) 6.dp else 12.dp

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = theme.backgroundColor),
        border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            DynamicHeaderSection(
                resume = resume,
                config = config,
                isEditing = isEditing,
                isMiniature = isMiniature,
                onUpdateResume = onUpdateResume
            )

            // Render Body according to LayoutStructure
            when (config.layoutStructure) {
                LayoutStructure.TWO_COLUMN_LEFT_SIDEBAR -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        // Left Sidebar
                        Column(
                            modifier = Modifier
                                .weight(0.38f)
                                .background(
                                    theme.primaryColor.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(sidebarPadding)
                        ) {
                            SidebarContent(resume, config, isEditing, isMiniature, onUpdateResume)
                        }

                        Spacer(modifier = Modifier.width(if (isMiniature) 6.dp else 12.dp))

                        // Right Main Column
                        Column(modifier = Modifier.weight(0.62f)) {
                            MainContent(resume, config, isEditing, isMiniature, onUpdateResume)
                        }
                    }
                }

                LayoutStructure.TWO_COLUMN_RIGHT_SIDEBAR -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(contentPadding)
                    ) {
                        // Left Main Column
                        Column(modifier = Modifier.weight(0.62f)) {
                            MainContent(resume, config, isEditing, isMiniature, onUpdateResume)
                        }

                        Spacer(modifier = Modifier.width(if (isMiniature) 6.dp else 12.dp))

                        // Right Sidebar
                        Column(
                            modifier = Modifier
                                .weight(0.38f)
                                .background(
                                    theme.primaryColor.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(sidebarPadding)
                        ) {
                            SidebarContent(resume, config, isEditing, isMiniature, onUpdateResume)
                        }
                    }
                }
//                else -> { /*LayoutStructure.COMPACT_GRID -> {*/
//                    Column(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(contentPadding)
//                    ) {
//                        MainContent(resume, config, isEditing, onUpdateResume)
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Row(modifier = Modifier.fillMaxWidth()) {
//                            Column(modifier = Modifier.weight(1f)) {
//                                SidebarContent(resume, config, isEditing, onUpdateResume)
//                            }
//                        }
//                    }
//                }
                else -> {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        MainContent(resume, config, isEditing, isMiniature, onUpdateResume)
                        Spacer(modifier = Modifier.height(12.dp))
                        SidebarContent(resume, config, isEditing, isMiniature, onUpdateResume)
                    }
                }
            }
        }
    }
}


// Styles for the Header
@Composable
private fun DynamicHeaderSection(
    resume: ResumeData,
    config: TemplateConfig,
    isEditing: Boolean = false,
    isMiniature: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    val theme = config.colorTheme
    val contactInfo = listOfNotNull(
        resume.personal.email.takeIf { it.isNotBlank() },
        resume.personal.phone.takeIf { it.isNotBlank() },
        resume.personal.location.takeIf { it.isNotBlank() }
    ).joinToString(" • ")

    val links = listOfNotNull(
        resume.personal.githublink.takeIf { it.isNotBlank() },
        resume.personal.linkedinlink.takeIf { it.isNotBlank() }
    ).joinToString(" • ")

    when (config.headerStyle) {
        HeaderStyle.DARK_BANNER -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.primaryColor)
                    .padding(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = resume.personal.name.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    )
                    if (contactInfo.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contactInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }
                    if (links.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = links,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.accentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        HeaderStyle.AVATAR_LEFT -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = theme.primaryColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = theme.primaryColor,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = resume.personal.name.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = theme.primaryColor
                        )
                    )
                    if (contactInfo.isNotBlank()) {
                        Text(
                            text = contactInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textColor.copy(alpha = 0.7f)
                        )
                    }
                    if (links.isNotBlank()) {
                        Text(
                            text = links,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.secondaryColor
                        )
                    }
                }
            }
        }

        HeaderStyle.LEFT_ACCENT_LINE -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(48.dp)
                        .background(theme.primaryColor, shape = RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = resume.personal.name.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = theme.primaryColor
                        )
                    )
                    if (contactInfo.isNotBlank()) {
                        Text(
                            text = contactInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        HeaderStyle.MINIMAL -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = resume.personal.name.ifBlank { "Your Name" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = theme.textColor
                    )
                )
                if (contactInfo.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = contactInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textColor.copy(alpha = 0.6f)
                    )
                }
            }
        }

        else -> {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = resume.personal.name.ifBlank { "Your Name" },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = theme.primaryColor,
                        textAlign = TextAlign.Center
                    )
                )
                if (contactInfo.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = contactInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textColor.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
                if (links.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = links,
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.secondaryColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}


// header and divider both
@Composable
private fun DynamicSectionHeader(
    title: String,
    config: TemplateConfig,
    isMiniature: Boolean = false
) {
    val theme = config.colorTheme
    val titleStyle = if (isMiniature) {
        MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = theme.primaryColor
        )
    } else {
        MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            color = theme.primaryColor,
            letterSpacing = 1.sp
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isMiniature) 2.dp else 6.dp)
    ) {
        when (config.dividerStyle) {
            DividerStyle.PILL_HEADER -> {
                Surface(
                    shape = RoundedCornerShape(if (isMiniature) 4.dp else 12.dp),
                    color = theme.primaryColor,
                    modifier = Modifier.padding(bottom = if (isMiniature) 2.dp else 6.dp)
                ) {
                    Text(
                        text = title.uppercase(),
                        style = titleStyle.copy(
                            color = Color.White
                        ),
                        modifier = Modifier.padding(
                            horizontal = if (isMiniature) 6.dp else 12.dp,
                            vertical = if (isMiniature) 2.dp else 4.dp
                        )
                    )
                }
            }

            DividerStyle.LEFT_ACCENT_STRIP -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = if (isMiniature) 2.dp else 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (isMiniature) 3.dp else 4.dp)
                            .height(if (isMiniature) 12.dp else 16.dp)
                            .background(theme.primaryColor, shape = RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(if (isMiniature) 4.dp else 8.dp))
                    Text(
                        text = title.uppercase(),
                        style = titleStyle
                    )
                }
            }

            DividerStyle.DoUBLE_LINE -> {
                Text(
                    text = title.uppercase(),
                    style = titleStyle
                )
                Spacer(modifier = Modifier.height(1.dp))
                HorizontalDivider(color = theme.secondaryColor, thickness = 1.dp)
//                Spacer(modifier = Modifier.height(2.dp))
//                HorizontalDivider(color = theme.secondaryColor.copy(alpha = 0.5f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(if (isMiniature) 2.dp else 6.dp))
            }

            else -> {
                // solid line
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = theme.primaryColor,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                HorizontalDivider(color = theme.secondaryColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}


// main and sidebar
@Composable
private fun MainContent(
    resume: ResumeData,
    config: TemplateConfig,
    isEditing: Boolean = false,
    isMiniature: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    val theme = config.colorTheme

    // Creer Obj
    if (resume.career.careerDescription.isNotBlank()) {
        DynamicSectionHeader("Career Objective", config)
        Text(
            text = resume.career.careerDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textColor
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    // Work Ex
    val validExp = resume.experience.filter { it.company.isNotBlank() || it.role.isNotBlank() }
    if (validExp.isNotEmpty()) {
        DynamicSectionHeader("Work Experience", config)
        validExp.forEach { exp ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = exp.company,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = theme.textColor
                )
                Text(
                    text = "${exp.startMonthYear} - ${exp.endMonthYear}",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textColor.copy(alpha = 0.6f)
                )
            }
            if (exp.role.isNotBlank()) {
                Text(
                    text = exp.role,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.secondaryColor
                )
            }
            if (exp.responsibilities.isNotBlank()) {
                Text(
                    text = exp.responsibilities,
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
    }


    // Projects
    val validProjects = resume.projects.filter { it.projectName.isNotBlank() }
    if (validProjects.isNotEmpty()) {
        DynamicSectionHeader("Projects", config)
        validProjects.forEach { proj ->
            Text(
                text = proj.projectName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = theme.textColor
            )
            if (proj.technology.isNotBlank()) {
                Text(
                    text = "Tech: ${proj.technology}",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.secondaryColor
                )
            }
            if (proj.description.isNotBlank()) {
                Text(
                    text = proj.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SidebarContent(
    resume: ResumeData,
    config: TemplateConfig,
    isEditing: Boolean = false,
    isMiniature: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    val theme = config.colorTheme
    val bodyStyle =
        if (isMiniature) MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp) else MaterialTheme.typography.bodySmall
    val titleStyle = if (isMiniature) MaterialTheme.typography.labelSmall.copy(
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold
    ) else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)

    // Technical Skills
    val progLangs = resume.skills.map { it.skill }.filter { it.isNotBlank() }
    val frameworks = resume.skills2.map { it.skill2 }.filter { it.isNotBlank() }
    val tools = resume.skills3.map { it.skill3 }.filter { it.isNotBlank() }

    if (progLangs.isNotEmpty() || frameworks.isNotEmpty() || tools.isNotEmpty()) {
        DynamicSectionHeader("Skills", config, isMiniature)
        if (progLangs.isNotEmpty()) {
            Text(
                "Languages: ${progLangs.joinToString(", ")}",
                style = bodyStyle,
                color = theme.textColor
            )
        }
        if (frameworks.isNotEmpty()) {
            Text(
                "Frameworks: ${frameworks.joinToString(", ")}",
                style = bodyStyle,
                color = theme.textColor
            )
        }
        if (tools.isNotEmpty()) {
            Text(
                "Tools: ${tools.joinToString(", ")}",
                style = bodyStyle,
                color = theme.textColor
            )
        }
        Spacer(modifier = Modifier.height(if (isMiniature) 4.dp else 10.dp))
    }

    // Education
    val validEdu =
        resume.higherEducation.filter { it.degree.isNotBlank() || it.institution.isNotBlank() }
    if (validEdu.isNotEmpty()) {
        DynamicSectionHeader("Education", config, isMiniature)
        validEdu.forEach { edu ->
            Text(
                text = if (isMiniature && edu.institution.isNotBlank()) edu.degree else "${edu.degree} - ${edu.institution}",
                style = titleStyle,
                color = theme.textColor
            )
            if (isMiniature && edu.institution.isNotBlank()) {
                Text(
                    text = edu.institution,
                    style = bodyStyle,
                    color = theme.textColor.copy(alpha = 0.7f)
                )
            }
            Text(
                text = "${edu.startYear} - ${edu.endYear}",
                style = bodyStyle,
                color = theme.textColor.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(if (isMiniature) 2.dp else 4.dp))
        }
        Spacer(modifier = Modifier.height(if (isMiniature) 4.dp else 10.dp))
    }

    // Languages Spoken
    val spokenLangs = resume.language.filter { it.language.isNotBlank() }
    if (spokenLangs.isNotEmpty()) {
        DynamicSectionHeader("Languages", config, isMiniature) // <-- Pass isMiniature
        spokenLangs.forEach { lang ->
            Text(
                text = "${lang.language} (${lang.proficiency})",
                style = bodyStyle,
                color = theme.textColor
            )
        }
    }
}