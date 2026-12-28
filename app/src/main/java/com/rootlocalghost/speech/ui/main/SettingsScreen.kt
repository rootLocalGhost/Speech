package com.rootlocalghost.speech.ui.main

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
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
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
import androidx.compose.ui.unit.dp
import com.rootlocalghost.speech.BuildConfig
import com.rootlocalghost.speech.data.AppChangelog
import com.rootlocalghost.speech.data.AppFontOption
import com.rootlocalghost.speech.data.ThemeMode
import com.rootlocalghost.speech.theme.JetBrainsMonoFontFamily
import com.rootlocalghost.speech.ui.components.SpeechLogo
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: UiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontOption: (AppFontOption) -> Unit,
    onToggleDynamicColor: () -> Unit,
    onToggleAutoCopy: () -> Unit,
    onSetVadSensitivity: (Float) -> Unit,
    onSetTimestampMode: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onClearAllTranscripts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var showClearDialog by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }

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
                    text = "This permanently deletes all ${state.transcripts.size} saved transcriptions.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllTranscripts()
                        showClearDialog = false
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

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.NewReleases,
                    contentDescription = null,
                    tint = colorScheme.tertiary
                )
            },
            title = { Text("Changelog") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppChangelog.entries.forEach { entry ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "v${entry.version} · ${entry.date}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = colorScheme.tertiary
                            )
                            Text(
                                text = entry.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface
                            )
                            entry.changes.forEach { bullet ->
                                Text(
                                    text = "• $bullet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) {
                    Text("Close")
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
        // Brand identity card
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
                        text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · Offline Whistle ASR",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Appearance section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.tertiary
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                val modes = listOf(
                    ThemeMode.SYSTEM to "System",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark",
                    ThemeMode.BLACK to "Black"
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
                headlineContent = { Text("Dynamic color") },
                supportingContent = { Text("Use wallpaper colors instead of Lime") },
                trailingContent = {
                    Switch(
                        checked = state.isDynamicColorEnabled,
                        onCheckedChange = { onToggleDynamicColor() }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Font family",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurface
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(AppFontOption.entries, key = { it.name }) { option ->
                        val selected = state.fontOption == option
                        FilterChip(
                            selected = selected,
                            onClick = { onSetFontOption(option) },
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
        }

        HorizontalDivider(color = colorScheme.outlineVariant)

        // Transcription section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Transcription",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.tertiary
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
                headlineContent = { Text("Auto-copy result") },
                supportingContent = { Text("Copy finished transcripts to clipboard") },
                trailingContent = {
                    Switch(
                        checked = state.isAutoCopyEnabled,
                        onCheckedChange = { onToggleAutoCopy() }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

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
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = colorScheme.tertiary
                    )
                }
                Slider(
                    value = state.vadSensitivity,
                    onValueChange = onSetVadSensitivity,
                    valueRange = 0.1f..1.0f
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

        // Release notes & data management
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "About & Data",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.tertiary
            )

            OutlinedButton(
                onClick = { showChangelogDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NewReleases,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("What's New (v${BuildConfig.VERSION_NAME})")
            }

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
