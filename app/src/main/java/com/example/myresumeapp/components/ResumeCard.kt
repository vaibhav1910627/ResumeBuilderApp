package com.example.myresumeapp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myresumeapp.data.model.ResumeData

@Composable
fun ResumeCard(
    resume: ResumeData,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    onEditToggle: () -> Unit = {},
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    Box(modifier = modifier) {
        val style = resume.resumeStyle.ifBlank { "Classic" }

        when (style) {
            "Modern" -> ModernResumeLayout(resume, modifier, isEditing, onUpdateResume)
            "Executive" -> ExecutiveResumeLayout(resume, modifier, isEditing, onUpdateResume)
            "Minimal" -> MinimalResumeLayout(resume, modifier, isEditing, onUpdateResume)
            else -> ClassicResumeLayout(resume, modifier, isEditing, onUpdateResume)
        }
        IconButton(
            onClick = onEditToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Icon(
                imageVector = if (isEditing) Icons.Default.Check else Icons.Outlined.Edit,
                contentDescription = if (isEditing) "Done" else "Edit",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun ClassicResumeLayout(
    resume: ResumeData,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HeaderSection(resume, TextAlign.Center, isEditing, onUpdateResume)
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFBDBDBD), thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            BodyContent(resume, isEditing = isEditing, onUpdateResume = onUpdateResume)

        }
    }
}

@Composable
fun ModernResumeLayout(
    resume: ResumeData,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        border = BorderStroke(1.dp, Color(0xFF1976D2))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE3F2FD), shape = MaterialTheme.shapes.small)
                .padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            if (resume.personal.name.isNotBlank()) {
                Text(
                    resume.personal.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D47A1)
                )
            }
            val contactInfo = listOfNotNull(
                resume.personal.email.takeIf { it.isNotBlank() },
                resume.personal.phone.takeIf { it.isNotBlank() },
                resume.personal.location.takeIf { it.isNotBlank() }).joinToString(" | ")
            if (contactInfo.isNotBlank()) {
                Text(
                    contactInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0XFF37474F)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            BodyContent(resume, primaryColor = Color(0xFF0D47A1))
        }
    }
}

@Composable
fun ExecutiveResumeLayout(
    resume: ResumeData,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.dp, Color(0xFF212121))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            HeaderSection(resume, TextAlign.Start)
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFF212121), thickness = 2.dp)
            Spacer(modifier = Modifier.height(12.dp))
            BodyContent(resume, primaryColor = Color(0xFF212121))
        }
    }
}

@Composable
fun MinimalResumeLayout(
    resume: ResumeData,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            HeaderSection(resume, TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            BodyContent(resume, primaryColor = Color.Gray)
        }
    }
}

@Composable
private fun HeaderSection(
    resume: ResumeData,
    alignment: TextAlign,
    isEditing: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {},
    primaryColor: Color = Color(0xFF1A1A1A)
) {


    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (alignment == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start
    ) {
        if (isEditing) {

            BasicTextField(
                value = resume.personal.name,
                onValueChange = { newName ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(firstName = newName)))
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = alignment
                ),
//                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            BasicTextField(
                value = resume.personal.name,
                onValueChange = { newName ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(middleName = newName)))
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = alignment
                ),
//                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            BasicTextField(
                value = resume.personal.name,
                onValueChange = { newName ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(lastName = newName)))
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = alignment
                ),
//                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            BasicTextField(
                value = resume.personal.email,
                onValueChange = { newEmail ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(email = newEmail)))
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = alignment
                ),
//                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            BasicTextField(
                value = resume.personal.phone,
                onValueChange = { newPhone ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(phone = newPhone)))
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = alignment
                ),
//                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            BasicTextField(
                value = resume.personal.location,
                onValueChange = { newLoc ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(location = newLoc)))
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryColor,
                    textAlign = alignment
                ),
//                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            BasicTextField(
                value = resume.personal.githublink,
                onValueChange = { newGithub ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(githublink = newGithub)))
                },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2),
                    textAlign = alignment
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            BasicTextField(
                value = resume.personal.linkedinlink,
                onValueChange = { newLinkedin ->
                    onUpdateResume(resume.copy(personal = resume.personal.copy(linkedinlink = newLinkedin)))
                },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2),
                    textAlign = alignment
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            if (resume.personal.name.isNotBlank()) {

                Text(
                    resume.personal.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            val contactInfo = listOfNotNull(
                resume.personal.email.takeIf { it.isNotBlank() },
                resume.personal.phone.takeIf { it.isNotBlank() },
                resume.personal.location.takeIf { it.isNotBlank() }
            ).joinToString(" • ")

            if (contactInfo.isNotBlank()) {
                Text(
                    text = contactInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF424242),
                    textAlign = TextAlign.Center
                )
            }

            val links = listOfNotNull(
                resume.personal.githublink.takeIf { it.isNotBlank() },
                resume.personal.linkedinlink.takeIf { it.isNotBlank() }
            ).joinToString(" • ")

            if (links.isNotBlank()) {
                Text(
                    text = links,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF1976D2),
                    textAlign = alignment
                )
            }
        }
    }

}

//        Spacer(modifier = Modifier.height(12.dp))
//        HorizontalDivider(color = Color(0xFFBDBDBD), thickness = 1.dp)
//        Spacer(modifier = Modifier.height(12.dp))
@Composable
private fun BodyContent(
    resume: ResumeData,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    isEditing: Boolean = false,
    onUpdateResume: (ResumeData) -> Unit = {}
) {
    // 2. Career Objective
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        if (resume.career.careerDescription.isNotBlank()) {
            ResumeSectionHeader("CAREER OBJECTIVE")
            if (isEditing) {
                BasicTextField(
                    value = resume.career.careerDescription,
                    onValueChange = { newDesc ->
                        onUpdateResume(resume.copy(career = resume.career.copy(careerDescription = newDesc)))
                    },

//                    label = {Text("Career Objective") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
//                        fontWeight = FontWeight.SemiBold,
//                        color = primaryColor
                    ),
//                label = { Text("Email") },
//                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = resume.career.careerDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF212121),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // 3. Technical Skills
        val programmingLangs = resume.skills.map { it.skill }.filter { it.isNotBlank() }
        val frameworks = resume.skills2.map { it.skill2 }.filter { it.isNotBlank() }
        val toolsAndPlatforms =
            resume.skills3.map { it.skill3 }.filter { it.isNotBlank() }
        val spokenLangs = resume.language.filter { it.language.isNotBlank() }.map {
            if (it.proficiency.isNotBlank()) "${it.language} (${it.proficiency})" else it.language
        }

        if (programmingLangs.isNotEmpty() || frameworks.isNotEmpty() || toolsAndPlatforms.isNotEmpty() || spokenLangs.isNotEmpty()) {
            ResumeSectionHeader("TECHNICAL SKILLS & LANGUAGES")
            if (isEditing) {
                val progString = programmingLangs.joinToString(", ")
                BasicTextField(
                    value = progString,
                    onValueChange = { newStr ->
                        val list = newStr.split(",")
                            .map { com.example.myresumeapp.data.model.Skills(it.trim()) }
                        onUpdateResume(resume.copy(skills = list))
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF212121)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
            } else {
                if (programmingLangs.isNotEmpty()) {
                    SkillCategoryRow("Programming Languages", programmingLangs)
                }
                if (frameworks.isNotEmpty()) {
                    SkillCategoryRow("Frameworks & Libraries", frameworks)
                }
                if (toolsAndPlatforms.isNotEmpty()) {
                    SkillCategoryRow("Tools & Platforms", toolsAndPlatforms)
                }
                if (spokenLangs.isNotEmpty()) {
                    SkillCategoryRow("Languages Spoken", spokenLangs)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }


        // 4. Experience
        val validExp =
            resume.experience.filter { it.company.isNotBlank() || it.role.isNotBlank() }
        if (validExp.isNotEmpty() || isEditing) {
            ResumeSectionHeader("WORK EXPERIENCE")
            validExp.forEachIndexed { index, exp ->
                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicTextField(
                            value = exp.company,
                            onValueChange = { newCompany ->
                                val updatedList = resume.experience.toMutableList()
                                updatedList[index] = exp.copy(company = newCompany)
                                onUpdateResume(resume.copy(experience = updatedList))
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1A1A)
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        BasicTextField(
                            value = "${exp.startMonthYear} - ${exp.endMonthYear}",
                            onValueChange = { v ->
                                val parts = v.split("-").map { it.trim() }
                                val start = parts.getOrNull(0) ?: exp.startMonthYear
                                val end = parts.getOrNull(1) ?: exp.endMonthYear
                                val list = resume.experience.toMutableList()
                                list[index] = exp.copy(startMonthYear = start, endMonthYear = end)
                                onUpdateResume(resume.copy(experience = list))
                            },
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = Color(
                                    0xFF616161
                                ), textAlign = TextAlign.End
                            ),
                            singleLine = true,
                            modifier = Modifier.width(120.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    BasicTextField(
                        value = exp.role,
                        onValueChange = { newRole ->
                            val updatedList = resume.experience.toMutableList()
                            updatedList[index] = exp.copy(role = newRole)
                            onUpdateResume(resume.copy(experience = updatedList))
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF424242)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    BasicTextField(
                        value = exp.responsibilities,
                        onValueChange = { newResponsibility ->
                            val updatedList = resume.experience.toMutableList()
                            updatedList[index] = exp.copy(responsibilities = newResponsibility)
                            onUpdateResume(resume.copy(experience = updatedList))
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
//                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF424242)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = exp.company,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                        Text(
                            text = "${exp.startMonthYear} - ${exp.endMonthYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF616161)
                        )
                    }
                    if (exp.role.isNotBlank()) {
                        Text(
                            text = exp.role,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF424242)
                        )
                    }
                    if (exp.responsibilities.isNotBlank()) {
                        Text(
                            text = exp.responsibilities,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF212121)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
        // 5. Higher Education
        val validEdu =
            resume.higherEducation.filter { it.degree.isNotBlank() || it.institution.isNotBlank() }
        if (validEdu.isNotEmpty() || isEditing) {
            ResumeSectionHeader("EDUCATION")

            validEdu.forEachIndexed { index, edu ->
                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicTextField(
                            value = "${edu.degree} - ${edu.institution}",
                            onValueChange = { deginst ->
                                val parts = deginst.split("-").map { it.trim() }
                                val deg = parts.getOrNull(0) ?: edu.degree
                                val inst = parts.getOrNull(1) ?: edu.institution
                                val updatedList = resume.higherEducation.toMutableList()
                                updatedList[index] = edu.copy(degree = deg, institution = inst)
                                onUpdateResume(resume.copy(higherEducation = updatedList))
                            },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF424242)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        BasicTextField(
                            value = "${edu.startYear} - ${edu.endYear}",
                            onValueChange = { startend ->
                                val parts = startend.split("-").map { it.trim() }
                                val sYear = parts.getOrNull(0) ?: edu.startYear
                                val eYear = parts.getOrNull(1) ?: edu.endYear
                                val updatedList = resume.higherEducation.toMutableList()
                                updatedList[index] = edu.copy(startYear = sYear, endYear = eYear)
                                onUpdateResume(resume.copy(higherEducation = updatedList))
                            },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF424242),
                                textAlign = TextAlign.End
                            ),
                            modifier = Modifier.width(100.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${edu.degree} - ${edu.institution}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${edu.startYear} - ${edu.endYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF616161)
                        )
                    }
                    if (edu.CGPA.isNotBlank()) {
                        Text(
                            text = "CGPA: ${edu.CGPA}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF424242)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
    // 6. Projects
    val validProjects = resume.projects.filter { it.projectName.isNotBlank() }
    if (validProjects.isNotEmpty() || isEditing) {
        ResumeSectionHeader("PROJECTS", primaryColor)
        validProjects.forEachIndexed { index, proj ->
            if (isEditing) {
                BasicTextField(
                    value = proj.projectName,
                    onValueChange = { name ->
                        val list = resume.projects.toMutableList()
                        list[index] = proj.copy(projectName = name)
                        onUpdateResume(resume.copy(projects = list))
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                BasicTextField(
                    value = proj.description,
                    onValueChange = { desc ->
                        val list = resume.projects.toMutableList()
                        list[index] = proj.copy(description = desc)
                        onUpdateResume(resume.copy(projects = list))
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF212121)),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {

                Text(
                    text = proj.projectName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                if (proj.technology.isNotBlank()) {
                    Text(
                        text = "Technologies: ${proj.technology}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF424242)
                    )
                }
                if (proj.description.isNotBlank()) {
                    Text(
                        text = proj.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF212121)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
    // Certificates
    val validCerts =
        resume.certificate.filter { it.topic.isNotBlank() || it.association.isNotBlank() }
    if (validCerts.isNotEmpty() || isEditing) {
        ResumeSectionHeader("CERTIFICATIONS")
        validCerts.forEachIndexed { index, cert ->
            if (isEditing) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicTextField(
                        value = cert.topic,
                        onValueChange = { top ->
                            val list = resume.certificate.toMutableList()
                            list[index] = cert.copy(topic = top)
                            onUpdateResume(resume.copy(certificate = list))
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    BasicTextField(
                        value = "${cert.startMonthYear}",
                        onValueChange = { moar ->
//                        val parts = moar.split("-").map { it.trim() }
//                        val start = parts.getOrNull(0) ?: cert.startMonthYear
//                        val end = parts.getOrNull(1) ?: exp.endMonthYear
                            val updatedList = resume.certificate.toMutableList()
                            updatedList[index] = cert.copy(startMonthYear = moar)
                            onUpdateResume(resume.copy(certificate = updatedList))
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF616161),
                            textAlign = TextAlign.End
                        ),
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${cert.topic} (${cert.association})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    if (cert.startMonthYear.isNotBlank()) Text(
                        text = cert.startMonthYear,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF616161)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    resume.customSections.filter { it.sectionTitle.isNotBlank() }.forEach { customSec ->
        ResumeSectionHeader(customSec.sectionTitle.uppercase(), primaryColor)
        customSec.fields.filter { it.label.isNotBlank() || it.value.isNotBlank() }
            .forEach { field ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (field.label.isNotBlank()) {
                        Text(
                            text = field.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                    }
                    if (field.value.isNotBlank()) {
                        Text(
                            text = field.value,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF424242)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

    }

}


@Composable
private fun ResumeSectionHeader(
    title: String,
    primaryColor: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.primary, thickness = 1.dp)
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun SkillCategoryRow(domainName: String, skillsList: List<String>) {
    val annotatedString = buildAnnotatedString {
        // Dark Bold Domain Header
        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))) {
            append("$domainName: ")
        }
        // Regular Skill Text
        withStyle(style = SpanStyle(fontWeight = FontWeight.Normal, color = Color(0xFF424242))) {
            append(skillsList.joinToString(", "))
        }
    }
    Text(
        text = annotatedString,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    )
}