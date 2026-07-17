# PROJECT SPECIFICATION: SHAKELI

## 1. PURPOSE & SCOPE
Shakeli is a native Android application designed to toggle the flashlight when a user shakes the device. The application operates strictly offline, guaranteeing:
- **Zero internet permission** (`android.permission.INTERNET` is absent).
- **Zero telemetric/analytical libraries** or user tracking.
- **Zero local storage of sensitive data** (no credentials, telemetry, or system tracking).

---

## 2. TARGET DEVICE CHARACTERISTICS
- **Primary Target Device:** Samsung Galaxy A22 4G
- **Operating System:** Android 13 (API 33)
- **Capa de Personalización:** One UI Core 5.1
- **Hardware Profile:**
  - Accelerometer sensor (`Sensor.TYPE_ACCELEROMETER`).
  - Back camera flash module controlled through `CameraManager`.

---

## 3. FACT-ASSUMPTION DISTINCTION
- **Measured Facts:** None currently available. System-specific metrics (including battery consumption, CPU usage, and sensor drift) will only be recorded once physical instrumentation can be performed on the target device.
- **Future Assumptions:**
  - The Samsung Galaxy A22 4G possesses a standard physical three-axis accelerometer capable of reporting events at regular intervals.
  - The camera flash can be safely controlled via `CameraManager.setTorchMode` without requiring active camera capture sessions.

---

## 4. FUNCTIONAL REQUIREMENTS (V1)
1. **Shake once to toggle:** Shake the device once to turn the flashlight on; shake again to turn it off.
2. **Accidental trigger prevention:** Filter out common physical activities (walking, running, climbing stairs, traveling in a vehicle, or picking up/turning the phone).
3. **Manual Override:** Provide a prominent on-screen manual button to toggle the flashlight.
4. **Monitoring Switch:** Provide an on-screen switch to enable or disable accelerometer monitoring.
5. **Adjustable Sensitivity:** Low, Normal, and High sensitivity levels.
6. **Configurable Cooldown:** Custom sleep intervals between successive shake detections.
7. **Haptic Feedback:** Optional tactile vibration upon positive gesture detection.
8. **Visible State Indicators:** Display monitoring state, flashlight state, and hardware availability/error warnings.
9. **Screen-Off Monitoring:** Support optional sensor monitoring when the screen is turned off.
10. **Persistent Notification:** Display a persistent notification while monitoring is active.
11. **Notification Actions:** Quick actions within the notification to toggle the flashlight or stop monitoring.

---

## 5. ANDROID VERSION CONSTRAINTS (13 TO 16)

### Android 13 (API 33)
- **POST_NOTIFICATIONS Permission:** Must be requested dynamically at runtime. If rejected by the user, the app's UI will flag a warning but will not act as a absolute blocker to starting the foreground service, provided OS policies allow running headless foreground services.

### Android 14 (API 34)
- **Foreground Service Types:** Mandates a specific type for all foreground services. Shakeli will utilize `specialUse`:
  ```xml
  android:foregroundServiceType="specialUse"
  ```
  with permissions:
  ```xml
  <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
  <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
  ```
  And inside the service declaration in the manifest:
  ```xml
  <property
      android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
      android:value="Continuous user-enabled accelerometer monitoring for a shake-to-toggle flashlight gesture" />
  ```

### Android 15 (API 35)
- **FGS Startup Restrictions:** Imposes stricter timeouts on foreground service startup and sensor accessibility. All sensor registrations must be tightly bound to the service's lifetime.

### Android 16 (API 36)
- **Edge-to-Edge Mandatory Rendering:** Apps must support edge-to-edge layouts natively, correctly handling safe system bars and layout insets without redundant or double padding.

---

## 6. SAMSUNG PLATFORM POLICIES (ONE UI CORE 5.1)
- **Process Persistence:** Long-term background process persistence cannot be guaranteed due to Samsung's proprietary battery saving mechanisms (Deep Sleep / App Suspension).
- **Samsung "Never Sleeping Apps" List:** The system API `PowerManager.isIgnoringBatteryOptimizations()` **does NOT detect** if Shakeli has been added to Samsung's proprietary "Never Sleeping Apps" list. Therefore, Shakeli will include an offline guide showing how to manually add the app to this list in Samsung settings.
- **Battery Claims:** No estimated battery consumption percentages or figures will be stated without real-world physical measurements on the target device.

---

## 7. HARDWARE INTEGRATION SPECIFICATIONS

### Flashlight Control (Zero CAMERA Permission)
The flashlight is controlled strictly via:
```kotlin
CameraManager.setTorchMode(cameraId, enabled)
```
Without opening the camera or establishing a capture session. In accordance with Android guidelines, **`android.permission.CAMERA` is NOT required** for standard `setTorchMode` operations, and therefore will not be declared or requested in this application.

### Camera-Unavailable State
The camera-unavailable state is purely callback-driven through `CameraManager.TorchCallback`. When the camera becomes unavailable (e.g. camera is opened by another application), Shakeli must update its state reactively and gracefully. **Periodic retry loops to gain access are strictly prohibited** to prevent high CPU usage, thermal issues, or system collisions.

### Accelerometer and Screen-off Monitoring
- **Wake-up vs Non-wake-up Sensors:** In screen-off mode, the application will query and distinguish between wake-up and non-wake-up sensors via:
  ```kotlin
  Sensor.isWakeUpSensor()
  ```
- **Wakelock Restrictions:** A partial wakelock (`PowerManager.PARTIAL_WAKE_LOCK`) is **strictly forbidden** from being acquired unless the user has explicitly turned ON the optional screen-off detection mode in the settings screen. When this option is off, the accelerometer registration is completely released upon screen-off.
- **Sampling Period:** The initial target rate for the accelerometer registration will be configured using an explicit microsecond period between `20_000` and `40_000` microseconds (e.g., 30,000 microseconds), subject to real-world calibration.

---

## 8. OPEN TECHNICAL DECISIONS
- The optimal acceleration threshold and peak-detection coefficients required to differentiate shake gestures on the Galaxy A22 hardware are left open and will be decided only after Phase 9 empirical calibration.
- The precise duration and haptic waveform pattern for the haptic feedback will be finalized based on physical feel during hardware trials.

---

## 9. IMPLEMENTATION ROADMAP (FASES 0 TO 10)
- **FASE 0 — Baseline y scaffolding:** Setup build system with Gradle Kotlin DSL, Jetpack Compose, Material 3, and core specifications documents.
- **FASE 1 — Control manual de linterna:** Basic UI with direct non-permission `CameraManager` flashlight control.
- **FASE 2 — Detector puro y tests unitarios:** Implement pure Kotlin `ShakeDetector` with high-density tests.
- **FASE 3 — Integración del sensor con la aplicación visible:** Hook up sensor events to the UI activity.
- **FASE 4 — Foreground service:** Implement `specialUse` background service with interactive notifications.
- **FASE 5 — Pantalla apagada y batería:** Implement wake-up sensor routing and partial wake lock.
- **FASE 6 — UI y configuración:** Polish Material 3 styles and local preferences via DataStore.
- **FASE 7 — Hardening y manejo de errores:** Handle camera collisions, exceptions, and hardware state callbacks.
- **FASE 8 — CI y APK debug:** Setup GitHub Actions build environment.
- **FASE 9 — Validación física en Samsung Galaxy A22:** Empirical matrix testing and sensor calibration.
- **FASE 10 — Release firmada:** Keystore configuration and release artifacts publication.

---

## 10. GATES DE ACEPTACIÓN

### Phase 0 Gate (Scaffolding Validation)
The Phase 0 scaffolding is declared complete and ready only when:
- The project successfully compiles using the specified toolchain (AGP 8.13.2, Gradle 8.13, Kotlin 2.3.21) from a completely clean checkout.
- `./gradlew assembleDebug` passes without errors.
- `./gradlew testDebugUnitTest` runs and passes unit tests.
- `./gradlew lintDebug` runs and finishes with zero blocking errors.
- `git diff --check` passes with no whitespace issues.
- `android.permission.INTERNET` and `android.permission.CAMERA` are completely absent from the manifest.
- All functional background services, receivers, and shake detection engines are entirely absent.
- `PROJECT_SPEC.md` and `AGENTS.md` are completely drafted with real specifications.
- Exactly one corrective commit is created on top of the original scaffold commit.
