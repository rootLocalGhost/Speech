package com.example.whistletranscribe.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whistletranscribe.data.DefaultDataRepository
import com.example.whistletranscribe.theme.SpeechTheme
import com.example.whistletranscribe.ui.components.SpeechLaunchOverlay
import com.example.whistletranscribe.ui.components.SpeechLogo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel {
        MainViewModel(DefaultDataRepository(context.applicationContext))
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val darkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    SpeechTheme(
        darkTheme = darkTheme,
        dynamicColor = state.isDynamicColorEnabled
    ) {
        val colorScheme = MaterialTheme.colorScheme
        val motionScheme = MaterialTheme.motionScheme
        val snackbarHostState = remember { SnackbarHostState() }
        var showLaunchAnimation by remember { mutableStateOf(true) }

        LaunchedEffect(state.errorMessage) {
            val message = state.errorMessage
            if (message != null) {
                snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Dismiss",
                    duration = SnackbarDuration.Long
                )
                viewModel.clearError()
            }
        }

        Box(modifier = modifier.fillMaxSize()) {
            NavigationSuiteScaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = colorScheme.surface,
                contentColor = colorScheme.onSurface,
            navigationSuiteItems = {
                item(
                    selected = state.currentTab == NavTab.TRANSCRIBE,
                    onClick = { viewModel.selectTab(NavTab.TRANSCRIBE) },
                    icon = {
                        Icon(
                            imageVector = if (state.currentTab == NavTab.TRANSCRIBE) {
                                Icons.Filled.GraphicEq
                            } else {
                                Icons.Outlined.GraphicEq
                            },
                            contentDescription = null
                        )
                    },
                    label = { Text("Transcribe") }
                )
                item(
                    selected = state.currentTab == NavTab.TRANSCRIPTS,
                    onClick = { viewModel.selectTab(NavTab.TRANSCRIPTS) },
                    icon = {
                        Icon(
                            imageVector = if (state.currentTab == NavTab.TRANSCRIPTS) {
                                Icons.Filled.History
                            } else {
                                Icons.Outlined.History
                            },
                            contentDescription = null
                        )
                    },
                    label = { Text("History") }
                )
                item(
                    selected = state.currentTab == NavTab.SETTINGS,
                    onClick = { viewModel.selectTab(NavTab.SETTINGS) },
                    icon = {
                        Icon(
                            imageVector = if (state.currentTab == NavTab.SETTINGS) {
                                Icons.Filled.Tune
                            } else {
                                Icons.Outlined.Tune
                            },
                            contentDescription = null
                        )
                    },
                    label = { Text("Settings") }
                )
            }
        ) {
            Scaffold(
                containerColor = colorScheme.surface,
                contentColor = colorScheme.onSurface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colorScheme.surface,
                            titleContentColor = colorScheme.onSurface
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SpeechLogo(
                                    modifier = Modifier.size(32.dp),
                                    drawBackground = true,
                                    animated = false
                                )
                                Text(
                                    text = "Speech",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colorScheme.onSurface
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = colorScheme.tertiaryContainer,
                                    contentColor = colorScheme.onTertiaryContainer,
                                    modifier = Modifier.semantics {
                                        contentDescription = "On-device NPU acceleration active"
                                    }
                                ) {
                                    Text(
                                        text = "NPU",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        },
                        actions = {
                            val themeLabel = when (state.themeMode) {
                                ThemeMode.SYSTEM -> "Theme: System"
                                ThemeMode.DARK -> "Theme: Dark"
                                ThemeMode.LIGHT -> "Theme: Light"
                            }
                            IconButton(onClick = { viewModel.toggleThemeMode() }) {
                                Icon(
                                    imageVector = when (state.themeMode) {
                                        ThemeMode.SYSTEM -> Icons.Filled.SettingsBrightness
                                        ThemeMode.DARK -> Icons.Filled.DarkMode
                                        ThemeMode.LIGHT -> Icons.Filled.LightMode
                                    },
                                    contentDescription = themeLabel,
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = state.currentTab,
                        transitionSpec = {
                            val forward = targetState.ordinal > initialState.ordinal
                            val spatialSpec = motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
                            val effectsSpec = motionScheme.defaultEffectsSpec<Float>()
                            if (forward) {
                                (slideInHorizontally(spatialSpec) { it / 6 } + fadeIn(effectsSpec))
                                    .togetherWith(slideOutHorizontally(spatialSpec) { -it / 6 } + fadeOut(effectsSpec))
                            } else {
                                (slideInHorizontally(spatialSpec) { -it / 6 } + fadeIn(effectsSpec))
                                    .togetherWith(slideOutHorizontally(spatialSpec) { it / 6 } + fadeOut(effectsSpec))
                            }
                        },
                        label = "destination_transition"
                    ) { tab ->
                        when (tab) {
                            NavTab.TRANSCRIBE -> TranscribeScreen(
                                state = state,
                                onStartRecording = viewModel::startRecording,
                                onStopRecording = viewModel::stopRecording,
                                onSelectLanguage = viewModel::selectLanguage,
                                onAudioFileSelected = viewModel::onAudioFileSelected,
                                onTranscribeFile = viewModel::transcribeSelectedFile
                            )
                            NavTab.TRANSCRIPTS -> TranscriptsScreen(
                                state = state,
                                onDeleteTranscript = viewModel::deleteTranscript
                            )
                            NavTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onSetThemeMode = viewModel::setThemeMode,
                                onToggleDynamicColor = viewModel::toggleDynamicColor,
                                onToggleAutoCopy = viewModel::toggleAutoCopy,
                                onSetVadSensitivity = viewModel::setVadSensitivity,
                                onSetTimestampMode = viewModel::setTimestampMode,
                                onSelectLanguage = viewModel::selectLanguage,
                                onClearAllTranscripts = viewModel::clearAllTranscripts
                            )
                        }
                    }
                }
            }
        }

            if (showLaunchAnimation) {
                SpeechLaunchOverlay(
                    onFinished = { showLaunchAnimation = false }
                )
            }
        }
    }
}
