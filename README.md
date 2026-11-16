# Flute (On-Device Speech-to-Text v1.0.0)

**Flute** is an offline, on-device speech-to-text Android application powered by the **Cactus Whistle foundation speech model** (`whistle.cact`, 16.9 MB) and designed using Material 3 Expressive UI components.

All audio transcription runs 100% locally on the device with zero cloud connectivity or telemetry.

---

## Key Features

1. **Unified Studio Transcribe Screen (Record & Import Merged):**
   - Real-time RMS audio waveform visualizer and live mic recorder.
   - System storage file picker integration (`.wav`, `.mp3`, `.m4a`, `.aac`, `.flac`, `.ogg`).
   - Hardware-accelerated decoding via `MediaCodec` into 16 kHz mono PCM WAV.
   - Live mode switcher chip (Live Mic vs File Import) on a single unified screen.

2. **Dynamic Material You + Material Expressive Flute Logo:**
   - Vector canvas rendering with automatic color scheme harmonization.
   - Dynamically adapts gradients, highlights, and accent nodes to wallpaper dynamic colors.
   - Breathing soundwave animation and spring pulse physics.

3. **Floating Pill Navigation Bar:**
   - Elevating floating pill navigation bar with smooth animated tab switch transitions.
   - Spring physics scale feedback and active container highlights.

4. **Gorgeous App Launch Animation:**
   - Fluid splash overlay with scaling dynamic logo, expanding soundwave halos, and smooth scale/fade entrance into `MainScreen`.

5. **Whistle Neural STT Engine (v1.0.0):**
   - Bundled **whistle.cact** model (`16,919,407 bytes`) embedded in app assets.
   - ARM64 native engine packaged via `libwhistle_engine.so` under `jniLibs/arm64-v8a`.
   - Word-level millisecond timestamps.
   - Real-time telemetry: Time-To-First-Token (TTFT) and decode throughput (tok/s).

6. **Redesigned Expressive Settings & Model Hub:**
   - Interactive Material You palette preview.
   - Segmented theme picker (System, Dark, Light) and wallpaper dynamic color toggle.
   - Clean 2-column Hardware & Model Specifications grid cards.
   - Silence VAD sensitivity slider and timestamp alignment mode controls.

---

## Project Structure

```text
Flute/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── assets/
│   │   │   │   └── whistle.cact              # Cactus Whistle STT model (16.9 MB)
│   │   │   ├── jniLibs/arm64-v8a/
│   │   │   │   └── libwhistle_engine.so      # Native Whistle inference engine
│   │   │   ├── java/com/example/whistletranscribe/
│   │   │   │   ├── MainActivity.kt           # Splash screen & activity entry
│   │   │   │   ├── data/
│   │   │   │   │   ├── AudioRecorder.kt      # 16kHz PCM WAV recorder
│   │   │   │   │   ├── AudioImporter.kt      # Audio decoder & converter
│   │   │   │   │   ├── WhistleEngine.kt      # Native CLI process manager
│   │   │   │   │   └── DataRepository.kt     # App state & repository
│   │   │   │   ├── theme/
│   │   │   │   │   ├── Color.kt              # Material 3 Glacier design tokens
│   │   │   │   │   ├── ExpressiveEffects.kt  # Spring tactile click modifier
│   │   │   │   │   └── Theme.kt              # Dynamic Material You Theme
│   │   │   │   ├── ui/components/
│   │   │   │   │   ├── FluteLogo.kt          # Reactive Material You logo
│   │   │   │   │   ├── FloatingNavigationBar.kt # Floating nav bar
│   │   │   │   │   └── SplashScreen.kt       # Launch animation
│   │   │   │   └── ui/main/
│   │   │   │       ├── MainScreen.kt         # App scaffolding & top bar
│   │   │   │       ├── MainViewModel.kt      # Reactive state holder
│   │   │   │       ├── TranscribeScreen.kt   # Merged record & import screen
│   │   │   │       ├── TranscriptsScreen.kt  # History tab
│   │   │   │       └── SettingsScreen.kt     # Expressive settings & model hub
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
│   └── build.gradle.kts
└── README.md
```
