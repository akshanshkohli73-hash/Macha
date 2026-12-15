# Macha Stage 1 blocker resolution

**Date:** 2026-12-08. **Branch:** `arena/b20fd95b-macha`. **Commit at investigation:** `6eaa1db`.
**Status:** documentation and evidence only. No source, Gradle, schema, playback or identity change was made.
**Gates:** C.1 remains NOT APPROVED. Q-13 is OWNER-APPROVED Option B, so Stage 1 is not C.1-gated, but it must not touch playback, queue, scanner, database schema, application ID or Kotlin package.

## 1. Environment findings

| Requirement | Sandbox (this Arena session) | Evidence |
|---|---|---|
| JDK 17 | **Not installed.** `java`, `javac`, `jar` not on PATH; `JAVA_HOME` unset. | `docs/evidence/stage1-baseline/01-gradlew-version.log`, `02-design-system-unit-tests.log`, `03-app-lint.log` |
| Android SDK 35, build-tools 35.0.0, platform-tools | **Not installed.** `ANDROID_HOME` and `ANDROID_SDK_ROOT` unset. No `sdkmanager`, `avdmanager`, `adb`. | `command -v` checks |
| Gradle 8.9 (wrapper distribution) | **Cannot download.** `services.gradle.org` returns no response (HTTP 000). No `~/.gradle` cache. | `curl` check |
| Google Maven (AGP 8.7.3, AndroidX, Compose, Media3, Room, Hilt) | **Cannot reach.** `maven.google.com` and `dl.google.com` return HTTP 000. | `curl` check |
| Maven Central and Gradle plugin portal | **Cannot reach.** `repo1.maven.org`, `plugins.gradle.org` return HTTP 000. | `curl` check |
| System packages (apt) | **Not usable.** This user cannot write `/var/lib/apt/lists`. No sudo. | `apt-get update` error |
| Allowed hosts | `pypi.org`, `registry.npmjs.org`, `api.github.com`, `github.com` return HTTP 200. | `curl` check |

**Conclusion:** the sandbox cannot build the app. Installing a JDK from PyPI or npm, or fetching an arbitrary Gradle or SDK binary, is outside the approved sources, and the Google and Gradle repositories are unreachable regardless. No dependency version was changed. Following the instruction not to download arbitrary binaries, I did not try workarounds.

### The Arena CI runner can build

The repository's own workflow, `.github/workflows/android.yml`, runs on GitHub-hosted `ubuntu-latest` with JDK 17 (`actions/setup-java@v5`), SDK 35 packages, and the Gradle wrapper. It triggers on pushes to `arena/**`. GitHub's runners can reach Google Maven and Gradle, so this is a working build environment for the branch. It is the route used for the baseline in §2.

## 2. Baseline verification

**Source baseline:** CI run `49605752224` on commit `6eaa1db`, conclusion **success**. The application code is identical to `2d9edcd`, which had a previous green run (`git diff --stat 2d9edcd 6eaa1db -- app core gradle …` is empty).

| Check | Result | Source |
|---|---|---|
| Gradle wrapper validation | Pass | CI step |
| `assembleDebug` (APK, 23.0 MB, `com.luna.app` 0.1.0) | Pass | CI annotation |
| Unit tests, all modules | Pass: **121 tests, 0 failures, 0 errors** across six reports | CI annotations |
| `lintDebug` | Pass (no error-level result): **93 issues, 1 module** (warnings and notices) | CI annotations |
| Instrumented tests, API 29 | 58 executed, 57 passed, 1 skipped, 0 failed | CI watch output |
| Instrumented tests, API 30 | 58 executed, 57 passed, 1 skipped, 0 failed | CI watch output |
| Instrumented tests, API 34 | 58 executed, 58 passed, 0 failed | CI watch output |

Local Gradle attempts failed before execution with `JAVA_HOME is not set`. Those failures are environmental. They are recorded separately in the three logs named in §1, and they are not counted as a code failure. Full job logs could not be downloaded from the sandbox. The results above come from the job status API, the watch output and check-run annotations, and §5 of `docs/evidence/stage1-baseline/05-ci-run-summary.md` lists the limits.

**Not covered by the baseline:** API 26 (minSdk is 24 until D-M1 is applied), the physical Mi A2, and any Stage 1 UI (none exists yet).

**Lint notices relevant to Stage 1:** `POST_NOTIFICATIONS` requires API 33 but minSdk is 24 (`Permissions.kt:15`); this is already guarded and is not a theme issue. Newer AGP and core-ktx versions exist. Upgrading them is a dependency change and needs approval.

## 3. Confirmed owner decisions

The owner confirmed the following in this message. These are recorded as owner direction, not as new register entries, and no approved decision has been reopened.

| Topic | Confirmed position | Authority |
|---|---|---|
| **T-1 (default colour source)** | **Not reopened.** The Macha palette is the default. Manual selection takes precedence. Android system dynamic colour must not automatically override Macha. | D-V1 (freeze §4, rules 1–4); owner direction |
| **T-2 (AMOLED)** | **Not reopened.** The AMOLED-friendly dark option is included in V1. | D-V2 (freeze §4) |
| Artwork-derived themes | Included. When the artwork mode is selected, the palette comes from the current artwork. Missing artwork or failed extraction shows the Macha palette without crashing (AC-V-04). | D-V1 rule 2 and 3 |
| Precedence | Manual choice is always applied. Artwork colour never overrides a manual choice. | D-V1 rule 1 |

### Discrepancies found and how they are resolved

1. **AC-V-02 wording.** Freeze AC-V-02 says dynamic colour is "not applied unless the user enables the explicit opt-in". Freeze §4 rule 4 says it "is **not offered** in V1". Q-7 says "not in V1 unless the owner asks". The owner's direction matches rule 4. **Stage 1 follows rule 4: no dynamic-colour option is offered.** AC-V-02 should be reworded to match. This is a documentation correction only, and it is listed as a follow-up, not made here.
2. **Screen spec S30 (Appearance) lines 578–579.** It includes a "Use device colours (Android 12 and later)" switch, and a "Light" theme option. Both conflict with D-V1 rule 4 and Q-8. **Stage 1 does not implement either.** The spec row should be annotated as superseded for those two items. Not edited here.
3. **Current code default.** `LunaThemeConfig.useDynamicColor = true` and `MainActivity` uses defaults, so the app currently applies dynamic colour on API 31+. This violates D-V1 rule 4. Fixing it is part of Stage 1 increment 1, and it changes the visible colour on Android 12+ devices. That change should be called out in the change record.
4. **`LunaThemeConfig` doc comment** says the config is "persisted in DataStore by the app layer". It is not yet persisted.

## 4. T-3: where the theme selector lives (recommendation)

**Recommendation: Settings → Appearance (screen S30), reached from the top-app-bar settings icon, as the permanent location.**

Rationale, with evidence:

- The screen spec already defines S30 Appearance inside the Settings root (S29). Its purpose is "Theme, colour and density" (`MACHA_SCREEN_BY_SCREEN_SPEC.md` line 577).
- `MACHA_COMPLETE_UI_ARCHITECTURE.md` (line 245) states that Settings is reached from the top app bar.
- Every other owner-approved setting that is a preference lives in Settings. D-L1 (remote lyrics, opt-in) and the EQ and playback settings are there, and the Settings grouping already lists Appearance first (line 562).
- The earlier V-1 proposal also placed the colour option at "Settings → Appearance". That was a recommendation, not an approval, but it is consistent.
- A selector on the Now Playing or Library screens would split preference UI across screens, and would compete with the theme's own visual effect on those screens.

**Stage 1 uses Settings as the permanent home, but it does not build the Settings root in the first milestone.** Milestone M1 builds the components and policy. The Settings root and S30 wiring come in milestone M2 (§6). Until then, the components are previewable in Compose previews and tests only.

## 5. Build, verification and identity guardrails

- **Do not** change `applicationId`, Kotlin packages, Room schema, playback, queue, scanner or DataStore files of the playback stores.
- **Do not** add dependencies. `shimmer` is declared and unused (DEP-1), and no new animation library is added.
- **Do not** change `minSdk` in Stage 1. D-M1 minSdk 26 is a separate PR; Q-10 is still open.
- The theme store is a **new** DataStore file (`theme_settings`), following `PlaybackSettingsStore`, and it stores only enum names and booleans.

## 6. Stage 1, first milestone (M1): implementation plan

M1 is the smallest reviewable slice. It is **not started** in this stage. It is ready to begin once the owner confirms the environment route (§7).

### M1 scope

1. **Theme model** (`core/design-system`, pure Kotlin): `enum ThemeMode { MACHA_DARK, AMOLED_BLACK, ARTWORK }` (default `MACHA_DARK`; `LIGHT` and `SYSTEM` are excluded until Q-8 closes), plus a `ThemeChoice` data class.
2. **Precedence policy** (`ThemePolicy`, pure, JVM-testable): given a `ThemeChoice` and optional artwork swatches, return the scheme specification. Rules: manual modes always win; `ARTWORK` uses swatches only when present, otherwise the Macha dark palette; dynamic colour is never selected.
3. **AMOLED palette** (`LunaBlackScheme`): dark scheme with background and surface set to `#000000` (AC-V-05), container tones stepped only where needed, and contrast tests for `onSurface` and `onSurfaceVariant` against black (at least 4.5:1, matching `Contrast.AA_NORMAL_TEXT`).
4. **Persistence design, implemented as a store class**: `ThemePreferenceStore` in a new DataStore file `theme_settings`, with `Flow<ThemeChoice>`, a default for missing or unknown values, and a setter. Round-trip tests where practical. Placement (design-system or `core/data`) must be confirmed against the module dependency graph before writing. This is the first open technical question for M1.
5. **Previewable components** (stateless): `ThemeModeRow` (selectable row), `ThemeSwatch` (colour preview chip with a content description), and `LunaThemePreview` (mini player and a list row in the chosen theme). Each has `@Preview` functions.
6. **Startup behaviour**: read the preference before the first composed frame by holding the splash screen with `installSplashScreen().setKeepOnScreenCondition` until the store has emitted once. This is UI-only and does not change playback.
7. **Remove the implicit dynamic colour path**: `LunaThemeConfig.useDynamicColor` stops selecting dynamic colour. The field is removed or its default is set so that dynamic colour is never chosen. Callers that pass `useDynamicColor = false` (the two androidTest files) keep working.

### M1 tests

- JVM unit tests: precedence (manual beats artwork; artwork missing falls back; dynamic colour never chosen); AMOLED contrast; default for unknown stored values.
- Existing `ContrastTest`, `GlassTierPolicyTest`, `ArtworkTintPolicyTest` continue to pass.
- Instrumented tests, if the CI device job runs them, must still pass on API 29, 30 and 34 (the existing screenshot tests use `useDynamicColor = false`).

### M1 explicit non-goals

- No Settings screen, no navigation change (M2).
- No playback, queue, scanner, database, `applicationId` or package change.
- No light theme, no system dynamic colour option.
- No change to `minSdk`.

### M1 regression risks

- Removing dynamic colour changes Android 12+ visuals for every user who currently has the default. It is the approved behaviour, but it is a visible change and needs a before/after screenshot.
- The mini player's artwork tint reads surface luminance (`rememberArtworkTint`). AMOLED surfaces are black, so luminance must still classify them as dark.
- Holding the splash screen adds startup time. Measure it on the CI emulator, and do not claim a Mi A2 result.

### M1 completion evidence

- CI run on the M1 commit: build, unit tests and lint pass, with counts recorded.
- Screenshots of each theme in portrait and landscape, from the CI device job or a local run, inspected and described.
- Diff proving no file in `core/playback`, `core/data/.../scan`, `local/entity`, `local/MusicDatabase.kt` or `applicationId` changed.

## 7. Windows setup checklist (owner, for a local build)

This checklist is for building on the owner's Windows machine. The CI route in §2 does not need it.

1. **JDK 17.** Install Eclipse Temurin 17 (x64, `.msi`). Set `JAVA_HOME` to its folder (for example `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`). Check with `java -version`, which must report 17.
2. **Android SDK.** Install Android Studio, or the standalone command-line tools into `%LOCALAPPDATA%\Android\Sdk`. Open the SDK Manager and install **Android SDK Platform 35**, **Build-Tools 35.0.0**, and **Platform-Tools**. For device tests, also install an emulator image such as `system-images;android-34;google_apis;x86_64`.
3. **Licences.** From `%LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest\bin`, run `sdkmanager --licenses` and accept them.
4. **Point Gradle at the SDK.** Set the environment variable `ANDROID_HOME` to the SDK folder. Or create `local.properties` in the repository root with `sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk`. This file is already in `.gitignore` (`local.properties`), so it will not be committed.
5. **Clone short.** Clone to a short path such as `C:\dev\Macha`. Long Windows paths break some Gradle and Room outputs. Enable long paths in Windows if you keep a deep path.
6. **Gradle 8.9.** The wrapper downloads it from `services.gradle.org` on first run. Do not install Gradle separately. The repository's `gradle/wrapper/gradle-wrapper.properties` pins 8.9.
7. **Run the baseline** from the repository root in PowerShell:
   ```
   .\gradlew.bat --no-daemon testDebugUnitTest test
   .\gradlew.bat --no-daemon lintDebug
   .\gradlew.bat --no-daemon :app:assembleDebug
   ```
   Save the output to a file, for example `.\gradlew.bat ... > baseline-unit.log 2>&1`.
8. **Device.** On the Mi A2, enable Developer options and USB debugging. Check the API level with `adb shell getprop ro.build.version.sdk` and do not assume it. Confirm `adb devices` lists it before any device run.

## 8. Next steps and owner actions

1. **Owner:** confirm the T-3 recommendation (Settings → Appearance, §4). Approving it does not change any approved decision.
2. **Owner or Stage 1 lead:** decide whether M1 may proceed on the CI route (§2). The baseline is already recorded green on `6eaa1db`.
3. **Follow-up documentation corrections** (not yet made): AC-V-02 wording (§3.1) and S30 superseded items (§3.2).
4. **Open questions for M1:** store placement (§6 item 4) and whether the splash hold is acceptable (§6 item 6).
