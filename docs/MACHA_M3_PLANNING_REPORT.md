# Macha M3: planning report (not approved for build)

Status date: 2026-12-08. Branch `arena/b20fd95b-macha`. Planning only. No M3 code has been written. **C.1 remains NOT APPROVED.** Q-13 Option B applies: C.1 gates playback-touching work only.

## 1. The term "M3" has two definitions in the repository

No document defines a Stage 1 theme-track M3. The milestone numbering in use is defined as follows.

| Track | Source | M1 | M2 | M3 |
|---|---|---|---|---|
| Stage 1 theme track | `MACHA_STAGE_1_BLOCKER_RESOLUTION.md` §6; `MACHA_STAGE_1_PLAN.md` §9 | Theme foundation | Settings → Appearance (approved, `1ca4185`) | **Not defined.** Remaining items are in §3 below. |
| Master roadmap | `MASTER_ROADMAP.md` §3, Phase 3 | Phase 1 (playback-touching; C.1-gated) | Phase 2, likes and playlists | **Phase 3, listening history (F3).** Playback-touching, gated by G1 (C.1) and owner approval of D-H2 and D-H3. |

**The owner must choose which M3 is meant before any work starts.** This report plans both, and marks each as allowed or blocked.

## 2. Option A: Stage 1 theme track, M3 (theme completion)

Proposed objective: close the theme-track items that M2 did not cover. All of this work is UI, theme or test. It is **not C.1-gated**.

### 2.1 Proposed scope

1. **AC-V-07 verification.** Confirm that a theme change updates every top-level screen (Library, Liked, Playlists) and Now Playing without restart. This is a test-coverage task. Now Playing is reached from the mini player, as in the existing `MiniPlayerDeviceTest` pattern. Playback is existing behaviour, and no playback code changes.
2. **Accessibility pass** (Stage 1 plan §9 item 7): content labels, touch targets, and reduce-motion (`LocalReduceMotion`) on the Appearance surfaces.
3. **Screenshot review** (Stage 1 plan §9 item 8): portrait and landscape for each mode on API 29, 30 and 34.
4. **Splash timing evidence** (Stage 1 M1 item 6): measure on the CI emulator only. Do not claim a Mi A2 result.
5. **Real-track artwork at app root** (outstanding): one device test that plays a known track and checks the Artwork theme at app root.

### 2.2 Items that need an owner decision before they can be planned

- **AC-V-08, user-facing reduce transparency.** The policy function exists and is unit-tested. The user-facing control is deferred in code. Adding it is a new visible Settings row, so the owner must approve it. If approved, it would live in Settings → Appearance and force `GlassTier.OPAQUE`.
- **Density** (listed in UI roadmap Stage 15). It has no acceptance criterion and no V1 decision. **Recommendation: exclude.**
- **Light theme.** Excluded by D-V1. Not in scope.
- **Dynamic colour.** Excluded by D-V1. Not in scope.

### 2.3 Likely files (Option A)

- `app/src/main/kotlin/com/luna/app/ui/SettingsScreen.kt` (only if the reduce-transparency row is approved)
- `app/src/main/kotlin/com/luna/app/ui/LunaApp.kt` (glass-tier wiring, if AC-V-08 is approved)
- `core/design-system/.../glass/GlassTier.kt` and `GlassTierPolicyTest.kt`
- `core/data` theme store (only if a new preference key is approved; see §4)
- `app/src/androidTest/.../ThemeModesDeviceTest.kt`, `SettingsAppearanceDeviceTest.kt`, `GlassSurfaceScreenshotTest.kt`
- `.github/workflows/artwork-theme-device.yml` (expected case count, if tests are added)
- `docs/MACHA_STAGE_1_M2_ACCEPTANCE.md` and the baseline evidence doc (evidence records)

### 2.4 Acceptance criteria (Option A, proposed)

| ID | Criterion | Verification |
|---|---|---|
| M3-A-01 | Theme change updates Library, Liked, Playlists and Now Playing without restart (AC-V-07) | Named device test passing on API 29, 30 and 34; screenshots |
| M3-A-02 | Reduce transparency forces the opaque glass tier (AC-V-08), if approved | Unit test on policy; device test on the user-facing row; screenshot |
| M3-A-03 | Labels, touch targets (48 dp minimum) and reduce-motion on Appearance surfaces | Unit or semantic test; screenshot review |
| M3-A-04 | Splash timing is recorded on the CI emulator | Recorded numbers; not a Mi A2 claim |
| M3-A-05 | Real-track artwork at app root (outstanding item) | Named device test with a known track |
| M3-A-06 | No playback, MediaSession, queue, scanner, database, `applicationId`, minSdk or dependency change | Diff boundary check against the protected paths in `MACHA_STAGE_1_M2_ACCEPTANCE.md` §5 |

Items that remain unverified after M3 must stay listed as unverified (API 26; physical Mi A2).

## 3. Option B: Master roadmap, M3 (listening history, F3)

**Status: BLOCKED.** This milestone is playback-touching and gated.

- **Gate G1 (C.1):** NOT APPROVED.
- **Owner decisions:** D-H1 is approved (30 s or 50 % threshold). D-H2 (repeat-one rows, Q-2) and D-H3 (clear history keeps `play_count`, Q-3) are still recorded as open in the master roadmap exit condition.
- **Behaviour change:** the current `PlayCountRule` counts on media-item transitions. D-H1 is a different rule. Changing it is a playback change.
- **Database:** history rows already exist (`play_history` table, `PlayHistoryEntity`). Clear history is a new write path, which Option B blocks until C.1 is approved.

### 3.1 What may proceed under Option B (read-only and UI)

- A History screen shell that reads the existing `play_history` table with read-only queries, showing the empty state "Nothing played yet" (A3.8).
- Its navigation entry, which depends on N-1 (the destination set) and is not decided.

### 3.2 What must wait for C.1

- Threshold recording, real `duration_ms` and `completed` writes (A3.2, A3.3).
- Repeat-one behaviour (A3.4).
- Clear history (A3.6, a write path).
- Any change to `PlayCountRule`, `PlayHistoryTracker` or the queue.
- Room migration, if any history column is added.

## 4. Work that must wait for C.1 (applies to both options)

- Playback engine, MediaSession, queue, transport and playback state.
- Playback speed and play-count logic.
- Scanner and database reconciliation, Room schema and migrations, new write paths.
- Now Playing controls that change playback.

## 5. Dependencies and risks

- **C.1 gate.** Option A does not need C.1. Option B does. Any change touching `core/playback`, the scanner or the database stops the milestone and goes to the owner.
- **Glass regressions.** Reduce transparency changes the tier on every screen. `GlassSurfaceScreenshotTest` must be rerun, and its screenshots compared.
- **API 34 intermittency.** The earlier Settings test failure is recorded as intermittent. M3 must not hide it. Each green run must be read by named test.
- **minSdk.** D-M1 (API 26) remains unapplied. Its change affects the API 24 and 25 glass-tier tests. It should be a separate PR, not bundled into M3. Q-10 wording is still open.
- **Store design.** A new reduce-transparency key should use the existing `ThemeSettingsStore`, not a second store. The owner should confirm this.
- **Existing playback commits.** See `MACHA_STAGE_1_M2_ACCEPTANCE.md` §5. This is an owner question, not an M3 task.

## 6. Test strategy

- JVM unit tests: policy precedence, reduce-transparency → OPAQUE on every API level, store round trip, default for unknown values.
- Device tests on API 29, 30 and 34, run through the main CI and the manual theme workflow. Each new test is named in the workflow's expected list. The count is updated, and no test is weakened or removed.
- Screenshots of each mode in portrait and landscape, published to `ci-evidence`, inspected and described.
- API 26 remains unrun. It is recorded as outstanding.

## 7. Owner decisions needed before M3 starts

1. **Which M3?** Option A (theme track) or Option B (listening history, blocked).
2. **AC-V-08:** approve the user-facing reduce-transparency row in Settings → Appearance, or keep it deferred.
3. **Density:** exclude (recommended) or include.
4. **Store:** confirm the reduce-transparency key goes into `ThemeSettingsStore`.
5. **Navigation:** the destination set (N-1) if any new destination is planned.
6. **Earlier playback commits:** confirm whether the playback, scanner and database changes in the branch history were authorised, given C.1 is NOT APPROVED.

## 8. What this report does not do

- It does not start M3.
- It does not change playback, MediaSession, queue, scanner, database, `applicationId`, minSdk or dependencies.
- It does not mark any outstanding item complete.

**Waiting for owner approval of the M3 plan.**
