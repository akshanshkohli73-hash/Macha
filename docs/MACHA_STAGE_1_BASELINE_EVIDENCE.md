# Macha Stage 1 baseline evidence

This file is the committed record of the Stage 1 baseline. Raw logs live in `docs/evidence/stage1-baseline/`, which `.gitignore` excludes (line 58), so only this document is in Git.

## A. Local Gradle attempts (sandbox, environmental failure)

### Local attempt: `./gradlew --version`

Exit code 1 before any task ran. Last lines of `01-gradlew-version.log` (ignored by git, kept in the workspace):

```
ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation.
```

### Local attempt: `./gradlew :core:design-system:testDebugUnitTest --no-daemon`

Exit code 1 before any task ran. Last lines of `02-design-system-unit-tests.log` (ignored by git, kept in the workspace):

```
ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation.
```

### Local attempt: `./gradlew :app:lintDebug --no-daemon`

Exit code 1 before any task ran. Last lines of `03-app-lint.log` (ignored by git, kept in the workspace):

```
ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation.
```

## B. CI baseline

Recorded 2026-12-08 from the repository's own workflow (`.github/workflows/android.yml`).

- **Branch:** `arena/b20fd95b-macha`
- **Commit built:** `6eaa1db0c5b3dc7356af80b32f68588205ad8945` (docs-only on top of `d4cdfd3`). The code under `app/`, `core/`, `gradle/`, `.github/` and `tools/` is byte-identical to `2d9edcd`, which had a previous green run. Verified with `git diff --stat 2d9edcd 6eaa1db -- app core gradle gradle.properties settings.gradle.kts build.gradle.kts .github tools` (empty).
- **Run:** `49605752224` (`Android CI`, event `push`), conclusion **success**.
- **Why this run:** the sandbox cannot run Gradle (see `01-gradlew-version.log`, `02-design-system-unit-tests.log`, `03-app-lint.log`). GitHub-hosted runners can reach Google Maven, Gradle and the SDK repositories.

## Jobs

| Job | Conclusion | Job ID |
|---|---|---|
| Build, lint and unit tests (JDK 17, SDK 35) | success | 152761184702 |
| Device tests (API 29 emulator) | success | 152762625364 |
| Device tests (API 30 emulator) | success | 152762625215 |
| Device tests (API 34 emulator) | success | 152762625337 |

Build job steps, all successful: JDK 17 setup, SDK 35 packages install, Gradle wrapper validation, `Build debug APK`, Room schema publish (non-blocking), `Unit tests (all modules)`, `Lint (debug)`, APK provenance, rolling debug pre-release publish (branch pushes), APK upload, report upload.

## Results read from CI annotations

- **APK:** `app-debug.apk`, 23,001,856 bytes, package `com.luna.app`, versionName `0.1.0`, commit `6eaa1db`.
- **Unit tests:** six reports, **121 tests, 0 failures, 0 errors, 0 skipped** (6, 74, 7, 10, 14, 10). The module-to-count mapping was not captured.
- **Lint:** `93 issues across 1 module(s)`, reported as notices. The lint step passed, so none is error-level. Two notable items for Stage 1: `Field requires API level 33 (current min is 24): POST_NOTIFICATIONS` (`Permissions.kt:15`), and `Not targeting the latest versions of Android`. Newer AGP (9.5.3) and core-ktx versions are available, but the version catalogue has not been changed.
- **Instrumented (emulator) tests:**
  - API 29: 58 executed, 57 passed, 1 skipped, 0 failed.
  - API 30: 58 executed, 57 passed, 1 skipped, 0 failed.
  - API 34: 58 executed, 58 passed, 0 skipped, 0 failed.
  - The skipped test name was not captured. The run log download is blocked from this sandbox.
  - These tests include playback, queue, DataStore, Room (`LibraryDaoDeviceTest`, `CollectionsDeviceTest`), mini player, and screenshot tests. They are the playback and database regression evidence for this baseline.

## Not covered by this baseline

- API 26 (minSdk is still 24 in six modules; D-M1 not applied).
- Physical Mi A2 device.
- Landscape and portrait layout review for any new theme UI (no new UI exists yet).

## Limits of this evidence

- Full job logs and artifacts could not be downloaded from the sandbox. Their download host is not on the allowed list (`productionresultssa5.blob.core.windows.net` and `results-receiver.actions.githubusercontent.com`). The facts above come from the job status API, the watch output, and check-run annotations.
- The run also published a rolling debug pre-release through the workflow's existing "branch pushes only" step. This is the repository's standing behaviour, not a change made in this stage.
