# Shakeli

Shakeli is a small native Android application that toggles the phone flashlight by shaking the device.

Primary target device: Samsung Galaxy A22 4G running Android 13.

## Technical Details
- **minSdk:** 26
- **compileSdk:** 36
- **targetSdk:** 36
- **Language:** Kotlin
- **Build System:** Gradle Kotlin DSL
- **UI:** Jetpack Compose & Material 3

## Project Documentation
- Detailed architectural parameters, requirements, and roadmap: [PROJECT_SPEC.md](PROJECT_SPEC.md)
- Engineering standards and guidelines for agents: [AGENTS.md](AGENTS.md)

*Note: The functional implementation of the application is currently pending. The repository is currently in **Phase 0 — Baseline & Scaffolding**.*

## Build and Validation Instructions
To clean the project:
```bash
./gradlew clean
```

To build the scaffolding project locally, execute:
```bash
./gradlew assembleDebug
```

To run the unit tests:
```bash
./gradlew testDebugUnitTest
```

To run the Android Lint code quality check:
```bash
./gradlew lintDebug
```
