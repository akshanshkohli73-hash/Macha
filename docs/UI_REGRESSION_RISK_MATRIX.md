# UI regression risk matrix

Status: planning. Each row names a behaviour that must keep working, the UI work that could break it, how likely that is, the test that catches it today, and the test to add. Protected areas come from the user's constraints: playback service, MediaSession, `PlaybackConnection`, Room schema and migrations, likes, playlists, history and play counts, queue state, audio focus, shuffle/repeat/speed persistence, and DSP infrastructure.

Likelihood and impact: H, M, L. "Existing test" lists the test seen in the repository or CI history; "NOT FOUND" means no test was located in this audit.

## 1. Protected behaviour

| ID | Behaviour | Risk from UI work | Likelihood | Impact | Existing test | Test to add or extend | Phase |
|---|---|---|---|---|---|---|---|
| R-1 | Play, pause, next, previous | Transport moved or re-wired | M | H | `NowPlayingDeviceTest.playPauseNextPreviousAreRealPlaybackCommands` | Keep; add bounds check after D2 layout fix | R1, R4 |
| R-2 | Seek drag-then-commit | Seek component moved to design system (R3) changes commit timing | M | H | `NowPlayingDeviceTest.seekShuffleRepeatAndSpeedChangePlayback` | Keep unchanged after extraction | R3 |
| R-3 | Shuffle, repeat cycle (OFF, ALL, ONE) | Chip or button change re-maps state | M | M | Same test; `NowPlayingPolicyTest` (repeat cycle) | Keep | R1, R3 |
| R-4 | Speed persistence across restarts | Speed chips re-laid out (D1) or speed row rebuilt with a new default | M | H | Same test (speed set). Restore-on-service-start: `PlaybackStateDeviceTest` (queue) only | **Add**: speed set, restart service, speed restored | R1 |
| R-5 | Like toggle writes to library | Like button moved, or list re-composed (like timing flake seen on API 29/30) | M | H | `NowPlayingDeviceTest.likeToggleWritesTheLibrary`, `CollectionsDeviceTest.likeFromTheSongMenuAppearsOnTheLikedTab` | Keep. Fix waits only, not the write path | R3, R5 |
| R-6 | Playlist create, rename, delete with confirm | Dialog extraction (R3) changes confirm flow | M | M | `CollectionsDeviceTest` (playlist tests) | Keep; confirm delete still requires confirm | R3 |
| R-7 | Add and remove playlist songs | Remove button added to song menu (R5) calls wrong ID | L | H | NOT FOUND for remove in UI | **Add**: remove from playlist updates the playlist and the count | R5 |
| R-8 | Play counts and history increment once per play | New Play and Shuffle in playlist header (R5) starts playback twice or counts a skip | M | H | `PlaybackStateDeviceTest.pausedQueueLoadDoesNotIncrementPlayCounts` | **Add**: header Play increments count once; paused restore does not | R5 |
| R-9 | Queue state: order, index, restore paused | Reorder and remove UI (R4) call the wrong index, or restore starts playing | M | H | `PlaybackStateDeviceTest` (paused restore); queue tab test | **Add**: reorder via UI matches `moveInQueue` result; restore stays paused after UI change | R4 |
| R-10 | Queue tap seeks to item | Queue list re-keyed; tap maps to the wrong index | M | M | `NowPlayingDeviceTest.queueTabShowsTheQueueAndTappingAnItemSeeksToIt` | Keep | R4 |
| R-11 | Audio focus (duck, pause on loss) | UI change should not touch focus. Risk comes only if the play button is wired to a new path | L | H | NOT FOUND in this audit | **Add** (manual or instrumented): focus loss pauses; regain does not auto-resume unless that is the existing rule | R4 (if any transport change) |
| R-12 | MediaSession and notification controls | Notification shade flake on API 29 (`MiniPlayerDeviceTest` at "shade Pause") is already open | M | M | `MiniPlayerDeviceTest.miniPlayerShowsRealPlaybackAndSkipsTracks` (flaky on API 29) | Investigate root cause (R1). Do not change service code | R1 |
| R-13 | Mini player hidden while Now Playing open; tap opens | Mini player wiring in `LunaApp.kt` changed by new nav | M | M | `miniPlayerTapOpensNowPlayingAndBackClosesIt` | Keep | R4, R5 |
| R-14 | Lyrics: remote lookup off (`allowRemote = false`) | Lyric UI calls remote provider by mistake | L | H | NOT FOUND (no test asserts the flag) | **Add** unit test on `NowPlayingViewModel`: lyrics called with `allowRemote = false` | R4 |
| R-15 | Lyrics synced highlight and manual save | Synced view rewritten (R4) changes line index logic | M | M | NOT FOUND (no fixtures) | **Add** fixtures and tests for `LyricTrack.lineIndexAt` through the view | R4 |
| R-16 | Sleep timer cancels and expires | Timer UI added (R4) sends `setSleepTimer(0)` by default | M | M | NOT FOUND for the UI. Playback test NOT FOUND | **Add**: set, expire, cancel; no sleep timer change without the user | R4 |
| R-17 | EQ enable and presets persist across service restart | Equaliser screen (R6) writes state on the wrong call, or restore-on-start gap is worsened | M | H | `DspSettingsDeviceTest` (`app/src/androidTest`); `DspControllerRestoreTest` (`core/audio-dsp/src/test`) | Keep; add a UI test that the screen reflects restored state | R6 |
| R-18 | DSP infrastructure unchanged | UI change accidentally edits `dsp-core` or `audio-dsp` | L | H | Module tests | Code review rule: R1–R8 must not touch `core/dsp-core`, `core/audio-dsp` | All |
| R-19 | Room schema and migrations | A UI change that adds a column or field to an entity | L | H | Room schemas are exported to `core/data/schemas` (`room.schemaLocation` in `core/data/build.gradle.kts`). No DAO or migration test was found in this audit | Rule: no entity change in UI phases. Add a CI check that `core/data/schemas` is unchanged in UI PRs | All |
| R-20 | Glass tier and reduce transparency | `reduceTransparency` setting maps to `OPAQUE`; wrong tier on API 29 (Mi A2) | M | L | `GlassTierPolicyTest`, `ContrastTest` | Add: OPAQUE when setting on, on API 29 device | R6 |
| R-21 | Permissions flow (audio, notifications) | Onboarding card (R7) blocks or changes the grant call | M | H | `NotificationPermissionTest`, `AppStartupTest` | Keep; add denied-state test | R7 |
| R-22 | Empty and error states (library scan, playlists, liked) | Shared components change messages or hide the empty state | M | L | `CollectionsDeviceTest` (empty states) | Keep | R3 |
| R-23 | Tab navigation and back behaviour (Playlists detail back) | New navigation (R5 albums and artists) breaks `BackHandler` on playlist detail | M | M | `NavigationInsetDeviceTest` (tabs) | **Add**: back from playlist detail returns to list; back from album returns to albums | R5 |
| R-24 | Bottom bar and mini player clearance (`miniClearance`) | Scrolling content covered by mini player after layout change | M | M | `NavigationInsetDeviceTest` | Keep; add a last-row-visible test per list | R3, R5 |
| R-25 | Landscape Now Playing usable | D2 fix or later tablet layout change regresses landscape | M | M | `landscapeLayoutKeepsNowPlayingOpenAndUsable` (checks enabled, not visible) | **Strengthen** to bounds (R1) | R1 |
| R-26 | Font scale and touch targets | New chip sizes clip at larger font scale | M | M | NOT FOUND | **Add**: font scale 1.5 and 2.0, chips and transport inside root | R8 |
| R-27 | Artwork backdrop: contrast and performance | Blur on the UI thread; scrim too light; crossfade > 320 ms | M | M | `ArtworkTintPolicyTest`, `ContrastTest` (partial) | Add: decode off main thread (code review); contrast test on backdrop | R4 |
| R-28 | Reduce motion | New animations ignore `LocalReduceMotion` | M | L | Mini player marquee and spring (partial) | **Add** a test per new animation: reduce motion disables it | R3, R4 |
| R-29 | Apache/GPL headers and manifest | Adapted file lacks header or manifest entry | M | H (licence) | Manual review | Checklist in each PR: header kept, entry in `SOURCE_MANIFEST.md` | All |
| R-30 | minSdk change breaks API 24–25 paths that are still used | Removing `SDK_INT` guards without checking | M | M | Unit tests (`GlassTierPolicyTest`) | R2 PR: CI on API 26; remove only dead branches | R2 |

## 2. Reference code risk (per adoption)

| Candidate (licence audit §7) | Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|---|
| C1 Artwork blur (Vivi) | Main-thread decode; memory on large artwork; Coil 3 API differences (Coil 3.0.4 vs reference 3.3.0) | M | M | Decode on `Dispatchers.Default`; downscale before blur; test on API 29 |
| C2 Blurred backdrop (Vivi) | Crossfade longer than 320 ms; no reduce-motion | M | L | Use `LunaMotion` token; reduce motion path |
| L7 Swipe actions (Mochy, no header) | Depends on Mochy queue, download, Toast; gesture conflicts with the mini player swipe and the system back gesture | H | M | Reimplement from pattern; no code copy; gesture test on API 29 |
| E1 Echo glass (API 31) | Using it would bypass the tier policy | M | M | Do not adopt (rejected in matrix) |
| E2 Echo backdrop (Apache, upstream unverified) | Unverified provenance; large shader code; API 31+ | H | H | Reject for now |
| E13 Echo DSP-like files | Provenance unknown; any change could alter DSP output | M | H | No change (rule R-18) |

## 3. Device coverage

| Device or API | Currently tested in CI | Required for this plan | Gap |
|---|---|---|---|
| API 29 (Mi A2 target) | Yes (device job) | Yes, primary | None in CI. The physical device itself is not yet verified (`UI_AUDIT.md`: "D10 open") |
| API 30 | Yes | Yes | None |
| API 34 | Yes | Yes | None |
| API 26 | No | Yes after R2 | Add CI job (R2, needs approval) |
| API 24–25 | No | Removed by R2 if approved | — |
| Physical Mi A2 | No (manual) | Yes before R1 is closed | Manual run; label the APK as a physical-device testing build |

## 4. Rules for every UI PR (from this matrix)

1. Name the protected rows (R-*) the PR can touch, and run their tests.
2. Do not change `core/playback`, `core/data` entities, `core/dsp-core`, `core/audio-dsp`, or the Room schema in a UI PR. Each of those needs its own review.
3. Any adapted file: header kept, manifest entry added or updated, reference SHA recorded.
4. New animation: use `LunaMotion`, honour reduce motion, cap at 320 ms.
5. New control: must call an existing API. If it does not, it is not added.
6. Device tests must assert visibility or bounds, not only "enabled" (R-25 shows why).
7. Keep the minSdk change and the API 26 CI job in separate PRs.
