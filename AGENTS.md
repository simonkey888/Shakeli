# AGENTS RULES & CONVENTIONS: SHAKELI

This document outlines binding rules, coding conventions, and architectural boundaries that any future agent or developer working on the Shakeli codebase must strictly adhere to.

---

## 1. WORKFLOW BOUNDARIES
1. **Understand Before Modifying:** Always read `README.md`, `PROJECT_SPEC.md`, and `AGENTS.md` before making any modifications to the repository.
2. **Incremental Execution:** Do not attempt multi-phase features concurrently. Work strictly on one phase at a time and ensure all tests pass before proposing progress.
3. **Draft Pull Requests:** All ongoing code changes must be submitted as a Draft Pull Request against the `main` branch. No direct merge to `main` without manual human review and explicit authorization.
4. **No History Rewrites:** Do not use `git push --force` or rewrite history of public or shared remote branches. Do not amend published commits; append corrective commits instead.

---

## 2. REPORTING REQUIREMENTS
Every agent completion report must explicitly include:
- **Base SHA:** The starting point commit SHA of the current phase.
- **Branch and HEAD SHA:** The current working branch name and final HEAD commit SHA.
- **Files Changed:** A precise list of created, modified, or deleted files.
- **Commands Executed:** A list of all validation or compile commands run in the environment.
- **Complete Validation Results:** Unedited console output of build, test, lint, and formatting tools.
- **Known Risks:** Technical or architectural risks discovered or left unresolved during the execution.
- **Scope Verification:** Confirmation of what features are implemented and which remain strictly absent.
- **Rollback:** Criterions and instructions to revert changes if regressions are found.
- **PR State:** Confirmation of draft status of the PR.
- **Merge & Deployment Confirmation:** Explicit declaration that no merge or production deployment was performed.

---

## 3. ARCHITECTURAL & CODING STANDARDS
1. **Language:** All new code must be written in Kotlin with clean, modern idioms.
2. **UI System:** Utilize Jetpack Compose and Material 3 for all user interface layouts. Use edge-to-edge layouts (`enableEdgeToEdge()`) respecting system bars, insets, and safe padding without double-padding.
3. **Strict Privacy Boundaries:**
   - **NO INTERNET:** Do not add `android.permission.INTERNET` under any circumstances.
   - **NO CAMERA PERMISSION:** Flashlight control must use `CameraManager.setTorchMode` directly without declaring or requesting `android.permission.CAMERA`.
   - **NO ANALYTICS:** Do not introduce telemetry, crash analytics, user accounts, or any remote tracking libraries.
4. **Testability:** Keep sensor processing logic completely decoupled from Android frameworks inside standard pure Kotlin classes (`ShakeDetector`). This ensures that the shake engine can be thoroughly tested via deterministic local JUnit tests.
5. **No Secrets in Git:** Never commit keystores, passwords, API keys, or build artifacts to the Git history. Use encrypted secrets for CI environments.
