<p align="center">
  <img src="app_icon.svg" alt="Home Note icon" width="96" height="96" />
</p>

# Home Note

A lightweight Android checklist app and **Jetpack Glance** home screen widget designed around compact, floating pastel note pills.

## Features

- **Transparent, space-efficient widget**: Active notes float directly over your wallpaper as rounded Material pastel pills with no bulky container or header.
- **One-tap actions from the widget**:
  - **Bottom-right `+` button**: Opens a floating quick-add dialog right over the home screen to create a note and pick its color.
  - **Tap any note**: Opens the floating editor to update the note text, change its pastel color, or delete it.
  - **Circle done button**: Marks a note as done directly from the widget.
- **Completed notes stay in the app**: Completed items are hidden from the widget to keep your home screen clean, and remain accessible in the app's **Completed** section where you can restore or clear them.
- **Predefined Material pastel palette**: Choose from 8 colors per note (`Butter`, `Mint`, `Sky`, `Lavender`, `Peach`, `Rose`, `Sage`, `Cloud`).
- **One-tap widget pinning**: Pin the widget directly from the in-app top bar on Android 8.0+.

## Tech Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **Jetpack Glance** (`androidx.glance:glance-appwidget` & `glance-material3`)
- **Kotlinx Serialization** (`FileNotesStorage` with atomic JSON persistence)
- **Glance AppWidget Unit Testing** + **JUnit** + **Coroutines Test**

## Build & Test

```bash
# Run JVM unit tests and Glance widget tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

> On Windows PowerShell, use `.\gradlew.bat testDebugUnitTest assembleDebug`.

## Project Structure

- `app/src/main/kotlin/com/homenote/app/data/` — `NoteItem`, `NoteColor`, `NotesStorage`, `NotesRepository`
- `app/src/main/kotlin/com/homenote/app/widget/` — `HomeNoteWidget`, `HomeNoteWidgetContent`, `ToggleNoteDoneAction`, `HomeNoteWidgetReceiver`
- `app/src/main/kotlin/com/homenote/app/ui/` — `MainScreen`, `MainScreenViewModel`, `NoteColorPicker`, Material 3 theme
- `app/src/main/kotlin/com/homenote/app/QuickAddNoteActivity.kt` — Translucent floating dialog for quick-add and widget note editing
- `app_icon.svg` — Vector source for the adaptive launcher icon
