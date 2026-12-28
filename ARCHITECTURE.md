# Architecture

Speech is a single-module Android app built with Kotlin, Jetpack Compose, and Material 3 Expressive.
All audio processing and transcription run offline on the device.

## Layer Overview

```mermaid
flowchart TD
    UI["Compose UI Layer (Transcribe, History, Settings)"]
    VM["MainViewModel (StateFlow<UiState>)"]
    Repo["DefaultDataRepository"]
    Engine["WhistleEngine (Native Process)"]
    Rec["AudioRecorder (16 kHz PCM WAV)"]
    Imp["AudioImporter (MediaExtractor + MediaCodec)"]
    Set["SettingsStore (DataStore Preferences)"]
    Hist["TranscriptStore (Atomic JSON File)"]

    UI --> VM
    VM --> Repo
    Repo --> Engine
    Repo --> Rec
    Repo --> Imp
    Repo --> Set
    Repo --> Hist
```

## Directory Layout

- `app/src/main/java/com/rootlocalghost/speech/MainActivity.kt` — Entry point, system splash screen, edge-to-edge setup.
- `app/src/main/java/com/rootlocalghost/speech/data/`
  - `AudioRecorder.kt` — Records 16 kHz mono 16-bit PCM audio with noise gating and safe WAV header finalization.
  - `AudioImporter.kt` — Sanitizes filenames, decodes compressed audio via platform codecs, and resamples to 16 kHz mono WAV.
  - `WhistleEngine.kt` — Runs `libwhistle_engine.so` with timeout, cancellation cleanup, and language allowlisting.
  - `DataRepository.kt` — Coordinates audio capture, import, transcription, persistence, and temp file cleanup.
  - `SettingsStore.kt` — Persists theme mode, font family, dynamic color flag, language, auto-copy, VAD sensitivity, and timestamp mode.
  - `TranscriptStore.kt` — Saves transcript history in app-private storage with atomic write-and-rename.
  - `WavHeader.kt` — Shared 44-byte PCM WAV header writer.
  - `Changelog.kt` — Structured release notes shown inside the app.
- `app/src/main/java/com/rootlocalghost/speech/theme/`
  - `Color.kt` — Signature Lime Light, Dark, and Black (AMOLED) palettes plus extended semantic tokens.
  - `Type.kt` — Bundled font families (`Google Sans Flex`, `Plus Jakarta Sans`, `Inter`, `JetBrains Mono`, `System`).
  - `Theme.kt` — `MaterialExpressiveTheme` wrapper with `MotionScheme.expressive()` and optional dynamic color.
- `app/src/main/java/com/rootlocalghost/speech/ui/`
  - `components/` — `SpeechLogo` and `SpeechLaunchOverlay`.
  - `main/` — `MainScreen`, `MainViewModel`, `TranscribeScreen`, `TranscriptsScreen`, `SettingsScreen`.

## Key Design Decisions

1. **Offline-First**: Fonts, model weights (`whistle.cact`), and native engine (`libwhistle_engine.so`) are bundled locally. Zero runtime network calls.
2. **Release APK Only**: Configured for `arm64-v8a` with R8 minification and resource shrinking enabled.
3. **Quiet Surfaces & Expressive Restraint**: Uses tonal surface hierarchy and Material 3 Expressive springs only where attention matters (record button morph, destination transitions, loading indicator).
