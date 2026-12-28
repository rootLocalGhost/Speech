# Privacy & Security

Speech is built to keep all voice data private on your device.

## Privacy Guarantees
- **No Network Permissions**: The app does not declare `android.permission.INTERNET`. Audio and transcripts never leave the device.
- **No Analytics or Trackers**: Zero telemetry, crash reporting SDKs, or ad libraries are included.
- **Temporary Audio Cleanup**: Recorded and imported temporary audio files in `cacheDir` are deleted immediately after transcription finishes or fails.
- **Backup Disabled**: `android:allowBackup="false"` prevents transcripts and internal files from uploading to cloud backups.

## Security Hardening
- **Filename Sanitization**: `AudioImporter` strips path separators and unsafe characters from `ContentProvider` display names and verifies canonical paths stay inside `cacheDir`.
- **Language Allowlist**: `WhistleEngine` validates language codes against a strict allowlist before launching the native process.
- **Process Timeout & Cleanup**: Native inference enforces a 180-second timeout and forcefully stops the process on timeout or coroutine cancellation.
- **R8 Shrinking**: Release APKs strip unused code and verbose debug logs (`Log.d` / `Log.v`).

## Reporting Vulnerabilities
If you find a security issue, please open a private security advisory on GitHub or report it responsibly without posting sensitive details publicly.
