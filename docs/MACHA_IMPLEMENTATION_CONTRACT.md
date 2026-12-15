# Macha implementation contract (Stage D)

Status: **contract, documentation only.** Date: 2026-12-08. Branch `arena/b20fd95b-macha`. Companion to `docs/MACHA_OWNER_DECISION_FREEZE.md` (the decisions, with IDs AC-* and §-references). Where this document and the freeze disagree, the freeze wins and this document must be corrected.

**No test in this document has passed.** "Specified" means a test is defined. "Run" means it was executed, and only then can evidence be recorded. Evidence columns are blank.

**C.1 remains NOT APPROVED.** Stage D.2 records the owner's Q-13 decision (Option B): C.1 gates playback-touching work only. Items marked **[C.1]** are the gated parts; their UI shells are not gated (§0 and freeze §13).

Conventions: "current" means the repository at commit `2d9edcd`. Paths are relative to the repository root.

---

## 0. C.1 boundary (OWNER-APPROVED Option B)

Authoritative text: `MACHA_OWNER_DECISION_FREEZE.md` §13. Summary:

- **Allowed before C.1 approval:** visual design system and theme foundation; UI-only layout changes; navigation presentation and screen composition; accessibility, responsive layouts and polish; UI components that change no playback or database behaviour; theme preference persistence in its own store; read-only queries for UI; build and test changes that touch no playback code.
- **Blocked until C.1 approval:** playback engine and MediaSession changes; queue, transport and playback state changes; playback speed and play-count logic; scanner and database reconciliation, Room schema and migrations, new write paths; changes to playback lifecycle, playback persistence or stability-sensitive logic.
- **Isolation rule:** split a crossing task. Ship the UI part with inert state and callbacks. Put the gated logic in a separate change that waits for C.1. Never merge gated logic just to make UI compile.

Items marked **[C.1]** below are the gated parts only. Their UI shells are not gated.

---

## 1. Per-decision contract

### 1.1 D-G8 Product identity (Macha)

| Field | Content |
|---|---|
| Verified current state | `applicationId` and namespace `com.luna.app` (`app/build.gradle.kts:10,14`); `app_name` "Luna" (`app/src/main/res/values/strings.xml:3`); introduced by commit `d2bd972` (renamed from `com.macha.app`, "Macha", in `f72c219`). Debug-key signed only; one debug pre-release (`luna-debug-latest.apk`). 127 files mention Luna; 6 files mention Macha (`git grep`). Lyrics user agent `Luna/0.1` (`core/lyrics/build.gradle.kts:17`). Notification icon `ic_stat_luna` (`C1_REMEDIATION_REPORT.md`) |
| Required final state | Phase 1: all user-visible text, label, notification resource and lyrics user agent say Macha. Phase 2 (separate, approved): `applicationId` `com.macha.app`. Phase 3 (optional, not scheduled): Kotlin packages |
| Modules | `:app` (manifest, `res/values`, `LunaApplication`/`MainActivity` class names are Kotlin, Phase 3); `:core:lyrics` (user agent); `:core:playback` (notification icon provider, `GlyphSmallIconProvider.kt`); docs **Stage D.2:** the notification icon resource and its naming in `core/playback` are **[C.1]**. Strings, launcher label, UI text and the lyrics user agent are not gated. |
| Persistence implications | Phase 1: none. Phase 2: **new application sandbox**; Room DB (`MusicDatabase` v1) and DataStore (`playback_speed`, `eq_state_v1`) are not migrated; user must reinstall; no in-app export exists. `allowBackup="false"` |
| UI implications | Launcher label, About screen (V1-REC-6), splash text, notification title |
| Tests | Unit: none needed. Instrumentation: update `AppIdentityEvidenceTest` expectations (specified). Device: launcher label reads "Macha" (manual, specified). Scan: no user-visible "Luna" (grep, specified) |
| Edge cases | Installed debug `com.luna.app` coexists with `com.macha.app` after Phase 2 (two apps); notification channel id reuse; intent or deep-link authorities; `FileProvider` authority (none found in grep, verify) |
| Dependencies | Owner decision on Phase 2 (Q-9). Phase 1 can precede the minSdk PR |
| Implementation order | Identity Phase 1 in the first identity PR; Phase 2 only after approval; Phase 3 never without a separate decision |
| Migration strategy | See freeze §2.6. Phase 2 is **not executed** in Stage D |

Acceptance (from freeze): AC-G8-01 (launcher "Macha"), AC-G8-02 (no user-visible "Luna"), AC-G8-03 (`applicationId` unchanged until approval), AC-G8-04 (artifact name "Macha").

### 1.2 D-N1 / D-N2 Navigation (five destinations) and full-screen Now Playing

| Field | Content |
|---|---|
| Verified current state | `enum class LunaTab` with 3 entries: Library, Liked, Playlists (`app/src/main/kotlin/com/luna/app/ui/LunaApp.kt:46-50`). `NavigationBar` used (Option B bar type). Now Playing is a full-screen overlay (`NowPlayingScreen.kt`, 591 lines) |
| Required final state | Five destinations in order: Library, Search, Playlists, History, Liked. Each has its own route, state, back stack and scroll position. Now Playing remains a dedicated full-screen overlay (D-N1). Mini player visible above the bar on all five destinations |
| Modules | `:app` (`ui/LunaApp.kt`, `ui/LibraryScreen.kt`, new `ui/SearchScreen.kt`, new `ui/HistoryScreen.kt` (names proposed), `ui/MiniPlayer.kt`); `:core:data` (queries, `MusicDaos.kt`); `:core:design-system` (bar styling only) |
| Persistence implications | None for navigation itself. Search adds queries only (no new table). History reads existing `HistoryEntities`. Liked reads existing like state (`UserSongState`). No schema change expected |
| UI implications | Five labelled items. Search field in top bar or screen. Empty states for Search and History. Clearance of list footers measured from the top of the bar (already implemented for three items; re-check) |
| Tests | Unit: `LunaTab` order and count (specified). Unit: Search query logic over local fakes (specified). Instrumentation: `NavigationInsetDeviceTest` extended to five items (specified). Device: scroll and back-stack restoration after rotation and process death (specified). Device: airplane mode Search (specified). Manual: Now Playing open and close returns to same destination (specified) |
| Edge cases | Back from non-Library returns to Library first. Re-tap of current item scrolls to top. Now Playing opened from a History row. Empty library. Search with no results. Very long lists under the mini player |
| Dependencies | C.1 for playback-touching navigation (open from mini player is not playback). Search depends on library data. History depends on the existing history layer, which must be verified during implementation (`HistoryEntities`, `MusicDaos`). Q-1 (Albums and Artists segments in Library) |
| Implementation order | Stage 3 (five destinations) after Stage 1 (design/theme foundation) and Stage 2 (Now Playing layout defects). Search and History content in Stage 4 |

Acceptance: AC-N-01 to AC-N-07 (freeze §3.4).

### 1.3 D-V1 / D-V2 Visual theme (dynamic, manual, AMOLED)

| Field | Content |
|---|---|
| Verified current state | `LunaThemeConfig.useDynamicColor = true` by default (`core/design-system/.../theme/Theme.kt:19-24`); `MainActivity.kt:21` `LunaTheme { }` uses defaults, so **Android dynamic colour is applied by default on API 31+** (violates the precedence rule). **No theme preference is persisted** (the doc comment claims DataStore; no key exists). `ArtworkPalette` exists in `core/design-system/.../components`. No AMOLED theme. `darkTheme` follows the system |
| Required final state | Theme modes: Macha dark (default), AMOLED black (`#000000` surfaces), artwork-derived (per-artwork palette), with Light not offered in V1 (Q-8 resolved by D-V1). Precedence: manual choice > artwork mode (only when chosen) > Macha palette fallback. no Android dynamic colour in V1 (D-V1 extra-mode rule; Q-7 resolved in Stage D.1). Choice persisted in DataStore; applied to all screens at once |
| Modules | `:core:design-system` (`theme/Theme.kt`, `theme/Color.kt`, `components/ArtworkPalette`); `:core:data` (DataStore key for theme settings, new file alongside `PlaybackSettingsStore.kt`); `:app` (`MainActivity.kt` reads the setting; Settings UI) |
| Persistence implications | New DataStore preferences keys (no Room change). Keys must be versioned (for example `theme_v1`) and missing keys default to Macha dark. Restoration before first frame where possible (preference read is async: plan a loading default) |
| UI implications | Settings → Appearance: Theme (Macha, AMOLED, Artwork), no dynamic colour opt-in in V1 (Q-7 resolved). Contrast must hold for all text and icons. Now Playing and mini player must follow the theme. Glass tier unchanged (BLUR only API 31+; reduce transparency forces opaque) |
| Tests | Unit: precedence function (manual wins; artwork fallback; dynamic off by default) (specified). Unit: contrast ratio for each palette, computed (specified). Unit: `GlassTierPolicy` (existing test file to update for minSdk 26, §1.8). Instrumentation: theme persists across restart (specified). Device: API 26 and API 31+ default palette check (specified). Device: artwork extraction failure fallback (specified). Visual: screenshots per theme on each top-level screen (specified; reuse `GlassSurfaceScreenshotTest` pattern) |
| Edge cases | Artwork missing; artwork decode error; extraction returns grey or near-black (fallback to Macha, specified); theme change during playback; system dark mode change while Macha dark is chosen (manual choice wins); reduce transparency enabled |
| Dependencies | Settings screen (S-series). Coil artwork loading. minSdk is not required (Stage D.1 correction) |
| Implementation order | **Stage 1** (design/theme foundation), before any screen work, because every later screen uses the palette |

Acceptance: AC-V-01 to AC-V-08 (freeze §4.5).

### 1.4 D-P2 Playback speed (0.50 to 2.00, seven steps, pitch 1.0)

| Field | Content |
|---|---|
| Verified current state | `NowPlayingPolicy.SpeedSteps = [0.75, 1, 1.25, 1.5, 2]` (`app/.../ui/NowPlayingPolicy.kt:12`); unit test asserts that list (`NowPlayingPolicyTest.kt:45`). Service clamp `MIN_SPEED 0.5`, `MAX_SPEED 2.0`, pitch `1f` (`core/playback/.../PlaybackConnection.kt:243-264`). Persisted `playback_speed` Float in DataStore (`core/data/.../settings/PlaybackSettingsStore.kt`), restored by `SpeedRestoreRule` |
| Required final state | `SpeedSteps = [0.50, 0.75, 1.00, 1.25, 1.50, 1.75, 2.00]`. All seven shown. Pitch always 1.0. Controls fit portrait and landscape. Verification reads `Player.playbackParameters` |
| Modules | `:app` (`NowPlayingPolicy.kt`, `NowPlayingScreen.kt:427` chips); `:core:playback` (no range change needed; clamp already 0.5 to 2.0); `:core:data` (no change, key stays `playback_speed`) |
| Persistence implications | None. Existing values (0.75, 1.0, 1.25, 1.5, 2.0) are members of the new set. Values outside the set clamp to nearest (freeze §5.3) |
| UI implications | Seven chips may not fit at small widths: use a horizontal scroller or a two-row layout. Test at 320 dp and landscape. Labels 0.50× to 2.00× |
| Tests | Unit: `NowPlayingPolicyTest` updated to seven values (specified). Unit: `SpeedRestoreRule` clamping (existing, extend). Device: each chip sets `playbackParameters.speed` and `pitch == 1.0` (specified; reads the player, not chip state). Device: restore after restart (specified). Device: portrait and landscape layout (specified) |
| Edge cases | Speed change while paused; speed change across a track change (must persist); service restart; speed is per-app, not per-track (confirm: the existing `playback_speed` key is global) |
| Dependencies | **[C.1]**: touches playback. Now Playing layout (Stage 2) must land first, because the chips live there |
| Implementation order | Stage 7 (playback-speed and play-count rules) after Stage 2 and after C.1 closure |

Acceptance: AC-P-01 to AC-P-05 (freeze §5.4).

### 1.5 D-H1 Play count (30 s or 50 %)

| Field | Content |
|---|---|
| Verified current state | `PlayCountRule.shouldCount` = `playWhenReady && reason != REPEAT` (`core/playback/.../PlayCountRule.kt:14-16`). `PendingPlayCount` counts a paused-loaded track on first start (`PendingPlayCount` (class in `PlayCountRule.kt`)). `LunaPlaybackService.onMediaItemTransition` calls `library.incrementPlayCount`. **Current rule is transition-based, not D-H1** **Stage D.1:** two separate events today. `PlayHistoryTracker` writes one record at play end, with a position-based `listenedMs` stored in `play_history.duration_ms`. The count is written at transition (audit §3.2). |
| Required final state | A pure JVM threshold rule: `listened >= min(30 s, 0.5 × duration)` (duration unknown or zero → 30 s), counted once per play. Listened time is real playback time (pause excluded, forward seek excluded). Track change resets. Repeat-one does not recount. `play_count` and history row written from the same event |
| Modules | `:core:playback` (new pure rule, e.g. `PlayThresholdRule.kt`; service wiring in `LunaPlaybackService.kt`; `PendingPlayCount` (class in `PlayCountRule.kt`) reworked or retained for paused restores); `:core:data` (`incrementPlayCount`, history insert: same transaction); `:core:domain` (model, no change expected) **Stage D.1:** reuse `PlayHistoryTracker.kt` as the history writer. Its listened time is position-based, so a content-time accumulator is needed (audit §3.3). |
| Persistence implications | `play_count` and history rows written together, ideally in one Room transaction. No schema change expected if the existing history table holds the event. Verify in `HistoryEntities` before implementation. The in-memory counter is lost on process death (confirm, freeze §6.3) |
| UI implications | None directly. History and any play count display must not change meaning without a note in the UI spec |
| Tests | Unit (JVM, specified): threshold for 3-minute track (30 s), 20 s track (10 s), zero/unknown duration (30 s), exact boundary, pause and resume, forward seek, repeat-one, track change, paused restore. Instrumentation (specified): `play_count` and history row agree after a played track. Device (specified): a 20 s file is counted once. **[C.1]** |
| Edge cases | Seek backward after threshold (already counted; no second count); skip before threshold (no count); queue end; crossfade (not implemented; PB-2); speed change mid-track (real-time measurement, freeze §6.3) |
| Dependencies | **[C.1]**. Q-2 (D-H2 repeat-one history rows), Q-3 (D-H3 clear history) |
| Implementation order | Stage 7, after Stage 2, with the speed work. Tests written before the rule change |

Acceptance: AC-H-01 to AC-H-09 (freeze §6.5).

### 1.6 D-GF Deleted files (automatic removal after successful scan only)

| Field | Content |
|---|---|
| Verified current state | `MediaStoreScanner.scan()` upserts songs, albums and artists; **never removes missing songs** (`core/data/.../scan/MediaStoreScanner.kt:36-56`). `SecurityException` returns failure (correct, no deletion). Only playlist and playlist-song deletes exist (`MusicDaos.kt:99-108`). Room **version 1**, `exportSchema = true` (`MusicDatabase.kt:25,36`). Permission path is API-aware (`ui/Permissions.kt`) **Stage D.1:** a null cursor returns an empty list and must become a failure; song id is the MediaStore `_ID`; no file path column; `playlist_songs` cascades from `songs`; likes are on `songs.liked`; `play_history` has no foreign key (audit §4.1). |
| Required final state | Successful scan (freeze §7.3 predicate) marks absent songs as missing (soft removal, `missing_since` or equivalent), hides them from lists, keeps playlist entries and likes, restores on return. No removal on failed, cancelled, denied or partial scans. Zero-row guard. Repeat scans idempotent |
| Modules | `:core:data` (`scan/MediaStoreScanner.kt`, new reconciliation planner, DAO methods in `MusicDaos.kt`, `MusicDatabase.kt` migration 1 to 2); `:core:domain` (scan result model); `:app` (LibraryViewModel reads missing flag; list filters) |
| Persistence implications | **Room schema change (version 1 to 2) with migration and exported schema JSON. Not performed in Stage D.** Playlist references kept. Likes kept (`UserSongState`). Identity matching by MediaStore id and content URI (Q-6) **Stage D.1:** soft removal is required, because a hard delete cascades to playlists and removes likes (audit §4.2). |
| UI implications | Missing songs hidden; playlist entries may show "unavailable" if still referenced; optional user action to drop entries (specified only) |
| Tests | Unit (JVM, specified): success predicate (all four conditions, freeze §7.3); planner for missing, restored, empty-library cases. Room instrumentation (specified): migration 1 to 2 with data preserved; marker set only on success; counts unchanged on failed scan; playlist and like rows kept. Device (specified): remove a file from storage, rescan, row hidden and playlist entry retained; restore file, rescan, visible again |
| Edge cases | MediaStore not yet populated (zero rows); external volume unmounted; scan cancelled mid-way; permission revoked mid-scan; song playing when removed (playback must not crash; **[C.1]**); duplicate files; ids changing after rescan (Q-6) |
| Dependencies | Room migration plan; Q-5, Q-6; C.1 for the playing-track edge case. Partly independent of playback |
| Implementation order | Stage 6 (library reconciliation and metadata defects) |

Acceptance: AC-GF-01 to AC-GF-06 (freeze §7.6).

### 1.7 Navigation and library data (Search and History) — dependency note

Search and History are specified inside §1.2 and rely on §1.6 only for the missing-song filter (hidden rows). Until §1.6 lands, Search and History must exclude nothing extra; they show what Library shows. This avoids a second definition of "missing".

### 1.8 D-M1 minimum API 26

| Field | Content |
|---|---|
| Verified current state | `minSdk = 24` in `:app`, `:core:audio-dsp`, `:core:data`, `:core:design-system`, `:core:lyrics`, `:core:playback` (six Android modules). Five JVM modules have no minSdk and are unaffected (`common`, `domain`, `dsp-core`, `lyrics-core`, `recommendations`). `compileSdk` and `targetSdk` = 35 everywhere |
| Required final state | `minSdk = 26` in the six Android modules. `compileSdk`/`targetSdk` unchanged. No unrelated dependency upgrades |
| Modules | The six Android `build.gradle.kts` files; `GlassTierPolicyTest.kt` (API 24 cases become unreachable: update); `GlyphSmallIconProvider.kt:55,64` (`SDK_INT < O` checks become dead: remove in the same PR) |
| Persistence implications | None |
| UI implications | None expected. Glass: API 26 to 30 use TONAL (no blur), which is already the case for 26 to 30 |
| Tests | Lint with minSdk 26 (specified). Unit tests for `GlassTierPolicy` at 26, 30, 31 (specified). Instrumentation on API 26 device or emulator (specified; no evidence). Notification channel creation on API 26 (specified; **unverified** that Media3 creates it) |
| Edge cases | `POST_NOTIFICATIONS` (API 33+ only, already guarded); `READ_EXTERNAL_STORAGE` for API 26 to 32; Media3 1.4.1 on API 26 (verify); Room 2.6.1 (verify); Haze 1.1.1 on API 26 (declared minSdk 21 per `GLASS_RENDERING.md`, verify) |
| Dependencies | Not playback-touching under Q-13 Option B, so not C.1-gated. Q-10 wording still open. Dead-guard removal in `core/playback` is **[C.1]** and excluded from this PR |
| Implementation order | First code PR, after the owner confirms Q-10 |

Acceptance: AC-M-01 to AC-M-05 (freeze §8.4).

---

## 2. Implementation sequence and dependencies

The owner's order (Stage D §7) is kept. Items marked **[C.1]** are playback-touching and cannot start until C.1 is closed (Q-13 Option B, §0). Their UI shells proceed.

| Step | Work | Depends on | Gate |
|---|---|---|---|
| 0a | Owner answers Q-9 (Phase 2 identity timing) and Q-10 (minSdk wording). Q-13 is approved (Option B) | Owner | None |
| 0b | minSdk 26 PR (§1.8, build and tests only; excludes playback-module source) and identity Phase 1 (§1.1, strings and UI only) | 0a | Not C.1-gated (Option B). Q-10 wording open |
| 1 | Design and theme foundation (§1.3): precedence, persistence, AMOLED, artwork fallback | None. Independent of 0b (theme does not need minSdk) | Not gated (Option B). Q-7 and Q-8 resolved by D-V1 |
| 2 | Now Playing layout defects (responsive layout, chips, header, portrait and landscape) | 1 | Layout: not gated. Wiring of speed, transport or queue to the player: **[C.1]** |
| 3 | Five navigation destinations (§1.2) | 1 | Not gated (navigation presentation) |
| 4 | Search and History over existing data (§1.2, §1.7) | 3 | UI and read-only queries: not gated. Any write path or schema change: **[C.1]**. Segment question Q-1 |
| 5 | Equaliser and sleep-timer UI (S26–S27, D-S1) | 2 | Screen shell: not gated. Wiring to DSP, EQ application or the sleep timer: **[C.1]**. D-E1 and D-S1 are open |
| 6 | Library reconciliation (§1.6) and metadata defects | Owner-approved migration plan; Q-5, Q-6 | **[C.1]**: scanner and database reconciliation are blocked (Option B) |
| 7 | Playback-speed UI (§1.4) and play-count rule (§1.5) | 2, C.1 | **[C.1]** |
| 8 | Verification across API 26 devices and the Mi A2 | 0b to 7 | Device availability |

Notes:
- Stage 6 (Room migration) must not be merged in the same PR as Stage 7 (playback). Both are **[C.1]** under Option B, because scanner and database reconciliation are blocked.
- Stage 5 (EQ and sleep-timer UI): the screen shell is not gated. Wiring it to the DSP or the sleep timer changes playback, so that part is **[C.1]** and must be split out (§0 isolation rule).
- Dependency map (summary): theme (1) before screens (2–5); navigation (3) before Search and History (4); Room migration (6) before missing-song filters in Search and History; C.1 before any service change (5 if service-touching, 7).

## 3. Traceability matrix

Columns: Decision → Requirement → Source area → Test (specified) → Acceptance evidence (blank until run).

| Decision | Requirement | Source area | Test (specified) | Acceptance evidence |
|---|---|---|---|---|
| D-G8 | R-G8-1 user-visible name Macha | `app/src/main/res/values/strings.xml`, `ui/*` | Grep for "Luna" in UI strings; device label check | _not run_ |
| D-G8 | R-G8-3 no applicationId change without approval | `app/build.gradle.kts:14` | Diff check in PR (no change to `applicationId`) | _not run_ |
| D-N2 | Five destinations in order | `ui/LunaApp.kt:46` (`LunaTab`) | Unit: enum order and count; `NavigationInsetDeviceTest` | _not run_ |
| D-N2 | State restoration per destination | `ui/LunaApp.kt` | Device: rotation and process death | _not run_ |
| D-N1 | Now Playing full-screen overlay kept | `ui/NowPlayingScreen.kt` | `NowPlayingDeviceTest` (existing 7 tests; re-run) | _not run in Stage D_ |
| D-N2 | Search is local only | `ui/SearchScreen` (new); `core/data` queries | Device: airplane mode search | _not run_ |
| D-N2 | History uses existing layer | `HistoryEntities`, `MusicDaos.kt` | Instrumentation: rows match data layer | _not run_ |
| D-V1 | Macha palette default; no automatic system dynamic colour | `theme/Theme.kt:19-24`; `MainActivity.kt:21` | Unit: precedence; device: default palette on API 26 and 31+ | _not run_ |
| D-V1 | Manual choice beats artwork | `theme/Theme.kt`, `ArtworkPalette` | Unit: precedence function | _not run_ |
| D-V1 | Fallback on artwork failure | `ArtworkPalette` | Unit and device: missing artwork | _not run_ |
| D-V1 | Theme persists | DataStore (new key) | Instrumentation: restart | _not run_ |
| D-V2 | AMOLED `#000000` option | `theme/Color.kt` | Unit: colour values; screenshot | _not run_ |
| D-V1/V2 | Contrast maintained | `theme/Color.kt` | Unit: computed contrast ratios | _not run_ |
| D-V1 | Low-power: no heavy blur below API 31 | `glass/GlassTier.kt` | `GlassTierPolicyTest` (update for 26) | _not run_ |
| D-P2 | Seven speed steps | `ui/NowPlayingPolicy.kt:12`; `ui/NowPlayingScreen.kt:427` | `NowPlayingPolicyTest` (update) | _not run_ |
| D-P2 | Pitch stays 1.0 | `PlaybackConnection.kt:264` | Device: `playbackParameters.pitch == 1.0` for each step | _not run_ |
| D-P2 | Persist and restore | `PlaybackSettingsStore.kt`, `SpeedRestoreRule` | Instrumentation and JVM test | _not run_ |
| D-P2 | Fits portrait and landscape | `NowPlayingScreen.kt` | Device screenshots at 320 dp and landscape | _not run_ |
| D-H1 | 30 s or 50 % threshold | `core/playback` new rule; `PlayCountRule.kt` | JVM tests (threshold table) | _not run_ |
| D-H1 | Once per play; repeat-one; pause; seek; track change | `PendingPlayCount` (class in `PlayCountRule.kt`), `LunaPlaybackService.kt` | JVM tests and device test | _not run_ |
| D-H1 | `play_count` and history consistent | `core/data` (`incrementPlayCount`, history insert) | Instrumentation: same transaction | _not run_ |
| D-GF | Successful scan removes missing (soft) | `scan/MediaStoreScanner.kt`; DAO; Room migration | Instrumentation: missing row marked | _not run_ |
| D-GF | No removal on failed, cancelled, denied, partial scans | `MediaStoreScanner.kt:36-56` | Instrumentation: row counts unchanged | _not run_ |
| D-GF | Playlists and likes kept | `MusicDaos.kt`, `UserSongState` | Instrumentation: references retained | _not run_ |
| D-GF | Idempotent repeat scans | Planner | JVM and instrumentation | _not run_ |
| D-M1 | minSdk 26 in six Android modules | six `build.gradle.kts` | Lint; Gradle config check | _not run_ |
| D-M1 | compileSdk and targetSdk unchanged | six `build.gradle.kts` | Diff check | _not run_ |
| D-M1 | Works on API 26 | whole app | Device or emulator API 26 | _no evidence_ |

## 4. Testable criteria index

All acceptance criteria are defined in `MACHA_OWNER_DECISION_FREEZE.md`. Summary by decision:

| Decision | Criteria | Count |
|---|---|---|
| D-G8 | AC-G8-01 to AC-G8-04 | 4 |
| D-N1/D-N2 | AC-N-01 to AC-N-07 | 7 |
| D-V1/D-V2 | AC-V-01 to AC-V-08 | 8 |
| D-P2 | AC-P-01 to AC-P-05 | 5 |
| D-H1 | AC-H-01 to AC-H-09 | 9 |
| D-GF | AC-GF-01 to AC-GF-06 | 6 |
| D-M1 | AC-M-01 to AC-M-05 | 5 |

## 5. Evidence policy
1. A criterion is **passed** only when a run is recorded here or in a report, with the command or device, the API level, and the commit.
2. Stage D records **zero** passed criteria.
3. Mi A2 evidence requires the device's Android version (`ro.build.version.sdk`) and the test log. Without it, the Mi A2 column stays "not verified".
4. Screenshots are not proof of contrast; contrast is computed by a test.

## 6. Unverifiable items at this stage
- Mi A2 behaviour: **no evidence**.
- API 26 runtime: **no evidence**.
- Library minSdk at pinned versions (Media3 1.4.1, Room 2.6.1, Coil 3.0.4, Haze 1.1.1): **not checked against POM files**.
- Media3 default notification channel creation on API 26: **not verified**.
- Resolved (Stage D.1): `playback_speed` is global. One DataStore key, not keyed by track (`PlaybackSettingsStore.kt`).
- Resolved (Stage D.1): `play_history` (song_id, played_at_ms, duration_ms holding listened ms, completed) can store a counted play without a schema change. Whether sub-threshold plays are written is an owner question (R-1).
- Tests in §3: **specified, not run**.
