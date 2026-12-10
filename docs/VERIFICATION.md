# Verification record

This file separates what was **run** from what was only **written**. A claim of "passing" appears
here only with the command or CI run that produced it.

## Where the Android build runs

The authoring sandbox cannot reach `services.gradle.org`, Maven Central or Google Maven, so **Gradle
cannot run locally**. All Android verification runs in GitHub Actions on this branch:

- Workflow: `.github/workflows/android.yml` (JDK 17, runner-provided Android SDK 35).
- Build job: `./gradlew :app:assembleDebug`, unit tests, `lintDebug`; uploads the debug APK as the
  `luna-debug-apk` artifact and to the rolling pre-release `debug-<branch>`.
- Device job: emulator API 30 and API 34 (`google_apis`, x86_64, KVM), run by
  `tools/ci/run-device-tests.sh`. Evidence (dumpsys, logcat, screenshots) is uploaded per API level.
- Per-test results are written as check-run annotations by `tools/ci/report-test-results.py`.

Latest run on this branch: <https://github.com/akshanshkohli73-hash/Macha/actions/runs/48147378672>
(head `9c4e8e6`, the commit under test). All three jobs passed:

| Job | Result |
|---|---|
| Build, lint and unit tests (JDK 17, SDK 35) | Success: debug APK assembled, androidTest sources compiled, unit tests (61, 0 failures) and lint run |
| Device tests, API 30 emulator | Success: 8 passed, 1 skipped by design (`NotificationPermissionTest` needs API 33+) |
| Device tests, API 34 emulator | Success: 9 of 9 passed, including `NotificationPermissionTest` (fresh install) |

The debug APK for this commit is published as `luna-debug-latest.apk` on the rolling pre-release
<https://github.com/akshanshkohli73-hash/Macha/releases/tag/debug-arena-b20fd95b-macha>
(SHA-256 `49014902cc172f6604a5a927413bc2481f8b9bfa02495c63c8c26f73c64d1b43`, 22,159,673 bytes). It is
debug-signed, for testing only. The release is replaced on each push to this branch, so the digest above
belongs to commit `9c4e8e6`. CI also reads the package, version and SDK levels from the APK itself
(`APK provenance` annotation in the build job).

### Flakiness recorded for the notification test

`NotificationPermissionTest` is the only test that depends on the system permission dialog. Across runs
on this branch it has failed twice on API 34 and passed on the other attempts:

- Run `48131181516`: the dialog did not appear.
- Run `48144290747`: the foreground window was Android's "App isn't responding" dialog (buttons
  "Close app" and "Wait"), so the app did not respond during its first launch. Cause not found.
- Runs `48127510197` and `48147378672`: passed.

Runs `48135236946` and `48138016846` never reached the tests. The first produced no device results, and
the second timed out at emulator boot after I added `emulator-options` and `emulator-boot-timeout`. Those
options were reverted. This is an emulator-level flake that has not been diagnosed. It is not a verified
product defect, and it is not hidden.

### Observed but not explained: SystemUI crash

In runs that include `PlaybackDeviceTest`, the API 30 emulator logcat contains
`FATAL EXCEPTION: SysUiBg` in `com.android.systemui`: `sbn.notification.smallIcon.loadDrawable(context)
must not be null` in `MediaDataManager`. This happens while Luna's media notification is posted. The
tests still pass. The cause is not yet known; it may involve the default Media3 notification icon. It
must be checked on a physical device, because a SystemUI crash would break lock-screen controls.


## Manual check on a physical device (user-reported)

- Installed the debug APK (`luna-debug-latest.apk`) on a physical Android phone.
- Local songs play, and the user confirmed the audio is audible.
- Not yet reported by the user: device model, Android version, the exact APK digest installed,
  background playback, notification and lock-screen controls, headphone unplug, and relaunch with the
  queue restored. These remain unverified on hardware.

This is a single human check. It is not an automated test result.

## Instrumented test cases (both API 30 and API 34)

These run in `app/src/androidTest` and `core/design-system/src/androidTest`, on the emulator, using
the app's real `MediaSessionService`, ExoPlayer and notification.

| Test | What it asserts |
|---|---|
| `AppStartupTest.launchShowsLibraryAndMiniPlayerHostWithoutCrashing` | Launcher activity starts and shows "Library" |
| `PlaybackDeviceTest.scanIndexesBothToneFilesWithDurationAndUri` | MediaStore scan indexes both generated tones; duration ~20 s; `content://` URI |
| `PlaybackDeviceTest.playbackStartsAndPositionAdvancesWithDecodedAudioFormat` | Playback starts; no player error; position advances; decoded track is `audio/*`, 44.1 kHz, mono (the reported Media3 Format, not a claimed quality); `AudioManager.isMusicActive` becomes true |
| `PlaybackDeviceTest.mediaSessionNotificationIsPostedAndShowsTransportControls` | A media notification is posted with a Pause action while playing |
| `PlaybackDeviceTest.notificationPauseAndPlayActionsControlPlayback` | Pause and Play from the notification change playback state |
| `PlaybackDeviceTest.playbackContinuesWhenAppIsSentToBackground` | After HOME, playback continues ≥ 4 s of position advance and the notification remains |
| `PlaybackDeviceTest.pauseResumeNextAndPreviousWorkOnTwoTrackQueue` | Pause, resume, next and previous on a two-track queue |
| `ComponentsSmokeTest.emptyStateShowsTitleAndMessage` | Design-system empty state renders title and message |
| `NotificationPermissionTest.libraryRequestsNotificationPermissionWhenMissing` | Fresh install only (runs first, in its own Gradle invocation). Library asks for POST_NOTIFICATIONS after audio is granted; allowing it grants the permission. Skipped below API 33 |

The test media are two synthetic sine tones (440 Hz and 660 Hz) generated by
`tools/testdata/make_tones.py` in CI. No copyrighted audio is used or redistributed.

### What these results do and do not prove

- They prove the decoder, output stream, session, notification actions and background continuation
  behave as asserted on the emulator.
- They do **not** prove that audio is audible to a listener. No test listens to the output, and the
  emulator's audio device is virtual. Audibility still needs a manual check on a physical device.

## Milestone C verification (run 48561528294, commit 945f72d)

- Build, lint and unit tests (JDK 17, SDK 35): success. 97 unit tests, 0 failures, across 9 modules.
  Lint still reports 88 issues in `:app`; these are not yet triaged.
- Device tests, all success:
  - API 29 emulator: 13 executed, 12 passed, 1 skipped by design (API 33+ only).
  - API 30 emulator: 13 executed, 13 passed.
  - API 34 emulator: 13 executed, 12 passed, 1 skipped by design.
  - Includes `MiniPlayerDeviceTest` (real playback in the mini player, Next, swipe) and the three
    `GlassSurfaceScreenshotTest` cases (current tier light and dark; opaque comparison).
- Earlier failures on this milestone, fixed:
  - `fd93530`: compile error on `offset` in `LunaMiniPlayer` (fixed in `df38ab0`).
  - Run 48558242445: on API 34, the Haze blur path threw `backgroundColor not specified`. This would
    have crashed the mini player on every API 31+ device. Fixed in `945f72d`.
  - Screenshot test used the Activity rule and set content twice. Fixed in `945f72d`.
- Screenshots: the `device-test-evidence-api{29,30,34}` artifacts were produced by this run
  (IDs 16413264412, 16414041366, 16413778393). They could not be downloaded from this sandbox,
  because the artifact blob host fails here. So no screenshot has been visually inspected yet.
- ANR lines on API 29 are from `com.google.android.googlequicksearchbox:search` (the emulator's
  search app), not Luna. No Luna ANR was seen on any API level in this run.
- Not verified: physical devices; the visual quality of the glass look; the API 29 tonal fallback
  on real hardware; the SystemUI `smallIcon` crash (not seen in this run, root cause still unknown).

## Lint decisions

- `UnsafeOptInUsageError` is disabled for `:core:audio-dsp` and `:core:playback` (see their
  `build.gradle.kts`). Media3 marks `AudioProcessor`, `DefaultAudioSink` and related APIs
  `@UnstableApi`; these modules use them deliberately. Each affected file also declares
  `@file:OptIn(UnstableApi::class)`, but this lint version does not honor file-level opt-ins.
- `:app` lint reports 85 warnings. They do not fail the build and are not yet triaged.

## Pure-JVM modules (run in the sandbox, shim-based)

Command: `JAVA_BIN=<java> KOTLINC_LIB=<kotlinc lib> tools/jvm-verify/verify.sh`

**Total: 35 passed, 0 failed.** The tests ran against a minimal JUnit-compatible shim, not JUnit 4.
This script is not a substitute for the Gradle test suite; the Gradle run in CI is the authoritative
result for these modules as well.

| Module | Tests |
|---|---|
| `core:dsp-core` | BiquadFilterTest (8), ParametricEQParserTest (6) |
| `core:lyrics-core` | LrcParserTest (7) |
| `core:recommendations` | OnDeviceRecommenderTest (6) |
| `core:audio-dsp` (pure `EqComposer`) | EqComposerTest (3) |
| `core:playback` (pure `SleepTimer`) | SleepTimerTest (5) |

Bugs this run found and fixed: a missing `pow` import in `OnDeviceRecommender`; a wrong low-shelf
slope and a hard clamp in `BiquadFilter`; `LHS`/`HHS` shelf names ignored by `ParametricEQParser`;
an incorrect expected timestamp in `LrcParserTest`.

## Problems found by CI and fixed on this branch

1. Gradle plugin conflict: `kotlin.jvm` was not declared at the root (`apply false`).
2. Kotlin daemon died on runners; the compiler now runs in-process.
3. Lint `UnsafeOptInUsageError` on Media3 unstable APIs (see decision above).
4. `SessionResult(RESULT_ERROR_NOT_SUPPORTED)` used an invalid code; now `SessionError.ERROR_NOT_SUPPORTED`.
5. `:app` manifest service type unresolved by lint; `media3-session` is now on the app classpath.
6. Playback tests read controller state on the test thread incorrectly (`runOnMainSync` recursion).
7. The device-test exit code was masked by the emulator runner, so failing tests showed green.
   The device stage is now a script that returns the Gradle exit code.
8. `:core:data` has no androidTest sources; its empty connected run was reported as a failure.
   The device stage now runs only `:app` and `:core:design-system`.
9. API 30 shared storage refused a second `adb push` intermittently; pushes are retried per file.
10. Missing runtime `POST_NOTIFICATIONS` request: the media notification (and lock-screen controls) is
    hidden on API 33+ without it. Library now asks for it after audio is granted.
11. Play count was incremented when the queue was restored; now only when `playWhenReady` is true.
12. Float-output PCM path bypassed the EQ; `LunaRenderersFactory` now disables float output so the
    integer path (where user processors run) is always used.
13. Parametric EQ output was written in native order; now little-endian, as the AudioTrack hand-off requires.
14. The notification-permission test could not revoke its own permission (it killed the test process).
    It now runs first on a fresh install and asserts the permission has not been granted.
15. GitHub keeps at most 10 notices per step and silently drops the rest. The reporter had been losing
    results this way. It now prints one notice with all results and writes the full list to the step summary.
16. Skipped tests were reported as PASSED. They are now reported as SKIPPED.
17. Gradle's shared results directory was overwritten by the second device stage. The first stage's results
    are now copied aside and reported.

## Not verified

- Audible output on a physical device (see "what these results do and do not prove").
- Physical devices of any kind; only emulators were used. Physical-device validation is **blocked**:
  the authoring sandbox has no `adb`, USB or serial device. No API 24–29 or 31–33 coverage yet.
- The lint result for `:app` has 88 warnings. None has been triaged yet. Lint XML was found for
  `:app` only; library modules' lint output has not been confirmed.
- Lock-screen controls, audio focus (calls, other apps), unplug/becoming-noisy behaviour.
- Queue restore after process death and relaunch.
- Permission flows for API 33+ media permissions on physical devices.
- Real LRCLIB network requests from the device. `LrcLibProviderTest` runs in the unit-test step
  against a mocked response; no live request is made in CI.
- Unit-test count: the CI step passed, but the per-test count for unit tests is not published as an
  annotation yet.
- Accessibility, performance, battery and memory targets.

## How to close the remaining gaps

1. Install `luna-debug-latest.apk` from the release above on a physical device and walk through: scan, play,
   listen, background, notification, lock screen, unplug, kill and relaunch (queue restored).
2. Add emulator images for API 24 and 31–33 to the device matrix.
3. Publish unit-test counts per module as annotations, like the instrumented results.
