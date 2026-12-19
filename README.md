# Notes

[![Release](https://github.com/xeronith/notes/actions/workflows/release.yml/badge.svg)](https://github.com/xeronith/notes/actions/workflows/release.yml)
![Platform](https://img.shields.io/badge/platform-Android%2024%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

A calm, local-first notes app for Android. Write in a distraction-free editor, keep thoughts
together with color-coded and shape-coded tags, and shape your home screen with pins, favorites,
and archives. Everything is stored on-device in a Room database — no account, no network.

## Screenshots

<p align="center">
  <img src="screenshots/1.png" alt="Home screen with pinned and recent notes, filters, and tags" width="23%" />
  <img src="screenshots/2.png" alt="Note editor with colour palette and tags" width="23%" />
  <img src="screenshots/3.png" alt="Tag picker sheet for assigning tags to a note" width="23%" />
  <img src="screenshots/4.png" alt="Creating a new tag with colour and shape" width="23%" />
</p>

## Features

- **Autosaving editor** — debounced writes while you type, flushed on background, and blank notes
  are cleaned up automatically when you leave them untouched.
- **Organize your way** — pin, favorite, archive, trash, restore, and permanently delete notes.
- **Tags that feel personal** — nine soft accent colors, six hand-drawn shapes, and inline tag
  management from both the home screen and the editor.
- **Instant search & filtering** — full-text search across titles, content, and tags, combined with
  All / Pinned / Favorites / Archived / Trash views and tag filters.
- **Share anywhere** — send a note as plain text through the Android share sheet.
- **Editorial design system** — Instrument Serif and Manrope typography, warm light and deep dark
  themes, pastel note washes, and expressive Compose animations throughout.

## Download

Grab the latest signed APK from the [Releases](https://github.com/xeronith/notes/releases/latest)
page. Requires Android 7.0 (API 24) or newer.

## Tech stack

- **Language:** Kotlin 2.2
- **UI:** Jetpack Compose (BOM 2026.02.01) + Material 3
- **State:** AndroidX Lifecycle, `ViewModel`, Kotlin `StateFlow`
- **Persistence:** Room 2.8 + KSP
- **Build:** Gradle 9.6, AGP 9.5.3 (built-in Kotlin), JDK 25 toolchain
- **SDK:** compile/target SDK 37, min SDK 24

The app is a single-activity Compose application with state-driven navigation (`Screen.Home` /
`Screen.Editor`), a single `NotesViewModel` as the source of truth, and no navigation or DI
frameworks.

## Getting started

### Prerequisites

- JDK 25 (the Gradle daemon toolchain is pinned in `gradle/gradle-daemon-jvm.properties`)
- Android SDK with platform 37 (via Android Studio, or set `ANDROID_HOME` / `local.properties`)

### Common commands

```bash
# Debug APK → app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleDebug

# JVM unit tests
./gradlew :app:testDebugUnitTest

# A single test class or method
./gradlew :app:testDebugUnitTest --tests "com.xeronith.notes.NotesLogicTest"
./gradlew :app:testDebugUnitTest --tests "com.xeronith.notes.NotesLogicTest.all_excludesArchivedAndTrashed"

# Signed and R8-optimized release APK → app/build/outputs/apk/release/app-release.apk
./gradlew :app:assembleRelease
```

### Release signing

Release builds read signing details from `keystore.properties` in the repository root:

```properties
storeFile=keystore/notes-release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

`keystore.properties` and the `keystore/` directory are gitignored and must never be committed.
If they are absent, debug builds and tests still work and release builds are left unsigned.

## Continuous delivery

[`.github/workflows/release.yml`](.github/workflows/release.yml) runs on every `v*` tag. It runs
the unit tests, builds the signed, R8-optimized release APK, and attaches it to a GitHub Release
as `notes-<tag>.apk`.

Configure these repository secrets before pushing a tag:

| Secret | Description |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded contents of the release keystore (e.g. `base64 < keystore/notes-release.jks \| tr -d '\n'`) |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password (`storePassword`) |
| `ANDROID_KEY_ALIAS` | Signing key alias (`keyAlias`) |
| `ANDROID_KEY_PASSWORD` | Signing key password (`keyPassword`) |

To publish a release, bump `versionCode` and `versionName` in
[`app/build.gradle.kts`](app/build.gradle.kts), then tag and push:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Project structure

```
app/src/main/java/com/xeronith/notes/
├── MainActivity.kt              # Single activity entry point
├── data/                        # Room entities, DAO, database, repository, seed data
├── ui/
│   ├── NotesApp.kt              # Screen switching and transitions
│   ├── NotesViewModel.kt        # App state, autosave, tag/filter logic
│   ├── components/              # Reusable UI: note cards, tag visuals, dialogs, sheets…
│   ├── screens/                 # HomeScreen and EditorScreen
│   ├── theme/                   # Palette, typography, colors, Material 3 theme
│   └── util/                    # Date/reading formatters and note sharing
└── res/                         # Fonts, launcher icons, themes, backup rules
```

## Development notes

- Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/)
  (`feat(ui): …`, `fix(editor): …`, `test: …`, `build: …`).
- Unit tests in `app/src/test/` are plain JUnit 4 and cover pure logic; instrumented tests in
  `app/src/androidTest/` require a device or emulator.
- Room currently uses destructive migrations (`fallbackToDestructiveMigration`) with schema export
  disabled — bump the database version when changing entities.
