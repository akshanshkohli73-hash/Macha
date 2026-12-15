# Macha UI feature gap analysis (Stage B)

> **Stage C correction (2026-12-08).** Navigation is **Option B** (standard bottom navigation with separate destinations), as the owner directed. Where this document recommends replacing the bottom bar with tabs, that recommendation is withdrawn. The destination set is open (owner decision N-1 in `MACHA_OWNER_DECISION_REGISTER.md`). Other corrections: `MACHA_MASTER_PRODUCT_ROADMAP.md` §14.


Status: specification. Statuses come from source (verified) unless marked NOT VERIFIED. "Working" means the UI calls a real backend function and a device or unit test covers it. "Interface without integration" means a control or screen exists but does not reach working behaviour; these must be fixed or hidden, never shipped as is.

Legend: **Working** · **Partial** · **Not implemented** · **Backend only** (backend exists, no UI) · **Not verified**.

Priority: P0 before the physical-device verification build; P1 next; P2 later; P3 gated vision.

## 1. Working features (verified)

| Feature | Status | Evidence |
|---|---|---|
| Library scan of device audio (MediaStore) | Working | `MediaStoreScanner`, `LibraryViewModel.scanDevice`; permission flow in `Permissions.kt` |
| Song list with play | Working | `LibraryScreen.kt`; device tests |
| Liked songs (like, unlike, list) | Working | `CollectionsScreens` `LikedScreen`; `CollectionsDeviceTest.likeFromTheSongMenuAppearsOnTheLikedTab`; `likeToggleWritesTheLibrary` |
| Playlists: create, open, delete (with confirm), rename | Working | `CollectionsScreens`; `CollectionsViewModel` |
| Playlist membership from song menu | Working | `SongActionsSheet` |
| Playlist detail: play, move up, move down, remove | Working | `CollectionsScreens` (verified in Stage B); `reorderPlaylist`, `removeFromPlaylist` |
| Mini player: play or pause, previous, next, swipe to skip, tap to open Now Playing | Working | `LunaMiniPlayer`, `MiniPlayerDeviceTest`, `miniPlayerTapOpensNowPlayingAndBackClosesIt` |
| Now Playing: transport, seek, shuffle, repeat, speed, like | Working (defects D1, D2) | `NowPlayingScreen.kt`; `NowPlayingDeviceTest` (7 tests, passing API 29, 30, 34 at `4721e2c`) |
| Queue view and tap to seek; queue remove | Working | `QueuePanel`; `queueTabShowsTheQueueAndTappingAnItemSeeksToIt` |
| Lyrics: stored lyrics display, plain text, "no lyrics" state | Working (plain and empty) | `LyricsPanel`; `lyricsTabShowsTheNoLyricsStateForTonesWithoutLyrics` |
| Background playback, media session, notification | Working (service) | `LunaPlaybackService`; notification and lock-screen behaviour NOT VERIFIED on device |
| Audio focus and becoming-noisy pause | Working (configured) | `LunaPlaybackService`; no automated test (NOT VERIFIED on device) |
| Queue restore on app start (paused) | Working | `QueuePersistence`; `PlaybackStateDeviceTest` |
| Speed control with persistence | Working | `PlaybackSettingsStore`, `SpeedRestoreRule`, `PlaybackSpeedTest` |
| Shuffle and repeat with persistence (in queue) | Working | `RepeatModeMappingTest`; queue saved with settings |
| Play counts and history rows | Working (backend) | `PlayCountRule`, `PendingPlayCount`, `PlayHistoryTracker`; no UI (see §3) |
| EQ and bass boost: process and persist | Working (backend) | `DspController`, `DspSettingsStore`, `DspSettingsDeviceTest`; no UI (see §3) |
| Sleep timer in service | Working (backend) | `SleepTimer`, `SleepTimerTest`, `PlaybackConnection.setSleepTimer`; no UI |
| Edge-to-edge and navigation insets | Working | `NavigationInsetDeviceTest` |
| Application startup | Working | `AppStartupTest` |

## 2. Partial (interface exists, behaviour incomplete or defective)

| Feature | Current | Desired experience | Required work | Priority |
|---|---|---|---|---|
| Now Playing speed chips | Five chips 0.75–2×, clipped at bottom in portrait (D1) | Six chips 0.5–2× in view at all sizes | Layout fix and policy change (P-1), bounds test | P0 |
| Now Playing landscape | Transport, shuffle, repeat, speed below the fold (D2). Test checks "enabled", not visibility | Every control visible without scrolling | Two-column layout; visibility tests | P0 |
| Playback errors | No listener. Failure is silent | Banner with skip and dismiss (S25) | Observer-only listener in `PlaybackConnection` (approval needed) | P0 |
| Buffering and ended states | None | Buffering indicator; queue-finished state with restart | Same listener | P0 |
| Library scan | Runs on start and by "Scan again"; progress is invisible | Progress line and last scan time (S18) | UI only plus last-scan key | P1 |
| Deleted files | Scanner never removes rows (I-5). Ghost songs in Library, Liked, playlists | Missing files removed from the library view | Scanner delete rule (data behaviour; owner approval) | P0 |
| Album and artist counts | Stored as 0 (I-4) | Real counts on cards | Compute during scan or in queries (no schema change) | P1 |
| Lyrics: synced display | Rendering code exists; no fixtures; not verified | Current line highlighted; tap to seek | Fixtures and device test; tap to seek | P1 |
| Playlist reorder | Move up and down buttons | Also drag handle | Drag UI (D-4), buttons kept | P2 |
| Playlist detail info | No total duration | Count and total duration in header | Repository sum | P2 |
| Theme | Dynamic colour on Android 12+ overrides Macha palette (I-1). Density not set (I-2). Reduce transparency not set (I-6) | Macha palette by default; user choice for dynamic, density, reduce transparency | Persist `LunaThemeConfig`; V-1 decision | P1 |
| Now Playing previous | Goes to previous item (`seekToPreviousMediaItem`) | Restart if past 3 s, else previous | UI policy; confirm (no backend change) | P2 |

## 3. Backend only (no UI, or UI not connected)

| Feature | Backend | Current UI | Desired experience | Required work | Priority |
|---|---|---|---|---|---|
| Sleep timer | `SleepTimer`, `setSleepTimer`, remaining time in state | None | Sleep sheet (S24), countdown on Now Playing | Sheet and countdown; "End of current song" needs an owner decision | P1 |
| Equaliser and bass boost | `DspController` (state, enable, base EQ, bass), presets (`EqPresets.all()`), persistence | None | Equaliser screen (S26) with honesty line (D-E2) | Inject controller into a ViewModel; verify process sharing | P1 |
| Parametric EQ import | `ParametricEQParser` | None | Import (S27) | File picker and band editor | P2 |
| Add to queue | `PlaybackConnection.addToQueue` | None | Song menu action | Song menu item | P1 |
| Play next | `PlaybackConnection.playNext` | None | Song menu action | Song menu item | P1 |
| Queue reorder | `PlaybackConnection.moveInQueue` | None | Drag in queue, with move up and down | Queue UI (S22) | P1 |
| Queue remove | `removeFromQueue` | Used in Queue tab | Keep | Done | — |
| Play history | `play_history`, `PlayHistoryTracker`, `recentlyPlayed` | None | History tab (S16), Home shelf | Repository timestamp query; clear history (D-H3) | P1 |
| Albums | `albums()`, `AlbumEntity` | None | Albums grid and detail (S04, S05) | Songs-by-album query; counts (I-4) | P1 |
| Artists | `artists()`, `ArtistEntity` | None | Artists list and detail (S06, S07) | Songs-by-artist query; counts (I-4) | P1 |
| Recently added | `songs.date_added` | None | Shelf and list (S17) | Ordered query | P1 |
| Remote lyrics | `LrcLibProvider`, `LyricsRepository(allowRemote)` | Hard-coded off | Toggle in Sources (S33), default off (D-L1) | Settings store; pass the value | P1 |
| Manual lyrics | `saveManualLyrics` | None | Edit lyrics sheet | UI only (D-UI-9, later) | P3 |
| Equaliser profiles (named) | `eq_profiles` table, `getAll()` | None | Saved named profiles | DAO Flow query (no schema change) | P2 |
| Output route | Not inspected | None | Audio info shows route | Verify API; omit until verified | P2 |

## 4. Interfaces without functional integration (must not ship as is)

These are the items most likely to become placeholder controls. Each must be wired or left out.

| Item | Where it would appear | Current state | Decision |
|---|---|---|---|
| Search | Top bar icon (S15) | No function; `MusicSource.search` has no implementation | Build a local-library search only. Do not wire `MusicSource.search` (it would be an online boundary) |
| Settings | Top bar icon (S29) | Not present | Build with real rows only; each row either works or is not shown |
| Remote lyrics toggle | S33 | Not present; remote provider exists | Build the toggle only with a working `allowRemote` value |
| Source list (YouTube, JioSaavn, Navidrome) | S33 | Not implemented; `MusicSource` interface has no implementation | Do not show as controls. A plain sentence states that other sources are not in this version |
| Output switching | S28 | Not implemented | Do not show a control. Read-only info only, if verified |
| Sleep timer "End of current song" | S24 | No backend hook | Omit unless the owner approves a service rule |
| Lyrics offset, word-level sync | S21 | `wordIndexAt` exists, no UI | Omit in v1 |
| Share, lyrics settings, song info beyond format | S23 | Not present | Omit in v1 |
| Smart playlists (`is_smart`) | S09 | Column exists, no rules | Omit |
| Recommendations | Home | `RecommendationEngine` exists, quality not verified | Omit until verified |
| Notifications settings | S35 | System controls only | Link to system settings, no toggle |
| Light theme | S30 | Scheme exists | Do not offer until reviewed |

## 5. Not implemented, no backend required

| Feature | Desired experience | Priority |
|---|---|---|
| Home shelves (Continue, Recently played, Most played, Liked, Playlists, Albums) | S02 | P1 |
| Search results and filters | S15 | P1 |
| Onboarding card and permission states | S35 | P1 |
| Licences and About | S34 (bundle `LICENSE` and `NOTICE.md`) | P1 |
| Appearance settings (theme, density, reduce transparency) | S30 | P1 |
| Playback settings (speed default; repeat and shuffle defaults) | S31 | P2 |
| Library settings (default sort, scan) | S32 | P2 |
| Unavailable notice pattern | S41 | P1 |
| Backdrop in Now Playing | §3.4 visual | P1 |
| Transitions (mini to full, tabs, detail) | Architecture §4.3 | P1 |
| Motion tokens in use (`LunaMotion`) | Visual §7 | P2 |

## 6. Android integration (verify before claiming)

| Feature | Current | Status | Priority |
|---|---|---|---|
| Notification controls | `DefaultMediaNotificationProvider`, MediaSession | Configured; device appearance NOT VERIFIED on Mi A2 | P0 verify |
| Lock-screen controls and artwork | MediaSession metadata; artwork from MediaStore | NOT VERIFIED | P0 verify |
| Audio focus | `handleAudioFocus = true` | Configured; no automated test | P0 verify |
| Headphone unplug | `setHandleAudioBecomingNoisy(true)` | Configured; NOT VERIFIED on device | P0 verify |
| Bluetooth media buttons | MediaSession default handling | NOT VERIFIED | P1 verify |
| Bluetooth route name | Not implemented | Not implemented | P2 |
| Insets and cutout | Edge-to-edge; `NavigationInsetDeviceTest` | Partial; cutout not verified | P1 |
| Notification permission | `POST_NOTIFICATIONS` API 33+ | Working | — |
| Foreground service type | `mediaPlayback` | Declared; verify on API 34 | P1 verify |

## 7. Gaps that are not UI (listed for completeness, owned elsewhere)

| Gap | Owner document | Note |
|---|---|---|
| minSdk 24 in code, approved 26 | `MASTER_ROADMAP` G2, `V1_IMPLEMENTATION_PLAN` M0.2 | Separate PR after C.1 closure |
| C.1 stability | `C1_*` docs | NOT APPROVED. Separate from redesign |
| D-H1 play-count rule | `V1_SCOPE_DECISIONS` | Proposal only; current rule is transition-based |
| D-N2 navigation | `V1_SCOPE_DECISIONS` | Conflicting status (G-1) |
| InnerTube sign-in and library | `ACCOUNT_AUTH_ARCHITECTURE` §6 | Not permitted in this stage; deferred (OD-3) |
| JioSaavn | `ACCOUNT_AUTH_ARCHITECTURE` §7, OD-4 | Long-term goal only; legitimate integration path required |
| Licence provenance for DSP | `COMPLIANCE.md` §3, `NOTICE.md` | G-6 to resolve |

## 8. Summary counts

- Working features: 20 (§1). Partial: 12 (§2). Backend only: 15 items (§3). Interfaces without integration to avoid: 12 (§4). Not implemented: 11 (§5). Android integration items to verify: 9 (§6).
- The biggest gap in user-visible value is the set of screens with backend already present: Albums, Artists, History, Sleep timer, Equaliser, and queue management. Each is a UI task on existing code.
- The biggest gap in trust is §2 P0 items: silent playback errors, invisible speed and landscape controls, and deleted files still in the library.
