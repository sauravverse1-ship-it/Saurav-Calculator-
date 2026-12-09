<div align="center">
  <img src="assets/aether-icon.png" width="160" alt="Aether Calculator icon">
  <h1>Aether</h1>
  <p><strong>An open-source, anime-inspired Android scientific calculator with synthesized DSP audio, spring-physics haptics, Sakuga VFX, and six precision calculation modes.</strong></p>

  <p>
    <a href="https://github.com/sauravverse1-ship-it/Saurav-Calculator-/releases">
      <img src="https://img.shields.io/github/v/release/sauravverse1-ship-it/Saurav-Calculator-?include_prereleases&display_name=tag&style=for-the-badge&logo=android&logoColor=white&color=7C3AED" alt="Latest Aether APK release">
    </a>
    <a href="https://github.com/sauravverse1-ship-it/Saurav-Calculator-/releases">
      <img src="https://img.shields.io/github/downloads/sauravverse1-ship-it/Saurav-Calculator-/total?label=Downloads&style=for-the-badge&logo=github&logoColor=white" alt="Total release downloads">
    </a>
    <a href="https://github.com/sauravverse1-ship-it/Saurav-Calculator-/actions/workflows/build-apk.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/sauravverse1-ship-it/Saurav-Calculator-/build-apk.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI%20Build" alt="GitHub Actions Build Status">
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=black" alt="Android API 24+">
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
    <img src="https://img.shields.io/badge/Privacy-100%25%20Offline-00E5FF?style=for-the-badge&logo=shield&logoColor=black" alt="100% Offline and Private">
  </p>
</div>

**Aether** is an open-source Android calculator built by **Saurav Verse** with Kotlin and Jetpack Compose. It combines a pure Kotlin `BigDecimal` recursive-descent math engine with a 60 FPS generative anime canvas, non-blocking Sakuga action overlays, on-device 44.1 kHz PCM sound synthesis, and a real-time Customization Studio.

---

## Previews

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="screenshots/preview-zero-return.jpg" alt="Aether Zero Return theme with combo counter and live result" width="100%" />
        <br />
        <sub><strong>Zero Return</strong> · Live Combo &amp; Inspect Pill</sub>
      </td>
      <td align="center" width="33%">
        <img src="screenshots/preview-solar-poster.jpg" alt="Aether Solar Poster editorial light theme" width="100%" />
        <br />
        <sub><strong>Solar Poster</strong> · Editorial Light Theme</sub>
      </td>
      <td align="center" width="33%">
        <img src="screenshots/preview-crimson-ripcord.jpg" alt="Aether Crimson Ripcord manga speed-lines theme" width="100%" />
        <br />
        <sub><strong>Crimson Ripcord</strong> · Manga Speed-Lines</sub>
      </td>
    </tr>
  </table>
</div>

---

## Download APK

**[View Aether Releases & Download Latest APK](https://github.com/sauravverse1-ship-it/Saurav-Calculator-/releases)**

1. Open the [Releases](https://github.com/sauravverse1-ship-it/Saurav-Calculator-/releases) page and select the latest version.
2. Download the `.apk` file from the **Assets** section (built automatically via GitHub Actions).
3. Install on Android 7.0 (API 24) or higher. Android may ask you to allow APK installation from your browser or file manager.

---

## Feature Report

### 1. Six Precision Calculation Modes
Switch seamlessly from the top mode pill or quick-access floating toolbar:

| Mode | Capabilities |
| --- | --- |
| **Standard** | Live expression evaluation, smart `()` balancing, sign toggle (`+/-`), percentage arithmetic (`200 + 10% = 220`), swipe-left to backspace, and long-press result to copy. |
| **Scientific** | `sin`, `cos`, `tan`, inverse trig (`sin⁻¹`, `cos⁻¹`, `tan⁻¹`), hyperbolic (`sinh`, `cosh`, `tanh`), `log`, `ln`, `exp`, `√`, `∛`, `x²`, `x³`, `x^y`, `x⁻¹`, `n!` (up to `170!`), `mod`, constants `π` & `e`, and `DEG`/`RAD` toggle. |
| **Programmer** | Live multi-base readout (`HEX`, `DEC`, `OCT`, `BIN`), selectable word sizes (`64-bit QWORD`, `32-bit DWORD`, `16-bit WORD`, `8-bit BYTE`), bitwise operators (`AND`, `OR`, `XOR`, `NOT`, `<<`, `>>`), and interactive bit-grid toggling. |
| **Percentage** | Four dedicated utilities: `X% of Y`, `X is ?% of Y`, `% Change`, and `Adjust by %` (`+`/`−` delta). |
| **Unit Convert** | Eight conversion categories: **Length**, **Mass**, **Temperature** (`°C` / `°F` / `K`), **Area**, **Volume**, **Speed**, **Data** (`B` to `TB`), and **Time**. |
| **Date & Time** | API 24-safe calendar date difference (years, months, days, total days, weeks, hours, minutes) and date shifting (add/subtract years, months, weeks, days). |

### 2. Pure Kotlin Math Engine & Number Formatting
- **Zero-Eval Recursive-Descent Parser (`MathEngine`)**: Evaluates expressions with `BigDecimal` (`MathContext(34, RoundingMode.HALF_UP)`) for exact decimal arithmetic (e.g., `0.1 + 0.2 = 0.3`) and floating-point noise sanitization for transcendental functions.
- **Smart Input Handling**: Supports implicit multiplication (`2(3+4)`, `(2+3)(1+4)`), auto-closing trailing parentheses, and smart deletion of full function tokens (`sin(`, `sqrt(`).
- **Inspection & Formatting (`NumberFormatter`)**: Tap **Inspect** (`Calculation Details`) for plain numeric output, scientific notation (`× 10^n`), and continued-fraction approximations (`toFractionString`). Customize digit grouping (`Comma`, `Space`, `Compact`), fixed decimal precision (`Auto` or `0–10`), and forced scientific notation.

### 3. Anime Aesthetic Engine & Sakuga VFX
- **16 Curated Themes (`CalcThemeId`)**:
  - **4 Flagship Anime Editions**: *Shadow Monarch*, *Hinokami & Water*, *Crimson Ripcord*, and *Zero Return*.
  - **12 Studio & Atmosphere Themes**: *Obsidian Pulse*, *Sakura Dusk*, *Neo-Tokyo 2099*, *Shonen Flame*, *Starlit Comet*, *Mecha Unit-01*, *Moonlit Spirit*, *Solar Poster*, *Titanium Frost*, *Emerald Synth*, *Cobalt Horizon*, and *Rose Obsidian*.
- **14 Accent Overrides**: Override any theme's glow with *System Cyan*, *Hinokami Gold*, *Ripcord Red*, *Miasma Violet*, *Solar Amber*, *Electric Cyan*, *Crimson Pulse*, *Emerald Mint*, *Cobalt Violet*, *Rose Coral*, *Sakura Pink*, *Mecha Lime*, *Comet Gold*, or *Theme Default*.
- **60 FPS Ambient Canvas (`AmbientCalculatorBackground`)**: Renders theme-specific layered generative artwork (shadow plumes, ukiyo-e ribbons, manga speed-lines, temporal rings, sakura drift, comet trails, cyber rain, and ki embers) energized dynamically by rapid-tap `COMBO` streaks (up to `99×`).
- **Sakuga Action Overlay (`AnimeActionOverlay`)**: Non-blocking full-screen VFX for `=` Ultimates (with optional 2-frame impact flash & hitstop), diagonal Clear sweep wipes, Error chromatic glitch slices, and Theme-switch transformation waves.

### 4. Customization Studio, Typography & Motion
- **Live Interactive Studio (`CustomizationStudioOverlay`)**: Preview changes on an interactive mini calculator stage in real time.
- **4 Button Geometries**: `Borderless Editorial` (default), `Squircle`, `Pill`, and `Soft Pad`.
- **4 Display Fonts**: `Poster Condensed` (Bebas Neue), `Space Grotesk`, `JetBrains Mono`, and `Outfit Soft`.
- **4 Spring-Physics Tiers (`SpringAnimationController`)**: `Subtle`, `Fluid`, `Cinematic`, and `Sakuga` (`ANIME_OVERDRIVE`) with coupled `Animatable` scale, X/Y squash-and-stretch, physical Y-axis keycap travel, and tap burst rings.

### 5. Real-Time DSP Audio & Haptics
- **On-Device Sound Synthesis (`SoundManager`)**: Synthesizes 16-bit 44.1 kHz mono RIFF/WAV PCM waveforms in code and preloads them into `SoundPool` with pitch-scaled digit taps and anti-overlap throttling.
- **5 Sound Profiles**: `Anime FX` (katana transients & RPG chords), `Futuristic`, `Mechanical` (keyswitch click + bass thock), `Soft`, and `Minimal` — with independent volume and category toggles (`Digits`, `Operators`, `UI`, `Alerts`).
- **Adaptive Haptics (`HapticEngine`)**: Multi-waveform vibration feedback via `VibratorManager` (Android 12+) / `Vibrator` across `Subtle`, `Crisp`, and `Strong` intensities.

### 6. Productivity, Persistence & Hardware Keyboard
- **Calculation History (`CalculationHistoryDb`)**: Local Room database storing up to 200 calculations with live search, tap-to-reuse expression/result, copy, and individual or bulk delete.
- **Memory Vault**: Primary `M` register (`MC`, `MR`, `M+`, `M−`, `MS`) plus unlimited persistent named memory slots stored in Jetpack DataStore.
- **14 Floating & Bottom-Sheet Overlays**: Settings Control Center, History Sheet, Scientific Drawer, Theme Panel, Sound Panel, Haptic Panel, Formatting Panel, Memory Vault, Keyboard Shortcuts, Calculation Details, Quick-Access Toolbar, Confirmation Toasts, Customization Studio, and Interactive Gesture Help.
- **Hardware Keyboard Support**: Full physical/Bluetooth keyboard mapping for digits, numpad, operators, `Shift+5/6/8/9`, `Enter`/`=`, `Backspace`, `Esc`/`C`, `Ctrl+C`, and `Ctrl+V`.

---

## Privacy & Security

Aether is built to be **100% offline, local-first, and privacy-respecting**:

- **Minimal Permissions**: `AndroidManifest.xml` declares only `android.permission.VIBRATE` for haptic feedback — **no `INTERNET`, location, camera, microphone, or storage permissions**.
- **Zero Telemetry or Tracking**: No analytics SDKs, crash uploaders, ads, or network calls exist in the app runtime.
- **On-Device Storage Only**: Calculation history (`aether_calc.db`), user preferences, and memory slots (`aether_calc_prefs`) remain strictly inside your app's private Android storage.
- **No Embedded Secrets**: Build configuration contains no hardcoded API keys, credentials, or keystores.

---

## Project Architecture

```text
Saurav-Calculator-/
├── .github/workflows/build-apk.yml          # CI workflow building APKs & tagged GitHub releases
├── screenshots/                             # App preview screenshots
├── assets/                                  # App icon & visual assets
└── app/src/main/java/com/example/
    ├── MainActivity.kt                      # Edge-to-edge host, keyboard shortcuts, mode stage & overlay orchestration
    ├── audio/
    │   ├── SoundManager.kt                  # 16-bit 44.1 kHz PCM DSP synthesizer + SoundPool playback engine
    │   └── HapticEngine.kt                  # API-adaptive VibrationEffect waveforms
    ├── data/
    │   ├── PreferencesModel.kt              # Themes, accents, shapes, fonts, audio, haptic & mode enums
    │   └── local/
    │       ├── CalculationHistoryDb.kt      # Room entity, DAO & database (aether_calc.db)
    │       └── PreferencesRepository.kt     # Jetpack DataStore persistence & named memory slots
    ├── domain/math/
    │   ├── MathEngine.kt                    # Recursive-descent BigDecimal evaluator & NumberFormatter
    │   └── ExtraCalculators.kt              # Programmer, Percentage, Unit Converter & Date/Time engines
    └── ui/
        ├── CalculatorViewModel.kt           # Unidirectional UI state, combo tracker, memory & history actions
        ├── animation/
        │   └── SpringAnimationController.kt # Coupled spring-physics & Sakuga squash-and-stretch controller
        ├── components/
        │   ├── AmbientCanvas.kt             # 60 FPS theme-reactive atmospheric canvas
        │   ├── AnimeActionOverlay.kt        # Full-screen Sakuga VFX overlay (Ultimates, wipes, glitches)
        │   ├── AnimatedDisplay.kt           # Hitstop reveal display, swipe-backspace & combo/inspect pills
        │   ├── CalculatorKeypads.kt         # Standard & Scientific keypads + utility instrument strip
        │   ├── TactileKeyButton.kt          # Shape-aware tactile keycap & burst renderer
        │   └── TopBarAndFloatingChrome.kt   # Top bar, mode switcher pill, floating toolbar & toasts
        ├── modes/
        │   └── ExtraModesScreens.kt         # Programmer, Percentage, Unit Converter & Date/Time views
        ├── overlays/
        │   ├── OverlayShell.kt              # Glass bottom sheets, Settings, History & Developer section
        │   ├── ControlPanelsOverlays.kt     # Theme, Sound, Haptic & Number Formatting panels
        │   ├── CustomizationStudioScreen.kt # Full-screen live interactive Customization Studio
        │   └── UtilityOverlays.kt           # Memory Vault, Calculation Details, Shortcuts & Help overlays
        └── theme/
            ├── AetherTheme.kt               # Theme composition locals & accent resolution
            ├── AnimePalettes.kt             # 16 curated palette definitions
            └── Type.kt                      # Bebas Neue, Space Grotesk, JetBrains Mono & Outfit typography
```

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Language & UI** | Kotlin `2.4.21`, Jetpack Compose (BOM `2024.09.00`), Material 3 |
| **Build System** | Android Gradle Plugin `9.1.1`, Gradle `9.3.1`, KSP `2.3.14` |
| **SDK Targets** | `minSdk 24` (Android 7.0) · `targetSdk 36` · `compileSdk 36.1` |
| **Persistence** | Room `2.7.0` (History) · Jetpack DataStore Preferences `1.1.7` (Settings & Memory) |
| **Audio & Motion** | Custom PCM WAV Synthesizer + Android `SoundPool` · Compose `Animatable` Spring Physics |
| **Testing** | JUnit 4, Kotlin Coroutines Test, Robolectric (`MathEngineTest`, `SoundSynthesizerTest`) |

---

## Build Locally

### Prerequisites
- **JDK 21** (Temurin or equivalent)
- **Android SDK 36** (`compileSdk 36.1`, Build Tools)
- **Gradle 9.3.1** (or Android Studio)

### Clone & Build

```bash
git clone https://github.com/sauravverse1-ship-it/Saurav-Calculator-.git
cd Saurav-Calculator-
```

Build the debug APK:

```bash
./gradlew assembleDebug
```

Run core unit tests (`MathEngineTest` and `SoundSynthesizerTest`):

```bash
./gradlew testDebugUnitTest --tests "com.example.MathEngineTest" --tests "com.example.SoundSynthesizerTest"
```

The generated APK is output to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Developer & Contributing

Created and maintained by **Saurav Verse**.

- **GitHub**: [@sauravverse1-ship-it](https://github.com/sauravverse1-ship-it)
- **Instagram**: [@saurav_kumar_009](https://www.instagram.com/saurav_kumar_009/)
- **Email**: `sauravverse1@gmail.com`

Contributions, bug reports, and feature ideas are welcome! Feel free to open an [issue](https://github.com/sauravverse1-ship-it/Saurav-Calculator-/issues) or submit a pull request.
