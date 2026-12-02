# EmotionDJ 🎵🧠

**EmotionDJ** is an Android application that detects a user's facial expression using on-device machine learning and curates a local music playlist to match their mood. 

Built as a Computer Science portfolio project to demonstrate modern Android architecture, on-device ML integration, and audio lifecycle management.

## 📱 Core Features

*   **On-Device Facial-Cue Analysis:** CameraX and Google ML Kit extract smiling probability and eye-openness attributes. A small, transparent heuristic maps those cues to experimental playlist categories; it does not determine a person's actual emotional state.
*   **Local Cue-Based Playback:** Maps the experimental categories to bundled local audio tracks using `MediaPlayer`.
*   **Audio Focus Management:** Gracefully handles interruptions (pauses when a phone call or YouTube Music starts, resumes when finished).
*   **Playback Controls:** A custom Jetpack Compose UI (`MusicBar`) providing play, pause, skip, and seek functionality.
*   **Manual Spotify Hand-off:** A dedicated button pauses local music and safely hands off to the Spotify app for a specific artist.
*   **Mood History:** Stores the most recent 100 category changes locally using Preferences DataStore.

## 🏗️ Architecture & Tech Stack

*   **Language:** Kotlin
*   **UI:** Jetpack Compose (Material 3)
*   **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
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

The classifier is deliberately presented as a playful expression-to-playlist experiment. Facial expressions are not reliable evidence of a person's internal mood.

## 🚦 Honest Feature Status

In the spirit of engineering transparency, here is the exact status of the project's features:

| Feature | Status | Notes |
| :--- | :--- | :--- |
| Facial-Cue Classification | ✅ Implemented | ML Kit attributes + custom heuristic thresholds; not a measure of actual emotion. |
| Local Music Playback | ✅ Implemented | Full queue, skip, seek, audio focus. |
| Spotify Hand-off | ✅ Implemented | Manual trigger to avoid interrupting local audio. |
| Mood History (DataStore) | ✅ Implemented | Saves and displays the latest 100 category changes locally. |
| Voice Input | 🟡 Partial | RecognizerIntent is wired, but end-to-end UX needs polish. |
| Statistics/Trends | ❌ Planned | History is available, but no trend aggregation or analytics are implemented. |
| Background Service | ❌ Planned | Playback lives in ViewModel; foreground service is next. |

## ⚠️ Disclaimer
EmotionDJ is an **experimental** academic project. Facial expressions are an unreliable proxy for actual emotional state. This application is **not** intended for clinical or psychological assessment. 

## 🚀 How to Build and Run

1. Clone the repository.
2. Ensure you have Android Studio and JDK 17+ installed.
3. Create a `local.properties` file in the root directory with your SDK path: `sdk.dir=/path/to/your/Android/sdk`.
4. Build via terminal: `./gradlew assembleDebug`
5. Install to a connected device/emulator: `./gradlew installDebug`

*(Note: The `res/raw/` folder contains 5-second sine-wave stubs for pipeline testing, not commercial music. Replace them only with audio you have the right to distribute.)*
