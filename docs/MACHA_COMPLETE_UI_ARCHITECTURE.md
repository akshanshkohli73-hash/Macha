# Macha complete UI architecture (Stage B)

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

> **Stage C correction (2026-12-08).** Navigation is **Option B** (standard bottom navigation with separate destinations), as the owner directed. Where this document recommends replacing the bottom bar with tabs, that recommendation is withdrawn. The destination set is open (owner decision N-1 in `MACHA_OWNER_DECISION_REGISTER.md`). Other corrections: `MACHA_MASTER_PRODUCT_ROADMAP.md` §14.


Status: specification. No application source, Gradle file, database schema or playback code was changed to produce this document. C.1 remains NOT APPROVED. This document does not authorise a build; builds are gated as described in §3.

Companion documents (same stage):
- `MACHA_SCREEN_BY_SCREEN_SPEC.md`: per-screen specification.
- `MACHA_VISUAL_DESIGN_SYSTEM.md`: tokens, components, motion.
- `MACHA_UI_FEATURE_GAP_ANALYSIS.md`: feature table.
- `MACHA_UI_IMPLEMENTATION_ROADMAP.md`: staged plan.
- `MACHA_UI_ACCEPTANCE_CRITERIA.md`: testable criteria.

Earlier research (Stage A, still valid where marked): `UI_SOURCE_AUDIT.md`, `UI_SOURCE_LICENCE_AUDIT.md`, `MACHA_DESIGN_SYSTEM_PROPOSAL.md`, `UI_SCREEN_REDESIGN_PLAN.md`, `UI_IMPLEMENTATION_ROADMAP.md`, `UI_REGRESSION_RISK_MATRIX.md`. Where this document corrects those, the correction is listed in §2.4.

---

## 0. Repository verification (performed for this stage)

| Check | Result |
|---|---|
| Branch | `arena/b20fd95b-macha` (base `5f3ff5bc` on `main`; status `active`) |
| HEAD | `400cb43` (Stage A documentation commit). Matches `origin/arena/b20fd95b-macha` |
| Working tree | Clean before this stage began |
| Last code commit | `4721e2c` (Now Playing device-test scoping). CI run `49559690744` on `4721e2c`: build, lint, unit and device API 29, 30, 34 all succeeded |
| Kotlin source | 6,312 lines in tracked `.kt` files (excluding tests). App UI: 11 files in `app/.../ui/`. Design system: 10 main files |
| Tests | 187 `@Test` functions in unit and device test files. 14 device test files under `androidTest`, 26 unit test files under `test` |
| Database | `MusicDatabase`, version 1, `exportSchema = true`, schemas in `core/data/schemas` |
| Documents read | All Stage A documents, `UI_AUDIT.md`, `COMPLIANCE.md`, `docs/SOURCE_MANIFEST.md`, `NOTICE.md`, `V1_SCOPE_DECISIONS.md`, `V1_UI_ARCHITECTURE.md` (§3, §5, §6 headings), `ACCOUNT_AUTH_ARCHITECTURE.md` (§1, §6, §7) |

Note on the request's file paths: `SOURCE_MANIFEST.md` is at `docs/SOURCE_MANIFEST.md`, not the repository root.

---

## 1. Current architecture (verified in source)

### 1.1 Module graph

```mermaid
graph TD
  APP[app: MainActivity, LunaApp shell, ui/*] --> DS[core:design-system]
  APP --> PB[core:playback]
  APP --> DATA[core:data: Room, DAOs, repositories, scanner, DataStore]
  APP --> LYR[core:lyrics]
  APP --> ADSP[core:audio-dsp]
  PB --> DOM[core:domain]
  PB --> DATA
  PB --> ADSP
  PB --> DSPC[core:dsp-core]
  ADSP --> DSPC
  DATA --> DOM
  LYR --> LYRC[core:lyrics-core]
  LYR --> DOM
  DS --> DOM
  REC[core:recommendations] --> DOM
```

Hilt is used for injection. `PlaybackModule` provides the singleton `DspController`. `LunaPlaybackService` is a `MediaSessionService`.

### 1.2 Navigation (as shipped)

`app/src/main/kotlin/com/luna/app/ui/LunaApp.kt` is the whole navigation host.

- No navigation library and no `NavHost`. Screen selection is `when (tab)`.
- `enum class LunaTab` has three entries: Library, Liked, Playlists. They are shown in a bottom `NavigationBar`.
- Playlist detail is a nullable `openPlaylistId` with a `BackHandler`.
- Now Playing is a boolean overlay (`nowPlayingOpen`, saved with `rememberSaveable`) with its own `BackHandler`. It is added with `if (nowPlayingOpen) NowPlayingRoute(...)`.
- There is no transition animation when Now Playing opens or closes (no `AnimatedVisibility`, `Crossfade`, or shared-element code in the shell).
- The mini player is hidden while Now Playing is open (`if (!nowPlayingOpen) MiniPlayer(...)`).
- Edge-to-edge is enabled (`MainActivity`). Status-bar padding is applied to the content column. Bottom insets are handled manually through `miniClearance` and `navHeight`.

```mermaid
stateDiagram-v2
  [*] --> Library
  Library --> Liked: bottom bar
  Library --> Playlists: bottom bar
  Liked --> Library: bottom bar
  Playlists --> PlaylistDetail: open playlist
  PlaylistDetail --> Playlists: back (BackHandler)
  Playlists --> Library: bottom bar
  state "Now Playing (overlay)" as NP
  Library --> NP: mini-player tap
  Liked --> NP: mini-player tap
  Playlists --> NP: mini-player tap
  NP --> Library: back or close (no transition)
```

### 1.3 State and data flow

| Layer | Pattern | Verified detail |
|---|---|---|
| ViewModels | Hilt `@HiltViewModel` | `LibraryViewModel`, `CollectionsViewModel`, `NowPlayingViewModel`. Each exposes `StateFlow`s. Write errors are a `status`/`error` string |
| Repositories | `LibraryRepository` interface in `core:domain`; `LibraryRepositoryImpl` in `core:data` | Flows over Room DAOs. Mapping in `Mappers.kt` |
| Playback UI bridge | `PlaybackConnection` (`core:playback`) | Connects a `MediaController` to `LunaPlaybackService`. Exposes `state: StateFlow<PlaybackUiState>` and command functions. Polls position with a ticker |
| Lyrics | `LyricsRepository` (`core:lyrics`) | Cache first (`LyricsDao`), then providers in order. Remote providers run only when `allowRemote` is true. The UI always passes `false` |
| Theme | `LunaTheme(config)` | `MainActivity` calls `LunaTheme {}` with defaults. See §2.3 |

### 1.4 Data model (Room, version 1)

| Table | Key columns (verified) | UI use today |
|---|---|---|
| `songs` | id, title, artist, artist_id, album, album_id, duration_ms, artwork_uri, uri, mime_type, bitrate_kbps, sample_rate_hz, date_added, track_number, liked, play_count, last_played_ms | Library list, Liked, Playlists, Now Playing |
| `albums` | id, title, artist, artist_id, year, artwork_uri, song_count | **No UI.** `song_count` is never computed (see §2.3) |
| `artists` | id, name, artwork_uri, album_count | **No UI.** `album_count` is never computed |
| `playlists` | id, name, description, artwork_uri, is_smart, created_at | Playlists tab. `is_smart` is never set or read in UI |
| `playlist_songs` | playlist_id, song_id, position | Playlist detail with move up, move down, remove |
| `play_history` | song_id, played_at_ms, duration_ms, completed, listened ms | **No UI** (History does not exist) |
| `playback_queue` | slot (0), song_ids, queue_index, repeat_mode, shuffle, position_ms | Restores queue on service start (paused). Not shown as a restore message |
| `lyrics` | song_id, lyrics, synced, provider, updated_at_ms | Read by Now Playing |
| `eq_profiles` | id, name, preamp_db, bands_json, is_built_in | **No UI.** `getAll()` exists, no Flow |

DataStore (Preferences) stores two things: `playback_settings` (speed only, key `playback_speed`) and `dsp_settings` (the EQ state as text, key `eq_state_v1`).

### 1.5 Playback (verified)

- `LunaPlaybackService` owns an `ExoPlayer` and a `MediaSession`. It uses `DefaultMediaNotificationProvider` for the notification.
- Audio focus: `setAudioAttributes(..., handleAudioFocus = true)`. Becoming-noisy (headphone unplug) is handled with `setHandleAudioBecomingNoisy(true)`.
- Speed: `PlaybackParameters(speed clamped to 0.5..2.0, pitch = 1f)`. Pitch is held at 1.0, so speed changes do not change pitch.
- Shuffle and repeat are set on the player and saved with the queue.
- Play counts: a play is counted at the item transition when `playWhenReady` is true and the transition is not a repeat (`PlayCountRule`). A restored queue is counted once, on the first real start (`PendingPlayCount`). Each play also writes a `play_history` row through `PlayHistoryTracker`, with listened time and a completed flag.
- Sleep timer: runs in the service (`SleepTimer`, a coroutine that ticks once per second). It is set through a custom command (`setSleepTimer` in `PlaybackConnection`). Remaining time is broadcast as a custom command, into `PlaybackUiState.sleepTimerRemainingMs`.
- Errors: **no `onPlayerError` listener exists in app or service code.** Only device tests listen for it. A playback failure therefore produces no UI state.
- Queue commands exist in `PlaybackConnection`: `seekToQueueItem`, `addToQueue`, `playNext`, `removeFromQueue`, `moveInQueue`. The app UI uses seek, remove, and not `addToQueue`, `playNext`, or `moveInQueue` (see §5).

### 1.6 DSP (verified)

- `DspController` (`core:audio-dsp`) holds `State(baseEq: ParametricEQ, bassBoostDb: Double, enabled: Boolean)`. It is a singleton. It submits effective settings to `ParametricEqProcessor`, which is inserted into the renderer (`LunaRenderersFactory`) in the service.
- Bass boost is clamped to 0..9 dB at 100 Hz (`EqComposer`). `EqPresets.all()` is in `core:dsp-core`.
- Persistence: every change calls `onChange`, which writes `EqStateCodec.encode(state)` to DataStore. The service restores it on start (`dsp.restore`). A restore is skipped once the user has changed something in that run.
- **No UI reaches `DspController` in the app.** It is available to tests through `LunaEntryPoint`.

### 1.7 Library scanning (verified)

- `LibraryViewModel.init` runs `scanDevice()` automatically. It can be run again from the "Scan again" button.
- `MediaStoreScanner` reads `EXTERNAL_CONTENT_URI` with `IS_MUSIC != 0`, sorted by title. It keeps the existing user state (liked, play count, last played) for songs already known. It upserts songs, albums (artwork from `content://media/external/audio/albumart/<albumId>`), and artists.
- **The scanner never deletes rows.** A file removed from the device stays in `songs` (and in playlists) until the database is cleared.
- **Album `song_count` and artist `album_count` are never computed.** They stay 0. Any count shown in the UI would be wrong.
- Permissions: `READ_MEDIA_AUDIO` and `POST_NOTIFICATIONS` on API 33+, `READ_EXTERNAL_STORAGE` below. `minSdk` is 24 in code.

### 1.8 Lyrics (verified)

- `LrcParser` (`core:lyrics-core`) and `LyricTrack` with `lineIndexAt`. The Lyrics panel renders synced lines with a `LazyColumn` (current line) and falls back to plain text.
- `LrcLibProvider` (`core:lyrics`) is a real remote provider for `https://lrclib.net`. It is bound in the lyrics module and gated by `isRemote` plus `allowRemote`. It is **not reachable from the UI**, which passes `allowRemote = false`. Decision D-L1 (opt-in, default off, Settings toggle) is recorded and has not been implemented.
- `saveManualLyrics` exists. There is no UI for it.

### 1.9 Design system (verified)

- `Tokens.kt`: `LunaSpacing` (4, 8, 12, 16, 24, 32, 48 dp), `LunaRadius` (12, 16, 24 dp), `LunaMotion` (`SCREEN_MS = 300`, `REVEAL_STAGGER_MS = 40`, `LYRIC_ADVANCE_MS = 280`). **`LunaMotion` is defined and used nowhere.**
- `Color.kt`: dark scheme (seed `#6C5CE7`, primary `#C9BEFF`, surface `#0E0E12`), light scheme (primary `#5A48D0`, surface `#FCF8FF`).
- `Type.kt`: platform default family, no bundled fonts. Nine styles: display small 36 sp, headline medium 28, headline small 24, title large 20, title medium 16, body large 16, body medium 14, label large 14, label small 11.
- Glass: `LunaGlassSurface` with tiers `BLUR`, `TONAL`, `OPAQUE`; `GlassTierPolicy` chooses BLUR at API 31 and above. **Used only by the mini player.**
- Components in `LunaComponents.kt`: `LunaArtwork`, `LunaEmptyState`, `LunaCard` (unused), `LunaSectionHeader` (Library, Liked), `LunaLoadingBlock` (unused, hand-written shimmer). `LunaMiniPlayer` (glass bar, swipe, marquee). `ArtworkPalette` (used by the mini player only; `SOURCE_MANIFEST.md` records it as an independent implementation).

### 1.10 Shipped screens (verified)

| Surface | File | Status (`UI_AUDIT.md` labels, checked against source) |
|---|---|---|
| Library | `LibraryScreen.kt` | PARTIAL: device song list, permission and scan states. Search, sort, albums, artists: NOT IMPLEMENTED |
| Liked | `CollectionsScreens.kt` (`LikedScreen`) | COMPLETE for list and unlike |
| Playlists list | `PlaylistsScreen` | COMPLETE for create, open, delete (with confirm) |
| Playlist detail | `PlaylistDetailScreen` | COMPLETE for play, move up, move down, remove, rename, delete |
| Song menu | `SongActionsSheet` | COMPLETE for like and playlist membership. Play next, add to queue: NOT IMPLEMENTED |
| Mini player | `LunaMiniPlayer`, `ui/MiniPlayer.kt` | COMPLETE: tap opens Now Playing, transport, swipe to skip |
| Now Playing | `NowPlayingScreen.kt` | See §5 |

---

## 2. Discrepancies between documentation and code

### 2.1 Governance and provenance conflicts

| # | Conflict | Sources | Action |
|---|---|---|---|
| G-1 | **D-N2 (top-level navigation) is recorded as an open owner decision, and the shipped app uses Option B (bottom bar).** `V1_SCOPE_DECISIONS.md` D-N2 and `V1_UI_ARCHITECTURE.md` §3 say the owner must choose, recommended Option A. `UI_AUDIT.md`, `MILESTONE_G_REPORT.md` and `C1_STATUS_MILESTONE_E.md` say D-N2 is complete or owner-approved | Owner decision needed (see §4.2). This document does not reopen it, per the earlier instruction; it records the conflict **Stage D:** five destinations decided (freeze §3). |
| G-2 | `COMPLIANCE.md` §3 says "No code copying, clean-room approach". `SOURCE_MANIFEST.md` records `LunaMiniPlayer.kt` as a GPL-3.0 adaptation of Vivi's `AppleMiniPlayer.kt` | Update `COMPLIANCE.md` §3 to say that manifest-listed files are adaptations, with headers kept |
| G-3 | `SOURCE_MANIFEST.md` says mini-player bar taps are not wired. Tap opens Now Playing (test `miniPlayerTapOpensNowPlayingAndBackClosesIt`) | Correct the manifest entry |
| G-4 | `UI_AUDIT.md` says tap-to-open is NOT IMPLEMENTED | Correct the row |
| G-5 | Echo's vendored `backdrop/` header cites `github.com/Kyant0/backdrop` (not found). The live repository is `Kyant0/AndroidLiquidGlass` | Verify the file-to-upstream mapping before any reuse (not done) |
| G-6 | `NOTICE.md` says adapted files are listed in `SOURCE_MANIFEST.md`. The DSP files (`core/dsp-core`, `core/audio-dsp`) are not listed, and `COMPLIANCE.md` §3 says DSP ideas were re-implemented | Check git history of those files and record the answer |
| G-7 | `V1_SCOPE_DECISIONS.md` OD-5 and D-M1: minSdk 26 approved, applied after C.1 closure. Code is still `minSdk = 24` in all modules | Gated (see §3) **Stage D:** D-M1 OWNER-APPROVED as API 26 (freeze §8). Not applied in Stage D. |

### 2.2 Stage A corrections

These corrections are to `UI_SCREEN_REDESIGN_PLAN.md` and the Stage A documents, found while verifying this stage.

| # | Stage A statement | Verified fact |
|---|---|---|
| A-1 | Playlist reorder "has no UI" | Playlist detail has move-up and move-down buttons (`CollectionsScreens.kt`). Drag reorder does not exist |
| A-2 | Shuffle, repeat and speed are shown on the Library | Not on Library. They are in Now Playing only |
| A-3 | Listed `LunaSectionHeader` as the only shared component besides `LunaArtwork` and `LunaEmptyState` | `LunaComponents.kt` also has `LunaCard`, `LunaLoadingBlock` (both unused) and `lunaContentPadding` |
| A-4 | "Shimmer library is a candidate" | `com.valentinilk.shimmer` is declared in the catalogue and used by no module. `LunaLoadingBlock` is a hand-written shimmer |
| A-5 | Speed chips "0.75× to 2×" are the design | Matches code, but conflicts with D-P2 (see §5.3) **Stage D: SUPERSEDED.** Seven steps (D-P2; freeze §5). |

### 2.3 Implementation gaps found in code that the Stage A documents did not record

| # | Finding | Effect |
|---|---|---|
| I-1 | `MainActivity` calls `LunaTheme {}` with defaults. On Android 12+ `useDynamicColor = true`, so the Macha seed palette `#6C5CE7` is **not** shown on modern devices. Theme config is never read from storage | The brand palette is invisible on API 31+. Decision V-1 (§4.3) **Stage D:** still true in code (verified: `LunaThemeConfig.useDynamicColor = true` by default, no theme persistence). Precedence now decided (freeze §4). |
| I-2 | `LunaThemeConfig.density` scales spacing, but nothing sets it | Dead setting |
| I-3 | `LunaMotion` tokens are unused. Animation durations are inline | Motion rules are not enforced (§ visual system §7) |
| I-4 | Album `song_count` and artist `album_count` are never computed | Any counts displayed are 0 |
| I-5 | The scanner never removes rows for deleted files | Ghost songs remain in Library, Liked and playlists |
| I-6 | `UiDensity` and reduce-transparency: `GlassTierPolicy` takes `reduceTransparency`, always passed `false` | No user control |
| I-7 | No `onPlayerError` listener in the app or service | Playback errors are silent |
| I-8 | Artwork uses MediaStore album art only. No embedded-tag fallback | Missing or low-resolution art on devices whose album-art cache is empty (not device-verified) |
| I-9 | `mostPlayed` loads all songs and filters in memory | Acceptable at current scale. Watch at 10,000+ songs |
| I-10 | `recentlyPlayed` reads the full `play_history` flow to produce distinct song ids | Same scaling note |

### 2.4 Corrections to Stage A documents

Stage A (`UI_SCREEN_REDESIGN_PLAN.md`, `UI_IMPLEMENTATION_ROADMAP.md`) should be corrected in the next documentation commit: item A-1 (reorder UI exists as buttons), I-4 and I-5 (not in those documents), and the minSdk gate reference.

---

## 3. Governance gates that apply to this redesign

| Gate | Source | What it means for the redesign |
|---|---|---|
| OD-7 scope lock | `V1_SCOPE_DECISIONS.md` §1 | "Do not start FloatingNav, a redesigned Now Playing or a redesigned mini-player." Requirements may be documented; builds stay gated |
| Build gate | `V1_SCOPE_DECISIONS.md` (list before §3) | No build of Now Playing, mini-player, FloatingNav or top-level navigation without recorded owner approval |
| D-N1 | Now Playing approval | Approved by the owner (the earlier UI Phase 1 brief asked for the D-N1 implementation). The redesign of Now Playing therefore needs a **new** approval for changes beyond D-N1 |
| D-N2 | Top-level navigation | Option B (owner direction, Stage C). Destination set open (N-1) | Conflict recorded in `V1_SCOPE_DECISIONS.md` (Stage C correction) **Stage D:** five destinations confirmed (freeze §3). |
| D-M1 / OD-5 | minSdk 26 | Apply after C.1 closure, as a separate PR, before feature work **Stage D:** OWNER-APPROVED as API 26 (freeze §8). |
| C.1 | Owner only | NOT APPROVED. Stability work (`docs/C1_*`) stays separate from this redesign |
| D-L1 | Remote lyrics default | Off by default, opt-in in Settings. Requires a Settings toggle |
| D-S1 | Sleep timer UI | Recommended in the Now Playing overflow menu. Not in the six approved features |
| D-E2 | EQ honesty text | "Applies to all audio; not bit-perfect" must be on the EQ screen |
| OD-3 / OD-9 | InnerTube | Deferred from V1. Metadata-only YouTube integration does not satisfy the objective |
| OD-4 / ACCOUNT_AUTH §7 | JioSaavn | Original product goal, subject to a legitimate integration path. JioSaavn's API policy restricts access to licensed partners. Not implemented |
| ACCOUNT_AUTH §6 | InnerTube sign-in | "Not permitted": no WebView login, no cookie or session capture or reuse |

Rule for this redesign: **specification is allowed now; building any redesigned surface needs owner approval for that surface.** The roadmap marks each stage with its gate.

---

## 4. Proposed final navigation architecture

### 4.1 Principles

1. Option B (owner direction, Stage C): standard bottom navigation with separate destinations. The earlier tab proposal in this section is withdrawn. The destination set is owner decision N-1.
2. Now Playing stays an overlay opened from the mini player (D-N1). It gains a real shared-element transition.
3. Settings is reached from the top app bar. Search is a bottom destination or a top-bar action (N-1).
4. Every destination is reachable without a bottom bar, and every back gesture returns to the previous surface.

### 4.2 Proposed structure (for owner confirmation)

```mermaid
flowchart TD
  L[Library - top-level] --> T1[Home]
  L --> T2[Songs]
  L --> T3[Liked]
  L --> T4[Playlists]
  L --> T5[History]
  T2 -->|segment| SEG1[Songs list]
  T2 -->|segment| SEG2[Albums grid]
  T2 -->|segment| SEG3[Artists list]
  SEG2 --> AD[Album detail]
  SEG3 --> ARD[Artist detail]
  T4 --> PD[Playlist detail]
  PD --> PE[Edit playlist sheet]
  L -->|search icon| S[Search]
  L -->|settings icon| SET[Settings]
  SET --> SEQ[Equalizer]
  SET --> SAUD[Audio output]
  SET --> SPB[Playback settings]
  SET --> SLIB[Library settings]
  SET --> SSRC[Sources and lyrics]
  SET --> SAPP[Appearance]
  SET --> SABOUT[About]
  MINI[Mini player] -->|tap or swipe up| NP[Now Playing overlay]
  NP --> NPQ[Queue tab]
  NP --> NPL[Lyrics tab]
  NP --> NPO[Overflow sheet]
  NPO --> SLEEP[Sleep timer sheet]
  NPO --> EQ2[Equalizer]
  NPO --> ADDPL[Add to playlist sheet]
```

Candidate bottom destinations for owner decision N-1 (recommended): **Library (Songs, Albums, Artists segments) · Search · Playlists · History · Liked**. The shipped set is Library, Liked, Playlists. **Stage D: SUPERSEDED.** Decided: five destinations Library, Search, Playlists, History, Liked (freeze §3).

Trade-offs:
- Option B keeps the bottom bar. What changes is the destination set (N-1), not the bar itself.
- Home is not in the candidate set. If the owner wants a Home surface, it is a destination (N-1) or a Library segment.
- Search may be a bottom destination or a top-bar action (N-1).

**Owner decision N-1:** adopt the structure above, or the D-N2 list exactly, or keep the shipped three-destination bottom bar. Recommended: the structure above. **Stage D: decided** (five destinations, D-N2; freeze §3).

### 4.3 Transitions

| Transition | Proposed behaviour | Reduce motion |
|---|---|---|
| Bottom destination change | Cross-fade content, 200 ms | Instant |
| Library to detail (album, artist, playlist) | Horizontal slide, 300 ms (`LunaMotion.SCREEN_MS`) | Fade, 150 ms |
| Mini player to Now Playing | Container transform from the mini-player bounds to full screen, artwork shared element, 320 ms | Fade, 150 ms |
| Now Playing to mini player | Reverse container transform, 280 ms. Also on swipe-down gesture (a supplement to the back button) | Fade |
| Lyrics or Queue tab | Horizontal page swipe within Now Playing, 250 ms | Instant |
| Sheets | Material 3 modal bottom sheet, standard spring | Fade |

Current behaviour: no transitions at all (§1.2). Every transition above is a change.

### 4.4 Back behaviour (proposed)

1. Overlays (sheets, dialogs) close first.
2. Now Playing closes to the mini player.
3. Detail screens return to their list, keeping the list's scroll position and tab.
4. Bottom destinations: back from a non-default destination returns to the default destination (Library). Back from Library exits the app.

This matches the current `BackHandler` behaviour for Now Playing and playlist detail, and extends it.

---

## 5. Decisions that need owner input

| ID | Decision | Recommendation | Evidence |
|---|---|---|---|
| N-1 | Bottom destination set (Option B; see §4.2) | Recommended set in §4.2 | Owner decision **Stage D: SUPERSEDED.** Decided: five destinations Library, Search, Playlists, History, Liked (D-N1/D-N2; freeze §3). |
| V-1 | Brand palette versus Android 12+ dynamic colour | Default to the Macha seed palette. Offer dynamic colour as a setting | I-1: the seed is invisible on API 31+ **Stage D: SUPERSEDED.** Decided by D-V1: manual and artwork-derived themes with precedence; Macha palette fallback; no automatic Android dynamic colour (freeze §4). |
| V-2 | AMOLED true-black dark theme | Add `Black` as a dark variant (surface `#000000`). Keep `#0E0E12` as default | Current dark surface is not black **Stage D: SUPERSEDED.** Decided by D-V2: AMOLED-friendly dark option (freeze §4). |
| P-1 | Speed steps | 0.5×, 0.75×, 1×, 1.25×, 1.5×, 2× (see §5.3) | D-P2 recommends 0.5–2.0 in 0.25 steps; code has 0.75–2 **Stage D: SUPERSEDED.** Decided by D-P2: seven steps 0.50 to 2.00 (freeze §5). |
| P-2 | Play-count rule | Keep the implemented rule until D-H1 is decided | D-H1 (30 s or 50%) is a proposal, not approved **Stage D: SUPERSEDED.** Decided by D-H1: 30 s or 50 % of duration (freeze §6). |
| L-1 | Remote lyrics toggle | Ship the Settings toggle, default off (D-L1) | Recorded decision; not implemented |
| E-1 | Equaliser scope | Presets, bass boost, enable, then band editing | D-E1 and D-E2 |
| S-1 | Sleep timer in overflow | Yes (D-S1) | Recorded recommendation |
| D-1 | Local search and library filter | Yes, as a filter over the local library. No online search | `MusicSource.search` has no implementation |
| D-2 | Albums and Artists as segments | Yes | Repository and tables already exist |
| D-3 | Recently added | Yes, using the `date_added` column (no schema change; new query only) | Column exists, no query |
| D-4 | Playlist drag reorder | Keep move up and down buttons; add drag later | Buttons exist |

### 5.3 Speed steps

Current: `SpeedSteps = [0.75, 1, 1.25, 1.5, 2]` (`NowPlayingPolicy.kt`). The service range is 0.5–2.0. D-P2 recommends 0.5–2.0 in 0.25 steps. The current chip set omits 0.5 and 1.75 and cannot reach values the service allows. Recommended set for owner approval: 0.5, 0.75, 1.0, 1.25, 1.5, 2.0 (six chips). A six-chip row needs a wider layout or a horizontal scroller, which is part of the Now Playing redesign. **Stage D: SUPERSEDED.** Target is seven steps, 0.50 to 2.00 (D-P2; freeze §5).

---

## 6. Architecture rules for the redesign

1. **Playback is read-only from the UI except through `PlaybackConnection`.** Screens call its functions. No screen touches `ExoPlayer`, `MediaSession` or the service.
2. **Repositories own data.** ViewModels combine repository flows and `PlaybackConnection.state`. Screens take state and callbacks (state hoisting), as `NowPlayingScreen` does today.
3. **Schema is frozen.** Stages add DAO queries and repository functions only. Any table or column change is a separate, owner-approved migration.
4. **No placeholder controls.** A control exists only when it calls a working function. Otherwise it is hidden, not disabled with a promise.
5. **Shared components first.** New screens are built from `design-system` components (visual spec §6), not from private composables.
6. **One motion source.** All durations come from `LunaMotion`, and all animations check `LocalReduceMotion`.
7. **Provenance before code.** No reference code is copied until the licence audit entry exists and G-2 is corrected.
