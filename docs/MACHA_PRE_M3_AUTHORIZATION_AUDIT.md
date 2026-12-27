# Pre-M3 authorization audit: scaffold-era protected-path commits

Status date: 2026-12-08. Branch `arena/b20fd95b-macha`. Read-only audit. No commit was reverted, rewritten or modified. No implementation. **C.1 remains NOT APPROVED.** Q-13 Option B applies.

## 1. Method

- Protected paths: `core/playback`, `core/data/.../scan`, `core/data/.../local` (entities, DAOs, `MusicDatabase.kt`), `core/data/schemas`, `app/build.gradle.kts`, `build.gradle.kts`, module build files, `gradle/libs.versions.toml`.
- Scope: every commit in `5f3ff5b..6eaa1db` (the scaffold era, before Stage 1 documentation) that changes any protected path. The base `5f3ff5b` is an ancestor of `HEAD`.
- **Found: 29 commits.** Commits from `6eaa1db` through `1ca4185` (Stage 1 docs, M1, M1.1, M2, M2.1, M2 docs) change no protected path. Checked by `git diff-tree` on each commit.
- The branch clone was shallow when the audit began. It was deepened (`fetch --unshallow`) to 158 commits so that the full history could be read. No commit was altered.

## 2. Commit table

Key: **C.1?** = touches playback engine, MediaSession, queue, speed/pitch, EQ, play history or play count, scanner or database write paths, schema, or identity (`applicationId`, DB file name). **Present** = ancestor of `HEAD` and its files exist at `HEAD`. All 29 are present.

| # | Commit | Date | Protected files changed | Nature | C.1? | Isolable without disruption? |
|---|---|---|---|---|---|---|
| 1 | `8b5c1ba` | 2026-12-08 | root `build.gradle.kts`, `core/data/build.gradle.kts`, `libs.versions.toml` (added) | Scaffold build and dependency baseline (Room, DataStore, Hilt) | No | No. Every later module depends on it |
| 2 | `7ff9cb8` | 2026-12-08 | `libs.versions.toml` | Dependency catalogue entries | No | Partly; catalogue lines only |
| 3 | `43839d3` | 2026-12-08 | `core/playback/build.gradle.kts`; `MachaPlaybackService`, `MachaRenderersFactory`, `MediaMapping`, `PlaybackConnection`, `PlaybackModule`, `QueuePersistence`, `SleepTimer` (+ test) | **Creates the playback engine**: Media3 service, MediaSession, queue persistence, sleep timer | **Yes** | No. Base of all playback code |
| 4 | `42eb1df` | 2026-12-08 | `libs.versions.toml` | Dependency catalogue (lyrics provider) | No | Partly |
| 5 | `f72c219` | 2026-12-08 | `app/build.gradle.kts` | App shell; `applicationId = com.macha.app`, `targetSdk 34`, `versionName 0.1.0` | Identity: **Yes** | No. Renamed by commit 6 |
| 6 | `d2bd972` | 2026-12-08 | 29 files: identity rename `com.macha.*` → `com.luna.*`; `applicationId` `com.macha.app` → `com.luna.app`; Room DB file `macha.db` → `luna.db`; DAOs, entities, scanner and playback files re-added under the new names | **Identity change** (applicationId, DB file name) plus DB, scanner and playback code under new names | **Yes** | No. Pervasive rename |
| 7 | `223dd66` | 2026-12-08 | app, core and playback build files; `PlaybackConnection.kt`; `libs.versions.toml` | Gradle wrapper restored, `targetSdk 35`, device tests, CI | Partly (targetSdk; one playback file) | No. Wrapper and target |
| 8 | `1720e46` | 2026-12-08 | root `build.gradle.kts` | Kotlin JVM plugin declared at root | No | Yes in principle |
| 9 | `9f2ff75` | 2026-12-08 | `LunaPlaybackService`, `LunaRenderersFactory`, `MediaMapping`, `PlaybackConnection`, `QueuePersistence` | Media3 `@UnstableApi` opt-in annotations (lint). I did not confirm that behaviour is unchanged | **Yes** (playback files touched) | No. Five playback files |
| 10 | `978102c` | 2026-12-08 | `core/playback/build.gradle.kts` | Lint configuration for the playback module | Build of playback module | Yes in principle |
| 11 | `8b74738` | 2026-12-08 | `LunaPlaybackService` | Unsupported custom session commands return `ERROR_NOT_SUPPORTED` | **Yes** (MediaSession behaviour) | Partly; one file |
| 12 | `c638877` | 2026-12-08 | `app/build.gradle.kts` | Expose `media3-session` to the app module (lint and manifest resolution) | No (build) | Yes in principle |
| 13 | `3e92936` | 2026-12-08 | `core/playback/build.gradle.kts`, `lint.xml` (added), `LunaPlaybackService`, `LunaRenderersFactory` | No play count on paused queue restore; integer output path so the EQ is not bypassed; lint suppression narrowed; POST_NOTIFICATIONS (app side) | **Yes** | No. Behaviour in audio pipeline and play count |
| 14 | `fd93530` | 2026-12-10 | `app/build.gradle.kts`, `Mappers.kt`, `MusicDaos.kt`, `libs.versions.toml` | Haze dependency; playlist query re-emits on membership change (DAO query and mapper) | **Yes** (DAO query change; read-only) | Partly |
| 15 | `7c77fa2` | 2026-12-10 | `LunaPlaybackService`, `ic_stat_luna.xml` (added) | Notification small icon resource | **Yes** (service file) | Partly |
| 16 | `bce1990` | 2026-12-11 | `app/build.gradle.kts`, `libs.versions.toml`, `themes.xml` and res | core-splashscreen dependency; removes pre-Android 12 splash drawable | No (build and startup, no playback) | Partly. Splash is in use by the theme work |
| 17 | `ee464a5` | 2026-12-11 | `GlyphSmallIconProvider.kt` (added), `LunaPlaybackService` | C.1 remediation D8: bitmap small icon on API 26+ | **Yes** (C.1 item D8) | No. Service file |
| 18 | `c9b2346` | 2026-12-13 | `PlaybackConnection`, `PlaybackSpeedTest` (added) | Speed set pitch equal to speed; now pitch 1.0 | **Yes** (speed and pitch) | Partly |
| 19 | `c6e0952` | 2026-12-13 | `LunaPlaybackService`, `PlayHistoryTracker.kt` (added), test | One history row per play, written at play end, with listened duration | **Yes** (history **DB write path**) | No. New write path |
| 20 | `73fb48b` | 2026-12-13 | `LunaPlaybackService` | EQ state persisted (`DspSettingsStore`, DataStore) and restored at service start | **Yes** (EQ, store write) | Partly |
| 21 | `1542155` | 2026-12-13 | `core/data/build.gradle.kts`, `MusicDatabase.kt` | Room schema export enabled; migration rules documented | **Yes** (database configuration) | Partly |
| 22 | `151ba63` | 2026-12-13 | `app/build.gradle.kts` | Test source-set dependency on `core:audio-dsp` | No (test build) | Yes |
| 23 | `b73701e` | 2026-12-13 | `LunaPlaybackService` | Replacing the queue closes the open play, so a same-id restart is not one long play | **Yes** (history and playback) | No. Service file |
| 24 | `bb26949` | 2026-12-13 | `schemas/.../1.json` (added) | Generated v1 schema committed as the migration baseline. No schema change | DB record, no schema change | Yes |
| 25 | `b9dfd52` | 2026-12-13 | `LunaPlaybackService`, `PlaybackConnection`, `PlayCountRule.kt` (added), tests | Shuffle and repeat via `PlaybackUiState`; speed as service command persisted in DataStore; play-count rule | **Yes** | No. Multiple playback files |
| 26 | `d93ee36` | 2026-12-13 | `UserSongState.kt` (added), `MusicDaos.kt`, `MediaStoreScanner.kt` | Rescan keeps likes and play counts; playlist rename and delete; atomic playlist DAO transactions | **Yes** (**scanner and DB write paths**) | No. New rescan logic |
| 27 | `2b82fa9` | 2026-12-13 | `LunaPlaybackService`, `SpeedRestoreRule.kt` (added), test | Speed restore on service start | **Yes** | No. Service file |
| 28 | `3038794` | 2026-12-13 | `LunaPlaybackService` | Custom session commands only for Luna's own package; standard media commands still accepted | **Yes** (MediaSession access) | Partly |
| 29 | `b7f9d07` | 2026-12-13 | `LunaPlaybackService`, `PlayCountRule.kt`, `PendingPlayCountTest` (added) | Restored or paused-loaded track counts once when the user starts it | **Yes** | No. Service file |

**Counts.** 29 commits. 19 are marked **Yes** for C.1-protected functionality (playback, MediaSession, audio pipeline, scanner, DB write path, schema configuration, or identity). 10 are build, dependency, lint, test or schema-record only, or are marked partly (commits 1, 2, 4, 7, 8, 10, 12, 16, 22, 24). Commits 5 and 6 are identity changes.

## 3. Findings

1. **Playback behaviour is present in the current branch.** Every protected-path commit is in `HEAD`. The playback service (`LunaPlaybackService.kt`) was changed by 13 commits. Play history, play count, speed restore, EQ persistence and custom-command access control are all live in the code.
2. **Database write paths exist.** Commits 19 (history rows), 26 (rescan user-state and playlist transactions) and 24/21 (schema record and export) add writes or configuration. The database version is still 1, and `grep` finds no `Migration` object. **No schema change has been made**, but the write paths exist.
3. **Identity was changed before the Stage 1 work.** Commit 6 changed `applicationId` from `com.macha.app` to `com.luna.app` and renamed the Room file from `macha.db` to `luna.db`. The brief lists `applicationId` as protected. A user with an installed earlier build would find an empty database at `luna.db`, because the old `macha.db` file is no longer opened. No installed base was found in the repository. **Owner confirmation is needed.**
4. **Dependencies were added in this era.** Haze (commit 14), core-splashscreen (16), Media3 session (12), `targetSdk` 35 (7). `minSdk` is still 24. Dependency versions were not changed by Stage 1 M1 or M2.
5. **C.1 remediation items are in the history.** Commit 17 is D8 and commit 28 is D6, both listed in the C.1 remediation report, which says C.1 is NOT APPROVED. Commit 13 changes the audio pipeline (integer output so the EQ is not bypassed). Commit 24 commits the generated schema as the migration baseline.
6. **The Stage 1 boundary is clean.** Stage 1 M1 and M2 did not change any protected path (checked from `6eaa1db` through `1ca4185`).

## 4. Can the playback, scanner and database commits be isolated?

**Not without disruption.** The commits are interdependent, and no commit should be reverted.

- `LunaPlaybackService.kt` was changed by 13 commits. Reverting one leaves the others depending on it.
- Commit 26 introduces `UserSongState` and the rescan rule. Reverting it would reintroduce the defect "rescan resets likes and play counts".
- Commit 6 is a pervasive rename. Reverting it would undo the identity decision.
- Build and dependency commits (1, 2, 4, 8, 10, 12, 16, 22) are needed by compiled code. Removing a catalogue line that a module uses breaks the build.
- I could not run Gradle in this sandbox. Any isolation claim is analytical and would need CI proof.

**Available routes, none of which this audit performs:**

- (a) Keep the history as it is and record the owner's decision on each protected commit (authorise, or hold behind C.1).
- (b) Make owner-approved forward commits that change behaviour, for example to disable a path. These would need CI evidence.
- (c) Separate the work into a different branch. This is not available under the session rules.

## 5. Stage 1 closeout and Master Roadmap Phase 3: distinction

| | **Stage 1 closeout (theme track)** | **Master Roadmap Phase 3 (listening history, F3)** |
|---|---|---|
| Source | `MACHA_STAGE_1_BLOCKER_RESOLUTION.md` §6; `MACHA_STAGE_1_PLAN.md` §9, §11 | `MASTER_ROADMAP.md` §3; `V1_PRODUCT_SPECIFICATION.md` A3.1–A3.8 |
| Scope | Theme, Appearance, AMOLED, Artwork, persistence, startup, accessibility, evidence | Threshold history, real duration and completion, repeat-one rule, clear history, History screen |
| Touches playback? | No. UI, theme and tests only | **Yes.** Play count, history rows, queue-replace behaviour |
| Touches database? | Preferences DataStore only | **Yes.** History write path, clear history (new write path) |
| C.1 gate | Not gated (Option B) | **Gated.** G1 (C.1) NOT APPROVED |
| Owner decisions | AC-V-08 placement; density; reduce-transparency store key | D-H2 (repeat-one rows), D-H3 (clear history keeps `play_count`); G1 |
| Current state | M1 not formally closed; M2 approved; M3 (theme) undefined | Code exists in branch (commits 19, 23, 25, 29). Not approved. Not verified against A3 |

**Key point.** Stage 1 closeout can proceed as UI and test work. Phase 3 cannot be closed. Its history code is already in the branch without C.1 approval. That is the main integrity question for the owner.

## 6. Unresolved owner decisions

1. **C.1 approval (G1).** NOT APPROVED. Decide whether C.1 can close, or what must be stable first (for example API 34 repeats).
2. **Protected-path history (this audit).** Confirm whether commits 3–29 were authorised, and decide how each is held.
3. **Identity (commit 6).** Confirm that `com.luna.app` and `luna.db` are final and that no installed build needs data migration.
4. **D-H2** (repeat-one history rows, Q-2) and **D-H3** (clear history keeps `play_count`, Q-3). Both open.
5. **D-M1 minSdk 26.** Approved as target, not applied. Confirm Q-10 (whether "after C.1 closure" still gates the PR). Note that `minSdk` is also set in `core/playback/build.gradle.kts`.
6. **N-1 and D-N2.** Destination set for bottom navigation (five destinations in order is the decision; the set is open). The current bar shows three tabs.
7. **AC-V-08.** Approve or defer a user-facing reduce-transparency row in Settings → Appearance.
8. **Density.** Include or exclude (recommended: exclude).
9. **Reduce-transparency store key.** Confirm it goes in `ThemeSettingsStore`.
10. **Which M3.** Stage 1 theme track, or Master Roadmap Phase 3 (blocked).
11. **D2.** AMOLED preview-card boundary: fix or accept.
12. **API 26 and physical Mi A2.** Owner action needed for a device or emulator route. Neither has been run.
13. **Splash timing acceptance.** Which emulator measurement counts as acceptance, since Mi A2 is not available.

## 7. Proposed safe sequence: Stage 1 closeout before Phase 3

Each step needs owner approval first. No step touches playback, MediaSession, queue, scanner, database, `applicationId`, minSdk or dependencies unless the owner has decided that step.

- **S0. Owner decisions 1–3.** Record the decision on the protected-path history and on identity. No code.
- **S1. Stage 1 M3 (theme track), if approved.** UI and test only: AC-V-07 named device tests on all top-level screens and Now Playing; accessibility pass; screenshots on API 29, 30 and 34; splash timing on the CI emulator. Verify each change through CI and record the result in the evidence doc.
- **S2. AC-V-08 (only if the owner approves the row).** Settings row and opaque-tier wiring, with unit and device tests.
- **S3. D2.** Preview-card boundary, if the owner asks for a fix.
- **S4. Stage 1 closeout record.** Update M1 and M2 status. Keep outstanding items visible: API 26, physical Mi A2, real-track artwork, mini-player layering, AC-V-07 (if any screen is unverified), AC-V-08 (if deferred), API 34 instability.
- **S5. minSdk 26 (D-M1), separate PR.** Only after owner confirms Q-10 and whether the `core/playback/build.gradle.kts` change is allowed.
- **S6. Phase 3 stays blocked** until G1 (C.1) is approved and D-H2 and D-H3 are decided. Only the read-only History shell (A3.8 empty state) may proceed earlier, once N-1 is decided.

**Not included in the sequence:** any revert, history rewrite, playback change, scanner or database change, or new write path.

**Waiting for owner approval. No implementation has been started.**

## 8. Decision status (recorded 2026-12-08, owner)

| Item | Status | Basis |
|---|---|---|
| Authorisation of the 29 scaffold-era commits | **Unknown** | The owner has not confirmed explicit authorisation. See investigation below. Nothing has been reverted. |
| App identity (`com.luna.app`, `luna.db`) | **Unconfirmed** | Conflicts with D-G8 (see below). |
| D-H2 repeat-one history entries | **Open** | Freeze Q-2. Recommended default: a loop counts only when the threshold is met again. |
| D-H3 clear history keeps play count | **Open** | Freeze Q-3. Recommended default: keep `play_count`. |
| C.1 approval | **Not approved** | Unchanged. Playback-dependent Phase 3 stays blocked. |

### 8.1 Investigation: authorisation of the 29 commits

Repository evidence only:

- **Authors.** 84 commits are by the owner account, and 45 + 6 + 4 are by agent identities (`arena-ai-coding-agent`, `Arena Agent`, `Macha agent`). The authorship does not record an approval.
- **Documents.** Several documents mention commit hashes from this list. A hash reference is not an approval, and none of the matched passages records owner approval for the playback, scanner or database behaviour.
- **C.1 status.** `C1_STATUS_MILESTONE_E.md` and `C1_REMEDIATION_REPORT.md` both state that C.1 is NOT APPROVED. `C1_REMEDIATION_REPORT.md` has an "Asked of owner" section, which shows the owner had not decided it.
- **Owner-approved freeze decisions** that touch this area are product decisions, not approvals of these commits: D-P2 (speed 0.50 to 2.00, pitch 1.0), D-H1 (play counted at 30 s or 50 %), and D-GF (missing files removed only after a successful scan). The implementation of each is not the same as approval to implement it.

**Conclusion.** No repository record shows explicit owner authorisation of the 29 commits. The status remains **Unknown**, as the owner recorded.

### 8.2 Conflict: identity decision D-G8

The freeze (`MACHA_OWNER_DECISION_FREEZE.md` §2) records the owner decision **D-G8: product identity is Macha**, and says "Luna is not the public identity. Existing 'Luna' text is a defect to correct."

- Commit `d2bd972` (rename to Luna) is the opposite of that decision. It moved the packages to `com.luna.*`, changed `app_name` to "Luna", and changed the `applicationId` from `com.macha.app` to `com.luna.app`. The Room file was renamed from `macha.db` to `luna.db`. The freeze does not mention the database file name.
- The freeze's Phase 2 (§2.6) changes `applicationId` only in a separate PR, with explicit owner approval, and records that installed users lose data. The fallback is to keep `com.luna.app` as an internal identifier, which requires the owner's written acceptance.
- The GitHub pre-release (`debug-arena-b20fd95b-macha`, `luna-debug-latest.apk`) is debug-signed and public. Its name carries "luna", which the freeze's release requirements also reference.

**Therefore "is `com.luna.app` and `luna.db` the permanent identity?" cannot be confirmed as "yes" without contradicting D-G8.** The owner needs to choose one of:

1. Keep `com.luna.app` as a permanent internal identifier, change only the public name to Macha, and record written acceptance (freeze §2.6 fallback).
2. Migrate to `com.macha.app` in a separate Phase 2 PR, accepting that installed users lose data.
3. Confirm "Luna" as the product identity, which overrides D-G8 and must be recorded as a new owner decision.

Additionally, `macha.db` → `luna.db` was not covered by any frozen decision, so it needs its own decision.

### 8.3 Immediate next steps (no implementation)

- Owner: decide the identity route in §8.2, and decide D-H2 and D-H3 (the recommended defaults are listed above).
- Owner: decide whether the 29 commits are authorised, held, or investigated further.
- Stage 1 UI closeout: scope needs owner confirmation first, because it depends on AC-V-08 and on which M3 is meant (see `MACHA_M3_PLANNING_REPORT.md`).
- Phase 3 remains blocked until C.1 is approved.
