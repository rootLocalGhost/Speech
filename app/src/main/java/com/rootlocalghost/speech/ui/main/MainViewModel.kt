package com.rootlocalghost.speech.ui.main

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rootlocalghost.speech.data.AppFontOption
import com.rootlocalghost.speech.data.DataRepository
import com.rootlocalghost.speech.data.ThemeMode
import com.rootlocalghost.speech.data.TranscriptionResult
import com.rootlocalghost.speech.data.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NavTab {
    TRANSCRIBE,
    TRANSCRIPTS,
    SETTINGS
}

@Immutable
data class UiState(
    val currentTab: NavTab = NavTab.TRANSCRIBE,
    val isRecording: Boolean = false,
    val recordingDurationSeconds: Int = 0,
    val recordingAmplitude: Float = 0f,
    val selectedLanguage: String = "en",
    val isTranscribing: Boolean = false,
    val lastResult: TranscriptionResult? = null,
    val transcripts: List<TranscriptionResult> = emptyList(),
    val importedFileUri: Uri? = null,
    val importedFileName: String? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val pendingAutoCopyText: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontOption: AppFontOption = AppFontOption.GOOGLE_SANS_FLEX,
    val isDynamicColorEnabled: Boolean = false,
    val isAutoCopyEnabled: Boolean = true,
    val vadSensitivity: Float = 0.75f,
    val timestampMode: String = "word"
)

class MainViewModel(private val repository: DataRepository) : ViewModel() {

    private val _currentTab = MutableStateFlow(NavTab.TRANSCRIBE)
    private val _importedFileUri = MutableStateFlow<Uri?>(null)
    private val _importedFileName = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _pendingAutoCopyText = MutableStateFlow<String?>(null)

    private val settingsState: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserSettings()
        )

    val uiState: StateFlow<UiState> = combine(
        combine(
            _currentTab,
            repository.audioRecorder.isRecording,
            repository.audioRecorder.durationSeconds,
            repository.audioRecorder.amplitude
        ) { tab, rec, dur, amp ->
            RecordingGroup(tab, rec, dur, amp)
        },
        combine(
            repository.isTranscribing,
            repository.currentResult,
            repository.transcripts,
            _importedFileUri,
            _importedFileName
        ) { transcribing, result, list, uri, fileName ->
            TranscriptionGroup(transcribing, result, list, uri, fileName)
        },
        combine(
            _errorMessage,
            _statusMessage,
            _pendingAutoCopyText
        ) { err, status, autoCopyText ->
            FeedbackGroup(err, status, autoCopyText)
        },
        settingsState
    ) { rec, trans, feedback, settings ->
        UiState(
            currentTab = rec.tab,
            isRecording = rec.isRecording,
            recordingDurationSeconds = rec.durationSeconds,
            recordingAmplitude = rec.amplitude,
            selectedLanguage = settings.selectedLanguage,
            isTranscribing = trans.isTranscribing,
            lastResult = trans.currentResult,
            transcripts = trans.transcripts,
            importedFileUri = trans.importedFileUri,
            importedFileName = trans.importedFileName,
            errorMessage = feedback.errorMessage,
            statusMessage = feedback.statusMessage,
            pendingAutoCopyText = feedback.pendingAutoCopyText,
            themeMode = settings.themeMode,
            fontOption = settings.fontOption,
            isDynamicColorEnabled = settings.isDynamicColorEnabled,
            isAutoCopyEnabled = settings.isAutoCopyEnabled,
            vadSensitivity = settings.vadSensitivity,
            timestampMode = settings.timestampMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState()
    )

    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    fun selectTab(tab: NavTab) {
        _currentTab.value = tab
    }

    fun selectLanguage(lang: String) {
        viewModelScope.launch {
            repository.setLanguage(lang)
        }
    }

    fun startRecording() {
        _errorMessage.value = null
        val file = repository.audioRecorder.startRecording(settingsState.value.vadSensitivity)
        if (file == null) {
            _errorMessage.value = "Could not start microphone recording."
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            val recordedFile = repository.audioRecorder.stopRecording()
            if (recordedFile != null && recordedFile.exists()) {
                val lang = settingsState.value.selectedLanguage.takeIf { it != "auto" }
                val result = repository.transcribeRecordedFile(recordedFile, lang)
                result.onSuccess { transcript ->
                    handleAutoCopyIfEnabled(transcript)
                }.onFailure {
                    _errorMessage.value = "Transcription error: ${it.message}"
                }
            } else {
                _errorMessage.value = "Recording was too short or empty."
            }
        }
    }

    fun onAudioFileSelected(uri: Uri, displayName: String?) {
        _importedFileUri.value = uri
        _importedFileName.value = displayName ?: "Selected Audio"
        _errorMessage.value = null
    }

    fun transcribeSelectedFile() {
        val uri = _importedFileUri.value ?: return
        viewModelScope.launch {
            val lang = settingsState.value.selectedLanguage.takeIf { it != "auto" }
            val result = repository.transcribeImportedUri(uri, lang)
            result.onSuccess { transcript ->
                _currentTab.value = NavTab.TRANSCRIBE
                handleAutoCopyIfEnabled(transcript)
            }.onFailure {
                _errorMessage.value = "Import error: ${it.message}"
            }
        }
    }

    private fun handleAutoCopyIfEnabled(transcript: TranscriptionResult) {
        if (settingsState.value.isAutoCopyEnabled && transcript.text.isNotBlank()) {
            _pendingAutoCopyText.value = transcript.text
            _statusMessage.value = "Transcript copied to clipboard"
        }
    }

    fun consumePendingAutoCopy() {
        _pendingAutoCopyText.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun deleteTranscript(id: String) {
        viewModelScope.launch {
            repository.deleteTranscript(id)
        }
    }

    fun clearAllTranscripts() {
        viewModelScope.launch {
            repository.clearAllTranscripts()
            _statusMessage.value = "All transcripts cleared"
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun cycleThemeMode() {
        val next = when (settingsState.value.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.BLACK
            ThemeMode.BLACK -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun setFontOption(option: AppFontOption) {
        viewModelScope.launch {
            repository.setFontOption(option)
        }
    }

    fun toggleDynamicColor() {
        viewModelScope.launch {
            repository.setDynamicColor(!settingsState.value.isDynamicColorEnabled)
        }
    }

    fun toggleAutoCopy() {
        viewModelScope.launch {
            repository.setAutoCopy(!settingsState.value.isAutoCopyEnabled)
        }
    }

    fun setVadSensitivity(value: Float) {
        viewModelScope.launch {
            repository.setVadSensitivity(value)
        }
    }

    fun setTimestampMode(mode: String) {
        viewModelScope.launch {
            repository.setTimestampMode(mode)
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.audioRecorder.release()
    }
}

private data class RecordingGroup(
    val tab: NavTab,
    val isRecording: Boolean,
    val durationSeconds: Int,
    val amplitude: Float
)

private data class TranscriptionGroup(
    val isTranscribing: Boolean,
    val currentResult: TranscriptionResult?,
    val transcripts: List<TranscriptionResult>,
    val importedFileUri: Uri?,
    val importedFileName: String?
)

private data class FeedbackGroup(
    val errorMessage: String?,
    val statusMessage: String?,
    val pendingAutoCopyText: String?
)
