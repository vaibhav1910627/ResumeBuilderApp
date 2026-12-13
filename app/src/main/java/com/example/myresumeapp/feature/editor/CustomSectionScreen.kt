package com.example.myresumeapp.feature.editor

import android.R.attr.onClick
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myresumeapp.components.ResumeCard
import com.example.myresumeapp.components.ResumeTopAppBar
import com.example.myresumeapp.data.model.CustomField
import com.example.myresumeapp.data.model.CustomSection
import com.example.myresumeapp.data.model.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomSectionScreen(
    uiState: UiState,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onUpdateSections: (List<CustomSection> ) -> Unit
) {
    var sections by remember { mutableStateOf(uiState.resume.customSections) }
    var showLivePreview by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        ResumeTopAppBar(
            title = "Custom Sections",
            onBack = onPrev,
            onPreviewClick = {showLivePreview = true }
        )
    }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text("Custom Sections & Fields", style = MaterialTheme.typography.headlineMedium)
            }

            itemsIndexed(sections) { secIndex, section ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Section #${secIndex + 1}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = {
                                sections = sections.toMutableList().also { it.removeAt(secIndex) }
                                onUpdateSections(sections)
                            }) {
                                Text("Remove Section", color = Color.Red)
                            }
                        }

                        OutlinedTextField(
                            value = section.sectionTitle,
                            onValueChange = { newTitle ->
                                sections = sections.toMutableList().apply {
                                    this[secIndex] = section.copy(sectionTitle = newTitle)
                                }
                                onUpdateSections(sections)
                            },
                            label = { Text("Section Title (e.g. Publicatins, Volunteer Work)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(8.dp))
                        Text("Fields", style = MaterialTheme.typography.titleSmall)

                        section.fields.forEachIndexed { fieldIndex, field ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = field.label,
                                    onValueChange = { newLabel ->
                                        val updatedFields = section.fields.toMutableList().apply {
                                            this[fieldIndex] = field.copy(label = newLabel)
                                        }
                                        sections = sections.toMutableList().apply {
                                            this[secIndex] = section.copy(fields = updatedFields)
                                        }
                                        onUpdateSections(sections)
                                    },
                                    label = { Text("Label / Title") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = field.value,
                                    onValueChange = { newValue ->
                                        val updatedFields = section.fields.toMutableList().apply {
                                            this[fieldIndex] = field.copy(value = newValue)
                                        }
                                        sections = sections.toMutableList().apply {
                                            this[secIndex] = section.copy(fields = updatedFields)
                                        }
                                        onUpdateSections(sections)
                                    },
                                    label = { Text("Value/Description") },
                                    modifier = Modifier.weight(1f)
                                )
                                if (section.fields.size > 1) {
                                    TextButton(onClick = {
                                        val updatedFields = section.fields.toMutableList()
                                            .apply { removeAt(fieldIndex) }
                                        sections = sections.toMutableList().apply {
                                            this[secIndex] = section.copy(fields = updatedFields)
                                        }
                                        onUpdateSections(sections)
                                    }) {
                                        Text("X", color = Color.Red)
                                    }
                                }
                            }

                        }
                        Button(
                            onClick = {
                                val updateFields = section.fields + CustomField()
                                sections = sections.toMutableList().apply {
                                    this[secIndex] = section.copy(fields = updateFields)
                                }
                                onUpdateSections(sections)

                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Add Field")
                        }
                    }
                }
            }
            item {
                Column(modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
            Button(
                onClick = {
                    sections = sections + CustomSection()
                    onUpdateSections(sections)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Add New Custom Section")
            }
//            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next / Preview")
            }
        }

    }
}
}
    if(showLivePreview) {
        ModalBottomSheet(onDismissRequest =  {showLivePreview = false}) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Live Resume Preview", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                ResumeCard(resume = uiState.resume, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}