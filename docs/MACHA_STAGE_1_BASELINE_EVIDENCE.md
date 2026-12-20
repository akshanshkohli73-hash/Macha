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

## M1 closure audit (verification record)

Scope: Stage 1 M1 theme modes (`7f986dc`, `446d1e4`) and M1.1 (`e3f795e`, `3c9ef7f`), plus evidence commits. Validation is CI only. This sandbox cannot run the Android build, so no local build or test result is claimed.

Labels used below: **Verified** = seen directly in a CI record (job status, step status, a named test notice) or in an inspected screenshot. **Inferred** = follows from a verified fact plus stated reasoning. **Unverified** = no evidence in this record.

### 1. Commits
| Commit | Subject | Note |
|---|---|---|
| `5356001` | docs: commit Stage 1 baseline evidence | M1 base (per the owner brief) |
| `7f986dc` | feat(theme): Stage 1 M1 theme modes, AMOLED palette and persisted choice | M1 |
| `446d1e4` | test(theme): device evidence for saved and live theme modes | M1 |
| `e3f795e` | fix(ui): make the song-row overflow icon visible under every theme | M1.1 |
| `3c9ef7f` | test(theme): deterministic ARTWORK-mode device verification | M1.1 |
| `2b733a2` | docs(theme): record M1.1 CI results and screenshot evidence | evidence, docs only |
| `1aac5f3` | ci(theme): manual workflow that reports ArtworkThemeDeviceTest outcomes by name | CI tooling, `workflow_dispatch` only |
| `de4a07e` | ci(theme): manual run also covers ThemeModes and ThemeSettings device tests by name | CI tooling |
| (this commit) | docs(theme): M1 closure audit record | evidence, docs only |

### 2. Diff boundary against the M1 base
Commands:
```
git fetch --unshallow origin arena/b20fd95b-macha   # the local clone was shallow
git log --oneline 5356001..HEAD
git diff --name-only 5356001 HEAD
git diff 5356001 HEAD -- '*.gradle.kts' '*.gradle' 'gradle/*' '*.toml' 'AndroidManifest.xml' 'gradle.properties'
```
- **Verified:** the range `5356001..HEAD` contains the commits listed in section 1, all on top of the base. The base is an ancestor of the branch.
- **Verified:** `git diff --name-only 5356001 3c9ef7f` lists 18 files (code and tests). Adding `2b733a2` (docs) and `1aac5f3` (workflow) brings `git diff --name-only 5356001 HEAD` to 20 files. The base is an ancestor of HEAD. Of these files, the only build-file change is one added project dependency in `core/design-system/build.gradle.kts`: `implementation(projects.core.domain)`. A grep over the full range finds no change to a version catalogue, `gradle.properties`, manifest, `applicationId`, `minSdk` or Gradle wrapper.
- **Verified:** no changed path is under `core/playback`, a scanner, a Room DAO or entity, `MusicDatabase`, or a migration or schema file.
- **Verified:** `app/build.gradle.kts` still sets `minSdk = 24`. It is not in the changed-file list.
- **Read-only dependency, not a change:** `ThemeViewModel` observes `PlaybackConnection.state` to read the current artwork URI. It does not write to playback. `ThemeSettingsStore` is a new DataStore file (`theme_settings`) in `core/data/settings`, separate from playback settings and the Room database.
- **Verified:** `MainActivity` changes are the theme wiring and a splash hold until the saved theme loads. `useDynamicColor` existed in the base (`Theme.kt`) and no longer exists in `core/design-system/src/main` or `app/src/main` at HEAD. `GlassSurfaceScreenshotTest` and `MiniPlayerGestureFramesTest` each dropped their `useDynamicColor = false` argument as a result.

### 3. CI records (verified from the GitHub job and check-run API)
| Run | Commit | Build | API 29 | API 30 | API 34 |
|---|---|---|---|---|---|
| 50499973364 | `7f986dc` | success | success | success | success (59 executed, 59 passed, 0 failed) |
| 50501760479 | `446d1e4`, attempt 1 | success | success | success | **failure**: 63 executed, 62 passed, 1 failed (`NavigationInsetDeviceTest.navigationModeChangesTheInsetTheWindowUsesAndTheLayoutFollowsIt`) |
| 50501760479 | attempt 2 | success | success | success | **failure**: 63 executed, 60 passed, 3 failed |
| 50501760479 | attempt 3 | success | success | success | **failure**: 63 executed, 60 passed, 3 failed |
| 50501760479 | attempt 4 | success | success | success | **success**: 63 executed, 63 passed |
| 50587191434 | `3c9ef7f` | success | success | success | **failure**: 67 executed, 64 passed, 3 failed |
| 50588490074 | `2b733a2` (docs only over `3c9ef7f`) | success | success | success | **failure**: 67 executed, 66 passed, 1 failed (`PlaybackDeviceTest.notificationPauseAndPlayActionsControlPlayback`: "Timed out after 15000ms waiting for: notification to switch to Play") |
| 50611020651 | `1e7cfa3` (final docs commit; push run) | success | success | success | success (job status; per-test names not captured) |
| 50612211056 | `b713916` (final HEAD; push run) | success | success | success | **failure**: 67 executed, 64 passed, 3 failed (`NotificationPermissionTest.libraryRequestsNotificationPermissionWhenMissing`, `NowPlayingDeviceTest.miniPlayerTapOpensNowPlayingAndBackClosesIt`, `MiniPlayerGestureFramesTest.swipeFrames`; FocusGuard and "Pixel Launcher isn't responding") |
| 50609649220 | `1aac5f3` (targeted, manual) | n/a | success | success | success |
| 50610155950 | `de4a07e` (targeted, manual) | n/a | success | success | success |

The three failures named in runs `446d1e4` (attempts 2 and 3), `3c9ef7f` and `2b733a2` vary between runs. They are:
- `NotificationPermissionTest.libraryRequestsNotificationPermissionWhenMissing` (focus was "Pixel Launcher isn't responding")
- `NowPlayingDeviceTest.miniPlayerTapOpensNowPlayingAndBackClosesIt`
- `MiniPlayerGestureFramesTest.swipeFrames` (same focus message)

Run `3c9ef7f` also published a logcat crash summary on the `ci-evidence` branch. It records "ANR in ... nexuslauncher ... Input dispatching timed out (Application does not have a focused window)". I observed this line. I have not established that it causes the test failures, and no root cause is claimed.

**Step-level, verified on `3c9ef7f`:** in the build job, the steps "Unit tests (all modules)" and "Lint (debug)" both succeeded. The unit-test step includes `ThemePolicyTest`, `ThemeModeCodecTest` and `GlassTierPolicyTest`. Per-test names for these are not in the captured logs.

### 4. API 34 record (all attempts)
API 34 results on the M1 commits, in order: `7f986dc` passed (run 50499973364). `446d1e4` failed on attempts 1, 2 and 3 and passed on attempt 4 (run 50501760479). `3c9ef7f` failed (run 50587191434). `2b733a2` failed on a different test (run 50588490074). `1e7cfa3` passed (run 50611020651). `b713916` failed (run 50612211056) with the same three tests as `3c9ef7f`. Across the M1 commits, API 34 has 3 passing attempts and 6 failing attempts: `7f986dc` (pass), `446d1e4` (fail, fail, fail, pass), `3c9ef7f` (fail), `2b733a2` (fail), `1e7cfa3` (pass), `b713916` (fail). The failing tests vary between runs. The final HEAD `b713916` does not have a green API 34 job.

- The tests were not changed for this record.
- The failing set differs between runs. No single test is consistently failing.
- Owner direction: keep the device tests and treat this as intermittent CI instability. No root cause is claimed. Coverage was not reduced.

### 5. Named test outcomes (verified from notices, not aggregate counts)
The main workflow's per-test notice is capped at 4096 characters and truncates partway through the list. It is not used for theme outcomes. The theme tests were therefore run in a targeted manual workflow (`.github/workflows/artwork-theme-device.yml`, `workflow_dispatch` only, not triggered by push).

Run `50610155950` (`de4a07e`), all three APIs, each with 9 cases, all PASSED:
- `ArtworkThemeDeviceTest`: `loaderDecodesTheFixtureAndThePolicyBuildsAnArtworkScheme`, `artworkPaletteIsSuppliedToTheThemeAndSetsThePrimaryColour`, `withoutArtworkTheArtworkModeFallsBackToMachaDark`, `manualMachaDarkIgnoresArtworkEvenWhenThePaletteLoads`
- `ThemeModesDeviceTest`: `coldStartShowsTheSavedAmoledTheme`, `coldStartShowsTheSavedArtworkModeWithMachaFallbackWithoutATrack`, `changingTheThemeAppliesWithoutRestartAndPersists`, `landscapeShowsTheSavedAmoledTheme`
- `ThemeSettingsDeviceTest`: `savedThemeIsReadBackByANewStoreInstance`

The ARTWORK test alone (run `50609649220`, `1aac5f3`) also passed all four cases on API 29, 30 and 34.

The failure annotations for `3c9ef7f` and `446d1e4` attempt 4 list no theme-class failure. Their passed-test notices are truncated, so those runs are not cited as named passes.

Artwork fixture: a 64×64 solid PNG generated in the test and written to the app cache. No library track, no network artwork.

### 6. Screenshots inspected
From `3c9ef7f` (after the overflow fix), verified by viewing the frames:
- API 29 `theme-live-1-macha` (portrait): overflow icons visible on Macha dark.
- API 34 `theme-cold-amoled-landscape`: overflow icons visible on pure black.

From `446d1e4` (before the fix), verified by viewing the frames:
- API 34 `theme-live-1-macha`: overflow icons dark on dark.
- API 34 `theme-cold-amoled-landscape`: overflow icons absent.
- API 34 `theme-cold-artwork-no-track-portrait`: Macha dark fallback.
- API 29 `theme-cold-amoled-landscape`: overflow icons absent.
- API 30 `theme-live-1-macha`: overflow icons dark on dark.

Not inspected: `theme-cold-amoled-portrait`, `theme-live-2-amoled` and `theme-live-3-artwork-no-track` from `3c9ef7f`, and the API 30 AMOLED and landscape frames.

### 7. Acceptance criteria (freeze §4.5, AC-V-01 to AC-V-08)
| AC | Criterion (short) | Status | Evidence |
|---|---|---|---|
| AC-V-01 | Fresh install shows the Macha palette, on API 26 and API 31+ | **Partly verified** | Macha default observed in screenshots on API 29, 30 and 34. Unit test "the config default is the Macha dark mode". **API 26 not run** (no API 26 in any CI matrix; `minSdk = 24`). |
| AC-V-02 | Android dynamic colour not applied unless opted in | **Verified (code and unit)** | No dynamic-colour reference in `core/design-system/src/main` or `app/src/main`. Unit test "theme config has no dynamic colour input". The freeze wording conflict is a documented follow-up, not a change made here. |
| AC-V-03 | Manual theme choice survives restart (DataStore) | **Verified** | Named PASSED on API 29, 30 and 34: `savedThemeIsReadBackByANewStoreInstance`, `changingTheThemeAppliesWithoutRestartAndPersists`, `coldStartShowsTheSavedAmoledTheme`. |
| AC-V-04 | Artwork mode with missing or failed artwork shows Macha, no crash | **Verified for missing artwork; extraction failure at unit level only** | Named PASSED on API 29, 30 and 34: `withoutArtworkTheArtworkModeFallsBackToMachaDark`. Unit test "artwork mode with no usable colour falls back to macha dark". No device test of a corrupt or undecodable file. |
| AC-V-05 | AMOLED uses `#000000` for background surfaces | **Verified (unit and screenshot)** | Unit test "amoled uses true black background and surfaces (AC-V-05)", included in the build job's passing unit-test step. Pure-black AMOLED frames inspected. |
| AC-V-06 | Contrast meets §4.4 on each built theme (measured) | **Verified at unit level only** | Unit tests "amoled keeps text readable on black and on every container tone (AC-V-06)" and "artwork scheme keeps every text pair readable", in the passing unit-test step. No device-level contrast measurement. |
| AC-V-07 | Changing the theme updates all top-level screens and Now Playing without restart | **Not verified** | `changingTheThemeAppliesWithoutRestartAndPersists` changes the theme and takes screenshots of the Library screen only. It asserts the stored mode, not colours, and does not visit other top-level screens or Now Playing. |
| AC-V-08 | Reduce transparency forces the opaque glass tier | **Not verified** | Unit test "reduce transparency wins on every API level" covers the policy function. The app has no user-facing setting for it yet (`GlassTier.kt` defers it to Milestone G), so the criterion cannot be checked on a device in M1. |

### 8. Still unverified
- API 26 (AC-V-01). No emulator in CI.
- Physical device (Mi A2). No physical-device test exists.
- Real-track artwork at app root (`PlaybackConnection` → `ThemeViewModel` → `MainActivity`). No library track with artwork is available to the tests.
- Splash-hold timing on device (`MainActivity` holds the splash until the saved theme loads). No timing evidence.
- AC-V-07 across all top-level screens and Now Playing.
- AC-V-08 (not yet implemented as a user setting).
- Compose `@Preview` rendering.
- Local Android build (not possible in this environment).
- API 34 stability (intermittent failures listed in section 3 and 4).

### 9. Artefact access limit
Job logs and workflow artifacts could not be downloaded from the sandbox. Their download host is not on the sandbox's allowed list. Every fact above comes from the job, step, check-run and annotation APIs, from `ci-evidence` branch files, or from screenshots read through the contents API.

## 10. Final handover status (M1)

- Final HEAD at the time of this section: the commit that adds this section, on top of `b713916`. `b713916`'s main CI run (`50612211056`): build, API 29 and API 30 passed; API 34 failed with the same three focus-related tests seen on `3c9ef7f`.
- **M1 formal status: NOT CLOSED.** AC-V-07 and AC-V-08 are not verified. AC-V-01 is only partly verified (API 26 not run). API 34 has no green run on the final commit.
- **Manual theme workflow (`.github/workflows/artwork-theme-device.yml`): kept.** Reason: it is the only source of per-test names for the theme device tests, because the main workflow's notice is truncated. It runs only on manual dispatch, so it adds no cost to ordinary pushes. Maintenance notes: the nine-case count is hard-coded in the reporter, so adding or renaming a theme test requires updating the class list and the expected count; the job uses the same emulator setup as the main workflow and must be kept in step with it.
- Outstanding items, not verified: API 26; physical Xiaomi Mi A2; real-track artwork at app root; splash timing on device; AC-V-07 across all top-level screens and Now Playing; AC-V-08 user-facing reduce-transparency setting (deferred in code to Milestone G); API 34 intermittent instability.
- C.1 remains NOT APPROVED. Q-13 Option B remains authoritative.
