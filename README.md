<div align="center">

<sub>AN ANDROID VOICE STUDIO · BUILT FOR THE DEVICE IN YOUR HAND</sub>

# Flute

### Speech, in your own rhythm.

Record a thought or choose an audio file. Flute turns it into text on your Android device, with no transcription service in the cloud.

[Build](#build-from-source) · [How it works](#how-it-works) · [Project overview (DOCX)](docs/Flute-Project-Overview.docx) · [Publishing notes](#publishing-readiness)

</div>

---

## A quieter kind of transcription

Flute brings speech capture and transcription into one considered, Material 3 Expressive experience. Its Whistle speech-recognition engine and model are bundled with the app, so transcription runs locally on your device.

> **Your recording stays on-device for transcription.** The app does not declare Android's `INTERNET` permission. Audio is recorded or selected locally and passed to the bundled engine.

## Made for a natural flow

| CAPTURE | UNDERSTAND | MAKE IT YOURS |
| --- | --- | --- |
| Record a voice note, or select audio using Android's file picker. | Transcribe with the bundled Whistle engine; inspect the text and available word timestamps. | Copy or share results, browse the current session, and tune the look and language. |

### Expressive by design

- **A unified recording and import studio** with recording-state waveform feedback.
- **Dynamic color and theme choices** that follow your preferences and, when available, your wallpaper.
- **Adaptive layouts and animated navigation** built with Jetpack Compose and Material 3.
- **A bundled speech model and native engine** for offline transcription.

## How it works

1. Choose **Record** to capture a voice note, or **Import** to select audio from your device.
2. Start transcription when you're ready.
3. Review the result, then copy or share it.

Imported audio is decoded with Android media APIs when needed. Format compatibility depends on the codecs available on the device; Flute's picker accepts audio files rather than promising a fixed list of extensions.

### A note on history

Transcripts are held in memory for the current app session. They are not stored as a persistent transcript library, so closing the app can clear the session's results.

## At a glance

| | |
| --- | --- |
| **Platform** | Android 7.0 (API 24) and later |
| **Interface** | Kotlin · Jetpack Compose · Material 3 Expressive |
| **Recognition** | Bundled Whistle engine and `whistle.cact` model |
| **Audio capture** | 16 kHz, mono PCM recording |
| **Native packaging** | Release configuration currently targets `arm64-v8a` |
| **App version** | 1.0.0 |

## Build from source

### Requirements

- Android Studio or an Android SDK installation
- Java 17 or later; the Gradle daemon is configured for JDK 25 and may be provisioned automatically
- Android SDK components required by the project (`compileSdk` 37)

### Build and test

```bash
git clone https://github.com/rootLocalGhost/Flute.git
cd Flute
./gradlew testDebugUnitTest lintDebug assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. On Windows, run `gradlew.bat` instead of `./gradlew`.

To build a local release APK and Android App Bundle:

```bash
./gradlew assembleRelease bundleRelease
```

GitHub releases are signed and published by the release workflow. The repository must have the signing secrets configured for that workflow to run.

## Project layout

```text
.
├── .github/workflows/       Android CI and release workflows
├── app/
│   └── src/
│       ├── androidTest/     Instrumentation tests
│       ├── main/
│       │   ├── assets/      Whistle model and engine asset
│       │   ├── java/        Compose UI, audio, and transcription code
│       │   ├── jniLibs/     Native engine binaries by ABI
│       │   └── res/         Android resources, themes, and fonts
│       └── test/            JVM unit tests
├── docs/                    Project overview
├── gradle/                  Version catalog and Gradle wrapper
└── README.md
```

## Contributing

Issues and pull requests are welcome. For changes, include a clear description and run the relevant Gradle checks before opening a pull request.

## Publishing readiness

Before distributing Flute through an app store, maintainers should add a repository license and verify redistribution terms and attribution for the bundled Whistle model, native engine, and font. No license file is currently included in this repository.

---

<div align="center">
<sub>FLUTE · SPEECH, HELD CLOSE</sub>
</div>
