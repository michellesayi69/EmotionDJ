# EmotionDJ 🎵🧠

[![Android CI](https://github.com/michellesayi69/EmotionDJ/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/michellesayi69/EmotionDJ/actions/workflows/android.yml)

**EmotionDJ** is an Android application that analyses facial-expression cues on-device and uses simple, explicit heuristics to select a local music category. It is an expression-to-playlist experiment, not a system that can determine a person's actual mood. 

Built as a Computer Science portfolio project to demonstrate modern Android architecture, on-device ML integration, and audio lifecycle management.

## 📱 Core Features

*   **On-Device Facial-Cue Analysis:** CameraX and Google ML Kit extract smiling probability and eye-openness attributes. A small, transparent heuristic maps those cues to experimental playlist categories; it does not determine a person's actual emotional state.
*   **Local Cue-Based Playback:** Maps the experimental categories to bundled local audio tracks using `MediaPlayer`.
*   **Audio Focus Management:** Gracefully handles interruptions (pauses when a phone call or YouTube Music starts, resumes when finished).
*   **Playback Controls:** A custom Jetpack Compose UI (`MusicBar`) providing play, pause, skip, and seek functionality.
*   **Manual Spotify Hand-off:** A dedicated button pauses local music and safely hands off to the Spotify app for a specific artist.
*   **Category History:** Stores the most recent 100 category changes locally using Preferences DataStore.

## 🏗️ Architecture & Tech Stack

*   **Language:** Kotlin
*   **UI:** Jetpack Compose (Material 3)
*   **Architecture:** MVVM (Model-View-ViewModel) with dedicated playback, history, and preference managers
*   **Machine Learning:** Google ML Kit (Face Detection)
*   **Async Programming:** Kotlin Coroutines & StateFlow
*   **Local Storage:** Preferences DataStore (Gson-serialized, bounded local history)
*   **Audio:** Android `MediaPlayer` API, `AudioManager` (Audio Focus)
*   **Camera:** CameraX

### How the Playback Pipeline Works
1. `CameraHelper` binds CameraX and passes frames to the on-device ML Kit face detector.
2. `MoodCueClassifier` applies explicit thresholds to smile and eye-openness cues and returns an experimental category plus a heuristic score (not a probability).
3. `MainViewModel` receives category changes, updates the UI, records them in Preferences DataStore, and selects local audio.
4. `MusicPlayer` requests audio focus, loads the matching queue from `MoodCatalog`, and manages playback controls.

The classifier is deliberately presented as a playful expression-to-playlist experiment. Facial expressions are not reliable evidence of a person's internal mood. The displayed cue score is a heuristic value, not a calibrated probability.

## 🚦 Honest Feature Status

In the spirit of engineering transparency, here is the exact status of the project's features:

| Feature | Status | Notes |
| :--- | :--- | :--- |
| Facial-Cue Classification | ✅ Implemented | ML Kit attributes + custom heuristic thresholds; not a measure of actual emotion. |
| Local Music Playback | ✅ Implemented | Full queue, skip, seek, audio focus. |
| Spotify Hand-off | ✅ Implemented | Manual trigger to avoid interrupting local audio. |
| Category History (DataStore) | ✅ Implemented | Saves and displays the latest 100 category changes locally. |
| Voice Artist Entry | ✅ Implemented | Uses Android speech recognition when available; if no service is installed, the app explains this and manual artist entry remains available. |
| Statistics/Trends | ❌ Planned | History is available, but no trend aggregation or analytics are implemented. |
| Background Service | ❌ Planned | Playback lives in ViewModel; foreground service is next. |

## 🔒 Privacy notes

- Camera frames are analysed locally by the bundled ML Kit face detector.
  The application code does not save face images or transmit camera frames.
- The app stores experimental categories, timestamps, category labels,
  saved artist preferences, and the theme setting in app-private Preferences
  DataStore. No application backend or cloud-sync service is used.
- Category history and saved artist preferences are excluded from Android cloud
  Auto Backup. DataStore preferences may be included in a direct
  device-to-device migration.
- Voice artist entry launches Android's speech-recognition service. Any
  audio processing or retention is governed by that installed service and
  its own privacy settings.

## ⚠️ Disclaimer
EmotionDJ is an **experimental** academic project. Facial expressions are an unreliable proxy for actual emotional state. This application is **not** intended for clinical or psychological assessment. 

## 🧪 Automated Verification

GitHub Actions runs the JVM unit tests and assembles the debug APK using
JDK 17, Android SDK 34, and Gradle 9.5. The expression-cue classifier has
10 focused unit tests cover each category, default and non-finite inputs,
strict threshold boundaries, out-of-range values, and score bounds. Both the
unit tests and debug APK build passed in
[main-branch workflow run](https://github.com/michellesayi69/EmotionDJ/actions/runs/47029640702).

Run the same checks locally with:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The CI build verifies compilation and unit-test behavior; it does not
replace a camera, audio-focus, or device playback test on a physical
Android device.

## Project contribution

EmotionDJ was developed as an **individual project**. Its implementation
brings together the Android interface, CameraX capture, ML Kit facial
attributes, an experimental rule-based expression-category classifier,
local audio playback and controls, audio-focus handling, DataStore
preferences/history, and a manual Spotify search hand-off.

The category mapping uses custom thresholds over smile and eye-openness
attributes. It is not a trained emotion-recognition model and does not
measure a person's actual emotional state.

## 🚀 How to Build and Run

1. Clone the repository.
2. Ensure you have Android Studio and JDK 17+ installed.
3. Create a `local.properties` file in the root directory with your SDK path: `sdk.dir=/path/to/your/Android/sdk`.
4. Run unit tests: `./gradlew testDebugUnitTest`.
5. Build via terminal: `./gradlew assembleDebug`.
6. Install to a connected device/emulator: `./gradlew installDebug`.

*(Note: The `res/raw/` folder contains 5-second sine-wave stubs for pipeline testing, not commercial music. Replace them only with audio you have the right to distribute.)*
