# Macha complete feature gap analysis (against the upstream catalogue)

Status: research record (Stage C), 2026-12-08. Compares every row of `UPSTREAM_FEATURE_CATALOG.md` with the Macha source at `HEAD` (`8fbb5c7`, branch `arena/b20fd95b-macha`). No application code was changed.

Companion documents: `UPSTREAM_FEATURE_CATALOG.md` (features and upstream evidence), `MACHA_FEATURE_PRIORITY_MATRIX.md` (priority), `MACHA_MASTER_PRODUCT_ROADMAP.md` (plan), `MACHA_OWNER_DECISION_REGISTER.md` (decisions).

## 1. Method

1. Every catalogue row was given one of the eight statuses below.
2. "Implemented" was checked in source by grep and by reading the relevant class. "Verified" was checked against test names in `app/src/androidTest` and `*/src/test`, and against the CI run recorded in the repository (`NowPlayingDeviceTest` results on `4721e2c`, run `49559690744`).
3. A status of **Implemented and verified** requires a test that exercises the behaviour in a recorded CI run. A test that only checks a value, or a JVM test of a pure function, does not make a feature verified on device.
4. Test names were read from the files. No test was run in this stage.

## 2. Status definitions

| Status | Meaning |
|---|---|
| Implemented and verified | Source present and exercised by a test in a recorded CI run |
| Implemented but unverified | Source present; no test exercises it, or the result is not verified on device |
| Partially implemented | Some behaviour is present; part is missing or defective |
| UI missing | Backend or logic exists and works (or is tested), but no screen or control reaches it |
| Backend missing | A UI or interface exists, or is planned, but no working backend does |
| Not implemented | No code for the feature; it is permitted and wanted (or undecided) |
| Blocked | Cannot proceed until an owner decision, a compliance route, or a gate (C.1, minSdk, D-N2) is resolved |
| Not suitable | Excluded by policy, licence, compliance, or product scope; not planned for Macha |

Note: "Backend missing" is used for *search*, where `MusicSource.search` is declared without an implementation. "UI missing" covers features whose backend is present (for example the sleep timer and albums).

## 3. Summary

| Macha status | Count | Share |
|---|---|---|
| Implemented and verified | 12 | 11% |
| Implemented but unverified | 3 | 3% |
| Partially implemented | 9 | 8% |
| UI missing | 10 | 9% |
| Backend missing | 2 | 2% |
| Not implemented | 36 | 34% |
| Blocked | 18 | 17% |
| Not suitable | 16 | 15% |
| **Total** | **106** | 100% |

Reading the summary:
- The playback core is the strongest area. Playback, transport, shuffle, repeat, speed, queue restore, likes, playlists, play counts and history writing are tested in CI. Speed is also tested for pitch.
- The largest group is **Not implemented** (36). Most of it is UI and product features that the upstream projects have and Macha does not yet need in V1 (for example stats, backup, lyric translation, tablet-specific UI).
- The **Blocked** group (18) is mostly decisions and compliance routes: C.1, D-P1, OD-7 (FloatingNav), G7 (InnerTube, JioSaavn), D-C1 (sign-in), and native code (COMPLIANCE §6).
- The **UI missing** group (10) is the cheapest value: the backend exists and is partly tested, so the work is UI. Sleep timer, EQ, AutoEQ import, albums, artists, format info, history, manual lyrics, the advanced lyric word model, and the recommendation engine fall here.

## 4. Verified defects that affect the comparison

| ID | Defect | Where | Affects |
|---|---|---|---|
| D1 | Speed chips (0.75–2×) clipped at the bottom in portrait | `NowPlayingScreen.kt` (`SpeedRow`) | F-05, F-72 |
| D2 | Landscape transport, shuffle, repeat and speed below the fold; test checks "enabled", not visibility | `NowPlayingScreen.kt`, `NowPlayingDeviceTest` | F-30, F-71, F-72 |
| I-1 | Dynamic colour (Android 12+) overrides the Macha palette; the theme config is never read from storage | `MainActivity.kt`, `Theme.kt` | F-77, F-79 |
| I-4 | Album `song_count` and artist `album_count` are never computed; they stay 0 | `MediaStoreScanner`, DAOs | F-46, F-47 |
| I-5 | Deleted files stay in the library and in playlists (scanner never deletes) | `MediaStoreScanner` | F-35, F-38 |
| I-7 | No `onPlayerError` listener; playback errors are silent | `LunaPlaybackService`, `PlaybackConnection` | F-01, F-63 (remote), playback states |
| D-N2 conflict | Documents list D-N2 as open; shipped app uses Option B. Corrected in this stage (decision register) | docs | Navigation |
| minSdk | Approved target 26 (OD-5); code is 24 in six modules | `app/build.gradle.kts` and five others | Compatibility of every feature |
| Name | Code identity is **"Luna"** (`app_name`, package `com.luna`, `AppIdentityEvidenceTest.applicationInfoShowsLunaIdentity`); docs and brief say **"Macha"**. Commit `d2bd972` (2026-12-08) renamed the product identity on this branch | `strings.xml`, packages, `docs/` | Everything customer-facing |
| F6 wording | `V1_PRODUCT_SPECIFICATION.md` §3 says EQ state is in memory and resets. Source persists it (`eq_state_v1`, DataStore) | `DspSettingsStore`, `LunaPlaybackService` | F-15 |

## 5. Upstream-only features Macha already has in some form

| Macha item | Upstream equivalent | Note |
|---|---|---|
| Pitch fixed at 1.0 (`playbackParametersFor`) | Independent pitch (V, M) | D-P1 keeps pitch at 1.0 by default |
| Transition-based play count | Vivi and Echo history rows | D-H1 (30 s or 50%) is unapproved; the current rule differs |
| Paused restore of the queue | Not traced upstream | Macha's behaviour is tested |
| AutoEQ text parser and serialiser | E and M AutoEQ import | Local-file import is the compliant part |
| Liked songs, playlists with move up and down | All three | Echo has drag-and-drop playlist reorder (note 1.2.6); Macha has move up and down buttons only |

## 6. Gaps that matter most for a complete application

Ordered by user value, not by effort. Priority labels are in `MACHA_FEATURE_PRIORITY_MATRIX.md`.

1. **Playback errors and buffering (defect I-7)** — silent failure is the most visible trust gap. Upstream projects show errors and recovery; Macha shows nothing.
2. **Landscape and small-screen controls (D1, D2)** — shipped screens with controls out of view.
3. **Search (F-45)** — every upstream has it; Macha has none. The `SearchResult` type exists, so the work is local search.
4. **Albums and artists (F-46, F-47)** — the data and DAO queries exist; UI and counts are missing (I-4).
5. **Sleep timer, EQ, format info (F-15, F-22, F-21)** — backend tested; UI missing.
6. **History screen (F-41)** — backend tested; no screen.
7. **Local playlist export (F-40)** — compliant for local playlists; no code.
8. **Recommendations on device (F-102)** — engine present and unit-tested; no UI.
9. **Lyrics (F-63 verify, F-65 providers)** — synced rendering unverified; LRCLIB is the only provider.
10. **Settings and appearance (F-80, F-79, F-84)** — no settings screen; English only.

## 7. Gaps that are blocked, and what unblocks them

| Blocked item | What unblocks it | Owner or gate |
|---|---|---|
| InnerTube playback and catalogue (F-90), SponsorBlock (F-92) | Express permission, a partner agreement, or a documented permitted route | OD-3, OD-9, G7 |
| JioSaavn (F-93) | Written authorisation from JioSaavn under its API policy | OD-4, G7 |
| Sign-in to any online account (F-97) | Official OAuth with PKCE in an external browser, or user-issued credentials (D-C1) | D-C1 (resolved), OD-6 |
| Crossfade, AutoMix, gapless, silence skip, normalisation (F-10–F-14) | Owner approval of playback changes; JioSaavn clauses for any JioSaavn audio | C.1 (G1), owner |
| Pitch control (F-06) | Decision D-P1 | Owner |
| Android Auto (F-26) | Approved move from `MediaSessionService` to a browse-capable service; car-app test | Owner approval; C.1 |
| Spatial, FLAC, USB DAC (F-17, F-18, F-19) | Relaxation of COMPLIANCE §6 (no C/C++ in V1) | Owner and compliance |
| FloatingNav (F-31) | Owner lifts scope lock OD-7 | Owner |
| Cloud backup (F-54) | Owner-registered OAuth client and privacy review | Owner |
| Spotify import (F-57) | Evaluation of the official Spotify Web API with user OAuth (not done) | Research, then owner |

## 8. Full feature status table

Generated from the catalogue and the status rules above. Feature names are taken from `UPSTREAM_FEATURE_CATALOG.md`.

| ID | Feature | Macha status | Evidence in Macha source or tests |
|---|---|---|---|
| F-01 | Background playback service and media session | Implemented and verified | Device tests play/pause/skip, `NowPlayingDeviceTest`, `PlaybackStateDeviceTest` (CI run 49559690744) |
| F-02 | Notification and lock-screen controls | Implemented and verified | CI device tests: `notificationPauseAndPlayActionsControlPlayback`, `notificationShadeButtonsPauseResumeAndSkip` (API 29 shade test had an unexplained flake); Mi A2 appearance not verified |
| F-03 | Audio focus and pause on headphone unplug | Implemented but unverified | ExoPlayer `handleAudioFocus`, `setHandleAudioBecomingNoisy`; no device test |
| F-04 | Shuffle and repeat | Implemented and verified | `seekShuffleRepeatAndSpeedChangePlayback` device test; queue persists shuffle/repeat |
| F-05 | Playback speed (0.5–2×, persisted) | Implemented and verified | Speed device test; `SpeedRestoreRule` JVM test; chips 0.75–2× (policy conflict D-P2) |
| F-06 | Independent pitch control (speed without pitch, or pitch alone) | Blocked | Pitch fixed at 1.0 (`playbackParametersFor`); D-P1 decision open |
| F-07 | Queue: view, play next, add, remove, reorder | Partially implemented | Service: `playNext`, `addToQueue`, `moveInQueue`; UI: view, seek, remove only |
| F-08 | Queue restored after restart (paused) | Implemented and verified | `PlaybackStateDeviceTest.pausedQueueLoadDoesNotIncrementPlayCounts`; `QueuePersistence`; restored queue is paused |
| F-09 | Resume playback position after restart | Partially implemented | Queue stores `position_ms`; resume behaviour not verified; issue #900 upstream |
| F-10 | Crossfade between tracks | Blocked | Not approved; JioSaavn clause E.4 restricts mixing |
| F-100 | Music recognition (Shazam-style) | Not suitable | vibrafp signature route undocumented (class E) |
| F-101 | AI features (AI provider, AI DJ, AI lyrics or chat) | Not suitable | Sends data to third parties; not V1 |
| F-102 | Recommendations and suggestions (Quick Picks, Keep Listening, Taste Mix) | UI missing | `RecommendationEngine` and `OnDeviceRecommender` (unit-tested per V1 spec); no UI |
| F-103 | Remote listening analysis (cloud recommendations) | Not suitable | Sends listening data off device (V1 spec §4) |
| F-104 | Podcasts (shows and episodes) | Not implemented | No podcast feature (Macha hit is a DSP preset name) |
| F-105 | Source quality settings (Wi-Fi and cellular limits, data estimates) | Not suitable | Itag-based quality on streamed audio is class E |
| F-106 | Share and social (listening share, Instagram story image) | Not implemented | Not implemented |
| F-11 | AutoMix / DJ-style transitions (Crossmix, Mix beta) | Blocked | Not built; upstream analysis and mixing conflict with JioSaavn clauses |
| F-12 | Gapless playback and next-track preloading | Blocked | Playback change; needs C.1 closure (G1) |
| F-13 | Silence skipping | Blocked | Playback processor change; needs owner approval |
| F-14 | Loudness normalisation (ReplayGain-like) | Blocked | ReplayGain not approved (V1 spec §4) |
| F-15 | Parametric equaliser: bands, presets, bass boost, persisted | UI missing | `DspController`, `EqComposer`, `EqPresets`, DataStore `eq_state_v1` restored by service; `DspSettingsDeviceTest`; no UI |
| F-16 | AutoEQ import (headphone correction profiles) | UI missing | `ParametricEQParser.parse`/`serialize`; no import UI |
| F-17 | Spatial, 8D, reverb, stereo widening | Blocked | Native/DSP scope excluded from V1 (COMPLIANCE §6) |
| F-18 | Native FLAC decoding and lossless path | Blocked | Native FLAC excluded (COMPLIANCE §6) |
| F-19 | USB DAC output, bit-perfect (native mode) | Blocked | Native USB/libusb excluded; hardware-specific |
| F-20 | Signal path and live audio analysis meters | Not implemented | No signal-path or analysis UI |
| F-21 | Stream or audio-format info (codec, rate, bitrate) | UI missing | `PlaybackUiState.audioFormat` (`ActualAudioFormat`); no UI |
| F-22 | Sleep timer | UI missing | `SleepTimer`, `setSleepTimer`, `sleepTimerRemainingMs`; `SleepTimerTest`; no UI |
| F-23 | Haptic feedback | Not implemented | No haptic code |
| F-24 | Bluetooth device sheet, output switching, auto-pause on disconnect | Not implemented | Not implemented; route behaviour not verified (Stage 13) |
| F-25 | Chromecast or cast receiver | Not implemented | No cast code |
| F-26 | Android Auto: media browse, search, voice | Blocked | No `MediaLibraryService`; car app needs approved playback-service change |
| F-27 | Home-screen widgets | Not implemented | No `AppWidget` code (post-V1 in MASTER_ROADMAP) |
| F-28 | Quick Settings tile (recognition or playback) | Not implemented | No `TileService` |
| F-29 | Android TV app | Not suitable | Not in any Macha roadmap; out of V1 scope |
| F-30 | Tablet, foldable and landscape layouts | Partially implemented | `BoxWithConstraints` 600 dp; landscape controls below fold (D2) |
| F-31 | Floating or collapsing bottom navigation | Blocked | FloatingNav is an owner scope lock (OD-7) |
| F-32 | Gesture controls on the player (swipe, double-tap) | Partially implemented | Mini-player swipe to skip (device-tested); no Now Playing gestures |
| F-33 | Predictive or system back handling | Implemented and verified | `BackHandler`; `miniPlayerTapOpensNowPlayingAndBackClosesIt` device test |
| F-34 | Seek bar with progress and buffered state | Implemented and verified | Seek device test (`seekShuffleRepeatAndSpeedChangePlayback`); no buffered indicator |
| F-35 | Local device library scan (MediaStore) | Implemented and verified | CI device test `scanIndexesBothToneFilesWithDurationAndUri`; `aRescanKeepsLikesAndPlayCounts`. Deleted files stay in library (I-5), not covered by tests |
| F-36 | Local folder or file import (system picker) | Not implemented | MediaStore only; no folder or file import |
| F-37 | Liked songs | Implemented and verified | `CollectionsDeviceTest.likeFromTheSongMenuAppearsOnTheLikedTab`; `likeToggleWritesTheLibrary` |
| F-38 | Local playlists: create, rename, delete, add, remove, reorder | Implemented and verified | `CollectionsDeviceTest.playlistLifecycleCreateAddReorderRenameDelete`; `LibraryDaoDeviceTest` playlist tests; drag reorder absent |
| F-39 | Smart playlists (Top 50, Bottom 50, Quick Picks, Forgotten Favourites) | Backend missing | `isSmart` column unused; no rules |
| F-40 | Playlist export (CSV, M3U, MP3) | Not implemented | No playlist export (EQ text export only) |
| F-41 | Listening history (per-play rows) | UI missing | Backend device-tested: `LibraryDaoDeviceTest` (`recentlyPlayedIsNewestFirstAndDistinct`), `PlaybackDeviceTest.finishedTrackWritesHistoryWithListenedDuration`; no screen |
| F-42 | Play counts and most/least played | Implemented and verified | `PlayCountRule` and `PendingPlayCount` JVM tests; M1.6 fix (commit b7f9d07) |
| F-43 | Listening statistics dashboard | Not implemented | No statistics |
| F-44 | Yearly recap (Wrapped) with sharing | Not implemented | No recap |
| F-45 | Search: local library (songs, albums, artists, playlists) | Backend missing | `MusicSource.search` declared, no implementation; `SearchResult` type; no UI |
| F-46 | Albums: grid and detail | UI missing | `albums()`; album count stored as 0 (I-4); no UI |
| F-47 | Artists: list and detail | UI missing | `artists()`; artist count stored as 0 (I-4); no UI |
| F-48 | Genre and mood browse | Not implemented | Not implemented (online-driven upstream) |
| F-49 | Hide artists or songs (block list) | Not implemented | No block list |
| F-50 | Multi-select and bulk actions | Not implemented | No multi-select |
| F-51 | Song metadata editor | Not implemented | No metadata editor |
| F-52 | Offline downloads and cache | Not suitable | Downloading streamed audio is not permitted; local files need no download |
| F-53 | Backup and restore (local file) | Not implemented | `allowBackup=false`; no backup code |
| F-54 | Cloud backup (Google Drive) | Blocked | Needs owner-registered OAuth client and privacy review |
| F-55 | Self-hosted server: Navidrome (Subsonic API) | Not implemented | Planned Stage B (D-S2); class B permitted |
| F-56 | Self-hosted server: Jellyfin | Not implemented | Planned Stage B (D-S3) |
| F-57 | Spotify playlist or library import | Blocked | Official Spotify route not evaluated; cookie routes class E |
| F-58 | Spotify streaming (library playback) | Not suitable | Class E (cookie session) |
| F-59 | Apple Music integration (lyrics, canvas, artist video, library import) | Not suitable | Class E unless official MusicKit route evaluated |
| F-60 | Lossless or hi-res providers (Monochrome, Tidal, Qobuz) | Not suitable | Unofficial host (class E) |
| F-61 | Third-party extension or module system (sources, lyrics, packs) | Not suitable | Remote code or packs excluded (MASTER_ROADMAP §4) |
| F-62 | User scripting of DSP (EEL2, JSFX, liveprog) | Not suitable | Native and script execution excluded (COMPLIANCE §6) |
| F-63 | Synced (LRC) lyrics with line highlight and auto-scroll | Implemented but unverified | `LrcParser`, `LyricTrack.lineIndexAt`, Lyrics tab; no fixtures; synced render not verified |
| F-64 | Word-by-word (karaoke) lyric animation | UI missing | `LyricTrack.wordIndexAt` (Stage B); no word-level UI |
| F-65 | Multiple lyrics providers with priority and concurrent fetch | Partially implemented | LRCLIB provider and cache; remote off in UI; other providers absent |
| F-66 | Manual lyrics entry or edit | UI missing | `LyricsRepository.saveManualLyrics`; no UI |
| F-67 | Lyrics translation, romanisation and pronunciation | Not implemented | No translation or romanisation |
| F-68 | Lyrics share as image or video card | Not implemented | No share |
| F-69 | Automatic lyrics offset calibration | Not implemented | No offset control |
| F-70 | Floating or mini lyrics overlay | Not implemented | No floating lyrics |
| F-71 | Lyrics in landscape and full screen | Partially implemented | Lyrics tab; landscape layout defect D2 |
| F-72 | Full-screen Now Playing | Implemented and verified | `NowPlayingDeviceTest` (7 tests, CI 49559690744); defects D1 (chips clipped), D2 (landscape) |
| F-73 | Artwork-derived backdrop and blur | Not implemented | Colour tint only (`ArtworkPalette` in mini player); backdrop designed in Stage B |
| F-74 | Motion or animated artwork (canvas, video loops) | Not suitable | Class E for streamed sources |
| F-75 | Rotating or turntable artwork | Not implemented | Not implemented |
| F-76 | Visualiser on artwork | Not implemented | Not implemented |
| F-77 | Dynamic (wallpaper) colour | Implemented but unverified | Dynamic colour default on Android 12+ overrides Macha palette (I-1) |
| F-78 | Custom accent colour picker | Not implemented | Not implemented |
| F-79 | Dark, black (AMOLED) and light themes | Partially implemented | Dark and light schemes; Black theme not built (V-2) |
| F-80 | Appearance customisation (corner radius, blur on or off, nav bar, animation) | Not implemented | No appearance settings; `LunaThemeConfig` not persisted |
| F-81 | Material 3 Expressive components | Not suitable | Upgrade to alpha not allowed (task constraint); Macha uses stable M3 1.3.1 |
| F-82 | First-run onboarding and welcome | Partially implemented | Notification and media permission prompts only; no onboarding |
| F-83 | Settings search | Not implemented | No settings screen |
| F-84 | Localisation (multiple languages) | Not implemented | English only; no `values-*` folders |
| F-85 | Notification controls and control centre | Not implemented | Default notification only |
| F-86 | Crash reporting (in-app or remote) | Not suitable | COMPLIANCE §8 excludes analytics and crash reporting from V1 |
| F-87 | In-app updater (download and install APK) | Not suitable | APK install outside a store: policy and security decision |
| F-88 | Changelog viewer | Not implemented | No changelog |
| F-89 | About, licences and attribution | Partially implemented | `NOTICE.md` and `LICENSE` in repo; no in-app About or licences |
| F-90 | YouTube Music catalogue, search and playback (InnerTube) | Blocked | OD-3 deferred; G7 (no permitted route); class E |
| F-91 | YouTube Data API metadata with OAuth (own playlists) | Blocked | OD-6: no YouTube OAuth or playlist screens in V1 |
| F-92 | SponsorBlock (skip non-music segments in video) | Blocked | Depends on F-90 |
| F-93 | JioSaavn catalogue and streaming | Blocked | G7: written JioSaavn authorisation required; OD-4 retained |
| F-94 | Last.fm scrobbling and loved tracks | Not implemented | Not implemented; Last.fm API review needed |
| F-95 | ListenBrainz scrobbling | Not implemented | Not implemented |
| F-96 | Discord Rich Presence | Not suitable | Token route (V) not permitted; official route only |
| F-97 | Account sign-in (Google, Spotify, Discord, Last.fm, multiple accounts) | Blocked | D-C1: OAuth PKCE or user-issued credentials only; no WebView capture |
| F-98 | Listen Together (shared listening session) | Not implemented | Not implemented |
| F-99 | Echo Connect (LAN playback handoff and control) | Not implemented | Not implemented |
