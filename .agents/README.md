# Agent Guide & Memory (`.agents/`)

This folder stores instructions, architectural notes, and change history for AI coding agents working in **Speech**.

## Project Rules
1. **Language**: Use ASD-STE100 Simplified Technical English in chat and code comments.
2. **Release Output**: Build **release APK only** (`assembleRelease`). Do **not** build an AAB (`bundleRelease`).
3. **Version Management**: Update `appVersionMajor`, `appVersionMinor`, and `appVersionPatch` at the top of `app/build.gradle.kts`.
4. **Offline-First Fonts**: All fonts live locally in `app/src/main/res/font/`. Keep `google_sans_flex_rounded.ttf` as the default font. Never add runtime Google Fonts downloads.
5. **Theme & Colors**:
   - Default theme is the **signature Lime** palette (`#B8F229` light / `#C3FF38` dark & black).
   - Dynamic color is **off** by default and toggled in Settings.
   - Support 4 modes: `SYSTEM`, `LIGHT`, `DARK`, and `BLACK` (AMOLED).
   - Use `MaterialTheme.colorScheme` and `SpeechThemeTokens.extendedColors`; avoid raw hex colors in UI composables.
6. **Changelog Sync**: Whenever you release or add user-facing changes, update both:
   - `CHANGELOG.md`
   - `app/src/main/java/com/rootlocalghost/speech/data/Changelog.kt`
7. **Security**:
   - Never pass unsanitized `ContentProvider` filenames to `File(...)`.
   - Always validate `WhistleEngine` CLI arguments against `ALLOWED_LANGUAGES`.
   - Keep `android:allowBackup="false"` in `AndroidManifest.xml`.
   - Delete temporary audio files in `finally` blocks.
8. **Git**: Use focused, granular Conventional Commits. Keep the working tree clean.

## Update Dependencies
```powershell
powershell -ExecutionPolicy Bypass -File scripts/update-deps.ps1 -Apply
```

## History Log
- **2026-12-29 (v2.0.0)**: Full production audit & overhaul:
  - Bundled `plus_jakarta_sans.ttf`, `inter.ttf`, and `jetbrains_mono.ttf` locally.
  - Replaced red theme with signature Lime Light/Dark/Black theme and added dynamic color toggle.
  - Recolored `SpeechLogo`, `assets/icon.svg`, launcher vectors, and splash themes; added animated `assets/hero.svg`.
  - Removed duplicate/mismatched `libwhistle_engine.so` copies from `assets/` and `jniLibs/x86_64/`.
  - Fixed `AudioImporter` path traversal, `MediaCodec` buffer bounds, resampler edge cases, and temp file leaks.
  - Fixed `AudioRecorder` WAV header stop race, buffer churn, and wired VAD noise gating.
  - Added timeout, cancellation cleanup, and language allowlist to `WhistleEngine`.
  - Added `SettingsStore` (DataStore), `TranscriptStore` (atomic JSON), and in-app changelog viewer.
  - Enabled R8 minification & resource shrinking; simplified versioning in `app/build.gradle.kts`.
  - Added `CHANGELOG.md`, `ARCHITECTURE.md`, `FEATURES.md`, `PRIVACY_AND_SECURITY.md`, `CONTRIBUTING.md`, GitHub templates, and this `.agents/` guide.
