# AGENTS RULES & CONVENTIONS: SHAKELI

This document outlines binding rules, coding conventions, and architectural boundaries that any future agent or developer working on the Shakeli codebase must strictly adhere to.

---

## 1. WORKFLOW BOUNDARIES
1. **Understand Before Modifying:** Always read `README.md`, `PROJECT_SPEC.md`, and `AGENTS.md` before making any modifications to the repository.
2. **Incremental Execution:** Do not attempt multi-phase features concurrently. Work strictly on one phase at a time and ensure all tests pass before proposing progress.
3. **Draft Pull Requests:** All ongoing code changes must be submitted as a Draft Pull Request against the `main` branch. No direct merge to `main` without manual human review and explicit authorization.
4. **No History Rewrites:** Do not use `git push --force` or rewrite history of public or shared remote branches.

---

## 2. ARCHITECTURAL & CODING STANDARDS
1. **Language:** All new code must be written in Kotlin with clean, modern idioms.
2. **UI System:** Utilize Jetpack Compose and Material 3 for all user interface layouts. Use edge-to-edge layouts (`enableEdgeToEdge()`) respecting system bars, insets, and safe padding.
3. **Strict Privacy Boundaries:**
   - **NO INTERNET:** Do not add `android.permission.INTERNET` under any circumstances.
   - **NO CAMERA PERMISSION:** Flashlight control must use `CameraManager.setTorchMode` directly without declaring or requesting `android.permission.CAMERA`.
   - **NO ANALYTICS:** Do not introduce telemetry, crash analytics, user accounts, or any remote tracking libraries.
4. **Testability:** Keep sensor processing logic completely decoupled from Android frameworks inside standard pure Kotlin classes (`ShakeDetector`). This ensures that the shake engine can be thoroughly tested via deterministic local JUnit tests.
5. **No Secrets in Git:** Never commit keystores, passwords, API keys, or build artifacts to the Git history. Use encrypted secrets for CI environments.

---

## 3. PLATFORM RESTRICTIONS
1. **Foreground Service:** Ensure compliance with Android 14+ rules by using `specialUse` type and declaring the mandatory sub-type property meta-tag.
2. **Battery Metrics:** Never display estimated battery savings or performance percentage claims without empirical physical hardware measurements.
3. **Sensor Management:** Explicitly query `Sensor.isWakeUpSensor()` when selecting sensors for screen-off detection to choose the appropriate hardware path. Use a partial wake lock ONLY when screen-off mode is enabled by the user.

---

## 4. REPORTING AND TRANSPARENCY
1. Always output complete, un-summarized reports of changes made.
2. If tests or lint validations fail, report them honestly. Never hide or ignore compilation warnings or toolchain errors.
