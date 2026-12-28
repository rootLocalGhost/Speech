package com.rootlocalghost.speech.ui.main

import android.content.ContextWrapper
import android.net.Uri
import com.rootlocalghost.speech.data.AppFontOption
import com.rootlocalghost.speech.data.AudioImporter
import com.rootlocalghost.speech.data.AudioRecorder
import com.rootlocalghost.speech.data.DataRepository
import com.rootlocalghost.speech.data.ThemeMode
import com.rootlocalghost.speech.data.TranscriptionResult
import com.rootlocalghost.speech.data.UserSettings
import com.rootlocalghost.speech.data.WhistleEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_initialState_hasLimeDefaults() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        val state = viewModel.uiState.first()
        assertEquals(NavTab.TRANSCRIBE, state.currentTab)
        assertEquals("en", state.selectedLanguage)
        assertEquals(ThemeMode.SYSTEM, state.themeMode)
        assertEquals(AppFontOption.GOOGLE_SANS_FLEX, state.fontOption)
        assertEquals(false, state.isDynamicColorEnabled)
        assertEquals(false, state.isRecording)
        assertEquals(false, state.isTranscribing)
    }

    @Test
    fun selectTab_updatesCurrentTab() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        backgroundScope.launch { viewModel.uiState.collect() }
        viewModel.selectTab(NavTab.TRANSCRIPTS)
        advanceUntilIdle()
        assertEquals(NavTab.TRANSCRIPTS, viewModel.uiState.value.currentTab)
    }

    @Test
    fun selectLanguage_updatesSelectedLanguage() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        backgroundScope.launch { viewModel.uiState.collect() }
        viewModel.selectLanguage("es")
        advanceUntilIdle()
        assertEquals("es", viewModel.uiState.value.selectedLanguage)
    }

    @Test
    fun cycleThemeMode_cyclesThroughAllFourModes() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        backgroundScope.launch { viewModel.uiState.collect() }

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.themeMode)

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.BLACK, viewModel.uiState.value.themeMode)

        viewModel.cycleThemeMode()
        advanceUntilIdle()
        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)
    }

    @Test
    fun setFontOption_updatesFont() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        backgroundScope.launch { viewModel.uiState.collect() }
        viewModel.setFontOption(AppFontOption.JETBRAINS_MONO)
        advanceUntilIdle()
        assertEquals(AppFontOption.JETBRAINS_MONO, viewModel.uiState.value.fontOption)
    }

    @Test
    fun toggleDynamicColor_updatesFlag() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        backgroundScope.launch { viewModel.uiState.collect() }
        viewModel.toggleDynamicColor()
        advanceUntilIdle()
        assertEquals(true, viewModel.uiState.value.isDynamicColorEnabled)
    }
}

private class FakeDataRepository : DataRepository {
    private val fakeContext = ContextWrapper(null)

    override val whistleEngine = WhistleEngine(fakeContext)
    override val audioRecorder = AudioRecorder(fakeContext)
    override val audioImporter = AudioImporter(fakeContext)

    private val _transcripts = MutableStateFlow<List<TranscriptionResult>>(emptyList())
    override val transcripts: StateFlow<List<TranscriptionResult>> = _transcripts.asStateFlow()

    private val _currentResult = MutableStateFlow<TranscriptionResult?>(null)
    override val currentResult: StateFlow<TranscriptionResult?> = _currentResult.asStateFlow()

    private val _isTranscribing = MutableStateFlow(false)
    override val isTranscribing: StateFlow<Boolean> = _isTranscribing.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    override val settingsFlow: Flow<UserSettings> = _settings.asStateFlow()

    override suspend fun initialize() {}

    override suspend fun transcribeRecordedFile(file: File, language: String?): Result<TranscriptionResult> {
        val result = TranscriptionResult(text = "Sample", language = language ?: "en", ttftMs = 0.0, decodeTps = 0.0)
        return Result.success(result)
    }

    override suspend fun transcribeImportedUri(uri: Uri, language: String?): Result<TranscriptionResult> {
        val result = TranscriptionResult(text = "Sample", language = language ?: "en", ttftMs = 0.0, decodeTps = 0.0)
        return Result.success(result)
    }

    override suspend fun deleteTranscript(id: String) {
        _transcripts.value = _transcripts.value.filter { it.id != id }
    }

    override suspend fun clearAllTranscripts() {
        _transcripts.value = emptyList()
        _currentResult.value = null
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    override suspend fun setFontOption(option: AppFontOption) {
        _settings.value = _settings.value.copy(fontOption = option)
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        _settings.value = _settings.value.copy(isDynamicColorEnabled = enabled)
    }

    override suspend fun setLanguage(language: String) {
        _settings.value = _settings.value.copy(selectedLanguage = language)
    }

    override suspend fun setAutoCopy(enabled: Boolean) {
        _settings.value = _settings.value.copy(isAutoCopyEnabled = enabled)
    }

    override suspend fun setVadSensitivity(value: Float) {
        _settings.value = _settings.value.copy(vadSensitivity = value)
    }

    override suspend fun setTimestampMode(mode: String) {
        _settings.value = _settings.value.copy(timestampMode = mode)
    }
}
