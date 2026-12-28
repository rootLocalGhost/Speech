package com.rootlocalghost.speech.ui.main

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.rootlocalghost.speech.data.TranscriptionResult
import com.rootlocalghost.speech.theme.JetBrainsMonoFontFamily
import java.util.Locale

enum class TranscribeInputMode {
    MIC_RECORD,
    FILE_IMPORT
}

internal data class LanguageOption(val code: String, val label: String)

internal val SupportedLanguages = listOf(
    LanguageOption("auto", "Auto"),
    LanguageOption("en", "English"),
    LanguageOption("es", "Spanish"),
    LanguageOption("fr", "French"),
    LanguageOption("de", "German"),
    LanguageOption("ja", "Japanese"),
    LanguageOption("zh", "Chinese"),
    LanguageOption("ko", "Korean"),
    LanguageOption("hi", "Hindi"),
    LanguageOption("bn", "Bengali"),
    LanguageOption("ar", "Arabic"),
    LanguageOption("pt", "Portuguese")
)

@Composable
fun TranscribeScreen(
    state: UiState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onAudioFileSelected: (Uri, String?) -> Unit,
    onTranscribeFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    var inputMode by remember { mutableStateOf(TranscribeInputMode.MIC_RECORD) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartRecording()
        } else {
            Toast.makeText(
                context,
                "Microphone permission is required to record audio",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onAudioFileSelected(uri, resolveFileName(context, uri))
            inputMode = TranscribeInputMode.FILE_IMPORT
        }
    }

    val onToggleRecording = {
        if (state.isRecording) {
            onStopRecording()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                onStartRecording()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.surface)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    CaptureControlsColumn(
                        state = state,
                        inputMode = inputMode,
                        onModeChange = { inputMode = it },
                        onSelectLanguage = onSelectLanguage,
                        onToggleRecording = onToggleRecording,
                        onPickFile = { filePicker.launch("audio/*") },
                        onTranscribeFile = onTranscribeFile
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TranscriptResultPane(
                        result = state.lastResult,
                        isTranscribing = state.isTranscribing,
                        timestampMode = state.timestampMode,
                        onCopy = { copyToClipboard(context, it) },
                        onShare = { shareTranscript(context, it) }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CaptureControlsColumn(
                    state = state,
                    inputMode = inputMode,
                    onModeChange = { inputMode = it },
                    onSelectLanguage = onSelectLanguage,
                    onToggleRecording = onToggleRecording,
                    onPickFile = { filePicker.launch("audio/*") },
                    onTranscribeFile = onTranscribeFile
                )

                if (state.isTranscribing || state.lastResult != null) {
                    TranscriptResultPane(
                        result = state.lastResult,
                        isTranscribing = state.isTranscribing,
                        timestampMode = state.timestampMode,
                        onCopy = { copyToClipboard(context, it) },
                        onShare = { shareTranscript(context, it) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CaptureControlsColumn(
    state: UiState,
    inputMode: TranscribeInputMode,
    onModeChange: (TranscribeInputMode) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleRecording: () -> Unit,
    onPickFile: () -> Unit,
    onTranscribeFile: () -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        SegmentedButton(
            selected = inputMode == TranscribeInputMode.MIC_RECORD,
            onClick = { onModeChange(TranscribeInputMode.MIC_RECORD) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = {
                SegmentedButtonDefaults.Icon(active = inputMode == TranscribeInputMode.MIC_RECORD) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                    )
                }
            }
        ) {
            Text("Live Mic")
        }

        SegmentedButton(
            selected = inputMode == TranscribeInputMode.FILE_IMPORT,
            onClick = { onModeChange(TranscribeInputMode.FILE_IMPORT) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = {
                SegmentedButtonDefaults.Icon(active = inputMode == TranscribeInputMode.FILE_IMPORT) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                    )
                }
            }
        ) {
            Text("Import Audio")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Spoken language",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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

    AnimatedContent(
        targetState = inputMode,
        label = "capture_mode_content"
    ) { mode ->
        when (mode) {
            TranscribeInputMode.MIC_RECORD -> {
                MicCaptureStage(
                    isRecording = state.isRecording,
                    isTranscribing = state.isTranscribing,
                    durationSeconds = state.recordingDurationSeconds,
                    amplitude = state.recordingAmplitude,
                    onToggleRecording = onToggleRecording
                )
            }
            TranscribeInputMode.FILE_IMPORT -> {
                FileImportStage(
                    selectedFileName = state.importedFileName,
                    isTranscribing = state.isTranscribing,
                    onPickFile = onPickFile,
                    onTranscribeFile = onTranscribeFile
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MicCaptureStage(
    isRecording: Boolean,
    isTranscribing: Boolean,
    durationSeconds: Int,
    amplitude: Float,
    onToggleRecording: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    val stageColor by animateColorAsState(
        targetValue = if (isRecording) colorScheme.errorContainer
        else colorScheme.surfaceContainerLow,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "stage_color"
    )

    val buttonColor by animateColorAsState(
        targetValue = if (isRecording) colorScheme.error else colorScheme.primary,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "record_btn_color"
    )

    val buttonContentColor by animateColorAsState(
        targetValue = if (isRecording) colorScheme.onError else colorScheme.onPrimary,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "record_btn_content_color"
    )

    val buttonRadius by animateDpAsState(
        targetValue = if (isRecording) 20.dp else 48.dp,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "record_btn_radius"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (isRecording) 1.05f else 1f,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "record_btn_scale"
    )

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = stageColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatDuration(durationSeconds),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isRecording) colorScheme.onErrorContainer else colorScheme.onSurface
                )
                Text(
                    text = when {
                        isTranscribing -> "Transcribing on device..."
                        isRecording -> "Listening — tap to stop"
                        else -> "Tap to start recording"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isRecording) colorScheme.onErrorContainer else colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(visible = isRecording) {
                WaveformVisualizer(
                    amplitude = amplitude,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )
            }

            Surface(
                onClick = onToggleRecording,
                enabled = !isTranscribing,
                shape = RoundedCornerShape(buttonRadius),
                color = buttonColor,
                contentColor = buttonContentColor,
                modifier = Modifier
                    .size(96.dp * buttonScale)
                    .semantics {
                        contentDescription = if (isRecording) "Stop recording" else "Start recording"
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isTranscribing) {
                        LoadingIndicator(
                            color = buttonContentColor,
                            modifier = Modifier.size(40.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaveformVisualizer(
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.error
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val samples = remember { mutableStateListOf<Float>().apply { repeat(28) { add(0.08f) } } }

    LaunchedEffect(amplitude) {
        if (samples.size >= 28) samples.removeAt(0)
        samples.add(amplitude.coerceIn(0.08f, 1f))
    }

    Canvas(modifier = modifier) {
        val count = samples.size
        val gap = 4.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(3.dp.toPx())
        val centerY = size.height / 2f

        samples.forEachIndexed { index, value ->
            val x = index * (barWidth + gap)
            val barHeight = (size.height * value).coerceAtLeast(6.dp.toPx())
            drawRoundRect(
                color = if (value > 0.14f) barColor else trackColor,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FileImportStage(
    selectedFileName: String?,
    isTranscribing: Boolean,
    onPickFile: () -> Unit,
    onTranscribeFile: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AudioFile,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = selectedFileName ?: "No audio file selected",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Supports WAV, MP3, M4A, OGG, and FLAC",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPickFile,
                    enabled = !isTranscribing,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (selectedFileName == null) "Choose File" else "Change")
                }

                Button(
                    onClick = onTranscribeFile,
                    enabled = selectedFileName != null && !isTranscribing,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    if (isTranscribing) {
                        LoadingIndicator(
                            color = ButtonDefaults.buttonColors().contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Transcribe")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun TranscriptResultPane(
    result: TranscriptionResult?,
    isTranscribing: Boolean,
    timestampMode: String,
    onCopy: (String) -> Unit,
    onShare: (TranscriptionResult) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isTranscribing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LoadingIndicator(modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            text = "Processing audio",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Running offline inference...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (result != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = result.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${result.language.uppercase(Locale.ROOT)} · ${String.format(Locale.US, "%.0f", result.ttftMs)} ms TTFT · ${String.format(Locale.US, "%.1f", result.decodeTps)} tok/s",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = colorScheme.tertiary
                        )
                    }

                    IconButton(onClick = { onShare(result) }) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share transcript",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }

                SelectionContainer {
                    Text(
                        text = result.text.ifBlank { "(No speech detected)" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurface
                    )
                }

                if (timestampMode == "word" && result.words.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        result.words.take(48).forEach { w ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = colorScheme.surfaceContainer,
                                contentColor = colorScheme.onSurfaceVariant
                            ) {
                                Text(
                                    text = "${w.word} ${String.format(Locale.US, "%.1fs", w.start)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else if (timestampMode == "segment" && result.words.isNotEmpty()) {
                    val start = result.words.first().start
                    val end = result.words.last().end
                    Text(
                        text = String.format(Locale.US, "Segment: %.2fs – %.2fs (%d words)", start, end, result.words.size),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = colorScheme.onSurfaceVariant
                    )
                }

                if (result.text.isNotBlank()) {
                    FilledTonalButton(
                        onClick = { onCopy(result.text) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Copy text")
                    }
                }
            } else {
                Text(
                    text = "Your transcript will appear here",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun resolveFileName(context: Context, uri: Uri): String? {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            return cursor.getString(nameIndex)
        }
    }
    return uri.lastPathSegment
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Transcript", text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareTranscript(context: Context, result: TranscriptionResult) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, result.title)
        putExtra(Intent.EXTRA_TEXT, result.text)
    }
    context.startActivity(Intent.createChooser(intent, "Share transcript"))
}
