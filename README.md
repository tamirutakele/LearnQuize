# LearnQuize — Android Learning and Quiz App

LearnQuize is an Android Studio project for a learning and quiz application.

## Overview
This repository contains an Android Gradle project. It is intended to provide a mobile learning experience with quiz-related functionality. Review the app screens and source code for the exact features currently implemented.

## Technologies
- Kotlin / Android (confirm individual source files for the exact language used)
- Android Studio
- Gradle Kotlin DSL (`.gradle.kts`)
- Android SDK

## Project structure
- `app/` — Android application module
- `gradle/` — Gradle wrapper configuration
- `build.gradle.kts` — root build configuration
- `settings.gradle.kts` — project/module settings
- `gradle.properties` — Gradle properties
- `gradlew`, `gradlew.bat` — Gradle wrapper scripts

## Requirements
- Android Studio
- A compatible JDK supported by the project's Gradle version
- Android SDK and an emulator or Android device

## Open and run
1. Clone the repository:
   ```bash
   git clone https://github.com/tamirutakele/LearnQuize.git
   ```
2. Open Android Studio.
3. Select **Open** and choose the cloned `LearnQuize` folder.
4. Allow Gradle sync to finish.
5. Connect an Android device with USB debugging enabled or start an emulator.
6. Select the app run configuration and click **Run**.

You can also build from a terminal in the project directory:
```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

## Development notes
- Keep Android package names, manifest declarations, and resource IDs consistent.
- Do not commit signing keys, passwords, or other private credentials.
- Check Android Studio's first Build error if a build fails.

## Author
**Tamiru Takele**

- GitHub: https://github.com/tamirutakele
