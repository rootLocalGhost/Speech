<div align="center">

<sub>AN EXPRESSIVE VOICE STUDIO · ANDROID</sub>

# Speech

## Your voice, clearly heard.

Record a thought or choose an audio file. Speech turns it into text on your Android device—with transcription kept on-device.

**CAPTURE** &nbsp; · &nbsp; **TRANSCRIBE** &nbsp; · &nbsp; **KEEP IT YOURS**

[How it works](#how-it-works) &nbsp; · &nbsp; [Build](#build-from-source) &nbsp; · &nbsp; [Project layout](#project-layout)

</div>

---

## A more considered way to transcribe

Speech brings recording and transcription together in a Material 3 Expressive experience. The bundled Whistle speech-recognition engine runs locally, with no transcription service in the cloud.

> **Your audio stays on your device for transcription.** Speech does not declare Android's `INTERNET` permission. Audio is recorded or selected locally and passed to the bundled engine.

## Made for a natural flow

| 01 · CAPTURE | 02 · UNDERSTAND | 03 · MAKE IT YOURS |
| --- | --- | --- |
| Record a voice note, or select audio with Android's file picker. | Transcribe with the bundled Whistle engine; inspect the text and available word timestamps. | Copy or share results, browse the current session, and tune the look and language. |

### Expressive by design

- **A unified recording and import studio** with recording-state waveform feedback.
- **Dynamic color and theme choices** that follow your preferences and, when available, your wallpaper.
- **Adaptive layouts and animated navigation** built with Jetpack Compose and Material 3.
- **A bundled speech model and native engine** for offline transcription.

## How it works

1. Choose **Record** to capture a voice note, or **Import** to select audio from your device.
2. Start transcription when you're ready.
3. Review the result, then copy or share it.

Imported audio is decoded with Android media APIs when needed. Format compatibility depends on the codecs available on the device; the picker accepts audio files rather than promising a fixed list of extensions.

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

From the checked-out project root:

```bash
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
├── gradle/                  Version catalog and Gradle wrapper
└── README.md
```

## Contributing

Issues and pull requests are welcome. For changes, include a clear description and run the relevant Gradle checks before opening a pull request.

## License

Speech is licensed under the **PolyForm Noncommercial License 1.0.0**. See [LICENSE](LICENSE) for details.

Before distributing Speech through an app store, maintainers should also verify redistribution terms and attribution for the bundled Whistle model, native engine, and font.

---

<div align="center">
<sub>SPEECH · YOUR VOICE, KEPT CLOSE</sub>
</div>
