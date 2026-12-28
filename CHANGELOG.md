# Changelog

All notable changes to Speech are listed in this file.
This project uses [Semantic Versioning](https://semver.org/).

## [2.0.0] - 2026-12-29

### Added
- Signature **Lime** default theme with **Light**, **Dark**, and **Black (AMOLED)** modes.
- Optional Android **Dynamic Color** toggle in Settings (off by default).
- Local bundled variable fonts in `res/font`: **Plus Jakarta Sans**, **Inter**, and **JetBrains Mono**.
- Font family picker in Settings (`Google Sans Flex` default, `Plus Jakarta Sans`, `Inter`, `JetBrains Mono`, and `System`).
- Animated `assets/hero.svg` and recolored Lime `assets/icon.svg` and launcher vectors.
- Persistent settings via Jetpack DataStore (`SettingsStore`).
- Persistent transcript history via atomic JSON storage (`TranscriptStore`).
- In-app **What's New** changelog dialog in Settings.
- One-command dependency update scripts (`scripts/update-deps.ps1` and `scripts/update-deps.sh`).
- Full project documentation and GitHub issue/PR templates.

### Fixed
- Fixed path traversal risk in `AudioImporter` by sanitizing provider display names.
- Fixed `MediaCodec` output buffer bounds and dynamic output format handling.
- Fixed `AudioImporter` resampler crash on empty audio buffers.
- Fixed `AudioRecorder.stopRecording()` race condition where WAV headers could be written late.
- Fixed hot-loop buffer allocation in `AudioRecorder` and added proper coroutine cleanup.
- Added timeout, cancellation cleanup, and language allowlist to `WhistleEngine`.
- Wired previously unused `Auto-copy result`, `VAD sensitivity`, and `Timestamp granularity` settings.
- Fixed `SliderState` recreation bug on the Settings sensitivity slider.
- Prevented launch splash replay on device rotation with `rememberSaveable`.

### Changed
- Changed project license from PolyForm Noncommercial License 1.0.0 to GNU Affero General Public License v3.0 (AGPL-3.0).
- Removed duplicate and mismatched `libwhistle_engine.so` files (saved ~3 MB raw).
- Enabled R8 minification and resource shrinking for release APK builds.
- Simplified version management at the top of `app/build.gradle.kts`.
- Updated release workflow and docs to build release APKs only (no AAB).
- Updated AndroidX, Compose BOM, Navigation Suite, and Coroutines to latest stable versions.

## [1.5.0] - 2026-11-20

### Changed
- Updated `SpeechLogo` composable and launch soundwave animation.
- Shared WAV header writer and added `WavHeaderTest`.
- Switched project license to PolyForm Noncommercial 1.0.0.

## [1.0.0] - 2026-10-01

### Added
- Initial on-device voice transcription using the bundled Whistle engine.
- Live microphone capture and local audio file import.
- Word-level timestamps, language selection, copy, and share actions.
