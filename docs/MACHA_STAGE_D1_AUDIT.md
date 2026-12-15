# Macha Stage D.1: freeze consistency audit

Status: **audit record, documentation only.** Date: 2026-12-08. Branch `arena/b20fd95b-macha`. Audited commit: `6a21353` (Stage D). Scope: `MACHA_OWNER_DECISION_FREEZE.md`, `MACHA_IMPLEMENTATION_CONTRACT.md`, `MACHA_OWNER_DECISION_REGISTER.md`, `MACHA_MASTER_PRODUCT_ROADMAP.md`. **Stage D.2 update:** Q-13 is closed (OWNER-APPROVED Option B). Passages that describe Q-13 as open are superseded by freeze §13.

**Restrictions honoured:** no Kotlin, Java, XML, Gradle, resource, schema or playback change; no APK build; no implementation; C.1 is **NOT APPROVED**; no owner approval is claimed or invented. Every source fact below was read in this audit. Nothing in this document is a test result.

**Owner approvals in force (unchanged):** D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1 (as recorded in the freeze). The audit does not reopen any of them. Where it clarifies how an approved decision is implemented, it says so.

---

## 1. Summary

- Of the 12 questions, **2 are already resolved** by approved decisions (Q-7, Q-8), **2 are technically resolvable** from source (Q-6, and Q-4 apart from one residual point), **1 is an implementation detail** that belongs in the contract (Q-5), and **7 need genuine owner decisions** (Q-1, Q-2, Q-3, Q-9, Q-10, Q-11, Q-12). Q-4 also leaves one owner point (R-1).
- The audit found **one owner question that the freeze did not list**: the scope of the C.1 gate (Q-13). Owner documents disagree on it. This is the main blocker to starting any implementation.
- The audit logged **twelve contradictions or gaps** (§8). Those that needed a text change are applied in this stage (§9). None changes an approved meaning.
- **Readiness:** the contract is technically ready for its first milestone (Stage 1, design and theme foundation) once its dependency error is fixed. It is **not yet cleared to start** until the owner answers Q-13. See §10.

---

## 2. The twelve questions: classification

Classes used: **(A)** technically resolvable from repository evidence; **(B)** implementation detail for the contract; **(C)** genuine owner decision; **(D)** already resolved by an approved owner decision.

| Q | Question | Class | Resolution in one line |
|---|---|---|---|
| Q-1 | Albums and Artists segments inside Library | **C** | Not in D-N2. Owner must answer. Not needed for the first milestone |
| Q-2 | Repeat-one: new history row when threshold met again on loop | **C** | Owner must answer. Default until answered: no second count and no second row in the same loop (see §3.3) |
| Q-3 | Clear history keeps `play_count` | **C** | Owner must answer. No clear-history code exists. Needed only before the S16 clear action |
| Q-4 | D-H1 threshold interpretations | **A/B**, plus owner point R-1 | Resolved in §3: content-time, unknown duration = 30 s, seek excluded, pause excluded. R-1 (History rows for sub-threshold plays) is owner-only |
| Q-5 | Scanner success predicate and soft removal | **B** (one fact changes the predicate) | Predicate tightened: a null cursor must be a failure. Soft removal is required, not optional (§4) |
| Q-6 | MediaStore id versus path | **A** | Identity is the MediaStore `_ID`. No path is stored, so a path fallback needs a schema change and is deferred (§4.3) |
| Q-7 | Dynamic colour opt-in | **D** | D-V1: extra modes only as recorded proposals. Not offered in V1 |
| Q-8 | Light theme offered to users | **D** | D-V1: extra modes only as recorded proposals. Not offered in V1. The screen spec row that lists Light is superseded |
| Q-9 | Phase 2 application-ID change: timing and acceptance | **C** | Owner must approve. Reassessed in §7 with the data-loss facts. Not approved |
| Q-10 | Does the minSdk 26 PR wait for C.1 | **C** | Owner must answer. The change is build-only and touches no playback code (§6) |
| Q-11 | DEP-1 unused dependencies | **C** (action), evidence **A** | Evidence: none of the three libraries is used. Remove or adopt is an owner decision (§5) |
| Q-12 | DEP-2 encrypted credential storage before M5 | **C** (deferred) | Owner decision at M5. Not in the first milestone. No credential code exists today |

---

## 3. D-H1 threshold: clarified implementation (approved meaning unchanged)

### 3.1 What the approved decision says
A play is counted after **30 s or 50 % of duration, whichever comes first**. The freeze also requires careful handling of seeks, pauses, repeat-one, short tracks, and consistency of `play_count` with history.

### 3.2 Current source (verified)
- `core/playback/.../PlayCountRule.kt`: `shouldCount` = `playWhenReady && reason != REPEAT`. A **transition-based** count, not D-H1. `PendingPlayCount` is a class in the same file.
- `core/playback/.../LunaPlaybackService.kt`: `countPlay` calls `library.incrementPlayCount` at transition (lines 72–75, 94, 130).
- `core/playback/.../PlayHistoryTracker.kt`: one `PlayRecord` per play, written when the play **ends**. `listenedMs` is the **player position** at the end (`close` uses `positionMs`), not accumulated listening time. A `durationMs` of 0 means unknown.
- `core/data/.../LibraryRepositoryImpl.kt:80-88` `recordPlay`: stores `listenedMs` in the column `play_history.duration_ms`. **The column name is misleading**: it holds listened time.
- Result: today there are **two separate events** (count at transition, history at end). The freeze's "same event" requirement is a target, not the current state.

### 3.3 Resolution (implementation rules)
| Case | Rule | Basis |
|---|---|---|
| What is measured | **Content time advanced while playing**: the amount of track audio actually heard, accumulated from position progress while `isPlaying` is true | Both thresholds are fractions of the track. Measuring real wall-clock time would mix units with a 50 % test on track length. This **corrects** freeze §6.3, which recommended wall-clock time |
| Speed | At 2×, content advances twice as fast, so the 30 s threshold is reached in half the real time. This follows from the rule above | Same unit as the 50 % test |
| Pause | Accumulation stops. No time accrues while paused | Approved "careful with pauses" requirement |
| Seek | A position jump is **not** counted. Accumulate only from small forward progress between two samples (a delta cap, for example 1 s, is a tuning value, not an approval). A backward seek does not reset the count if the play has already counted | Position-based counting would count a 60 s forward seek as 60 s heard, which the approved "careful with seeking" rule forbids |
| Unknown or zero duration | Threshold = 30 s | 50 % is undefined without a duration. The 30 s alternative is the only bounded choice |
| Short track (for example 20 s) | Threshold = 10 s (50 %) | Follows directly from the approved rule |
| Repeat-one | The loop continues the same play. No second count in the same play. See §3.4 | AC-H-05 (default), Q-2 |
| Track change | Resets the counter; the new track starts its own count | Approved |
| Restored paused queue | Not counted until the user starts the track and reaches the threshold | Existing `PendingPlayCount` rule, kept |
| Process death | The counter is in memory and restarts. A restarted track is a new play | Stated as a default; no approved requirement either way. Low impact |
| Once per play | At most one count per play | Approved |
| Consistency | One event decides both `play_count` and the history row. The row is written when the threshold is met, and the record of the play stores listened time | Approved "keep history and play-count consistent". Target state |

**Status of this resolution:** these are implementation rules within the approved meaning. They are not owner approvals, and the owner may object. None of them changes the 30 s / 50 % rule itself.

### 3.4 Repeat-one default (Q-2)
Until the owner answers Q-2, the implementation must **not count a loop iteration** and **must not write a second history row for the same play**. This is the conservative default. It means a loop does not produce extra counts or rows. It does not decide whether a loop should count as a new play later. Freeze AC-H-05 is updated to state this default.

### 3.5 Owner point R-1 (new): sub-threshold plays in History
D-H1 requires history and count to be consistent. The current History records every play, including very short ones. Making History show only counted plays changes what History contains. This is a **genuine owner decision**. Recommended: History holds counted plays only, because that is the literal reading of "consistent". The contract does not assume either answer until the owner decides.

---

## 4. Scanner reconciliation and playlist/liked references (D-GF)

### 4.1 Verified current source
- `core/data/.../scan/MediaStoreScanner.kt`: `readSongs()` queries `MediaStore.Audio.Media.EXTERNAL_CONTENT_URI` with selection `IS_MUSIC != 0`. The query is wrapped in `?.use { ... }`, so **a null cursor returns an empty list without an error**. `scan()` then upserts zero songs and reports success.
- Song `id` is the MediaStore `_ID` as a string. `uri` is the content URI built from that id. There is **no file-path column** in `SongEntity` (`core/data/.../entity/MediaEntities.kt`).
- `songs.liked` is a column on the song row (`MusicDaos.kt:40-47`). `playlist_songs.song_id` is a foreign key to `songs.id` with `onDelete = CASCADE` (`PlaylistEntities.kt`). `play_history.song_id` has **no foreign key** (`HistoryEntities.kt`), so history rows survive a song deletion.
- `scan()` upserts with `keepUserState` (it reads previous `liked`/`play_count`). Existing user state is preserved across rescans, and nothing removes missing rows.

### 4.2 Consequences
1. **A hard delete of a song row would destroy data.** The cascade would remove its playlist memberships, and the like is stored on the same row. Hard deletion therefore conflicts with D-GF's "preserve playlists and liked data where possible". **Soft removal is required, not optional.**
2. **A null cursor must be a failure.** Today a null cursor simply yields zero songs. Any removal logic built on that result would treat a failed query as a valid empty scan. The success predicate in freeze §7.3 requires a non-null cursor; the implementation must return a distinct failure instead of an empty list.
3. **The `IS_MUSIC != 0` filter defines membership.** A file that stops reporting as music is treated as missing after a successful scan. This must be documented as part of the predicate, not as a surprise.

### 4.3 Identity (resolves Q-6)
- Identity = MediaStore `_ID` (and its content URI). The codebase has no other stable key.
- A path fallback would need a new column, which is a Room schema change. It is **deferred**, not required by D-GF.
- Risk to verify on device: whether `_ID` stays stable after a rescan on the target devices. Not verified in this audit.

### 4.4 Safe reconciliation algorithm (implementation, for the contract)
1. Query. If the cursor is null, return a failure. Do not reconcile.
2. Run to completion. Cancellation or an exception returns a failure. Do not reconcile.
3. Require permission for the whole scan (already the case: `SecurityException` returns failure).
4. Partial-result guard: if the previous library was non-empty and this result is empty, return a failure.
5. Upsert returned songs (existing behaviour, keeps user state).
6. Mark as missing only the songs in the library that were **not returned** by this successful scan. Hide them from lists. Keep the rows, the `liked` value and all `playlist_songs` rows.
7. A returned song that was marked missing is restored (marker cleared). Its references work again.
8. Repeat scans are idempotent: the second identical successful scan changes no rows.

This is the algorithm in freeze §7.3–7.4, with the null-cursor and cascade facts made explicit. It does not weaken D-GF.

---

## 5. Dependencies (DEP-1, DEP-2)

- **DEP-1 (verified):** `gradle/libs.versions.toml` declares `reorderable` (line 24, 72), `shimmer` (lines 26, 74) and `material3-adaptive-navigation-suite` (line 65). No Kotlin or build file uses `sh.calvin.reorderable`, `com.valentinilk.shimmer` or the adaptive navigation suite. The word "shimmer" appears in `LunaComponents.kt:139,144` only as a label for a hand-written `rememberInfiniteTransition` animation. **The register's claim "no module references them" is correct.** Removing them is a Gradle change and needs the owner (Q-11).
- **DEP-2 (verified):** no encrypted-storage or credential code exists in `core` or `app` (search for `EncryptedSharedPreferences`, Keystore, `KeyGenParameterSpec`, `credential`: no matches). It is needed only for M5. Owner decision, deferred (Q-12).

---

## 6. API 26 gate (D-M1): verification

### 6.1 Facts verified
- `minSdk = 24` in exactly six Android modules: `:app`, `:core:audio-dsp`, `:core:data`, `:core:design-system`, `:core:lyrics`, `:core:playback`. The five JVM modules (`:core:common`, `:core:domain`, `:core:dsp-core`, `:core:lyrics-core`, `:core:recommendations`) use `kotlin.jvm` and declare no minSdk.
- Version checks below 26 exist only as `SDK_INT < O` guards in `GlyphSmallIconProvider.kt:55,64`. Once minSdk is 26 they are dead code. No other code path requires a level above 26 except the existing guards for 31, 33 and TIRAMISU, which already branch safely.
- `GlassTier` (`core/design-system/.../glass/GlassTier.kt`): `BLUR` from 31, `TONAL` below. Raising minSdk to 26 removes only the API 24–25 cases in `GlassTierPolicyTest`.
- Database: `MusicDatabase` is version 1 with an exported schema at `core/data/schemas/com.luna.core.data.local.MusicDatabase/1.json`.

### 6.2 Not verified (environment limits)
- Library minSdk values for Media3 1.4.1, Room 2.6.1, Coil 3.0.4 and Haze 1.1.1: **cannot be checked here**. There is no Gradle cache and no Android SDK in this sandbox, and the Maven host is outside the allowed hosts. Freeze §8.3 keeps these as unverified.
- Lint at minSdk 26 and any API 26 runtime behaviour: **not run**.

### 6.3 Gate status
The minSdk change is build configuration plus removal of dead guards and one test file update. It does not touch playback code. Whether it waits for C.1 is an owner decision (Q-10). The contract must not make other work depend on it (correction in §9).

---

## 7. Application-ID migration: reassessment

### 7.1 Facts
- `applicationId` and namespace: `com.luna.app` (`app/build.gradle.kts:10,14`). Label: "Luna" (`app_name`). The app was `com.macha.app` before commit `d2bd972`.
- Local database file: **`luna.db`** (`core/data/.../di/DataModule.kt:32`). Preferences: DataStore preferences (playback settings including `playback_speed`, the EQ state `eq_state_v1`, and a theme store once created).
- `allowBackup="false"` (manifest). No export or import code exists.
- Release state: the only GitHub release is **a pre-release** (`prerelease=true`, verified with `gh api`), debug-signed, asset `luna-debug-latest.apk`. Its body says "Not a release".
- Stage C device evidence (`NowPlayingDeviceTest` on API 29, 30, 34) ran with the `com.luna.app` package. A device that ran those tests may hold a `com.luna.app` installation with test data. This audit cannot see the owner's devices.

### 7.2 What changing `applicationId` loses
Android treats a new `applicationId` as a different app. On that device the new app starts with **empty private storage**. The following would be lost from the old installation unless exported first:
- playlists and playlist membership;
- liked songs (`songs.liked`);
- play counts and listening history (`play_count`, `play_history`);
- the playback queue (`playback_queue`);
- EQ profiles and active EQ state (`eq_profiles`, `eq_state_v1`);
- the saved speed (`playback_speed`) and any theme preference;
- the lyrics table (`lyrics`).

Audio files and the MediaStore library are **not** lost: the new app rescans them. The old app stays installed until uninstalled.

### 7.3 Recommendation (unchanged direction, now with facts)
- **Phase 1 (display identity)** is independent of data. It can proceed once the owner approves it. It does not change `applicationId`.
- **Phase 2 (`com.macha.app`)** should happen **before the first public release**, because the loss grows once real users have data. Today the only artifact is a pre-release for testers. The cost is the test data on devices that have `com.luna.app`.
- Before Phase 2, the owner should choose one of: accept losing test data on those devices; or export nothing and reinstall. No export feature is in scope, and building one would be a new feature needing its own decision.
- Phase 2 is **not approved** (Q-9). This audit does not approve it.

---

## 8. Contradictions found, and resolution

| # | Where | Contradiction | Resolution applied |
|---|---|---|---|
| K-1 | Freeze §13 vs `V1_SCOPE_DECISIONS` OD-8, `MASTER_ROADMAP` G1, `MACHA_MASTER_PRODUCT_ROADMAP` G1 | Freeze says non-playback work is not gated by C.1. OD-8 says feature implementation respects the C.1 gate. G1 says "All feature implementation". `C1_STATUS_MILESTONE_E` says C.1 should not gate M1 work that does not touch the flagged areas. The Stage D brief said playback-touching work only | **Not resolved by the audit.** Recorded as owner question Q-13. Freeze §13 is reworded to show the conflict instead of stating the answer |
| K-2 | Contract §2 | Stage 1 (theme) depends on step 0b (minSdk), which waits for Q-10. Theme does not need minSdk. This would chain theme to C.1 through Q-10 | **Corrected.** Stage 1 depends only on the scope answer. The minSdk PR is independent and only removes dead guards and tests |
| K-3 | Freeze §4.1 vs D-V1 | §4.1 says dynamic colour "may only exist as an explicit user opt-in". D-V1 says extra modes exist only as recorded proposals | **Corrected:** not offered in V1 (Q-7 resolved by D-V1). The opt-in can be proposed later |
| K-4 | Screen spec line 578 vs D-V1 | Lists Light and System and a "Use device colours" switch | **Superseded inline** (annotation added). Light and the switch are not offered in V1 |
| K-5 | Freeze AC-H-05 vs D-H2 proposal | AC-H-05 forbids a second count in the same play. D-H2 proposes a new row when the threshold is met again on a loop | **Clarified:** AC-H-05 is the default until Q-2 is answered; D-H2 stays open |
| K-6 | Freeze §6.3 vs D-H1 measurement | §6.3 recommended wall-clock time. The 50 % test is in track units | **Corrected** to content-time (§3.3). The approved 30 s / 50 % meaning is unchanged |
| K-7 | Freeze §7.4 and §11 Q-6 | "Path secondary" implies a stored path. No path is stored | **Corrected:** identity is the MediaStore `_ID`; a path fallback is deferred (§4.3) |
| K-8 | Contract §1.6 | Says nothing about null cursors, and that `playlist_songs` cascades | **Corrected** with the facts in §4 |
| K-9 | Contract §1.5 | Lists modules without `PlayHistoryTracker`, and describes history and count as one event today | **Corrected:** current state is two events; `PlayHistoryTracker.kt` added; `duration_ms` naming noted |
| K-10 | Freeze §2.6 | Lists the data at risk without the file names | **Clarified** with `luna.db`, DataStore, and the pre-release status (§7) |
| K-11 | Contract §2 step 5 | Depends on D-E1 and D-S1 (both open in the register), which the freeze's question list does not mention | **Added** to freeze §11 as open items that gate Stage 5. Not treated as approved |
| K-12 | Register DEP-1 vs the word "shimmer" in `LunaComponents.kt` | Could look like a use | **Checked:** the register is correct; the word is a label only (§5) |

No contradiction was found between the seven approved decisions themselves.

---

## 9. Corrections applied in this stage

Only factual corrections and clarifications were made. No approved meaning changed.
- Freeze: §4.1 (K-3); §6.3 (K-6); §6.5 AC-H-05 (K-5); §7.4 identity (K-7); §11 (new items R-1, Q-13, D-E1, D-S1; classifications); §13 (K-1 wording); §2.6 (K-10).
- Contract: §1.5 (K-9); §1.6 (K-8); §2 dependencies (K-2, K-11); §6 unverifiable items resolved where the source answers them.
- Screen spec: a superseded annotation on the theme row (K-4).

The register and the master roadmap are left unchanged apart from the single cross-reference in §10.

---

## 10. Final readiness assessment

**Technical readiness of the contract: yes, for Stage 1 (design and theme foundation), after the corrections in §9.**
- Verified current state, final state, source files, persistence keys and tests are defined.
- Stage 1 no longer depends on minSdk or on Q-10.
- Stage 1 does not touch playback.
- Stage 1 does not need Q-7 or Q-8: both are resolved by D-V1 (not offered in V1).

**Start clearance: not yet.** The contract cannot be treated as cleared for implementation until the owner answers **Q-13 (C.1 scope)**:
- If C.1 gates **all feature implementation** (OD-8 and roadmap G1), Stage 1 is blocked like every other feature. Only verification and documentation may continue.
- If C.1 gates **only playback-touching work** (the Stage D brief), Stage 1 may start. Stages 2 and 7, and any service change, stay gated.

**Other owner answers that are not blocking Stage 1:** Q-1, Q-2 (default in place), Q-3, Q-9, Q-10, Q-11, Q-12, R-1, D-E1, D-S1.

Conclusion: the implementation contract is **consistent and specific for its first milestone, but it is not genuinely cleared to start until Q-13 is answered.** Nothing in this stage marks C.1 approved.

---

## 11. Corrected implementation dependencies

| Step | Work | Depends on | Gated by C.1? |
|---|---|---|---|
| Q-13 | Owner answers the C.1 scope | Owner | — |
| 1 | Theme foundation (precedence, persistence, AMOLED, fallback) | Q-13 only | Only if Q-13 says all features |
| 0b (independent) | minSdk 26 PR (build, dead guards, tests) | Q-10 | Per Q-10 answer |
| 0c (independent) | Identity Phase 1 (display strings) | Owner approval of Phase 1 | Per Q-13 |
| 3 | Five destinations | Step 1 | Per Q-13 |
| 4 | Search and History (depends on the scanner marker only for hiding missing songs) | Step 3; step 6 for hiding | Per Q-13 |
| 5 | EQ and sleep-timer UI | Step 2; D-E1; D-S1; service change needs C.1 | Partly, service work is C.1 |
| 2 | Now Playing layout defects | Step 1 | Layout: per Q-13. Playback change: C.1 |
| 6 | Library reconciliation (Room migration 1 to 2) | Owner-approved migration plan; Q-5 and Q-6 settled here | Per Q-13 |
| 7 | Speed and play count | Step 2; C.1 | **Yes** (playback) |
| 8 | Verification across API 26 devices and Mi A2 | Device access | Verification allowed now (roadmap M1) |

Independent of C.1 under either reading: documentation, owner question answers, the verification plan, and the device checklist (roadmap M1 allows verification now). Under the narrower reading, also Stage 1, Stage 3, Stage 4 (UI only) and Stage 6 (schema work, no playback).

---

## 12. C.1 boundaries (explicit)

- **C.1 remains NOT APPROVED.** This audit does not approve it, and no Stage D document does.
- **Known for certain:** playback-touching work (speed, play count, service changes, Android Auto) waits for C.1 under every reading.
- **Open (Q-13):** whether non-playback feature work waits for C.1.
- **Not C.1 work:** documentation, evidence collection, and device verification plans.

---

## 13. Remaining genuine owner decisions

| ID | Decision | Blocks |
|---|---|---|
| **Q-13** | Scope of the C.1 gate (all feature work, or playback-touching work only) | Start of any implementation |
| Q-10 | Whether the minSdk 26 PR waits for C.1 | The minSdk PR only |
| Q-9 | Phase 2 application-ID change: timing and acceptance of data loss | Phase 2 only |
| Q-1 | Albums and Artists segments in Library | Library segment content |
| Q-2 | Repeat-one new row and new count on loop | Stage 7 loop behaviour (default in place) |
| Q-3 | Clear history keeps `play_count` | S16 clear action |
| R-1 | History shows only counted plays, or every play | History content |
| Q-11 | Remove or adopt `shimmer`, `reorderable`, adaptive navigation suite | Gradle cleanup only |
| Q-12 | Encrypted credential storage | M5 only |
| D-E1 | EQ persistence store (recommended DataStore for active state) | Stage 5 |
| D-S1 | Sleep-timer UI in the Now Playing overflow | Stage 5 |

---

## 14. Application-ID migration recommendation (final)

1. Keep `com.luna.app` until the owner decides Q-9.
2. Phase 1 (display identity) may proceed when approved; it changes no data.
3. Phase 2 should happen before the first public release. Before doing it, tell the owner that the installed `com.luna.app` loses its playlists, likes, history, play counts, queue, EQ, speed, theme and lyrics cache.
4. Do not build an export or import feature as part of Phase 2 without a separate decision.

---

## 15. Unverifiable items

- Library minSdk values at the pinned versions (no Gradle cache or Maven access here).
- Lint at minSdk 26; any API 26 runtime behaviour; Mi A2 behaviour (no device evidence; the device's Android version is not known here).
- Whether MediaStore `_ID` values stay stable across rescans on target devices.
- Whether the owner's devices hold `com.luna.app` data.
- Any test pass. No test was run in this audit.
