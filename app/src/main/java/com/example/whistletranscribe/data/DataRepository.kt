package com.example.whistletranscribe.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

interface DataRepository {
    val whistleEngine: WhistleEngine
    val audioRecorder: AudioRecorder
    val audioImporter: AudioImporter
    val transcripts: StateFlow<List<TranscriptionResult>>
    val currentResult: StateFlow<TranscriptionResult?>
    val isTranscribing: StateFlow<Boolean>

    suspend fun initialize()
    suspend fun transcribeRecordedFile(file: File, language: String? = null): Result<TranscriptionResult>
    suspend fun transcribeImportedUri(uri: Uri, language: String? = null): Result<TranscriptionResult>
    fun deleteTranscript(id: String)
}

class DefaultDataRepository(private val context: Context) : DataRepository {
    override val whistleEngine = WhistleEngine(context)
    override val audioRecorder = AudioRecorder(context)
    override val audioImporter = AudioImporter(context)

    private val _transcripts = MutableStateFlow<List<TranscriptionResult>>(emptyList())
    override val transcripts: StateFlow<List<TranscriptionResult>> = _transcripts.asStateFlow()

    private val _currentResult = MutableStateFlow<TranscriptionResult?>(null)
    override val currentResult: StateFlow<TranscriptionResult?> = _currentResult.asStateFlow()

    private val _isTranscribing = MutableStateFlow(false)
    override val isTranscribing: StateFlow<Boolean> = _isTranscribing.asStateFlow()

    override suspend fun initialize() {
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
            result.onSuccess {
                _currentResult.value = it
                _transcripts.value = listOf(it) + _transcripts.value
            }
            result
        } finally {
            _isTranscribing.value = false
        }
    }

    override suspend fun transcribeImportedUri(uri: Uri, language: String?): Result<TranscriptionResult> {
        _isTranscribing.value = true
        return try {
            val imported = audioImporter.importUri(uri).getOrThrow()
            val result = whistleEngine.transcribe(
                audioFile = imported.file,
                language = language,
                title = imported.originalName
            )
            result.onSuccess {
                _currentResult.value = it
                _transcripts.value = listOf(it) + _transcripts.value
            }
            result
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _isTranscribing.value = false
        }
    }

    override fun deleteTranscript(id: String) {
        _transcripts.value = _transcripts.value.filter { it.id != id }
        if (_currentResult.value?.id == id) {
            _currentResult.value = null
        }
    }

    private fun formatTime(millis: Long): String {
        val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(millis))
    }
}
