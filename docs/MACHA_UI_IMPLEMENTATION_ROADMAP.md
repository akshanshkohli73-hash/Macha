# Macha UI implementation roadmap (Stage B)

> **Stage C correction (2026-12-08).** Navigation is **Option B** (standard bottom navigation with separate destinations), as the owner directed. Where this document recommends replacing the bottom bar with tabs, that recommendation is withdrawn. The destination set is open (owner decision N-1 in `MACHA_OWNER_DECISION_REGISTER.md`). Other corrections: `MACHA_MASTER_PRODUCT_ROADMAP.md` §14.


Status: plan only. Nothing in this document is approved for build by itself. Each stage has a gate (§2). No stage is a single large rewrite commit; every stage is split into small pull requests, each with its own tests and screenshots.

Stage numbers match `MACHA_SCREEN_BY_SCREEN_SPEC.md` (the "Stage" column).

---

## 1. Principles

1. **Visual before structural, but defects first.** P0 defects (speed chips clipped, landscape controls below the fold, silent playback errors, ghost songs) are fixed before any new screen.
2. **Backend already exists for most features.** Albums, artists, history, queue management, sleep timer and the equaliser are UI work on existing code, not new backend. Schema changes are not in this roadmap.
3. **One gate per risk.** Build gates for D-N2, D-N1 and minSdk stay in place.
4. **Each stage ends with evidence:** unit tests, device tests, and screenshots on the Mi A2 (API 29) and an API 34 emulator.
5. **No reference code is copied** until the licence entry exists and COMPLIANCE §3 is corrected (Stage 0).

## 2. Gates and dependencies

```mermaid
flowchart LR
  S0[Stage 0: prerequisites and decisions] --> S1[Stage 1: Now Playing P0 defects and mini player]
  S0 --> S3[Stage 3: scanner and dialogs]
  S1 --> S6[Stage 6: playback states]
  S1 --> S2[Stage 2: collections visual]
  S3 --> S4[Stage 4: Home, Songs segments, Albums, Artists, History, sheets]
  S4 --> S5[Stage 5: local search]
  S6 --> S7[Stage 7: queue management]
  S7 --> S8[Stage 8: lyrics]
  S6 --> S9[Stage 9: overflow and sleep timer]
  S9 --> S10[Stage 10: equaliser and audio info]
  S0 --> S11[Stage 11: settings, licences, unavailable notice]
  S11 --> S15[Stage 15: appearance themes]
  S12[Stage 12: onboarding and permissions] --> S4
  S13[Stage 13: Android integration verification] --> S14[Stage 14: insets and landscape]
  S15 --> S16[Stage 16: vision, gated]
  classDef gate fill:#2a2a33,stroke:#c9beff,color:#fff;
  class S0 gate;
```

| Gate | Condition | Blocks |
|---|---|---|
| G-A C.1 closure | Owner closes C.1 (currently NOT APPROVED) | Any merge to the redesign branch that touches playback or Room |
| G-B minSdk 26 | D-M1 applied as its own PR after G-A | Stage 13 device claims for API 26–28 (the physical device is API 29) |
| G-C D-N2 | Owner confirms N-1 (top-level structure) | Stage 4 shell change, Stage 5 search placement |
| G-D Licence | Stage 0 licence step complete for each reuse candidate | Any Reuse or Adapt item in Stages 1, 6, 9 |
| G-E Playback observer | Owner approves observer-only listener (S25) | Stage 6 |
| G-F Scanner delete | Owner approves removal of missing files from the view (I-5) | Stage 3 |
| G-G Remote lyrics | D-L1 setting; owner approves the disclosure text | Stage 8 remote part |

Owner decisions are listed in §5.

---

## 3. Stages

Each stage: **Scope · Reuse · Backend work · Risks · Tests · Evidence · Acceptance · Gate**. Acceptance criteria are summarised here and detailed in `MACHA_UI_ACCEPTANCE_CRITERIA.md`.

### Stage 0 — Prerequisites and documentation corrections

- **Scope:** correct the conflicting documents found in Stage B. Items: G-2 (`COMPLIANCE.md` §3 "no code copying" versus `SOURCE_MANIFEST` and `NOTICE`), G-3 and G-4 (mini-player tap status in `SOURCE_MANIFEST.md` and `UI_AUDIT.md`), G-1 (D-N2 status across `V1_SCOPE_DECISIONS.md`, `V1_UI_ARCHITECTURE.md` and `UI_AUDIT.md`), A-1 to A-5 in `UI_SCREEN_REDESIGN_PLAN.md`. Verify the DSP provenance question (G-6) with `git log --follow` on `core/dsp-core` and `core/audio-dsp`. Verify the Echo backdrop upstream (G-5). Record the minSdk gap (G-7) as an open item.
- **Reuse:** none.
- **Backend:** none.
- **Risks:** the owner may not agree with the documented status; keep it as an open item rather than changing the decision.
- **Tests:** a documentation check (links resolve; no duplicate decision IDs).
- **Evidence:** diff review.
- **Acceptance:** no document states a status that the source contradicts; D-N2 status is listed as an open owner decision with the conflicting sources cited.
- **Gate:** none (documentation only). Must be a separate commit from any code.

### Stage 1 — Now Playing P0 defects and mini player

- **Scope:** fix speed chips and landscape layout (D1, D2) by the layout and six-chip change (visual §5.3, P-1). Add the progress edge to the mini player. Correct the screen's previous-track rule only if approved (P2 in the gap table). Fix the API 29 notification-shade flake root cause in `MiniPlayerDeviceTest` before changing the mini player.
- **Reuse:** none new. Keep `LunaMiniPlayer` (manifest-recorded adaptation). Extract `LunaSeekBar`, `LunaTransportRow`, `LunaChipRow` as private-to-public moves with no behaviour change.
- **Backend:** none. `NowPlayingPolicy.SpeedSteps` changes (UI policy only; the service already accepts 0.5–2.0).
- **Risks:** the speed change alters a persisted value if steps are stored; check that a saved 0.75 or 1.25 still maps to a chip (it does: 0.75 and 1.25 remain). A saved 1.75 would not exist (no chip ever produced it). Test it.
- **Tests:** unit: `NowPlayingPolicy` speed labels and step set; device: `boundsInRoot` checks for every control at 360×640 portrait and landscape 640×360; font scale 2.0 without clipping; existing seven device tests still pass.
- **Evidence:** screenshots of portrait, landscape, 200% font scale, on API 29 and 34 (before and after).
- **Acceptance:** AC-NP-01 to AC-NP-04 (acceptance document). No control clipped or below the fold in any tested size.
- **Gate:** Stage 1 is a P0 fix to a shipped screen, not a redesign. It needs no navigation approval. It does not change playback.

### Stage 2 — Collections visual alignment

- **Scope:** Liked, Playlists, playlist detail, create and rename dialog, song menu. Extract `LunaSongRow`, `LunaPlaylistRow`, `LunaDialog`, `LunaSheet`, `LunaSheetAction`, `LunaStatusLine` from private composables. Apply the visual system (type, rows, dialogs). Add Play and Shuffle to Liked and playlist header.
- **Reuse:** Own.
- **Backend:** none.
- **Risks:** extraction changes test tags; keep every existing tag (`CollectionsDeviceTest` depends on text). Dialog focus rules change.
- **Tests:** existing `CollectionsDeviceTest` unchanged and passing; new: Play and Shuffle on Liked; header counts; dialogs open focus on the text field.
- **Evidence:** before and after screenshots of Liked, Playlists, playlist detail, dialogs, sheet.
- **Acceptance:** AC-COL-01 to AC-COL-03.
- **Gate:** none beyond Stage 1 merged.

### Stage 3 — Scanner and dialogs

- **Scope:** scan status line and progress line (S18); removal of missing files from the library view (I-5); calculate album and artist counts during scan (I-4); confirm dialog extraction (S36).
- **Reuse:** Own.
- **Backend:** scanner delete rule (G-F approval). Counts in DAO or repository queries, not new columns. The scanner writes the same tables; no migration.
- **Risks:** deleting rows for missing files also deletes playlist membership if cascaded. Decide first: remove from the view only (filter by file existence) or delete rows. The recommended approach is to keep the rows and filter in the query, which avoids losing playlist membership when a drive is temporarily unmounted. Owner must confirm (G-F).
- **Tests:** unit: scanner removal logic with a fake repository; counts after scan; device: deleting a test file and rescanning removes it from Songs, Liked and playlist views (per G-F decision).
- **Evidence:** screenshots of scanning states.
- **Acceptance:** AC-LIB-01 to AC-LIB-03.
- **Gate:** G-F.

### Stage 4 — Home, Songs segments, Albums, Artists, History, sheets

- **Scope:** top-level structure per N-1 (G-C). Home shelves. Songs with Albums and Artists segments. Album and artist detail. History. Recently added. Song actions sheet with Play next, Add to queue, Go to album and artist, Add to playlist. Playlist add sheet.
- **Reuse:** Own. Reference reading only for shelf and segmented-control patterns (Echo and Vivi layout concepts, no code).
- **Backend:** repository functions: songs by album, songs by artist, history with timestamps, recently added, most played (exists). DAO queries only. No schema change.
- **Risks:** navigation change touches `NavigationInsetDeviceTest` and `LunaApp.kt` back behaviour; a bottom bar removal is visible to users. Back-stack rules need tests. History clear (D-H3) must not reset play counts.
- **Tests:** unit: shelf builder, day grouping across midnight, album and artist filters with null ids; device: tab order and back, album opens and plays, Play next and Add to queue change queue order, history shows a played song, empty states.
- **Evidence:** screenshots of Home (empty and populated), Albums grid, album detail, artists, history, song sheet, phone and tablet.
- **Acceptance:** AC-NAV-01 to AC-NAV-03; AC-LIB-04 to AC-LIB-07.
- **Gate:** G-C (N-1 approved). If N-1 is not approved, keep the shipped three-destination bottom bar (Option B) and add Albums and Artists as segments of Library only.

### Stage 5 — Local search

- **Scope:** search screen (S15) over the local library. Recent searches stored.
- **Reuse:** Own.
- **Backend:** DAO `LIKE` queries over title, artist, album name; normalisation in the repository. A small DataStore list for recent searches. `MusicSource.search` is **not** wired.
- **Risks:** `LIKE` is case-insensitive only for ASCII in SQLite. Non-ASCII matching (diacritics) needs a normalisation function applied in both query and data, or a documented limit. Record the limit in the release notes.
- **Tests:** unit: normalisation (case, diacritics, whitespace); ranking; device: type title and play; no-match state; clear.
- **Evidence:** screenshots of empty search, results, no-match.
- **Acceptance:** AC-SEARCH-01 to AC-SEARCH-03.
- **Gate:** Stage 4 merged; G-C.

### Stage 6 — Playback states

- **Scope:** error, buffering and ended states (S25). Playback banner. Buffering on play button. Queue-finished state.
- **Reuse:** Own. Read Media3 `Player.Listener` documentation; no reference code.
- **Backend:** observer-only `Player.Listener` in `PlaybackConnection` (or the service) that writes state into `PlaybackUiState`. No change to what the player plays, to focus, to speed, or to the queue. Approval G-E.
- **Risks:** the listener must not change playback, play counting or queue persistence. Test that play-count results are unchanged with the listener attached (existing `PlayCountRule` and `PlayHistoryTracker` tests are the guard, plus a new integration test).
- **Tests:** unit: mapping from `PlaybackException` and `Player.STATE_*` to UI state (pure function); device: a broken fixture file shows the banner, Skip plays the next item; buffering test if a slow fixture is available (NOT VERIFIED today).
- **Evidence:** screenshots of error banner (mini player and Now Playing), buffering, queue finished.
- **Acceptance:** AC-PB-01 to AC-PB-04. The existing playback regression tests pass unchanged.
- **Gate:** G-E; G-A (C.1 closure) because this touches playback state. If C.1 is not closed, stop at a design note.

### Stage 7 — Queue management

- **Scope:** queue screen (S22): reorder with move up and down and drag, add and play next (already in S14 from Stage 4), "Playing from" line.
- **Reuse:** Own, using the existing move up and move down actions as the accessible path. `sh.calvin.reorderable` 2.1.1 is declared in `gradle/libs.versions.toml` and used by no module (verified). Using it for drag would be the first use of a declared dependency; that is a dependency decision for the owner, not a silent change. Until then, drag is not built.
- **Backend:** `moveInQueue` exists. "Playing from" needs a runtime-only source name in `PlaybackConnection` state (no persistence, no schema change).
- **Risks:** reorder while playing changes the current index; test that the current item stays current. The restored queue must stay paused after reorder.
- **Tests:** device: reorder changes the playback order; remove keeps current; tap seeks; regression matrix R-9 (restore paused).
- **Evidence:** screenshots of the queue with a reordered item.
- **Acceptance:** AC-QUEUE-01 to AC-QUEUE-04.
- **Gate:** Stage 6 merged; G-A.

### Stage 8 — Lyrics

- **Scope:** synced lyric display (S21) with tap to seek; plain text; "no lyrics" state; remote lookup behind the Settings toggle (S33); fixtures for tests.
- **Reuse:** Own. Behaviour reading from the Echo lyrics screen only (no copying); the Echo file is not reusable without a licence step.
- **Backend:** `allowRemote` read from the settings store (G-G). `saveManualLyrics` exists but its UI is later (P3).
- **Risks:** remote lookup sends song title and artist to lrclib.net. It must be off by default and disclosed (D-L1). Tests must prove no network call when the toggle is off.
- **Tests:** unit: `LyricTrack.lineIndexAt` boundaries; device with plain, synced and empty LRC fixtures; tap seeks; no network when off.
- **Evidence:** screenshots of synced, plain, empty, and remote-off text.
- **Acceptance:** AC-LYR-01 to AC-LYR-04.
- **Gate:** G-G for the remote part. The synced display can ship before the remote part.

### Stage 9 — Overflow and sleep timer

- **Scope:** Now Playing overflow sheet (S23), sleep timer sheet (S24), countdown on Now Playing.
- **Reuse:** Own.
- **Backend:** none new. `setSleepTimer` and state exist. "End of current song" omitted unless approved.
- **Risks:** the sleep timer runs in the service; a UI countdown must read the service state, not a UI timer, so it survives screen changes.
- **Tests:** unit: `SleepTimerTest` extended (cancel, remaining time); device: set and cancel; countdown text appears.
- **Evidence:** screenshots of the overflow sheet, sleep sheet, countdown.
- **Acceptance:** AC-SLP-01 to AC-SLP-03.
- **Gate:** none beyond Stage 4 (sheets).

### Stage 10 — Equaliser and audio information

- **Scope:** equaliser screen (S26) with enable, presets, bass boost, reset, and the honesty line (D-E2). Audio info sheet (S28) read-only.
- **Reuse:** Own. The DSP filters are the existing Macha code; their provenance (G-6) must be resolved before any further DSP change, but this UI does not change DSP code.
- **Backend:** inject `DspController` into a ViewModel. Verify that the app and the service share one `DspController` instance (singleton in one process); if not, stop and fix the wiring (this is a risk to the existing EQ, which must not change behaviour). Named profiles from `eq_profiles` need a DAO `Flow` query (later, P2).
- **Risks:** a UI change must not change the DSP output. Use the existing `DspSettingsDeviceTest` as a guard. The EQ state write path (`onChange`) is not modified.
- **Tests:** existing `DspSettingsDeviceTest` and `DspControllerRestoreTest`; new: switch off disables the effective EQ; preset survives restart; bass boost clamps; honesty line shown.
- **Evidence:** screenshots of the equaliser (on, off), audio info sheet.
- **Acceptance:** AC-EQ-01 to AC-EQ-04.
- **Gate:** the process-sharing check. Owner awareness that the EQ becomes user-visible (D-E1 status).

### Stage 11 — Settings, licences and unavailable notice

- **Scope:** Settings root (S29), Playback settings (S31, with only approved defaults), Library settings (S32), Sources and lyrics (S33), About and licences (S34), unavailable notice pattern (S41). A settings store for app preferences.
- **Reuse:** Own. Licence texts bundled as assets.
- **Backend:** a DataStore file for app preferences (same pattern as `PlaybackSettingsStore`; no new dependency). Licence and notice bundled as assets.
- **Risks:** a settings store that is read before use can show defaults briefly; show the default and then the stored value without a flash on the first frame, or accept the brief default. Do not add settings that have no working behaviour.
- **Tests:** unit: defaults; device: each row opens; licences open offline; remote lyrics default off.
- **Evidence:** screenshots of Settings root and each sub-screen.
- **Acceptance:** AC-SET-01 to AC-SET-04.
- **Gate:** G-D for the licence assets (the licence text bundling itself is not a reuse of reference code).

### Stage 12 — Onboarding and permissions

- **Scope:** the permission card (S35), "denied permanently" detection, "open settings" path, notification permission explanation.
- **Reuse:** Own.
- **Backend:** none beyond the Activity result API.
- **Risks:** the "denied permanently" state differs by API level; test on API 29 and API 34.
- **Tests:** existing `NotificationPermissionTest`, `AppStartupTest`; new: denied state, open settings path.
- **Evidence:** screenshots of each permission state on API 29 and 34.
- **Acceptance:** AC-PERM-01 to AC-PERM-03.
- **Gate:** none.

### Stage 13 — Android integration verification

- **Scope:** verify notification controls, lock screen, audio focus, headphone unplug, Bluetooth buttons, foreground service type on the Mi A2 (API 29) and API 34. Document results. Fix only confirmed defects, and only if the fix does not change playback architecture (any such fix needs G-A).
- **Reuse:** none.
- **Backend:** none planned. Any fix is a separate, approved change.
- **Risks:** Mi A2 availability; manual steps cannot be automated fully. Record the manual checklist with results.
- **Tests:** manual checklist (documented as a manual test, not as automated coverage); an automated audio-focus test if a second audio fixture is available.
- **Evidence:** a checklist with results and notes, and screenshots of the notification and lock screen.
- **Acceptance:** AC-AND-01 to AC-AND-05.
- **Gate:** G-A and G-B for any claim about API 26–28. The verification build must be labelled a physical-device testing build (not a production release).

### Stage 14 — Insets and landscape

- **Scope:** cutout handling; a single inset helper (`LunaInsetPadding`); landscape review of every screen; tablet layout check.
- **Reuse:** Own.
- **Backend:** none.
- **Risks:** landscape changes affect every screen; screenshot every screen.
- **Tests:** extend `NavigationInsetDeviceTest` to landscape and cutout (where a device or emulator setting exists; otherwise NOT VERIFIED).
- **Evidence:** screenshots of each top-level screen in landscape and on tablet.
- **Acceptance:** AC-INS-01 to AC-INS-03.
- **Gate:** none.

### Stage 15 — Appearance themes

- **Scope:** persisted `LunaThemeConfig`; Dark (default), Black (AMOLED), Light (reviewed), System, dynamic colour off by default (V-1), density, reduce transparency.
- **Reuse:** Own.
- **Backend:** settings store (from Stage 11); `MainActivity` reads it.
- **Risks:** changing the default from dynamic to Macha palette changes what Android 12+ users see; this is a visible change and needs V-1 approval. Light theme needs a full review before it is offered.
- **Tests:** unit: `GlassTierPolicy` reduce transparency returns OPAQUE; device: Black surface is `#000000`; theme switch applies without restart.
- **Evidence:** screenshots of each theme on Now Playing and Songs.
- **Acceptance:** AC-THEME-01 to AC-THEME-04.
- **Gate:** V-1, V-2 approval; the light theme needs its own review.

### Stage 16 — Vision (gated, not planned for build)

- **Scope:** long-term objectives only: InnerTube and JioSaavn sources, Navidrome, online search, recommendations, output switching, car mode. None of these is built, and no screen appears for them in v1.
- **Constraints:** InnerTube sign-in is not permitted (`ACCOUNT_AUTH_ARCHITECTURE.md` §6). JioSaavn requires a legitimate integration path, and its API policy limits access to licensed partners (§7). OD-9: metadata-only YouTube does not satisfy the InnerTube objective. Each would need a separate architecture, compliance review and owner approval.
- **Reuse:** not applicable.
- **Backend:** not applicable.
- **Gate:** owner approval per source, with a compliance review first.

---

## 4. Test strategy across stages

| Layer | What | When |
|---|---|---|
| Unit (JVM) | Policies (speed, time, seek fraction, repeat), mappings (errors, formats), shelf builder, grouping, search normalisation, sleep timer, DSP parsers, scanner logic | With each stage |
| Device (instrumented) | Each screen's core flow; bounds checks for controls; back behaviour; empty and error states | With each stage; on API 29 (Mi A2 target), 30 and 34 (CI) |
| Screenshot evidence | Each screen, phone portrait, landscape, tablet, 100% and 200% font scale | With each stage; reviewed by a person |
| Manual checklist | Notifications, lock screen, headphones, Bluetooth | Stage 13 |
| Regression | `UI_REGRESSION_RISK_MATRIX.md` rows (43 from Stage A) | Each stage |

Existing guards that must stay green in every stage: `PlayCountRuleTest`, `PendingPlayCountTest`, `PlayHistoryTrackerTest`, `SpeedRestoreRuleTest`, `RepeatModeMappingTest`, `SleepTimerTest`, `DspSettingsDeviceTest`, `DspControllerRestoreTest`, `PlaybackStateDeviceTest`, `NavigationInsetDeviceTest`, `NotificationPermissionTest`, `AppStartupTest`, and the seven `NowPlayingDeviceTest` cases.

## 5. Owner decisions required (summary)

| ID | Decision | Needed by |
|---|---|---|
| N-1 | Top-level structure (see architecture §4.2), and resolve D-N2 status | Stage 4 |
| V-1 | Macha palette by default; dynamic colour as an option | Stage 15 |
| V-2 | Add Black (AMOLED) option | Stage 15 |
| P-1 | Speed steps 0.5–2× (six chips) | Stage 1 |
| G-F | Missing files: remove from the view (recommended) or delete rows | Stage 3 |
| G-E | Observer-only playback-state listener | Stage 6 |
| G-G / D-L1 | Remote lyrics toggle, default off, disclosure text | Stage 8 |
| S-1 | Sleep timer in overflow; "End of current song" yes or no | Stage 9 |
| E-1 | Equaliser scope (presets, bass; band editor later) | Stage 10 |
| D-H3 | What "Clear history" removes (history only, not play counts) | Stage 4 |
| D-H1 | Play-count rule (current transition rule versus 30 s or 50%) | Before any change to play counting (not in this roadmap) |
| G-A | C.1 closure | Before Stages 6–7 and any playback-touching work |
| G-B | minSdk 26 PR (D-M1) | Before API 26–28 device claims |

## 6. Stage order summary

| Order | Stage | Depends on | Build now? |
|---|---|---|---|
| 1 | 0 documentation corrections | — | Yes (docs only) |
| 2 | 1 Now Playing P0 fixes | 0 (decisions P-1) | After approval |
| 3 | 2 Collections visual | 1 | After approval |
| 4 | 3 Scanner and dialogs | G-F | After approval |
| 5 | 4 Home, Albums, Artists, History, sheets | 3, G-C | After approval |
| 6 | 5 Search | 4 | After approval |
| 7 | 6 Playback states | G-E, G-A | After approval and C.1 |
| 8 | 7 Queue management | 6 | After approval |
| 9 | 8 Lyrics | G-G (remote only) | After approval |
| 10 | 9 Overflow and sleep | 4 | After approval |
| 11 | 10 Equaliser and audio info | 9 | After approval |
| 12 | 11 Settings, licences | 0 | After approval |
| 13 | 12 Onboarding | 4 | After approval |
| 14 | 13 Android integration verification | G-A, G-B | Verification only |
| 15 | 14 Insets and landscape | 13 | After approval |
| 16 | 15 Appearance themes | 11, V-1, V-2 | After approval |
| 17 | 16 Vision | per source | No |

## 7. Commit and PR rules

- One stage, or one part of a stage, per pull request. No pull request mixes a visual change with a backend change.
- Documentation-only changes are committed separately from code.
- C.1 stability work is never mixed into a redesign pull request.
- No dependency changes in redesign pull requests. If a stage seems to need a dependency, stop and record it as a decision.
- No schema changes. A schema change is a separate, owner-approved migration PR with its own tests.
- Every PR lists the screen IDs it touches and the acceptance criteria it claims.
- A verification APK is labelled a physical-device testing build, not a release. No APK is described as the redesign.
