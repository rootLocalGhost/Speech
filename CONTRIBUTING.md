# Contributing

Thank you for contributing to Speech.

## Development Setup
1. Install **Android Studio** (or Android SDK platform `37`, API extension `1`) and **JDK 25**.
2. Clone the repository:
   ```bash
   git clone https://github.com/rootlocalghost/Speech.git
   cd Speech
   ```
3. Run tests, lint, and build the release APK:
   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleRelease
   ```

## Updating Dependencies
Check for stable updates:
```powershell
powershell -ExecutionPolicy Bypass -File scripts/update-deps.ps1
```
Apply updates:
```powershell
powershell -ExecutionPolicy Bypass -File scripts/update-deps.ps1 -Apply
```

On macOS/Linux:
```bash
./scripts/update-deps.sh --apply
```

## Coding & Commit Style
- Write clear, concise comments and PR descriptions (ASD-STE100 style preferred).
- Use semantic color roles from `MaterialTheme.colorScheme` and `SpeechThemeTokens.extendedColors`. Do not scatter raw hex values in UI screens.
- Keep commits small, focused, and formatted with [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `docs:`, `chore:`, `build:`, `test:`).
- Verify `testDebugUnitTest`, `lintDebug`, and `assembleRelease` pass before opening a pull request.
