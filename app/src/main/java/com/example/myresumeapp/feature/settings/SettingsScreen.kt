package com.example.myresumeapp.feature.settings

import android.view.RoundedCorner
import android.widget.Space
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import com.example.myresumeapp.components.ResumeTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    use3DCarousel: Boolean,
    on3DCarouselChange: (Boolean) -> Unit,
    saveToRezumeFolder: Boolean,
    onSaveToRezumeFolderChange: (Boolean) -> Unit,
    enableHaptics: Boolean,
    onEnableHapticsChange: (Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            ResumeTopAppBar(title = "Settings")
        }
    ) {padding ->
        Column(modifier = Modifier
            .padding(padding)
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Preferences", style = MaterialTheme.typography.titleLarge)

            Card(modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                Row(modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ViewCarousel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("3D Cylindrical Navigation Carousel", style = MaterialTheme.typography.titleMedium)
                        Text("Use 3D rotating wheel for section navigation", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = use3DCarousel,
                        onCheckedChange = on3DCarouselChange
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Direct Save to Downloads/Rezume", style = MaterialTheme.typography.titleMedium)
                        Text("Save PDF directly into app folder without asking", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = saveToRezumeFolder,
                        onCheckedChange = onSaveToRezumeFolderChange
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Haptic Touch Feedback", style = MaterialTheme.typography.titleMedium)
                        Text("Vibrate on button taps and carousel swipes", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = enableHaptics,
                        onCheckedChange = onEnableHapticsChange
                    )
                }
            }
        }
    }
}
