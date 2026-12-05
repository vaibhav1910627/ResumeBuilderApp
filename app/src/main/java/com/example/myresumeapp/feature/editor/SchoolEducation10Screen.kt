package com.example.myresumeapp.feature.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.myresumeapp.components.ResumeCard
import com.example.myresumeapp.components.ResumeTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.text.input.KeyboardType
//import androidx.wear.compose.foundation.weight
import com.example.myresumeapp.data.model.UiState
import kotlin.text.filter
import kotlin.text.isDigit






@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolEducation10Screen(
    uiState: UiState,
    onPrev: () -> Unit,
    onNext: () -> Unit,
//    onAdd: () -> Unit,
//    onRemove: (Int) -> Unit,
    // Add 'index: Int' to the signature

    onFieldChange: (school10: String?, board10: String?, startYear10: String?,endYear10: String?, percent10: String?) -> Unit

) {

    val textColor = MaterialTheme.colorScheme.onBackground
    val focusManager = LocalFocusManager.current
    var showLivePreview by remember { mutableStateOf(false) }
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = textColor,
        unfocusedTextColor = textColor,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    Scaffold(
        topBar = {
            ResumeTopAppBar(
                title = "Secondary Education",
                onBack = onPrev,
                onPreviewClick = { showLivePreview = true }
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
                Text("Education", style = MaterialTheme.typography.headlineMedium)
            }

            // Loop through the list of qualifications
            val edu1 = uiState.resume.school10Education
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                            Text(
                                "Secondary Education(Class 10)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.weight(1f))



                        OutlinedTextField(
                            value = edu1.school10 ,// FIXED: Use 'qual' from the loop
                            onValueChange = { onFieldChange(it, null, null, null, null) },
                            label = { Text("School Name") },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),

                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )

                        OutlinedTextField(
                            value = edu1.board10, // FIXED: Use 'qual'
                            onValueChange = { onFieldChange(null, it, null, null, null) },
                            label = { Text("Board") },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),

                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = edu1.startYear10,
                                onValueChange = { input ->
                                    val processedValue = if (input.length >= 4) {
                                    val year = input.filter { it.isDigit() }.toIntOrNull()
                                    if (year != null && year > 2025) "0" else input
                                } else {
                                    input
                                }
                                    onFieldChange(
                                        null,
                                        null,
                                        processedValue,
                                        null,
                                        null
                                    )
                                },
                                label = { Text("Start Year") },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),

                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Next) }
                                ),
                                modifier = Modifier.weight(1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            )
                            OutlinedTextField(
                                value = edu1.endYear10,
                                onValueChange = { input ->
                                    val processedValue = if (input.length >= 4) {
                                        val year = input.filter { it.isDigit() }.toIntOrNull()
                                        if (year != null && year >= 2025) "Pursuing" else input
                                    } else {
                                        input
                                    }
                                    onFieldChange(
                                        null,
                                        null,
                                        null,
                                        processedValue,
                                        null
                                    )
                                },
                                label = { Text("End Year") },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),

                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Next) }
                                ),
                                modifier = Modifier.weight(1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            )

                            OutlinedTextField(
                                value = edu1.percentage10,
                                onValueChange = { input ->
                                    val processedValue = if (input.length >= 4) {
                                        val percentageedu = input.filter { it.isDigit() }.toIntOrNull()
                                        if (percentageedu != null && percentageedu > 100) "0" else input
                                    } else {
                                        input
                                    }
                                    onFieldChange(
                                        null,
                                        null,
                                        null,
                                        null,
                                        processedValue
                                    )
                                },
                                label = { Text("Percentage") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),

                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.clearFocus() }
                                ),
                                modifier = Modifier.weight(1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            )

                    }
                        }
                }
            }



            // NEXT Button - At the bottom
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

