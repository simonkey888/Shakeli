# Shakeli

Shakeli is a small native Android application that toggles the phone flashlight by shaking the device.

Primary target device: Samsung Galaxy A22 4G running Android 13.

## Product goals

- Shake once to turn the torch on; shake again to turn it off.
- Optional operation while the screen is off.
- Persistent foreground-service notification while shake monitoring is enabled.
- Adjustable shake sensitivity and cooldown.
- Haptic confirmation and clear error feedback.
- No ads, account, analytics, network access, or unnecessary permissions.
- Reliable behavior when another app is using the camera.

## Technical direction

- Native Android application written in Kotlin.
- Single app module using Jetpack Compose and Material 3.
- `minSdk 26`; `compileSdk` and `targetSdk 36`.
- `CameraManager`/Camera2 torch APIs.
- Accelerometer-based shake detector implemented as a testable pure Kotlin component.
- Foreground service for active monitoring, started explicitly from a visible activity.
- Optional partial wake lock only for screen-off monitoring, with a clear battery warning.
- Local preferences only; no network permission.

## Status

Project specification initialized. Application implementation pending.

See `PROJECT_SPEC.md` and `AGENTS.md` before making code changes.
