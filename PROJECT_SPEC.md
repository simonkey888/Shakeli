# PROJECT SPECIFICATION: SHAKELI

## 1. PURPOSE & SCOPE
Shakeli is a small, stable, highly efficient, and private native Android application that toggles the phone flashlight when a user shakes the device. The application operates strictly offline, ensuring zero telemetric transmission, zero analytical tracking, zero ads, and zero remote communication of any form.

---

## 2. TARGET DEVICE CHARACTERISTICS
- **Primary Target Device:** Samsung Galaxy A22 4G
- **Operating System:** Android 13 (API 33)
- **Layer System:** One UI Core 5.1
- **Hardware Integration:**
  - Accelerometer sensor (`Sensor.TYPE_ACCELEROMETER`)
  - Back camera flash controlled through the `CameraManager` API.

---

## 3. FUNCTIONAL REQUIREMENTS (V1)
1. **Shake to Toggle:** Shake the device once to turn the flashlight on; shake it again to turn it off.
2. **Accidental Prevention:** Filter out common physical activities (walking, climbing stairs, running, riding public transport, picking up/turning the phone) from triggering the gesture.
3. **Manual Override:** Provide a prominent on-screen manual button to toggle the flashlight directly.
4. **Monitoring Switch:** Provide an on-screen switch to enable or disable accelerometer monitoring.
5. **Adjustable Sensitivity:** Low, Normal, and High sensitivity levels.
6. **Configurable Cooldown:** Debounce interval to prevent accidental rapid toggles.
7. **Haptic Feedback:** Optional brief haptic vibration upon gesture detection.
8. **Visible State Indicators:** Display monitoring state (Active/Inactive), flashlight state (On/Off), and error/availability conditions (Camera in use, No flash hardware).
9. **Screen-Off Monitoring:** Support optional sensor monitoring when the screen is turned off.
10. **Persistent Notification:** Display a persistent notification while monitoring is active.
11. **Notification Actions:** Quick actions within the notification to toggle the flashlight or stop monitoring immediately.
12. **Privacy First:** No internet access, no accounts, no analytics, no unnecessary permissions.
13. **Local Persistence:** Securely save configurations locally across app restarts.

---

## 4. ARCHITECTURE & REVENUE PREVENTIONS
Shakeli uses the **MVVM (Model-View-ViewModel)** design pattern coupled with a **Foreground Service** to handle background tasks cleanly.

### Pure Kotlin Detector (`ShakeDetector`)
To ensure high testability, the shake-detection logic is encapsulated in a pure Kotlin class (`ShakeDetector`) entirely decoupled from Android SDK frameworks (such as `Context`, `SensorEventListener`, or OS schedulers). It processes timestamped coordinate streams and produces deterministic callback events, allowing 100% test coverage locally on a JVM.

---

## 5. HARDWARE & PERMISSION SPECIFICATION

### Flashlight Control (Zero CAMERA Permission)
The flashlight will be controlled exclusively using:
```kotlin
CameraManager.setTorchMode(targetCameraId, enabled)
```
Without opening the camera or establishing a capture session. In accordance with modern Android guidelines, **`android.permission.CAMERA` is NOT required** for standard `setTorchMode` operations, and therefore will not be declared or requested.

### Foreground Service `specialUse` (Android 14+)
To comply with the strict foreground service rules of Android 14 and beyond, Shakeli declares the foreground service as type `specialUse`:
```xml
<service
    android:name=".service.ShakeService"
    android:foregroundServiceType="specialUse" />
```
The manifest declares:
```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
```
Inside the `<service>` declaration, the custom subtype property is embedded for OS transparency:
```xml
<property
    android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
    android:value="Continuous user-enabled accelerometer monitoring for a shake-to-toggle flashlight gesture" />
```

### Permission Matrix & Failures
- **`android.permission.POST_NOTIFICATIONS`**: Recommended for displaying the status bar notification on Android 13+. If rejected by the user, the application's UI will flag a warning but will not prevent launching the foreground service itself, provided OS policies allow running headless foreground services.
- **`android.permission.WAKE_LOCK`**: Mandatory only for screen-off monitoring to keep the CPU awake.
- **`android.permission.VIBRATE`**: Standard normal permission for tactile feedback.

---

## 6. SENSOR OPERATIONAL SPECIFICATION

### Wake-up vs Non-wake-up Sensors
- Under the screen-off monitoring mode, the application will query and distinguish between wake-up and non-wake-up sensors utilizing:
```kotlin
Sensor.isWakeUpSensor()
```
- A partial wake-lock (`PowerManager.PARTIAL_WAKE_LOCK`) is **strictly forbidden** from being acquired unless the user has explicitly turned ON the optional screen-off detection mode in the settings screen. When the mode is inactive, the accelerometer registration is completely released upon screen-off to maximize battery health.

### Initial Accelerometer Rate
The future registration rate for the accelerometer will be set using an explicit microsecond delay parameter between `20_000` and `40_000` microseconds:
```kotlin
sensorManager.registerListener(listener, accelerometer, 30_000) // 30ms period
```
This rate is subject to fine-tuning during physical calibration on the Galaxy A22.

---

## 7. ANDROID & SAMSUNG PLATFORM RESTRICTIONS

### Samsung One UI Core 5.1 Suspending Rules
- Samsung devices utilize automated background-killer policies (Deep Sleep / Suspend). The API:
```kotlin
PowerManager.isIgnoringBatteryOptimizations()
```
**Does NOT detect** if an app has been placed on Samsung's proprietary "Never Sleeping Apps" list.
- Therefore, the application UI will present an inline educational tutorial guiding the user to manually configure Shakeli under "Never Sleeping Apps" in Samsung's device settings.

### Battery Consumption Policy
To maintain rigorous scientific and engineering standards, **no estimated battery consumption figures or battery percentage drain claims** are to be stated in the UI, documentation, or code comments without real-world hardware instrumentation and empirical measurements.

---

## 8. IMPLEMENTATION ROADMAP (FASES 0 TO 10)
- **FASE 0 — Baseline y scaffolding:** Setup build system, create project skeleton, establish specifications, and write scaffolding unit tests.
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

## 9. GATES DE ACEPTACIÓN
1. **Compilation Gate:** Zero compilation warnings, targeting API 36 with Gradle Kotlin DSL.
2. **Quality Gate:** 100% local unit tests passed, Android Lint clean of blocker-level errors.
3. **Offline Integrity:** Total absence of `INTERNET` permission in `AndroidManifest.xml`.
