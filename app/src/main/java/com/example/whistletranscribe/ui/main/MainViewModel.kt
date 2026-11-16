package com.example.whistletranscribe.ui.main

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.whistletranscribe.data.DataRepository
import com.example.whistletranscribe.data.TranscriptionResult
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

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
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
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isDynamicColorEnabled: Boolean = true,
    val isAutoCopyEnabled: Boolean = true,
    val vadSensitivity: Float = 0.75f,
    val timestampMode: String = "word"
)

class MainViewModel(private val repository: DataRepository) : ViewModel() {

    private val _currentTab = MutableStateFlow(NavTab.TRANSCRIBE)
    private val _selectedLanguage = MutableStateFlow("en")
    private val _importedFileUri = MutableStateFlow<Uri?>(null)
    private val _importedFileName = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    private val _isDynamicColorEnabled = MutableStateFlow(true)
    private val _isAutoCopyEnabled = MutableStateFlow(true)
    private val _vadSensitivity = MutableStateFlow(0.75f)
    private val _timestampMode = MutableStateFlow("word")

    val uiState: StateFlow<UiState> = combine(
        combine(
            _currentTab,
            repository.audioRecorder.isRecording,
            repository.audioRecorder.durationSeconds,
            repository.audioRecorder.amplitude,
            _selectedLanguage
        ) { tab, rec, dur, amp, lang ->
            Tuple5(tab, rec, dur, amp, lang)
        },
        combine(
            repository.isTranscribing,
            repository.currentResult,
            repository.transcripts,
            _importedFileUri,
            _importedFileName
        ) { transcribing, result, list, uri, fileName ->
            Tuple5(transcribing, result, list, uri, fileName)
        },
        combine(
            _errorMessage,
            _themeMode,
            _isDynamicColorEnabled,
            _isAutoCopyEnabled,
            _vadSensitivity
        ) { err, theme, dynamic, autoCopy, vad ->
            Tuple5(err, theme, dynamic, autoCopy, vad)
        },
        _timestampMode
    ) { group1, group2, group3, timestamp ->
        UiState(
            currentTab = group1.v1,
            isRecording = group1.v2,
            recordingDurationSeconds = group1.v3,
            recordingAmplitude = group1.v4,
            selectedLanguage = group1.v5,
            isTranscribing = group2.v1,
            lastResult = group2.v2,
            transcripts = group2.v3,
            importedFileUri = group2.v4,
            importedFileName = group2.v5,
            errorMessage = group3.v1,
            themeMode = group3.v2,
            isDynamicColorEnabled = group3.v3,
            isAutoCopyEnabled = group3.v4,
            vadSensitivity = group3.v5,
            timestampMode = timestamp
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
        _selectedLanguage.value = lang
    }

    fun startRecording() {
        _errorMessage.value = null
        repository.audioRecorder.startRecording()
    }

    fun stopRecording() {
        val recordedFile = repository.audioRecorder.stopRecording()
        if (recordedFile != null && recordedFile.exists()) {
            viewModelScope.launch {
                val lang = _selectedLanguage.value.takeIf { it != "auto" }
                val result = repository.transcribeRecordedFile(recordedFile, lang)
                result.onFailure {
                    _errorMessage.value = "Transcription error: ${it.message}"
                }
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
            val lang = _selectedLanguage.value.takeIf { it != "auto" }
            val result = repository.transcribeImportedUri(uri, lang)
            result.onSuccess {
                _currentTab.value = NavTab.TRANSCRIBE
            }.onFailure {
                _errorMessage.value = "Import error: ${it.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun deleteTranscript(id: String) {
        repository.deleteTranscript(id)
    }

    fun clearAllTranscripts() {
        repository.transcripts.value.forEach {
            repository.deleteTranscript(it.id)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun toggleThemeMode() {
        _themeMode.value = when (_themeMode.value) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
    }

    fun toggleDynamicColor() {
        _isDynamicColorEnabled.value = !_isDynamicColorEnabled.value
    }

    fun toggleAutoCopy() {
        _isAutoCopyEnabled.value = !_isAutoCopyEnabled.value
    }

    fun setVadSensitivity(value: Float) {
        _vadSensitivity.value = value
    }

    fun setTimestampMode(mode: String) {
        _timestampMode.value = mode
    }

    override fun onCleared() {
        super.onCleared()
        repository.audioRecorder.stopRecording()
    }
}

private data class Tuple5<A, B, C, D, E>(
    val v1: A,
    val v2: B,
    val v3: C,
    val v4: D,
    val v5: E
)
