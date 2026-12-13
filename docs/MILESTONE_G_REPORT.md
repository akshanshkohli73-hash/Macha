# Milestone G report: closure and evidence

Status: **Milestone G is not complete. C.1 remains NOT APPROVED.** Several C.1 items are fixed with evidence, a few are still open, and one (D10, physical devices) has not been tested at all. This report separates what is confirmed from what is not.

## 1. Commits and branch

- Branch: `arena/b20fd95b-macha` (base `5f3ff5bcc5036def7598676381b0f49daafe9457` on `main`).
- Milestone G start commit: `489156d`.
- Last code commit: `e1923f3` (D2 root cause and fix). Later commits in this session: `b7f9d07` (M1.6, M2 display), `e68cbe7` and the removal of its diagnostic (D2), `414b45e`, `c089bf9`, `3038794`, `1b9299e`, `2b82fa9`, and earlier Milestone G commits from `b9dfd52` to `d93ee36`.
- This report is committed after `e1923f3`; its hash is the branch HEAD.

## 2. M1 completion checklist

| Item | Implementation | Evidence | Status |
|---|---|---|---|
| M1.3 shuffle and repeat | `PlaybackUiState` derives `shuffle` and `repeatMode` from the Media3 player state. | JVM `RepeatModeMappingTest` (3). Device `PlaybackStateDeviceTest.shuffleAndRepeatReachThePlaybackStateAndMatchMedia3`, passed on API 29, 30, 34 in run `49099945711`. | Confirmed |
| M1.5 speed, pure restore rule | `SpeedRestoreRule`: the saved speed is applied on service start only if the user has not chosen a speed in this run; clamped to the allowed range. | JVM `SpeedRestoreRuleTest` (4). | Confirmed (rule only) |
| M1.5 speed, DataStore persistence | `PlaybackSettingsStore` (DataStore `playback_settings`, key `playback_speed`); `SET_SPEED` writes it. | Device `PlaybackStateDeviceTest.chosenSpeedIsSavedToDataStore`, passed on all APIs. This is a write and read within one process, not a process restart. | Confirmed (in-process) |
| M1.5 real restart and restored playback | Not verified. | `recordWhetherTheServiceCanRestartInProcess` (evidence, not a pass/fail gate): `destroyedInProcess=false`, `clientCount=1` on API 29 and 34 (`screens/service-restart-api*.txt`, run `49099945711`). The service is never destroyed in-process while something holds a controller. | **Not verified** |
| M1.6 play counts, pure rule | `PlayCountRule` (no count on a paused load or a repeat-one loop); `PendingPlayCount` (a restored track counts once, when the user first starts it). | JVM `PlayCountRuleTest` (3), `PendingPlayCountTest` (8). | Confirmed |
| M1.6 play counts, live service | Device tests: `pausedQueueLoadDoesNotIncrementPlayCounts`, `pressingPlayOnARestoredTrackCountsItOnce`, `skippingToTheNextTrackCountsItOnce`, `naturalCompletionCountsTheNextTrackOnce`, `repeatOneLoopDoesNotCountAgain`. | The first three and `repeatOneLoopDoesNotCountAgain` appear in the annotation pass list for API 29, 30 and 34. The annotations truncate the pass list, so `naturalCompletion` is confirmed only by the API 34 count (51 executed, 51 passed). On API 29 and 30 one test is skipped and not yet identified; it may be this one. | Confirmed on API 34; API 29/30 pending the skip identity |

Known gap in M1.6: the count is written from a transition or the first start of a track. The history log (`PlayHistoryTracker`) is separate, so a repeat-one loop still writes one history row per loop, while the count does not change. This is intentional and documented in `PlayCountRule`.

## 3. M2 implementation and test coverage

Implemented:
- Bottom navigation with separate destinations Library, Liked and Playlists (D-N2).
- Liked tab: persistent liked list, unlike from the list, empty state ("No liked songs yet").
- Playlists tab: create (name dialog), empty state ("No playlists yet"), open a playlist.
- Playlist detail: play from the top, reorder (move up or down), remove a track, rename, delete with confirmation. Deleting a playlist keeps its songs.
- Song menu on every song row: like or unlike, add to or remove from playlists, create a playlist and add the song to it.
- Duplicate membership is rejected in the DAO (`addSongIfAbsent`); reorder and remove renumber transactionally (`PlaylistDao`, `@Transaction`).
- Rescan keeps likes, play counts and playlist order (`UserSongState`, `aRescanKeepsLikesAndPlayCounts`).
- Artists are shown as "Unknown artist" when MediaStore stores the `<unknown>` placeholder. Display only; the stored value is unchanged because lyrics lookup and recommendations use it (`DisplayArtistTest`, 4 JVM tests).

Tests (device, passed on API 29, 30 and 34 in run `49099945711`):
- `CollectionsDeviceTest`: `likeFromTheSongMenuAppearsOnTheLikedTab`, `likedTabShowsAnEmptyStateWhenNothingIsLiked`, `playlistLifecycleCreateAddReorderRenameDelete`, `likesAndPlaylistOrderSurviveALibraryRescan`.
- `LibraryDaoDeviceTest`: 14 DAO tests (ordering, reorder, rename, delete cascade, rescan, duplicates).

Known M2 limitation: the detail screen and the song rows use the tone fixtures, which have no artwork and no artist tag. Real-library behaviour (artwork, many tracks, long names) is not tested.

## 4. D2: navigation inset

**Status: FIXED with evidence, pending CI confirmation on the same commit.**

Root cause, established from the diagnostic in run `49098227902` (`ci-evidence/run-49098227902-api{29,30,34}`, `screens/navdiag-api*.txt`):
- Writing `Settings.Secure.navigation_mode` does not change the bar on any of the three images. The inset stayed identical for values 0 and 2.
- The navigation-bar interaction overlay does change the bar, immediately and without a recreate:
  - API 29 and 30: three-button 126 px, gestural 42 px.
  - API 34: gestural 63 px, three-button 126 px.
- The test was changing the wrong control, so its failure was a test-setup defect, not an app layout defect.

Fix (`e1923f3`): `NavigationInsetDeviceTest` now switches `com.android.internal.systemui.navbar.gestural` and `.threebutton`. It asserts that the gesture bar is shorter than the three-button bar, that the mini player moves with the bar, and that the footer and mini player sit above the bar with the expected gap. It restores the original overlay afterwards and writes the before and after measurements.

Measured in run `49099945711` (`ci-evidence/run-49099945711-api*/screens/nav-api*-{threebutton,gesture}-measure.txt`):

| API | Bar three-button | Bar gesture | Footer top three-button | Footer top gesture |
|---|---|---|---|---|
| 29 | 126 px | 42 px | 1790 px | 1874 px |
| 30 | 126 px | 42 px | 1790 px | 1874 px |
| 34 | 126 px | 63 px | 1790 px | 1853 px |

The footer moves with the bar on every API. The test passed on all three.

Limits: the emulator is the only device checked. Real devices with their own navigation overlays are not covered (see D10). The inset values differ between images, so the test asserts a difference, not fixed values.

## 5. D5, D6, D7, D8, D10

**D5, swipe motion: partially evidenced, OPEN.**
- Evidence: `ci-evidence/run-49098227902-api34/screens/swipe-api34-{1-rest,3-drag-held,5-settled,7-right-settled}.png` and `swipe-api34-timeline.txt`. These were reviewed visually.
- Review: at rest the mini player is full width. Under a held drag it slides left and is partly off-screen. After release it returns to rest.
- Limits: the frames are discrete screenshots, not continuous video. The timeline shows the bar moving about 0.56 of the finger distance, which looks like intended damping, but I have not confirmed that from the code. The test uses the emulator and fixture content.

**D6, exported service and custom commands: partially fixed, OPEN.**
- `LunaPlaybackService` stays exported, because system media controls and other media controllers need it.
- Custom session commands `SET_SPEED` and `SET_SLEEP_TIMER` are now offered only to controllers from Luna's own package (`3038794`). Other packages get `ERROR_NOT_SUPPORTED`.
- Verified: the notification and shade controls, which run in-process, pass on all APIs (`notificationShadeButtonsPauseResumeAndSkip`, `notificationPauseAndPlayActionsControlPlayback`).
- Not verified: no test connects a foreign controller (system media controls, Bluetooth, assistant) to check that the standard commands still work. This needs a second package or a physical device.
- Lint: the CI lint step passes. I have not re-audited the `ExportedService` finding itself.

**D7, launcher focus failures: NOT REPRODUCED in the last three runs; cause NOT established; OPEN.**
- Evidence: run `49088514142`, API 34. The failure text was "Pixel Launcher isn't responding". The ANR was `com.google.android.apps.nexuslauncher`, "Input dispatching timed out (Application does not have a focused window)". The ANR is in the system launcher, not in Luna.
- Runs `49092815758`, `49098227902` and `49099945711` passed the focus tests on API 34.
- No application change addresses this. It looks like an emulator or launcher issue. I have not proven it.

**D8, SystemUI crash: cause NOT established; OPEN.**
- The published crash summaries (`crash-summary.txt`) contain ANR and broadcast-timeout lines from other packages: Google search (`:search`), IMS, Play services and the system launcher (runs `49087326647`, `49088514142`).
- The summaries for runs `49092815758` and `49098227902` are empty on all APIs. No SystemUI FATAL EXCEPTION or `smallIcon` line appears in any published summary.
- Logcat is not published in full, and the artifacts cannot be downloaded from the sandbox. The available logs are not sufficient to establish a SystemUI crash cause.

**D10, physical devices: NOT TESTED.**
- No physical device was available in this sandbox. All device results in this report come from the Android emulator images (google_apis x86_64) on API 29, 30 and 34.
- Physical-device checks still required before C.1 can be approved: real gesture navigation and its overlays, OEM system UI and launcher, notification shade on a real device, Bluetooth and external media controllers, real music library (MediaStore), audio focus with a phone call, and battery-saving behaviour.
- Nothing in this report is marked as verified on a physical device.

## 6. CI runs

Branch `arena/b20fd95b-macha`, workflow "Android CI".

| Run | Commit | Build, lint, unit (JDK 17, SDK 35) | API 29 | API 30 | API 34 | Notes |
|---|---|---|---|---|---|---|
| 49098227902 | `b7f9d07` | pass | 1 failed (D2) | 1 failed (D2) | 1 failed (D2) | Diagnostic run; 52 executed |
| 49099945711 | `e1923f3` | pass | 51 executed, 50 passed, 1 skipped, 0 failed | 51 executed, 50 passed, 1 skipped, 0 failed | 51 executed, 51 passed, 0 skipped, 0 failed | Final code commit |

The one skipped test on API 29 and 30 is not identified. Candidates are the two classes that call `Assume`, `NavigationInsetDeviceTest` and `NotificationPermissionTest`, but I have not confirmed which one. This must be resolved before C.1.

Earlier runs in this milestone are listed in the session history: `49085967693`, `49087326647`, `49088514142`, `49090070252` (compile failure, fixed in `3038794`), `49090255905`, `49092815758`.

Repeat runs: the API 34 notification test timed out in run `49090255905`. The same commit was run again (`414b45e`, run `49092815758`), and that test passed. This is recorded as an unexplained flake, not dismissed as a known cause.

## 7. Screenshots and evidence locations

Evidence is on the `ci-evidence/run-<id>-api<N>` branches of `origin`.

- Liked empty state: `run-49098227902-api34/screens/collections-liked-empty-api34.png`
- Playlists empty state: `run-49098227902-api34/screens/collections-playlists-empty-api34.png`
- Playlists with one playlist: `run-49098227902-api34/screens/collections-playlists-api34.png`
- Liked with one song: `run-49098227902-api34/screens/collections-liked-api34.png`
- Playlist detail after rename and reorder ("Long drive", tone-b first, "Unknown artist"): `run-49098227902-api34/screens/collections-detail-api34.png`
- Navigation footers: `run-49099945711-api{29,30,34}/screens/nav-api*-{threebutton,gesture}-footer.png` and the matching `-measure.txt`
- D2 diagnostic: `run-49098227902-api{29,30,34}/screens/navdiag-api*.txt`
- Swipe frames (D5): `run-49098227902-api34/screens/swipe-api34-*.png` and `swipe-api34-timeline.txt`
- Restart evidence: `run-49099945711-api{29,34}/screens/service-restart-api*.txt`

## 8. Known bugs and limitations

1. Real service restart is not verified. The service is never destroyed in-process, so restore-on-new-service is covered only by the pure rule test.
2. One device test is skipped on API 29 and 30, and it is not yet identified.
3. The D6 external-controller path is not tested.
4. D7 cause is not established. D8 cause is not established. Logcat is not available in full.
5. D10 physical-device verification has not been done.
6. Artists are shown as "Unknown artist" for display only. The stored `<unknown>` value is kept.
7. The M2 screens are tested with fixture tones only. No artwork, no real library.
8. A repeat-one loop writes one history row per loop, while the play count does not change.
9. The per-test names in the CI annotations are truncated. Full results are in the Gradle XML, which the sandbox cannot download.

## 9. Can C.1 be approved?

**No. C.1 remains NOT APPROVED.**

Items with evidence: D2 (fixed, emulator only), M1.3, M1.5 (rule and in-process persistence), M1.6 (rules and live service on API 34), and the M2 functionality above.

Items without a closed result: D5 (partial), D6 (partial), D7 (open), D8 (open), D10 (not tested), the M1.5 real-restart check (not verified), and the identity of the skipped test.

Before C.1 can be reconsidered, the owner would need: the skipped test identified and passing; an external-controller check for D6; a physical-device run for D10; a root cause or a documented limit for D7 and D8; and a full CI pass on the final commit. The owner decides approval, not this report.

## 10. Next milestone

Close the open items above (skip identity, external controller, D7 and D8 causes, real-device run), then present C.1 for owner review. No new feature work is planned in this milestone.
