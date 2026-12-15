# Macha UI audit (UI development phase 1A)

Audit basis: branch `arena/b20fd95b-macha`, HEAD `800055f` (Milestone G report), inspected at the start of UI phase 1. Source files and test names were read directly from the repository. Device evidence is recorded in `docs/MILESTONE_G_REPORT.md` and the `ci-evidence/run-<id>-api<N>` branches. Individual screenshot filenames are not listed here unless they were checked.

## Status key

- **COMPLETE**: the UI exists, is connected to working logic, and has device or unit evidence.
- **PARTIAL**: the UI exists, but part of its behaviour is missing, unconnected, or unverified.
- **NOT IMPLEMENTED**: no UI. Any backing logic is listed separately.
- **NOT VERIFIED**: code exists, but no evidence shows it works on a device.

## Navigation and shell

| Area | Status | Evidence | Missing | Files |
|---|---|---|---|---|
| Bottom navigation: Library, Liked, Playlists (D-N2) | COMPLETE | `NavigationInsetDeviceTest` (footer and nav geometry on API 29, 30, 34; run `49099945711`, per the Milestone G report). `AppStartupTest`. | Only three destinations. No Albums, Artists, History, Settings. | `app/.../ui/LunaApp.kt` |
| Edge-to-edge and system-bar insets | COMPLETE for the bottom bar | D2 test passes on all three APIs. Footer moves with the bar (1790 px three-button, 1874 px gesture on API 29). | Checked on the emulator only. Not checked on a physical device (D10). | `MainActivity.kt`, `LunaApp.kt` |
| Top bar and app title | NOT IMPLEMENTED | Library shows a plain title text. | No consistent top bar, no search, no actions. | `ui/LibraryScreen.kt` |
| Back handling | PARTIAL | Playlist detail back is handled (`BackHandler`). | Nothing else needs it yet. | `LunaApp.kt` |

## Library

| Feature | Status | Evidence | Missing | Files |
|---|---|---|---|---|
| Songs list (device scan, rows, play from row) | COMPLETE | `PlaybackDeviceTest` and `AppStartupTest` cover playback from the library. No dedicated scan device test was found; scan behaviour is NOT VERIFIED on a device. | No sorting, no filtering. | `ui/LibraryScreen.kt`, `ui/LibraryViewModel.kt` |
| Scan states: loading, empty, permission denied, error | PARTIAL | Scan status text; permission prompt via `NotificationPermissionTest` and `AppStartupTest`. | Permission-denied explanation with a Settings link is not implemented (spec §6). Empty state copy differs from the spec. | `ui/LibraryScreen.kt`, `ui/Permissions.kt` |
| Albums | NOT IMPLEMENTED | `LibraryRepository.albums()` exists. | No screen. | `core/domain/.../LibraryRepository.kt` |
| Artists | NOT IMPLEMENTED | `LibraryRepository.artists()` exists. | No screen. | same |
| Search | NOT IMPLEMENTED | none | Entire feature. | none |
| Song row actions (like, menu) | COMPLETE | `CollectionsDeviceTest.likeFromTheSongMenuAppearsOnTheLikedTab`, passing on all APIs. | | `ui/CollectionsScreens.kt` (`SongRow`, `SongActionsSheet`) |

## Liked

| Feature | Status | Evidence | Missing | Files |
|---|---|---|---|---|
| Liked list, unlike, empty state | COMPLETE | `CollectionsDeviceTest` (liked empty state test present). Screenshots from the Milestone G report. | Play-all button. | `ui/CollectionsScreens.kt` |
| Loading and error states | PARTIAL | Error message with dismiss exists in code. | Retry is not offered. No device evidence for the error path. | `ui/CollectionsViewModel.kt` |

## Playlists

| Feature | Status | Evidence | Missing | Files |
|---|---|---|---|---|
| Playlist list, create, empty state | COMPLETE | `CollectionsDeviceTest` (playlist lifecycle tests). | | `ui/CollectionsScreens.kt` |
| Playlist detail: play, reorder, remove, rename, delete | COMPLETE | `CollectionsDeviceTest`; Milestone G report records detail screenshots after rename and reorder. | Drag-to-reorder: only up and down buttons. | `ui/CollectionsScreens.kt` |
| Duplicate membership | COMPLETE | `LibraryDaoDeviceTest.addingASongTwiceKeepsOneRowAndItsPlace`. | | `core/data/.../MusicDaos.kt` |

## Mini player

| Feature | Status | Evidence | Missing | Files |
|---|---|---|---|---|
| Show current track, play/pause, previous, next | COMPLETE | `MiniPlayerDeviceTest.miniPlayerShowsRealPlaybackAndSkipsTracks`. | | `core/design-system/.../LunaMiniPlayer.kt`, `ui/MiniPlayer.kt` |
| Swipe to skip | COMPLETE | `MiniPlayerGestureFramesTest` (swipe frames on API 34, listed in `docs/MILESTONE_G_REPORT.md`). | Continuous motion not recorded. | `MiniPlayerSwipe.kt` |
| Tap to open Now Playing | COMPLETE (corrected in Stage C) | Device test `miniPlayerTapOpensNowPlayingAndBackClosesIt`, CI run 49559690744 on `4721e2c`. | Earlier entry was stale. | `LunaMiniPlayer.kt`, `ui/MiniPlayer.kt` |

## Now Playing (D-N1, approved)

| Feature | Status before phase 1B | Evidence | Files |
|---|---|---|---|
| Dedicated full-screen Now Playing | NOT IMPLEMENTED | No composable or route existed. | `docs/V1_UI_ARCHITECTURE.md` §5 (requirements) |
| Artwork (large) with fallback | NOT IMPLEMENTED | `LunaArtwork` and `ArtworkPalette` exist in the design system, unused on a full screen. | `core/design-system/.../LunaComponents.kt` |
| Title, artist, album | NOT IMPLEMENTED | Album is in the `Song` model. | `core/domain/.../MediaModels.kt` |
| Seek bar, elapsed and total time | NOT IMPLEMENTED | `PlaybackConnection.seekTo` exists and is unused by any UI. | `core/playback/.../PlaybackConnection.kt` |
| Transport: previous, play/pause, next | PARTIAL (mini player only) | Mini player device test. | `ui/MiniPlayer.kt` |
| Shuffle and repeat | PARTIAL (no UI) | `PlaybackConnection.setShuffle/setRepeat`; device test `shuffleAndRepeatReachThePlaybackStateAndMatchMedia3`. | `PlaybackConnection.kt` |
| Like toggle | PARTIAL (in rows, not in Now Playing) | `CollectionsViewModel.setLiked`. | `ui/CollectionsViewModel.kt` |
| Speed | PARTIAL (no UI) | `PlaybackConnection.setSpeed`; persisted and tested (`speedChangeDoesNotChangePitch`, `chosenSpeedIsSavedToDataStore`). | `PlaybackConnection.kt` |
| Queue | PARTIAL (no UI) | `PlaybackConnection.seekToQueueItem/removeFromQueue/moveInQueue` exist. No UI calls them. | `PlaybackConnection.kt` |
| Lyrics | NOT IMPLEMENTED (no UI) | `LyricsRepository`, `LrcParser`, `LyricTrack.lineIndexAt`, `LyricsDao` exist. Remote providers are gated by `allowRemote`, but no setting controls it. | `core/lyrics/...`, `core/lyrics-core/...` |
| Equalizer | NOT IMPLEMENTED (no UI) | `DspController` (setBaseEq, setBassBoostDb, setEnabled, state) is applied to playback (`LunaRenderersFactory`). `EqPresets.all()` exists. No UI calls it. `EqProfileEntity` is unused. | `core/audio-dsp/...`, `core/dsp-core/...` |
| Sleep timer | PARTIAL (no UI) | `PlaybackConnection.setSleepTimer`, `sleepTimerRemainingMs`. No test was found for the sleep timer. | `PlaybackConnection.kt` |
| Add to playlist | PARTIAL | Song actions sheet exists in Library and Liked rows. | `ui/CollectionsScreens.kt` |
| Loading state (first item, buffering) | NOT IMPLEMENTED | `NowPlaying` has no buffering flag. | `core/domain/.../PlaybackModels.kt` |
| Error state (stream or file) | NOT IMPLEMENTED | No `onPlayerError` handling anywhere in the app or playback modules. | `core/playback/...` |
| Ended state ("Queue finished") | NOT IMPLEMENTED | No ended flag. | `core/playback/...` |
| Empty state ("Play from Library") | NOT IMPLEMENTED | | |
| Restoring saved queue (paused) | COMPLETE (playback) | `PlaybackStateDeviceTest.pausedQueueLoadDoesNotIncrementPlayCounts`; `QueuePersistence`. No UI shows the restored queue yet. | `core/playback/.../QueuePersistence.kt` |
| Tabs: Now, Lyrics, Queue | NOT IMPLEMENTED | | |
| Overflow: Equalizer, sleep timer, add to playlist | NOT IMPLEMENTED | | |
| Accessibility: content descriptions, state announcements, 48 dp targets | NOT IMPLEMENTED | | |
| Large-screen two-column layout | NOT IMPLEMENTED | | |

## Other screens and features (from the roadmap)

| Screen | Status | Evidence | Files |
|---|---|---|---|
| History (recently played, most played) | NOT IMPLEMENTED | `LibraryRepository.recentlyPlayed/mostPlayed` and play history are recorded (`PlaybackDeviceTest.finishedTrackWritesHistoryWithListenedDuration`). No screen. | |
| Settings (remote lyrics, EQ import, storage) | NOT IMPLEMENTED | none | |
| Equalizer full screen with presets and profiles | NOT IMPLEMENTED | Presets exist in code. Named profiles table exists but is unused. | `core/dsp-core/.../ParametricEQ.kt` |
| Lyrics editor (manual lyrics) | NOT IMPLEMENTED | `LyricsRepository.saveManualLyrics` exists. | `core/lyrics/.../LyricsRepository.kt` |
| Glass design system and themes | COMPLETE | `ComponentsSmokeTest` (design-system androidTest), `GlassSurfaceScreenshotTest` (app androidTest); `ArtworkTintPolicyTest`, `ContrastTest`, `GlassTierPolicyTest` (JVM tests in `core/design-system`). | `core/design-system/...` |
| Notifications (media controls) | COMPLETE | `PlaybackDeviceTest` (notification shade buttons and pause/play actions). Shade screenshots are recorded in `docs/C1_REMEDIATION_REPORT.md`. | `core/playback/...` |
| Permissions and first-run prompts | PARTIAL | `NotificationPermissionTest`. Denial path is not verified on a device. | `ui/Permissions.kt` |

## Verification status

- Compose UI tests run on API 29, 30 and 34 emulators in CI.
- No physical device has been tested (D10 is open). Any statement about real-device behaviour is not verified.
- Screenshots exist for several screens in the `ci-evidence` branches. No Now Playing screenshot exists yet. Phase 1B must capture its own "before" set (none was possible without a build; see the report).

## Gaps that block a complete Now Playing

1. Playback error state: the playback layer has no error handling. Added in phase 1B (`PlaybackConnection`, additive).
2. Buffering and ended states: the playback snapshot has no flags for them. Added in phase 1B (additive fields on `NowPlaying`).
3. Lyrics remote lookup: no setting controls `allowRemote`. Phase 1B keeps remote lookup off and says so in the UI.
4. Equalizer: the DSP controller is reachable, but the DSP state is restored only when the service starts (see `docs/EQ_INTEGRATION_POINTS.md`).

## Phase 1B status (Now Playing implementation)

Build and test status: **NOT VERIFIED.** The sandbox has no JDK, Android SDK or Gradle distribution, and it can only reach GitHub, npm and PyPI. The new code was checked by reading it against the existing signatures, not by compiling it.

Added in phase 1B:

- `ui/NowPlayingScreen.kt`: full-screen layer with artwork (`LunaArtwork` fallback), title, artist and album, like toggle, seek bar, previous, play/pause and next, shuffle, repeat, speed steps, lyrics and queue tabs, and empty, loading, not-found, failure and error-banner states. Two columns at 600 dp or wider and in landscape. Insets come from `WindowInsets.systemBars`.
- `ui/NowPlayingViewModel.kt`: calls only existing APIs (`PlaybackConnection`, `LibraryRepository.setLiked`/`likedSongs`, `LyricsRepository.lyricsFor(allowRemote = false)`).
- `ui/NowPlayingPolicy.kt`: pure rules (layout choice, repeat cycle, time format, speed steps, lyric states).
- `app/src/test/.../NowPlayingPolicyTest.kt`: JVM tests for those rules (not run).
- `LunaMiniPlayer` gets an optional `onOpen` tap target. `MiniPlayer` and `LunaApp` pass it. Back closes Now Playing first.

Not implemented in phase 1B (shown as absent, not as placeholders):

- Equalizer access (`DspController` exists, no UI).
- Sleep timer control (`PlaybackConnection.setSleepTimer` exists, no UI).
- Queue reorder (`moveInQueue` exists, no UI).
- Playback error state. Playback has no error handling, and the playback layer was not changed.
- Buffering and ended states. The snapshot has no fields for them.
- Remote lyrics. No setting enables them, so lyrics are local only.
- Device tests for Now Playing, and before and after screenshots.
