package com.example.myresumeapp.feature.latex

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.myresumeapp.components.ResumeTopAppBar
import com.example.myresumeapp.data.model.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LateXEditorScreen(
    uiState: UiState,
    onBack: () -> Unit,
    onUpdateLatexSource: (String) -> Unit
) {
    var latexCode by remember { mutableStateOf(uiState.resume.latexSourceCode) }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Scaffold(
        topBar = { ResumeTopAppBar(title = "LateX Resume Editor", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally)
        {
            Text("Edit LaTeX Source Code", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = latexCode,
                onValueChange = {
                    latexCode = it
                    onUpdateLatexSource(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                placeholder = { Text("Enter LaTeX code here...") }
            )

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {clipboardManager.setText(AnnotatedString(latexCode))
                        Toast.makeText(context, "LaTeX code copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Compile / Export PDF")
                }
            }
        }
    }
}