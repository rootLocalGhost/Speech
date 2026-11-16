package com.example.whistletranscribe.ui.main

import android.content.ContextWrapper
import android.net.Uri
import com.example.whistletranscribe.data.AudioImporter
import com.example.whistletranscribe.data.AudioRecorder
import com.example.whistletranscribe.data.DataRepository
import com.example.whistletranscribe.data.TranscriptionResult
import com.example.whistletranscribe.data.WhistleEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    fun uiState_initialState_hasDefaultValues() = runTest {
        val viewModel = MainViewModel(FakeDataRepository())
        val state = viewModel.uiState.first()
        assertEquals(NavTab.TRANSCRIBE, state.currentTab)
        assertEquals("en", state.selectedLanguage)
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

    override suspend fun initialize() {}

    override suspend fun transcribeRecordedFile(file: File, language: String?): Result<TranscriptionResult> {
        val result = TranscriptionResult(text = "Sample", language = language ?: "en", ttftMs = 0.0, decodeTps = 0.0)
        return Result.success(result)
    }

    override suspend fun transcribeImportedUri(uri: Uri, language: String?): Result<TranscriptionResult> {
        val result = TranscriptionResult(text = "Sample", language = language ?: "en", ttftMs = 0.0, decodeTps = 0.0)
        return Result.success(result)
    }

    override fun deleteTranscript(id: String) {
        _transcripts.value = _transcripts.value.filter { it.id != id }
    }
}
