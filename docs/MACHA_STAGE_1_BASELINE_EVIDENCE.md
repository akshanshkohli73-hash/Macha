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

## M1.1 verification addendum

Scope: overflow icon visibility fix and deterministic ARTWORK device test. Validation is CI-only. This sandbox cannot run the Android build, so no local build or test result is claimed.

### Commits
- `e3f795e` fix(ui): song-row overflow icon uses `onSurfaceVariant` tint (`app/src/main/kotlin/com/luna/app/ui/CollectionsScreens.kt`, `MoreButton`). Size, position, touch target and click behaviour are unchanged.
- `3c9ef7f` test(theme): `core/design-system/src/androidTest/kotlin/com/luna/core/designsystem/ArtworkThemeDeviceTest.kt`. Four tests. Uses a generated 64×64 solid PNG in the app cache, not device-library tracks or network artwork.

### CI run 50587191434 (commit `3c9ef7f`)
| Job | Result |
|---|---|
| Build | success |
| API 29 | success |
| API 30 | success |
| API 34 | failure: 67 executed, 64 passed, 0 skipped, 3 failed |

Failed on API 34: `NotificationPermissionTest.libraryRequestsNotificationPermissionWhenMissing`, `NowPlayingDeviceTest.miniPlayerTapOpensNowPlayingAndBackClosesIt`, `MiniPlayerGestureFramesTest.swipeFrames`. All three failed through FocusGuard/requireFocus.

- The CI annotations list failures only. They do not show per-class results. `ArtworkThemeDeviceTest` does not appear among the failures. Its pass status is therefore inferred from its absence, not confirmed from a per-test readout.
- The same three API 34 tests also failed on an earlier commit (`446d1e4`), per the previous session's record. Under owner direction, this is recorded as intermittent CI instability. No root cause is claimed, and device-test coverage has not been reduced.

### Screenshot evidence
Inspected from run `50587191434` (commit `3c9ef7f`, after the fix):
- API 29 `theme-live-1-macha`: overflow icons visible in light grey on the Macha dark surface.
- API 34 `theme-cold-amoled-landscape`: overflow icons visible on pure black.

Inspected from run `50501760479` (commit `446d1e4`, before the fix):
- API 34 `theme-live-1-macha`: overflow icons dark on dark.
- API 34 `theme-cold-amoled-landscape`: overflow icons absent.
- API 34 `theme-cold-artwork-no-track-portrait`: Macha dark fallback.
- API 29 `theme-cold-amoled-landscape`: overflow icons absent.
- API 30 `theme-live-1-macha`: overflow icons dark on dark.

Not inspected: API 29 and API 34 `theme-live-2-amoled`, `theme-live-3-artwork-no-track`, `theme-cold-amoled-portrait`, `theme-cold-artwork-no-track-portrait` from `3c9ef7f`, and API 30 frames from `3c9ef7f`.

### Real-artwork verification
- `ArtworkThemeDeviceTest` covers the ARTWORK path with a generated fixture: decode through `ArtworkPaletteLoader`, `ThemePolicy.readableAccent` and `resolve`, `rememberArtworkSwatches`, and `LunaTheme(config, artwork)`.
- Its CI pass is inferred, as stated above.
- Not verified: the app-root path from a real playing track's artwork (`PlaybackConnection` → `ThemeViewModel` → `MainActivity`). No deterministic library track with artwork is available in the test set.

### Diff boundary check
- Not verified in this session. The M1 base commit `5356001` is not present in this clone, so `git diff 5356001 HEAD` cannot run here. This check needs to be run against the base in an environment that has it.
- The M1.1 commits touch only `CollectionsScreens.kt` and the new design-system test file.

### Still unverified
- API 26 (`minSdk` is 24).
- Physical device.
- Real-track ARTWORK behaviour at app root.
- Compose `@Preview` rendering.
- Splash-hold timing on device.
- API 34 stability.
- Local Android build.
