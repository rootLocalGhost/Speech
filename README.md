<p align="center">
  <img src="assets/hero.svg" alt="Speech — Private, offline voice transcription for Android" width="100%" />
</p>

<p align="center">
  <a href="CHANGELOG.md"><img alt="Changelog" src="https://img.shields.io/badge/Changelog-v2.0.0-B8F229?style=flat-square&labelColor=141F0D" /></a>
  <img alt="Platform" src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-B8F229?style=flat-square&labelColor=141F0D" />
  <img alt="Privacy" src="https://img.shields.io/badge/Offline-100%25%20On--Device-B8F229?style=flat-square&labelColor=141F0D" />
  <img alt="License" src="https://img.shields.io/badge/License-AGPL--3.0-B8F229?style=flat-square&labelColor=141F0D" />
</p>

Speech records audio or imports local audio files and transcribes them **offline** on Android with the bundled Whistle engine. No internet permission, no cloud uploads, no trackers.

> **Latest release:** Version **2.0.0** is now in release. The license has been changed from PolyForm Noncommercial License 1.0.0 to **AGPL-3.0**.

## Screenshots

| Home (Light) | Home (Dark) | Import |
| --- | --- | --- |
| ![Home screen in light theme](assets/screenshots/home_light.png) | ![Home screen in dark theme](assets/screenshots/home_dark.png) | ![Audio import screen](assets/screenshots/import_screen.png) |

| History | Settings |
| --- | --- |
| ![Transcript history screen](assets/screenshots/history_screen.png) | ![Settings screen](assets/screenshots/settings_screen.png) |

## Features

- **Offline Voice Transcription**: Powered by the bundled Whistle engine (`arm64-v8a`).
- **Live Mic & File Import**: Record 16 kHz mono audio or import `WAV`, `MP3`, `M4A`, `OGG`, and `FLAC`.
- **Timestamps & Metrics**: View word-level chips or segment summaries plus `TTFT` and `tok/s`.
- **Persistent History & Settings**: Stored locally in app-private storage (DataStore + atomic JSON).
- **Signature Lime Theme**: **Light**, **Dark**, **Black (AMOLED)**, and **System** modes, plus optional Android dynamic color.
- **Bundled Local Fonts**: `Google Sans Flex` (default), `Plus Jakarta Sans`, `Inter`, `JetBrains Mono`, and `System`.
- **In-App Changelog**: View release notes in **Settings -> What's New**.

See [FEATURES.md](FEATURES.md) for the full list and [ARCHITECTURE.md](ARCHITECTURE.md) for technical details.

## Build from Source

Requirements:
- Android SDK platform `37` (API extension `1`)
- JDK `25` (matches `gradle/gradle-daemon-jvm.properties`)

Run checks and build the release APK (no AAB):

```bash
./gradlew testDebugUnitTest lintDebug assembleRelease
```

Output APK: `app/build/outputs/apk/release/`.

### Version Management

Change only the version block at the top of `app/build.gradle.kts`:

```kotlin
val appVersionMajor = 2
val appVersionMinor = 0
val appVersionPatch = 0
```

### Update All Dependencies (One Command)

Windows (PowerShell):
```powershell
powershell -ExecutionPolicy Bypass -File scripts/update-deps.ps1 -Apply
```

macOS / Linux:
```bash
./scripts/update-deps.sh --apply
```

## Project History

- **v2.0.0** (current release): Signature Lime theme (Light, Dark, Black), bundled local fonts, DataStore + JSON persistence, security/audio fixes, R8 shrinking, APK-only releases, in-app changelog, and license change from PolyForm Noncommercial 1.0.0 to AGPL-3.0.
- **v1.5.0**: Updated microphone logo, launch soundwave overlay, shared WAV header helper, and PolyForm Noncommercial license.
- **v1.0.0**: Initial offline Whistle transcription app for Android.

See [CHANGELOG.md](CHANGELOG.md) for every change.

## Feedback & Contributing

- Report bugs with our [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.yml).
- Suggest improvements with our [Feature Request template](.github/ISSUE_TEMPLATE/feature_request.yml).
- Read [CONTRIBUTING.md](CONTRIBUTING.md) and [PRIVACY_AND_SECURITY.md](PRIVACY_AND_SECURITY.md) before sending a PR.

## License

[GNU Affero General Public License v3.0 (AGPL-3.0)](LICENSE).

This project's license has been changed from PolyForm Noncommercial License 1.0.0 to AGPL-3.0.
