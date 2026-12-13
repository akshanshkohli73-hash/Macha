# Macha V1 implementation plan

Status: **plan only. Nothing here is approved for execution.** Every milestone after M0 requires the owner's approval, and C.1 closure is a hard prerequisite. Effort figures are **planning estimates, not measurements**; they assume one engineer with device testing and carry wide ranges.

## 1. Gate: C.1 closure (M0.1)

Feature work does not start until C.1 is approved by the owner. C.1 is currently **NOT APPROVED** (`docs/C1_REMEDIATION_REPORT.md`).

Items that must be closed with evidence, not assertion:

| Item | Current state (from the remediation report and source) | Closure evidence |
|---|---|---|
| D2 gesture mode on API 30/34 | Unverified | Device run on API 30 and 34 |
| D5, D6, D9, D10 | Open | Per-defect test or recorded evidence |
| D7 focus and window guard | Implemented (`FocusGuard.kt`, uncommitted or committed as per remediation history; verify) | Device run; guard checks foreground package and window owner |
| D8 notification icon | Mitigated; root cause not confirmed; API 24–25 keep the resource icon | Icon seen in the actual shade on API 29, 30 and 34, after updates and track changes |
| D15 SystemUI fatal detection | Aggregator rewritten and fixture-tested (17 tests); API 34 repeat flake open | Repeat workflow where a confirmed SystemUI fatal fails the job, and API 34 runs stable |
| API 34 repeat stability | Run 1 failed once in the normal repeat run; runs 2–5 passed | Repeat runs stable on API 29, 30 and 34 with classified failures |
| Shade test | `openShadeShowing` matches `textContains("luna-test-tone")` (weaker title check) | A full shade test, or an explicit recorded limitation accepted by the owner |

The owner approves C.1. No agent approves it.

## 2. Milestones

Priority: P0 must be done before the feature it blocks; P1 approved V1 feature; P2 needed for V1 completeness.

### M0 Gates and baseline (after C.1)

| Task | Description | Depends on | Priority | Complexity | Effort (estimate) |
|---|---|---|---|---|---|
| M0.1 | C.1 closure and owner approval | Remediation work | P0 | — | Not estimated here |
| M0.2 | **minSdk 24 → 26** as its own PR. Remove `SDK_INT < O` guard in `GlyphSmallIconProvider`, remove 24–25 test branches, check `GlassTierPolicy` tests, confirm channel on API 26, add an API 26 CI device job | M0.1, D-M1 owner decision | P0 | S–M | 1–3 days |
| M0.3 | Confirm the storage permission path on API 26–32 (`READ_EXTERNAL_STORAGE`) with a device run | M0.2 | P0 | S | 0.5–1 day |
| M0.4 | Settle D-C1 (`COMPLIANCE.md` §5.2 wording) | Engineering | Done in milestone E (`ACCOUNT_AUTH_ARCHITECTURE.md`; §5.2 amended, §5.5–5.6 added). Owner decides only Q1 and Q2 | S | Done |

### M1 Foundation (data and playback state)

> **Status after milestone F:** done: M1.1 (schema export and v1 baseline), M1.2 (in-memory DAO tests), M1.4 (pitch fix, device-checked), M2.2 (duplicate add). Not done: M1.3 (shuffle and repeat are in `NowPlaying`, not yet in `PlaybackUiState`), M1.5 (speed persistence), M1.6 (restore play-count tests). Details: `docs/MILESTONE_F_REPORT.md`.

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M1.1 | Turn on `exportSchema = true`; commit schema v1 JSON | M0 | P0 | S | 0.5 day |
| M1.2 | Room instrumented or Robolectric DAO test harness; tests for existing DAOs | M1.1 | P0 | M | 2–3 days |
| M1.3 | Playback state: add `shuffle` and `repeat` to `PlaybackUiState` (P1) | M0 | P1 | S | 1 day |
| M1.4 | Speed pitch fix: `PlaybackParameters(speed, 1f)` (P2); device pitch check | M0 | P1 | S | 1 day |
| M1.5 | Speed persistence (P3), restore on launch | M1.3 | P1 | S | 1 day |
| M1.6 | Unit tests for restore suppression of play counts (P5) | M0 | P1 | S | 0.5 day |

### M2 Likes and playlists (F1, F2)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M2.1 | DAO: `deletePlaylist`, explicit rename, transactional reorder with contiguous positions (S2–S4) | M1.2 | P1 | M | 2 days |
| M2.2 | Duplicate add: the composite primary key already prevents duplicates, but `insertSong` uses `REPLACE`, which would move a repeated song. Change the add path to check membership and return a no-op result. No migration needed | M1.2 | P1 | S | 0.5–1 day |
| M2.3 | Repository methods and view models for Liked and Playlists | M2.1 | P1 | S | 1–2 days |
| M2.4 | `SongRow` with like indicator and `SongActionsSheet` (D-N2 required) | M2.3, D-N2 | P1 | M | 2–3 days |
| M2.5 | Liked screen, Playlists list, Playlist detail (rename, delete, reorder, play) | M2.4 | P1 | M | 3–4 days |
| M2.6 | Add-to-playlist picker and create-playlist dialog | M2.4 | P1 | S | 1 day |

### M3 Listening history (F3)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M3.1 | Owner decision D-H1, D-H2, D-H3 | Owner | P1 | — | Owner |
| M3.2 | Threshold tracker in the playback service: accumulate audible time per item, write one row with real `duration_ms` and `completed` (P4) | M1.6, M3.1 | P1 | M | 2–3 days |
| M3.3 | Repeat-one loop rule (A3.4) | M3.2 | P1 | S | 0.5 day |
| M3.4 | Clear history with confirmation (A3.6) | M3.2 | P1 | S | 0.5–1 day |
| M3.5 | History screen (list, empty state, clear) | M3.2, D-N2 | P1 | S | 1–2 days |

Note: existing rows written with `duration_ms = 0` remain. Decide whether to keep them (recommended) or to mark them as legacy in a migration (D-H4, not yet listed; add to `V1_SCOPE_DECISIONS.md` if needed).

### M4 Playback controls (F4)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M4.1 | Shuffle and repeat controls in the surfaces that exist (Songs queue actions, and the gated Now Playing for the main control) | M1.3, D-N1 for Now Playing | P1 | S | 1–2 days |
| M4.2 | Speed control with named steps (D-P2), applied to current and later items | M1.4, M1.5 | P1 | S–M | 2 days |
| M4.3 | Queue sheet: view, remove, reorder (existing engine calls) (D-N3) | M4.1, D-N1 | P1 | M | 2–3 days |
| M4.4 | Device tests: shuffle and repeat across notification and lock-screen controls (A4.8) | M4.1 | P1 | M | 1–2 days |

### M5 Now Playing (gated) (F7 surface)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M5.1 | **Owner approval of Now Playing requirements** (`V1_UI_ARCHITECTURE.md` §5) and D-N1 | Owner | P0 for M5 | — | Owner |
| M5.2 | Now Playing screen: artwork, transport, progress, state presentation (§5.2) | M5.1, M4.1, M4.2 | P1 | M–L | 4–6 days |
| M5.3 | Like toggle in Now Playing (F1) | M2.4, M5.2 | P1 | S | 0.5 day |
| M5.4 | Overflow (EQ entry, add to playlist, sleep timer if D-S1) | M5.2 | P1 | S | 1 day |
| M5.5 | Accessibility pass (TalkBack labels and state announcements, 200% font scale) | M5.2 | P1 | S–M | 1–2 days |

### M6 Lyrics (F5)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M6.1 | Owner decision D-L1 (default off), D-L2 (7-day negative cache) | Owner | P1 | — | Owner |
| M6.2 | Negative cache with timestamp (S8); migration if needed | M1.1, M6.1 | P1 | M | 1–2 days |
| M6.3 | Lyrics settings: remote lookup toggle, cache information | M6.1 | P1 | S | 0.5–1 day |
| M6.4 | `LyricsView` with synced, plain, instrumental, loading, error, not-found and disabled states; tap-to-seek; active line (A5.1–A5.3) | M5.2 (tab) | P1 | M | 3–4 days |
| M6.5 | Manual lyrics: paste LRC or text; remove (A5.6–A5.7) | M6.2 | P1 | S–M | 1–2 days |
| M6.6 | Malformed LRC tests; 200% font scale check (A5.8–A5.9) | M6.4 | P1 | S | 1 day |

### M7 Equalizer and audio settings (F6)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M7.1 | Persistence store decision D-E1; store EQ state; restore on service start (S7) | M1.1, M1.2 | P1 | M | 2–3 days |
| M7.2 | Profiles: save named profile to `eq_profiles`; list, delete | M7.1 | P1 | S–M | 1–2 days |
| M7.3 | AutoEQ text import with error states (A6.4) | M7.2 | P1 | S | 1 day |
| M7.4 | `EqualizerScreen`: bypass, presets, bass boost, limits text (D-E2) | M7.1, D-N2 | P1 | M | 2–3 days |
| M7.5 | Device test: EQ audibly active on API 26 and API 34 with a reference tone (A6.6); state preserved across restart | M7.1 | P1 | M | 1–2 days |

### M8 Integration and release readiness

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| M8.1 | Full acceptance run: every `[gate]` criterion mapped to a test or a recorded manual check | M2–M7 | P1 | M | 2–3 days |
| M8.2 | README "Inspired by" section (X.6) | None | P1 | S | 0.5 day |
| M8.3 | Remove `docs` claims that no longer match the release (status tables) | M8.1 | P1 | S | 0.5 day |
| M8.4 | Owner release approval | M8.1 | P0 | — | Owner |

### Stage B (after M8 approval)

| Task | Description | Depends on | Priority | Complexity | Effort |
|---|---|---|---|---|---|
| B.1 | Owner approval of D-S2 and of the provider interface design (`ONLINE_SOURCE_STRATEGY.md` §8) | M8.4 | P2 | — | Owner |
| B.2 | Credential store (encrypted) | B.1 | P2 | M | 2–3 days |
| B.3 | Navidrome provider (token and salt auth, streaming, playlists, starred items) | B.2 | P2 | L | 1–2 weeks |
| B.4 | Navidrome CI test server or documented manual test | B.3 | P2 | M | 2–3 days |
| B.5 | Jellyfin provider (API key preferred) | B.3 | P2 | L | 1–2 weeks |
| B.6 | Fallback: local file ↔ user server copy, by identity match (`ONLINE_SOURCE_STRATEGY.md` §7) | B.3 | P2 | M–L | 1–2 weeks |

### Stage C (not scheduled)

Listed for completeness. None starts without an owner decision and, where stated, a legitimate route.

| Item | Blocker |
|---|---|
| YouTube / InnerTube playback (objective retained) | §4.4 route (R1–R3) |
| JioSaavn catalogue and fallback (objective retained) | §5.4 route |
| Android Auto media browse | Album and artist browse, Car App Library check |
| Home-screen widgets | Post-V1 |
| Crossfade, ReplayGain, gapless work | Playback refactor exclusion; owner decision |
| Smart playlist rules | Rule design |
| Recommendations shelf | Owner decision |
| Dependency upgrades (Media3, Room, Kotlin, Haze) | Separate evaluation with evidence |

## 3. Per-feature readiness assessment

Each approved feature: what exists, what is incomplete, what is missing, what can be reused, what must change, required tests, dependencies, complexity. Evidence paths are in the source tree at `474b5e7` plus discovery commit `efeb313`.

### F1 Likes and favourites

- **Exists:** `songs.liked` column; `SongDao.setLiked`, `likedFlow` (ordered by title); `LibraryRepository.setLiked`, `likedSongs`.
- **Incomplete:** no UI of any kind. No like state visible in any list.
- **Missing:** like toggle in rows and Now Playing; Liked screen; state announcement; orphan check on library removal (none exists yet, since the library cannot remove songs).
- **Reuse:** the DAO, repository and flow as they are.
- **Modify:** nothing in the data layer, unless a like-toggle transaction with a play-state update is needed (not expected).
- **Tests:** DAO test (set, read, sort, persistence across reopen); view-model test for list updates; device test for the heart toggle state.
- **Dependencies:** M1.2 (DAO test harness), M2.4 (row component), D-N2 (navigation).
- **Complexity:** S.

### F2 Playlist management

- **Exists:** tables `playlists`, `playlist_songs` with cascade foreign keys; `PlaylistDao` (upsert, insert membership, remove, ids by position, update position, flows); `LibraryRepository` create, add, remove, reorder; `PlaylistAssemblyTest` (unit test, assembly only).
- **Incomplete:** `reorderPlaylist` relies on `updatePosition`; contiguity is not guaranteed by the schema. No explicit rename.
- **Missing:** delete playlist (no DAO query); rename; UI; add-from-song; duplicate-add rule in code (the schema's composite primary key prevents duplicate rows, but `insertSong` uses `REPLACE`, which would move a repeated song to a new position); contiguous repair; queue from a playlist.
- **Smart playlists:** the `is_smart` flag exists in `PlaylistEntity` and in the domain model. No rule evaluation exists. **Not implemented. Not to be presented as a feature.**
- **Backup:** not in V1. Playlists are lost on uninstall (`allowBackup=false`). Stated in the release notes.
- **Reuse:** all DAO methods; `PlaylistAssemblyTest` as a regression for assembly.
- **Modify:** add delete and rename; transactional reorder; a membership check before add (no migration; the composite primary key already exists).
- **Tests:** DAO tests for delete cascade, reorder contiguity, duplicate rule; interrupted-reorder test (transaction); device test for drag reorder.
- **Dependencies:** M1.1, M1.2, M2.1–M2.6.
- **Complexity:** M.

### F3 Listening history

- **Exists:** `play_history` table with index on `played_at_ms`; `PlayHistoryDao` (insert, distinct recent song IDs, all rows ordered by time); `LibraryRepository.recentlyPlayed`, `mostPlayed`, `incrementPlayCount`; the service calls `incrementPlayCount` on counted transitions.
- **Incomplete:** rows always `duration_ms = 0` and `completed = false`. Written on each transition, not on a threshold. Restore suppression exists but has no test. `play_count` and history are written together, so changing the threshold changes both.
- **Missing:** the threshold; repeat-one rule; clear history; history screen; privacy wording.
- **Reuse:** the table and DAO; `recentlyPlayed` as the basis of a Recent list.
- **Modify:** the write path moves from the transition to a threshold tracker; update `incrementPlayCount` or split it into "count" and "history" (decide with D-H1).
- **Tests:** threshold unit tests with a fake clock (skip in first seconds, reaching threshold, repeat-one, seek behaviour); restore suppression test; device check that a real play records one row.
- **Dependencies:** D-H1–D-H3, M1.6, M3.2.
- **Complexity:** M.

### F4 Playback controls: shuffle, repeat, speed

- **Exists:** `PlaybackConnection.setShuffle`, `setRepeat` (OFF, ALL, ONE mapping), `setSpeed` (clamped to 0.5 minimum; maximum in the connection); `QueueEntity` stores repeat, shuffle, position and index; queue restore; `PlaybackUiState.speed`.
- **Incomplete:** no UI. `PlaybackUiState` lacks shuffle and repeat. Speed sets pitch equal to speed. Speed is not persisted. Queue editing (`addToQueue`, `playNext`, `removeFromQueue`, `moveInQueue`) has no UI.
- **Missing:** all controls and the queue sheet; pitch fix; speed persistence; state tests.
- **Reuse:** all connection methods and the queue persistence schema.
- **Modify:** `PlaybackUiState`; `setSpeed`; queue or settings store for speed.
- **Tests:** unit tests for `PlaybackUiState` mapping; device test for pitch (tone frequency unchanged at 1.5× speed, with a measured tolerance) — **to be designed**; device test for notification controls after an in-app shuffle change.
- **Dependencies:** M1.3, M1.4, M1.5; Now Playing approval (D-N1) for the main control surface.
- **Complexity:** M.

### F5 Lyrics

- **Exists:** `LrcParser` (line and word timing, offset handling, active-line calculation on `LyricTrack`), `LyricsRepository` (cache first, providers in set order, remote gate `allowRemote`, manual save with provider `user`), `LrcLibProvider` (`lrclib.net`), `LyricsEntity` and DAO, `LrcParserTest` and `LrcLibProviderTest`.
- **Incomplete:** one provider. No negative caching: "not found" is not stored, so each open repeats the lookup. The `allowRemote` flag is not connected to a setting. No manual removal. Repository returns `LunaResult` with `NotFound` and `Network` error types.
- **Missing:** UI; settings toggle; negative cache; remove manual lyrics; LRCLIB privacy wording in the UI.
- **Reuse:** parser, active-line logic, repository, provider, DAO.
- **Modify:** add a negative-cache record (S8, migration); add removal; wire the setting.
- **Tests:** parser malformed-input tests (partly present); repository tests for cache, negative cache TTL, remote gate off, manual precedence; UI tests for each state; device check that synced highlight tracks playback.
- **Dependencies:** M6.1, M6.2; Now Playing tab (M5) or a separate surface if D-N1 is not approved.
- **Complexity:** M.

### F6 Equalizer and audio settings

- **Exists:** `DspController` (state, `setBaseEq`, `setBassBoostDb` clamped to `EqComposer.BASS_MAX_DB`, `setEnabled` bypass); `ParametricEqProcessor` inserted in the renderer; `EqComposer`; `EqPresets` with a test that every preset is well-formed; `ParametricEQParser` with serialise; `EqProfileEntity` and DAO; `EqComposerTest`, `BiquadFilterTest`, `ParametricEQParserTest`.
- **Incomplete:** in-memory state only. No UI. `eq_profiles` unused. Output path is integer PCM only (float output disabled, documented).
- **Missing:** persistence; UI; profile management; import UI; device evidence that the EQ is audible.
- **Reuse:** all DSP code, presets, parser, DAO.
- **Modify:** persistence store (D-E1); service start restore; view model.
- **Tests:** unit tests for store round trip and profile DAO; device test on API 26 and 34 for audible effect (measured level change); test that bypass keeps curve.
- **Dependencies:** M7.1 (migration or store), D-E1, D-E2.
- **Complexity:** M–L (the device audibility test is the hard part).

## 4. Dependency graph

```
M0.1 C.1 closure ──► M0.2 minSdk 26 ──► M0.3 storage path (API 26–32)
     │
     └──► M1.1 exportSchema ──► M1.2 DAO tests
               │                 │
M1.3 shuffle/repeat state ──► M1.4 pitch fix ──► M1.5 speed persist
               │
               ├──► M2.1 playlist DAO ──► M2.3 repos/VMs ──► M2.4 SongRow ──► M2.5/M2.6 screens
               │                                                 │
               ├──► M3.1 owner D-H ──► M3.2 threshold ──► M3.3–3.5 history
               │
               ├──► M4.1 controls ──► M4.2 speed UI ──► M4.3 queue sheet ──► M4.4 device tests
               │
M5.1 owner approves Now Playing (D-N1) ──► M5.2 Now Playing ──► M5.3 like, M5.4 overflow, M5.5 a11y
                                                   │
               M6.1 owner D-L ──► M6.2 negative cache ──► M6.4 LyricsView ◄── (tab in M5.2)
                                                   │
               M7.1 EQ store ──► M7.2 profiles ──► M7.3 import ──► M7.4 EQ screen ──► M7.5 device audibility
                                                   │
M2–M7 ──► M8.1 acceptance ──► M8.2 README credit ──► M8.4 owner release approval
M8.4 ──► Stage B (B.1 owner) ──► B.2 credentials ──► B.3 Navidrome ──► B.5 Jellyfin ──► B.6 fallback
```

Parallelism: after M1, the M2 (playlists), M3 (history), M4 (controls) and M6/M7 data work can run in parallel by different owners, subject to the navigation decision (D-N2) and the Now Playing approval (D-N1). The UI integration points are the only shared bottleneck.

## 5. Acceptance mapping

| Acceptance criterion (spec §5) | Test type | Milestone |
|---|---|---|
| A1.1–A1.6 likes | DAO test; VM test; device heart toggle | M2.4, M5.3 |
| A2.1–A2.9 playlists | DAO tests (delete, reorder, duplicates); device drag | M2.1, M2.5 |
| A3.1–A3.8 history | Threshold unit tests; restore test; device one-row check; UI empty state | M3 |
| A4.1–A4.8 controls | VM and state tests; device pitch check; notification check | M1, M4 |
| A5.1–A5.9 lyrics | Parser tests; repository tests; UI state tests; device sync check; font-scale check | M6 |
| A6.1–A6.8 EQ | Unit (store, profiles, import errors); device audibility on API 26 and 34; restart test | M7 |
| X.1 states | Compose UI test per screen | Each UI milestone |
| X.2 accessibility | Automated accessibility checks and a manual TalkBack pass | M5.5, M8.1 |
| X.3 API 26, 30, 34 | Device CI matrix | M0.2, M8.1 |
| X.4 no unexpected network | Network-free test run and a manual check of requests | M8.1 |
| X.5 no SDKs | Dependency review | M8.1 |
| X.6 README credit | Document review | M8.2 |
| X.7 no fake controls | UI review against each feature's state | M8.1 |

## 6. Effort summary (estimates)

| Block | Range (engineer-days) |
|---|---|
| M0 (after C.1) | 2–5 |
| M1 foundation | 6–10 |
| M2 likes and playlists | 10–15 |
| M3 history | 5–8 |
| M4 playback controls | 6–10 |
| M5 Now Playing (gated) | 7–11 |
| M6 lyrics | 8–12 |
| M7 EQ | 8–13 |
| M8 acceptance and release | 4–6 |
| **V1 total** | **56–90** |
| Stage B (Navidrome, Jellyfin, fallback) | 20–35 |

Assumptions: one engineer; device testing included; no time for owner decisions; C.1 closure not included. The range is wide because device audibility, pitch and migration work are not yet measured. Re-estimate after M1.

## 7. Risks

| Risk | Impact | Mitigation |
|---|---|---|
| C.1 remains open for a long period | All feature work blocked | Keep M0 small and evidence-driven; allow spec and architecture work to continue |
| Owner does not approve Now Playing | Lyrics, controls and EQ entry have no home | Provide a fallback surface (a sheet from the mini-player's existing actions) only if owner approves; otherwise, keep F5 and F4 behind a gated surface and say so |
| History threshold changes user-visible counts | Play counts drop | Release note; decide D-H3; keep `play_count` separate if owner requests |
| Pitch fix changes behaviour users notice | Speed sounds different | Explicit release note; speed is a new control, so no existing behaviour is removed |
| Migrations (S6, S7, S8) | Data loss if wrong | `exportSchema`, migration tests, and a backup test before release |
| EQ audibility varies by device | Support issues | Document the integer-PCM limitation; test on two API levels; no bit-perfect claim |
| API 26 device behaviour differs from API 34 | Late regressions | CI job for API 26 added in M0.2 |
| Policy conflict in `COMPLIANCE.md` §5.2 | Future login-based source could breach access rules | D-C1 decision before any login-based work |
| YouTube and JioSaavn objectives unmet | Owner expectation gap | Recorded as retained objectives with the routes in `ONLINE_SOURCE_STRATEGY.md` §4.4 and §5.4 |
| Reference code temptation (clean-room) | Licence risk | Re-implementation only; design notes name ideas, not files |

## 8. Owner approvals required before each block

| Block | Approval |
|---|---|
| M0 | C.1 (owner); D-M1 minSdk timing |
| M1 | None beyond M0 (internal) |
| M2 | D-N2 navigation option |
| M3 | D-H1, D-H2, D-H3 |
| M4 | D-P1, D-P2; D-N1 for the main control surface |
| M5 | D-N1; D-S1 if sleep timer is added |
| M6 | D-L1, D-L2 |
| M7 | D-E1, D-E2 |
| M8 | Release approval |
| Stage B | D-S2, D-S3, D-C1 |
