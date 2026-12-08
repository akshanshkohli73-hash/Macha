# Verification record

This file separates what was **run** from what was only **written**. A claim of "passing" appears
here only with the command and result.

## Environment of the authoring sandbox

- No Android SDK, no Gradle, no Maven Central or Google Maven access. Only GitHub, npm and PyPI
  were reachable.
- A JVM came from a PyPI wheel (OpenJDK 25). The Kotlin 2.5.0 compiler came from the npm package
  `kotlin-compiler` (JetBrains compiler jars). JUnit was not available.

## Run: pure-JVM modules (real Kotlin compiler, shim test runner)

Command: `JAVA_BIN=<java> KOTLINC_LIB=<kotlinc lib> tools/jvm-verify/verify.sh`

| Module | Result |
|---|---|
| `core:common` | Compiles. No tests. |
| `core:domain` | Compiles. No tests. |
| `core:dsp-core` | BiquadFilterTest (8 tests) + ParametricEQParserTest (6 tests) pass. |
| `core:lyrics-core` | LrcParserTest (7 tests) passes. |
| `core:recommendations` | OnDeviceRecommenderTest (6 tests) passes. |
| `core:audio-dsp` (pure `EqComposer` only) | EqComposerTest (3 tests) passes. |
| `core:playback` (pure `SleepTimer` only) | SleepTimerTest (5 tests) passes. |

**Total: 35 passed, 0 failed** (after the fixes listed in `CHANGELOG.md`).

Caveat: the tests ran against a minimal JUnit-compatible shim, not JUnit 4. Gradle + JUnit in CI is
the authoritative run and has **not** happened yet.

### Bugs found by this run and fixed
1. `OnDeviceRecommender`: missing `kotlin.math.pow` import (compile error).
2. `BiquadFilter`: low-shelf coefficient used the wrong slope term; output was hard-clamped in the
   recurrence, so boosts above 0 dB could not show their true gain.
3. `ParametricEQParser`: `LHS`/`HHS` shelf names were ignored, so bands were dropped silently.
4. `LrcParserTest`: an incorrect expected timestamp in the test (10550 ms instead of 5500 ms).

## Written but NOT compiled or run

- `:app`, `:core:design-system`, `:core:data`, `:core:playback`, `:core:audio-dsp` (Media3, Compose,
  Room, Hilt and Coil code), `:core:lyrics` (Android parts).
- Android instrumented test `ComponentsSmokeTest`.
- The Media3 `DefaultAudioSink.Builder().setAudioProcessorChain(...)` call in
  `MachaRenderersFactory` and the `Tracks.Group` API use: written against Media3 1.4.1 from memory.
  Confirm against the artifact before relying on them.
- Room DAO queries and migrations (schema version 1, no migrations yet).
- `MediaStoreScanner`; `LrcLibProvider` HTTP path and `LrcLibProviderTest` (JSON mapping). The test
  is in an Android module, so it was **not** run.

## Not verified

- Build with Gradle; lint; `assembleDebug`; any Android unit or instrumented test.
- Playback on device: background playback, notification, lock-screen, audio focus, unplug
  behaviour, queue restore after process death.
- Scanning on a real device; permission flows on API 24–34.
- Accessibility, performance, battery, and memory targets.

## How to close the gaps

1. Run `gradle :core:common:test …` locally or in CI (JDK 17 + Android SDK 34).
2. Run the instrumented tests on an emulator (API 30 and 34).
3. Install the debug APK on a device and walk through: scan, play, background, notification,
   lock screen, unplug, kill and relaunch (queue restored).
