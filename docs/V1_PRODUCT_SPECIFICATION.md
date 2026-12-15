# Macha V1 product specification

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

Status: **planning specification for owner review. No implementation has started. C.1 is NOT APPROVED.**
Base: `arena/b20fd95b-macha`. Evidence labels are defined in §9.

## 1. Product direction (owner-approved)

Macha is a **hybrid Android music player**:

1. A complete **local** library and playback experience (the core, and the only fully verified part today).
2. **Supported online music sources**, separated from local playback (see `ONLINE_SOURCE_STRATEGY.md`).
3. **Optional user-owned music servers** (Navidrome/Subsonic, Jellyfin) as a source family.
4. One coherent listening experience across all sources.

Macha is not a basic offline player. The two product requirements below are **retained objectives**. They are not in V1 implementation scope, and they are not withdrawn:

| Objective | V1 status | Conditions under which it can be built |
|---|---|---|
| **YouTube / YouTube Music integration through InnerTube**, including catalogue, search and playback | Deferred from V1 implementation. Retained product objective. No permitted route exists today | A documented, permitted route that the owner approves, such as express written permission from YouTube or a formal partner agreement. Until then, not implemented |
| **JioSaavn catalogue and fallback playback** | Deferred from V1 implementation. Retained product objective | Written authorisation from JioSaavn under its API policy, or a documented partner agreement. Until then, not implemented |

Neither objective may be satisfied by:

- metadata-only YouTube integration (search or playlist metadata without playback is **not** the original requirement);
- scraping, undocumented endpoints, anti-bot circumvention, token or session-cookie reuse, or stream decryption;
- a third-party broker that holds YouTube or JioSaavn credentials on the user's behalf.

## 2. Platform baseline

- **Target minimum Android version: API 26 (Android 8.0).** Approved as the target. Not yet applied: `minSdk` is still 24 and must not be changed in this milestone. The change is a separate, gated task (see `V1_IMPLEMENTATION_PLAN.md`, M0.2).
- targetSdk remains 35 until a separate decision.
- No Gradle, AGP, Kotlin or Media3 upgrade is part of V1 planning. Upgrades are evaluated separately.

Implications of API 26 (evidence in §9):

| Area | Current state (verified in source) | Implication of minSdk 26 |
|---|---|---|
| Small notification icon | `GlyphSmallIconProvider` returns the resource icon below API 26 (`SDK_INT < O` guard, lines 55 and 64) | The guard and the resource-icon fallback become dead code. Removing them is part of the minSdk change, and needs the D8 device evidence to be re-checked on API 26+ |
| Notification channels | No app-side channel code found. Media3 creates the media notification | No change expected, but the channel must be confirmed on device at API 26 |
| Glass tiers | `GlassTierPolicy.BLUR_MIN_SDK = 31`; `TONAL` for API 24–30; `OPAQUE` when reduce-transparency is on | API 26 users get `TONAL`. The `TONAL` branch is already the default for 26–30, so visuals on 26+ do not change. Haze 1.1.1 `minSdk` is 21 per `GLASS_RENDERING.md` |
| Runtime permissions | `requiredRuntimePermissions`: `READ_EXTERNAL_STORAGE` below API 33 (manifest `maxSdkVersion=32`); `READ_MEDIA_AUDIO` and `POST_NOTIFICATIONS` from API 33 | API 26–32 keep the storage path. Permission tests on API 26–32 are still required |
| Background execution | Foreground service type `mediaPlayback` declared; playback via Media3 `MediaSessionService` | API 26 has the same background-execution limits as API 24 for this path. Release-time check needed on API 26 (not verified on device) |
| Android Auto | Not implemented | Not affected yet. The Media3 browse tree is independent of minSdk, but the Car App Library minimum must be checked before Stage B |
| Dead code and tests | `SDK_INT` branches in tests (e.g., `MiniPlayerDeviceTest`, `NavigationInsetDeviceTest`) cover 24–25 | Remove 24–25 branches only when minSdk changes. API 26 becomes the lowest tested level, which needs a CI emulator at API 26 added |

## 3. Scope: approved V1 features

Six features are approved for V1. "Existing" means present in source. "Verified" means exercised by a recorded CI run. Full readiness is in `V1_IMPLEMENTATION_PLAN.md` §3.

| # | Feature | Existing today | Gap to V1 |
|---|---|---|---|
| F1 | Likes and favourites | `songs.liked` column, `SongDao.setLiked`, `likedFlow`, `LibraryRepository.likedSongs` | No UI, no like control, no Liked screen |
| F2 | Playlist management | Tables `playlists` and `playlist_songs`, `PlaylistDao` (upsert, add, remove, reorder, position update), `LibraryRepository` playlist methods, `PlaylistAssemblyTest` | No UI. No delete-playlist query. No rename flow. Smart flag has no rule engine |
| F3 | Listening history | `play_history` table, written from `incrementPlayCount` on each counted transition, `recentlyPlayed` and `mostPlayed` flows | No screen. Rows always have `duration_ms = 0` and `completed = false`. No threshold rule, no dedup, no clear action |
| F4 | Playback controls: shuffle, repeat, speed | `setShuffle`, `setRepeat`, `setSpeed` in `PlaybackConnection`. `QueueEntity` stores repeat and shuffle | No UI. `PlaybackUiState` carries `speed` but not shuffle or repeat. Speed sets pitch with speed (see §5.4) |
| F5 | Lyrics experience | `LyricsRepository` (cache, then providers, manual save), `LrcParser` (line and word timing), `LrcLibProvider`, `LyricTrack` active-line logic | No UI. One provider only. No negative cache. No remote-lookup setting |
| F6 | Equalizer and audio settings | `DspController`, `ParametricEqProcessor` (in the renderer chain), `EqComposer`, bass boost, `EqPresets`, AutoEQ text parser and serialiser, `EqProfileDao` | No UI. EQ state persists in DataStore (`eq_state_v1`) and the service restores it (corrected in Stage C; see `DspSettingsStore.kt`, `LunaPlaybackService.kt`). `EqProfileDao` is not referenced by `DspController` or any UI (named profiles not wired) |

Supporting surface, required by F1–F6 and therefore in V1:

- **F7 Now Playing** (the surface that carries lyrics, transport controls, like, speed and EQ entry). Its design is **owner-gated** and must be approved before it is built. Requirements are in `V1_UI_ARCHITECTURE.md` §5.
- **F8 Library navigation** (how the approved screens are reached without a new floating navigation bar). Options are in `V1_UI_ARCHITECTURE.md` §3.

Recommended but not approved (listed for the owner's decision, see `V1_SCOPE_DECISIONS.md`):

- **Sleep timer UI.** Service and test exist (`SleepTimer.kt`, `SleepTimerTest.kt`, `luna.SET_SLEEP_TIMER`). Not in the six; recommended for the Now Playing overflow menu.
- **Navidrome/Subsonic as a V1 source.** The product identity includes user-owned servers, but the six approved features do not. Recommended as a second V1 stage after F1–F6 pass acceptance.
- **Recommendations shelf** (`OnDeviceRecommender`, unit-tested). Not in the six. Deferred.

## 4. Explicit V1 exclusions

| Item | Reason |
|---|---|
| YouTube / InnerTube playback, search and catalogue | Deferred (§1). No permitted route yet |
| JioSaavn catalogue and fallback | Deferred (§1). Awaiting written authorisation |
| Spotify (any route) | Unofficial route captures session cookies (Mochy `sp_dc`). Official route not evaluated for V1 |
| Google OAuth and YouTube playlist screens | Owner decision: YouTube deferred |
| FloatingNav | Owner scope lock |
| Full-screen Now Playing **redesign**, mini-player **redesign** | Owner scope lock. The Now Playing requirements in §5 are documented, but the build is gated |
| Native DSP, JamesDSP/EEL2 scripts, native FLAC, USB DAC | COMPLIANCE §6 (no C/C++ in V1) |
| Casting, Android Auto, home-screen widgets | Not approved for V1. Platform work, see roadmap Phase 5 |
| Crossfade, gapless changes, ReplayGain | Not approved. Playback refactors are out of scope |
| Smart playlist rule engine | The `isSmart` flag is not an implementation. Rules need design |
| Lossless, Hi-Res or bitrate badges | COMPLIANCE §7. Shown only when the source reports them |
| Analytics, crash reporting, telemetry | COMPLIANCE §8 |
| Cloud backup of library data | `allowBackup=false`; backup needs a privacy and migration decision |
| Remote listening-analysis services (Echo `FlowNeuroengineApi` pattern) | Sends listening data off device. Not adopted |

## 5. Acceptance criteria

Each criterion is testable. "Device" means an instrumented run on API 26, 30 and 34 or a documented manual check. Criteria marked **[gate]** must pass before the feature is called complete.

### F1 Likes and favourites

- A1.1 **[gate]** A user can like and unlike a song from Now Playing and from every song row that shows a menu (Library, Playlist detail, History, Queue).
- A1.2 **[gate]** The Liked screen lists exactly the songs with `liked = 1`, sorted by title, and updates without restart when a song is unliked.
- A1.3 Liked state survives process death and app restart.
- A1.4 Liking a song that is in the queue or playing updates its control state within one frame of the write (no stale icon).
- A1.5 A song deleted from MediaStore and removed from the library also disappears from Liked (no orphan rows). **Stage D (D-GF):** a song that a successful scan no longer finds is hidden from Liked, but its like reference is kept (freeze §7.4). "No orphan rows" is refined accordingly.
- A1.6 Liked state is not exported or sent anywhere (no network).

### F2 Playlist management

- A2.1 **[gate]** Create a playlist with a non-blank name (blank names are rejected with a message). Names are trimmed.
- A2.2 **[gate]** Rename, and delete a playlist. Delete removes its membership rows (cascade), but **not** the songs from the library. Delete asks for confirmation.
- A2.3 **[gate]** Add a song to a playlist from any song menu. A song may appear once per playlist (the add is a no-op with feedback if it already exists).
- A2.4 **[gate]** Remove a song from a playlist (membership only; the song stays in the library).
- A2.5 **[gate]** Reorder songs in a playlist by drag. Positions are contiguous from 0 after every edit.
- A2.6 Play a playlist from its first song, and play from any row. The queue shows the playlist order.
- A2.7 Playlist membership and order survive restart. Restarting during a reorder must not corrupt positions (test with an interrupted transaction).
- A2.8 Deleting a song from the library (if the library ever supports it) removes it from every playlist (cascade, already in schema).
- A2.9 The `isSmart` flag stays false and unexposed in V1. Smart playlists are not implemented and are not labelled as such.

### F3 Listening history

- A3.1 **[gate]** The History screen lists plays, most recent first. A song played twice appears twice (one row per play), each with its time.
- A3.2 **[gate]** A play is recorded only after a defined threshold (proposed: 30 seconds of audible playback or 50 percent of duration, whichever is shorter; owner decision in `V1_SCOPE_DECISIONS.md` D-H1). Skipping a song in the first seconds does not record a play. Today's behaviour (record on every counted transition) changes and must be called out in the release notes. **Stage D: decided** as 30 seconds or 50 percent of duration, whichever comes first (D-H1; freeze §6).
- A3.3 Each recorded row stores real `duration_ms` (time actually played) and `completed` (reached the end). Rows with `duration_ms = 0` no longer appear after the change.
- A3.4 Repeat-one does not record a new row on each loop unless the threshold is met again for that loop (owner decision D-H2).
- A3.5 Restoring a saved queue on launch records nothing (existing behaviour, keep it covered by a test).
- A3.6 **[gate]** Clear history asks for confirmation and removes all rows. Clear does not change `play_count` on songs unless the user chooses that (owner decision D-H3).
- A3.7 History is local only. It is never transmitted (COMPLIANCE §8).
- A3.8 Empty state: "Nothing played yet" with no broken controls.

### F4 Playback controls: shuffle, repeat, speed

- A4.1 **[gate]** Shuffle toggles shuffle mode. The control shows its state (on or off) to TalkBack. Shuffle state is read from the playback service, not kept only in the UI.
- A4.2 **[gate]** Repeat cycles off → all → one. Each state has a distinct icon and content description.
- A4.3 **[gate]** Speed offers a bounded set of values (proposed 0.5× to 2.0×, in 0.25× steps, default 1.0×). The chosen speed applies to the current track and to later tracks in the session. **Stage D: decided** as seven values, 0.50× to 2.00× in 0.25× steps (D-P2; freeze §5). Default 1.0×.
- A4.4 **[gate]** Speed does **not** change pitch by default. Today `setSpeed` calls `PlaybackParameters(s)`, which sets pitch equal to speed. The fix must set pitch to 1.0 explicitly, and the device test must confirm that the output is not pitch-shifted. Pitch-shifting speed, if wanted, is a separate option (D-P1).
- A4.5 Shuffle, repeat and speed survive a process restart. Shuffle and repeat already persist through `QueueEntity`; speed must be added to the persisted state.
- A4.6 The queue sheet shows the upcoming order, removes an item, and reorders an item (these use existing `removeFromQueue` and `moveInQueue`).
- A4.7 Changing shuffle does not interrupt the current track.
- A4.8 Lock-screen and notification controls (existing) keep working after a shuffle or repeat change made in the app (device test).

### F5 Lyrics

- A5.1 **[gate]** Lyrics open from Now Playing and show one of these states: **synced** (current line highlighted, tap-to-seek), **plain** (static text), **instrumental** (a clear label), **loading**, **not found**, **network error** (with retry), **disabled by setting** (remote lookup off and nothing cached).
- A5.2 **[gate]** Synced lyrics advance with playback. The highlighted line updates within 250 ms of the line time (device check, with a fixed test track).
- A5.3 Word-timed lyrics highlight words (where `LyricLine.hasWordTiming`). Lines without word timing fall back to line highlighting.
- A5.4 **[gate]** Remote lookup (LRCLIB) is controlled by a setting, default **off** until the owner decides D-L1. When off, the app sends no lyric request. When on, the request sends title and artist only.
- A5.5 Fetched lyrics are cached (existing). Negative results (not found) are cached for a bounded time (proposed 7 days) so the app does not repeat requests on every open.
- A5.6 Manual lyric entry: the user can paste LRC or plain text. Saved lyrics take precedence over provider lyrics for that song and are labelled as user-entered.
- A5.7 A user can remove manual lyrics and return to the cached or remote result.
- A5.8 Malformed LRC does not crash the parser. Lines without timestamps are kept as plain text.
- A5.9 Lyrics text is selectable and scalable with the system font setting, with no clipping at 200 percent font scale.

### F6 Equalizer and audio settings

- A6.1 **[gate]** An equalizer screen toggles the EQ on and off (bypass), shows the current preset, and offers the factory presets from `EqPresets`.
- A6.2 **[gate]** Bass boost is adjustable within the existing bounded range (`EqComposer.BASS_MAX_DB`).
- A6.3 **[gate]** The EQ state (enabled, preset or custom curve, bass boost) persists across restarts. Today it does not. Persistence uses `EqProfileDao` or an equivalent store, to be decided (D-E1).
- A6.4 A user can import an AutoEQ-style text profile (`ParametricEQParser`) and save it as a named profile. Invalid text shows a specific error and changes nothing.
- A6.5 Bypass keeps the user's settings (existing: `DspController.setEnabled` keeps `baseEq`).
- A6.6 Device compatibility: the EQ is inserted in the renderer chain with integer PCM output (`LunaRenderersFactory`, float output off). A device test must confirm that the EQ is audibly active on at least one API 26 and one API 34 device (via a measurable level check, not by ear).
- A6.7 The screen states its limits plainly: "Applies to all audio in Macha. Not bit-perfect." Macha does not claim bit-perfect output (COMPLIANCE §7).
- A6.8 Changing settings while playing applies without a stop or a glitch that the device check can detect (sampled test).

### Cross-cutting criteria

- X.1 **[gate]** Every screen has loading, empty, error and permission states, as specified in `V1_UI_ARCHITECTURE.md` §6.
- X.2 **[gate]** Every interactive control has a content description or a visible label. Touch targets are at least 48 dp.
- X.3 **[gate]** The app works on API 26 (new minimum), 30 and 34 (device). API 29 remains a regression target while the CI matrix still includes it.
- X.4 **[gate]** No network request is made by any V1 feature except the LRCLIB lookup when the owner-approved setting is on.
- X.5 **[gate]** No analytics or crash SDK is added (COMPLIANCE §8).
- X.6 **[gate]** The README contains the "Inspired by" section for VIVI, Echo and Mochy (COMPLIANCE §9, currently missing).
- X.7 No capability badge or button is shown for a feature that does not work (COMPLIANCE §7).

## 6. Non-functional requirements

- **Performance.** Opening the Library or a playlist with 5,000 songs renders the first screen without a visible stall (device check, to be measured, target to be set after a baseline).
- **Reliability.** No data loss on process death for likes, playlists, history, speed, shuffle, repeat, EQ and lyrics (the cases in §5).
- **Privacy.** Local-first. Only LRCLIB (opt-in) and, later, user-configured servers may use the network.
- **Accessibility.** TalkBack labels, state announcements for toggles (shuffle, repeat, like, EQ bypass), 48 dp targets, contrast from `Contrast.kt`, reduce-transparency honoured.

## 7. Dependencies on the C.1 gate

Feature implementation is gated by C.1 closure (see `V1_IMPLEMENTATION_PLAN.md` §1). Specifically:

- D7 (focus and window guard) and D15 (SystemUI fatal detection) protect the device tests every feature will rely on.
- D2, D5, D6, D9 and D10 are mini-player gesture defects. The mini-player is the surface where like and playback controls will appear, so those defects must be closed before any control is added to it.
- D8 changes the notification icon. Shuffle and repeat changes affect the notification, so D8 must be closed first.

## 8. Glossary

- **Synced lyrics**: LRC lines with timestamps. **Plain lyrics**: text without timing.
- **Threshold play**: a play counted only after the user has listened for the defined time.
- **Bypass**: EQ off without losing the user's curve.

## 9. Evidence labels

- **Verified**: exercised by a recorded CI run. The basic playback path, notification and lock-screen controls, and the MediaStore scan qualify on API 29, 30 and 34 (`docs/C1_REMEDIATION_REPORT.md`). The glass screenshot test exists, but a passing CI run for it is not confirmed in this milestone, so it is not listed as verified.
- **Implemented, not exposed**: source present and unit-tested, no UI path.
- **Partial**: some of the feature is in source.
- **Planned**: a decision exists, no code.
- **Unverified**: source-level claim, no device run.
- **Blocked by policy or platform**: see `COMPLIANCE.md`.
- **Deferred**: owner-approved postponement, objective retained.
