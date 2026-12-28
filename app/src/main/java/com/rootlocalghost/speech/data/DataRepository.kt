package com.rootlocalghost.speech.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface DataRepository {
    val whistleEngine: WhistleEngine
    val audioRecorder: AudioRecorder
    val audioImporter: AudioImporter
    val transcripts: StateFlow<List<TranscriptionResult>>
    val currentResult: StateFlow<TranscriptionResult?>
    val isTranscribing: StateFlow<Boolean>
    val settingsFlow: Flow<UserSettings>

    suspend fun initialize()
    suspend fun transcribeRecordedFile(file: File, language: String? = null): Result<TranscriptionResult>
    suspend fun transcribeImportedUri(uri: Uri, language: String? = null): Result<TranscriptionResult>
    suspend fun deleteTranscript(id: String)
    suspend fun clearAllTranscripts()

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setFontOption(option: AppFontOption)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setLanguage(language: String)
    suspend fun setAutoCopy(enabled: Boolean)
    suspend fun setVadSensitivity(value: Float)
    suspend fun setTimestampMode(mode: String)
}

class DefaultDataRepository(private val context: Context) : DataRepository {
    override val whistleEngine = WhistleEngine(context)
    override val audioRecorder = AudioRecorder(context)
    override val audioImporter = AudioImporter(context)

    private val settingsStore = SettingsStore(context)
    private val transcriptStore = TranscriptStore(context)

    private val _transcripts = MutableStateFlow<List<TranscriptionResult>>(emptyList())
    override val transcripts: StateFlow<List<TranscriptionResult>> = _transcripts.asStateFlow()

    private val _currentResult = MutableStateFlow<TranscriptionResult?>(null)
    override val currentResult: StateFlow<TranscriptionResult?> = _currentResult.asStateFlow()

    private val _isTranscribing = MutableStateFlow(false)
    override val isTranscribing: StateFlow<Boolean> = _isTranscribing.asStateFlow()

    override val settingsFlow: Flow<UserSettings> = settingsStore.settingsFlow

    override suspend fun initialize() {
        val loaded = transcriptStore.load()
        _transcripts.value = loaded
        _currentResult.value = loaded.firstOrNull()
        whistleEngine.initialize()
    }

    override suspend fun transcribeRecordedFile(file: File, language: String?): Result<TranscriptionResult> {
        _isTranscribing.value = true
        return try {
            val result = whistleEngine.transcribe(
                audioFile = file,
                language = language,
                title = "Voice Note (${formatTime(System.currentTimeMillis())})"
            )
            result.onSuccess { item ->
                val updated = listOf(item) + _transcripts.value
                _currentResult.value = item
                _transcripts.value = updated
                transcriptStore.save(updated)
            }
            result
        } finally {
            file.delete()
            _isTranscribing.value = false
        }
    }

    override suspend fun transcribeImportedUri(uri: Uri, language: String?): Result<TranscriptionResult> {
        _isTranscribing.value = true
        var tempFile: File? = null
        return try {
            val imported = audioImporter.importUri(uri).getOrThrow()
            tempFile = imported.file
            val result = whistleEngine.transcribe(
                audioFile = imported.file,
                language = language,
                title = imported.originalName
            )
            result.onSuccess { item ->
                val updated = listOf(item) + _transcripts.value
                _currentResult.value = item
                _transcripts.value = updated
                transcriptStore.save(updated)
            }
            result
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            tempFile?.delete()
            _isTranscribing.value = false
        }
    }

    override suspend fun deleteTranscript(id: String) {
        val updated = _transcripts.value.filter { it.id != id }
        _transcripts.value = updated
        if (_currentResult.value?.id == id) {
            _currentResult.value = updated.firstOrNull()
        }
        transcriptStore.save(updated)
    }

    override suspend fun clearAllTranscripts() {
        _transcripts.value = emptyList()
        _currentResult.value = null
        transcriptStore.clear()
    }

    override suspend fun setThemeMode(mode: ThemeMode) = settingsStore.setThemeMode(mode)
    override suspend fun setFontOption(option: AppFontOption) = settingsStore.setFontOption(option)
    override suspend fun setDynamicColor(enabled: Boolean) = settingsStore.setDynamicColor(enabled)
    override suspend fun setLanguage(language: String) = settingsStore.setLanguage(language)
    override suspend fun setAutoCopy(enabled: Boolean) = settingsStore.setAutoCopy(enabled)
    override suspend fun setVadSensitivity(value: Float) = settingsStore.setVadSensitivity(value)
    override suspend fun setTimestampMode(mode: String) = settingsStore.setTimestampMode(mode)

    private fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(millis))
    }
}
