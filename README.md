# Speech

Speech is an Android app for recording or importing audio and transcribing it locally with the bundled Whistle engine.

## Screenshots

| Home (light) | Home (dark) | Import |
| --- | --- | --- |
| ![Home screen in light theme](assets/screenshots/home_light.png) | ![Home screen in dark theme](assets/screenshots/home_dark.png) | ![Audio import screen](assets/screenshots/import_screen.png) |

| History | Settings |
| --- | --- |
| ![Transcript history screen](assets/screenshots/history_screen.png) | ![Settings screen](assets/screenshots/settings_screen.png) |

## Features

- Record audio or select a local audio file.
- Transcribe with the bundled Whistle model and engine; transcription runs on-device.
- View word timestamps and detected language.
- Browse transcripts for the current app session, then copy, share, or delete them.
- Choose a light, dark, or system theme, with optional Android dynamic color.

## Architecture

The app is a single-module Kotlin project using Jetpack Compose, Material 3, and a `ViewModel` backed by `StateFlow`. It bundles the Whistle model and native engine. The configured app ABI is `arm64-v8a`; audio recording and import use Android media APIs.

## Build from source

Requirements:

- Android SDK platform 37 (API extension 1).
- JDK 25. The Gradle daemon toolchain is configured for JDK 25 and can be provisioned by Gradle.

Run from the repository root:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

To build release artifacts locally:

```bash
./gradlew assembleRelease bundleRelease
```

The GitHub release workflow signs artifacts and requires its configured signing secrets.

## Limitations

- Transcript history is held in memory and is cleared when the app process ends.
- Import decoding depends on codecs available on the device.
- The app supports Android 7.0 (API 24) and later.

## License

PolyForm Noncommercial License 1.0.0. See [LICENSE](LICENSE).
