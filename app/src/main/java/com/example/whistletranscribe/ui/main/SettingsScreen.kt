package com.example.whistletranscribe.ui.main

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.whistletranscribe.ui.components.SpeechLogo
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: UiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColor: () -> Unit,
    onToggleAutoCopy: () -> Unit,
    onSetVadSensitivity: (Float) -> Unit,
    onSetTimestampMode: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onClearAllTranscripts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = colorScheme.error
                )
            },
            title = { Text("Clear all transcripts?") },
            text = {
                Text(
                    text = "This will permanently delete all ${state.transcripts.size} saved transcriptions.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllTranscripts()
                        showClearDialog = false
                        Toast.makeText(context, "Transcripts cleared", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colorScheme.error)
                ) {
                    Text("Delete all")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Brand & Engine Identity
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SpeechLogo(
                    modifier = Modifier.size(56.dp),
                    drawBackground = true,
                    animated = true
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Speech",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "On-device Whistle ASR · NPU Accelerated",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Appearance Section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.primary
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                val modes = listOf(
                    ThemeMode.SYSTEM to "System",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark"
                )
                modes.forEachIndexed { index, (mode, label) ->
                    SegmentedButton(
                        selected = state.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                    ) {
                        Text(label)
                    }
                }
            }

            ListItem(
                supportingContent = { Text("Adapt palette to your wallpaper") },
                trailingContent = {
                    Switch(
                        checked = state.isDynamicColorEnabled,
                        onCheckedChange = { onToggleDynamicColor() }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            ) {
                Text("Dynamic color")
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant)

        // Transcription Section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Transcription",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.primary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Default language",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurface
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(SupportedLanguages, key = { it.code }) { option ->
                        val selected = state.selectedLanguage == option.code
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(option.code) },
                            label = { Text(option.label) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null
                        )
                    }
                }
            }

            ListItem(
                supportingContent = { Text("Copy finished transcripts to clipboard") },
                trailingContent = {
                    Switch(
                        checked = state.isAutoCopyEnabled,
                        onCheckedChange = { onToggleAutoCopy() }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            ) {
                Text("Auto-copy result")
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Voice activity sensitivity",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "${(state.vadSensitivity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.primary
                    )
                }
                val sliderState = remember(state.vadSensitivity) {
                    SliderState(
                        value = state.vadSensitivity,
                        trackRange = 0.1f..1.0f
                    )
                }
                Slider(
                    state = sliderState,
                    onValueChange = onSetVadSensitivity
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Timestamp granularity",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurface
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val options = listOf(
                        "word" to "Word",
                        "segment" to "Segment",
                        "off" to "Off"
                    )
                    options.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = state.timestampMode == value,
                            onClick = { onSetTimestampMode(value) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                        ) {
                            Text(label)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant)

        // Data Management
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Data",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.primary
            )

            FilledTonalButton(
                onClick = { showClearDialog = true },
                enabled = state.transcripts.isNotEmpty(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorScheme.errorContainer,
                    contentColor = colorScheme.onErrorContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.transcripts.isEmpty()) {
                        "No saved transcripts"
                    } else {
                        "Clear all transcripts (${state.transcripts.size})"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
