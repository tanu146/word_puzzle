# Word Puzzle Game - Android Developer Assessment - BlackLight Games

A highly polished, Wordscapes-style word puzzle game built with modern Android development practices.

## Features
- **Circular Letter Wheel**: Custom-drawn canvas with smooth touch gesture handling.
- **Dynamic Crossword Grid**: Responsive layout that adapts to level data.
- **Persistent Progress**: Saved using Room Database with a star-based reward system.
- **State Management**: Flawless handling of configuration changes and process death using SavedStateHandle.
- **Vibrant UI**: Modern Material 3 design with glassmorphism and animated gradients.

---

## Architectural Choices (MVVM)
The project follows the **MVVM (Model-View-ViewModel)** architecture pattern, ensuring a clean separation of concerns:
- **Model**: Data layer using **Room** for local persistence and a repository pattern for level data.
- **View**: Built entirely with **Jetpack Compose**, utilizing a single-activity architecture for streamlined navigation.
- **ViewModel**: Manages UI state using `StateFlow`. It remains platform-independent and survives configuration changes.

---

## Custom Swipe Logic
The **Letter Wheel** is the core interaction component. It was implemented using a custom **Jetpack Compose Canvas**:
1. **Gesture Detection**: Used `pointerInput` with `detectDragGestures` to capture touch events.
2. **Coordinate Mapping**: On every drag event, the finger's `Offset` is mapped to a polar coordinate system to determine which letter the user is currently hovering over based on a radius threshold.
3. **Visual Feedback**: 
   - A dynamic line is drawn from the last selected letter to the current touch position.
   - Letters scale and change color instantly upon selection to provide satisfying haptic-like visual feedback.
4. **Validation**: Upon `onDragEnd`, the accumulated string is sent to the ViewModel for validation against the level's requirements.

---

## Level Data Structure
Level data is structured to be easily extensible. Currently stored in a structured Data Class:
```kotlin
data class Level(
    val id: Int,
    val wheelLetters: String,
    val gridWords: List<GridWord>
)

data class GridWord(
    val word: String,
    val startRow: Int,
    val startCol: Int,
    val isVertical: Boolean
)
```
- **Grid Positioning**: Each word defines its own starting coordinate and orientation, allowing for complex intersecting layouts.
- **Extensibility**: The system is ready to transition to JSON or a remote API by simply updating the `LevelRepository`.

---

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Database**: Room
- **State**: Flow, ViewModel, SavedStateHandle
- **Build System**: Kotlin DSL (build.gradle.kts)

---

## How to Access the App
The playable APK is included as a binary asset in the **GitHub Releases** section of this repository:
1. Navigate to the [Releases](https://github.com/tanu146/word_puzzle/releases) page.
2. Under the latest release (e.g., `v1.0`), look for the **Assets** section.
3. Download the `app-debug.apk` file.
4. Transfer it to your Android device and install (ensure "Install from Unknown Sources" is enabled).
