package com.example.myresumeapp.feature.latex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myresumeapp.components.ResumeTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildModeSelectionScreen(
    onSelectFormBuilder: () -> Unit,
    onSelectLatex: () -> Unit
) {
    Scaffold(
        topBar = {ResumeTopAppBar(title = "Choose Build Mode") }
    ) {
        padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("How would you like to build your resume?", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = onSelectFormBuilder,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Standard Form Builder (Guided UI)")
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = onSelectLatex,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("LaTeX-Driven Building (Raw Code & PDF)")
            }
        }
    }
}