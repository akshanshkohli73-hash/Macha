# Macha owner decision freeze (Stage D)

Status: **frozen decisions, documentation only.** Date: 2026-12-08. Branch `arena/b20fd95b-macha`. Base for this stage: commit `2d9edcd` (Stage C).

This document records seven owner decisions made after Stage C and freezes them as the implementation contract. It is documentation only. No application source, Gradle file, Room schema, manifest, resource, playback code or APK was changed to produce it.

**C.1 remains NOT APPROVED.** Nothing here approves C.1 on the owner's behalf. Playback-touching work (D-P2, D-H1, and any change to playback state) stays gated by C.1 as recorded in `MACHA_MASTER_PRODUCT_ROADMAP.md`. **Stage D.2:** the C.1 gate scope is OWNER-APPROVED as Option B (freeze §13).

## 0. Rules for this freeze

1. **OWNER-APPROVED** means the owner approved the decision in the Stage D brief. The decisions are not reopened here.
2. Where this document interprets an approved decision to make it testable, the interpretation is labelled **Interpretation (confirm)**. An interpretation is not a new decision. The owner can confirm or amend it without reopening the decision itself.
3. Where a fact in the repository contradicts a decision, the contradiction is recorded as a **current-state gap**. The gap is not treated as a reason to change the decision.
4. Each acceptance criterion (AC) below is a testable statement. No test in this document is claimed to have passed. Evidence fields are blank until a test is run and recorded.
5. Companion document: `docs/MACHA_IMPLEMENTATION_CONTRACT.md` (verified current state, final state, modules, tests, traceability matrix).

## 1. Decision summary

| ID | Decision (owner-approved) | Status | Supersedes (from Stage C register) | Section |
|---|---|---|---|---|
| D-G8 | Product identity is **Macha**. Public name, app name, docs and UI use Macha. Luna is not the public identity. | OWNER-APPROVED | G8 (open) | §2 |
| D-N1 / D-N2 | Bottom navigation with five separate destinations in this order: **Library, Search, Playlists, History, Liked** (Option B). Dedicated full-screen Now Playing is kept. | OWNER-APPROVED | N-1 (open); D-N2 conflict note | §3 |
| D-V1 / D-V2 | Dynamic artwork-derived themes **and** manual theme selection, with a defined precedence. Manual AMOLED-friendly dark option. | OWNER-APPROVED | V-1 (open), V-2 (open) | §4 |
| D-P2 | Playback speed 0.50 to 2.00 in 0.25 steps (seven values), pitch 1.0. | OWNER-APPROVED | P-1 / D-P2 (open) | §5 |
| D-H1 | A play is counted after **30 s or 50 % of duration, whichever comes first**. | OWNER-APPROVED | D-H1 (open) | §6 |
| D-GF | Missing files are removed from the library automatically, **only after a successful scan**. | OWNER-APPROVED | G-F (open) | §7 |
| D-M1 | Minimum Android API **26**. | OWNER-APPROVED | D-M1 / OD-5 (approved target, not applied) | §8 |

Decisions in the Stage C register that are **not** in this list keep their Stage C status (for example D-N3, D-C1, D-L1, D-E2, POLICY-1..3, C.1). Open items not decided here are listed in §11.

## 2. D-G8 Product identity: Macha

### 2.1 Decision
- The public product name is **Macha**. The app name, launcher label, UI text, documentation and release metadata use Macha.
- Luna is not the public identity. Existing "Luna" text is a defect to correct, not a second brand.

### 2.2 Verified current state (repository evidence)
| Item | Current value | Evidence |
|---|---|---|
| `applicationId` | `com.luna.app` | `app/build.gradle.kts:14` |
| `namespace` (app) | `com.luna.app` | `app/build.gradle.kts:10` |
| Other namespaces | `com.luna.core.*` (audiodsp, data, designsystem, lyrics, playback) | each `core/*/build.gradle.kts` |
| Launcher / app label | `app_name` = `Luna` | `app/src/main/res/values/strings.xml:3` |
| Application class | `LunaApplication` (manifest `.LunaApplication`) | `app/src/main/AndroidManifest.xml:17` |
| Signing | No `signingConfigs` block. Only debug-key signing is evidenced | `app/build.gradle.kts` (no signing block); GitHub release body states "Signed with the Android debug key" |
| Release metadata | `versionName = "0.1.0"`, `versionCode = 1`, `isMinifyEnabled = false` for release | `app/build.gradle.kts:17-24` |
| Public release | One GitHub pre-release `debug-arena-b20fd95b-macha`, asset `luna-debug-latest.apk`, debug-signed | `gh api repos/akshanshkohli73-hash/Macha/releases` |
| Notification icon resource | `ic_stat_luna` posted under `com.luna.app` | `docs/C1_REMEDIATION_REPORT.md` row D8 |
| Lyrics user agent | `Luna/0.1 (https://github.com/akshanshkohli73-hash/Macha)` | `core/lyrics/build.gradle.kts:17` |
| Device identity test | `AppIdentityEvidenceTest` checks the `com.luna.app` identity | `app/src/androidTest/kotlin/com/luna/app/AppIdentityEvidenceTest.kt` |
| Remaining "luna" occurrences | 127 files in `*.kt`, `*.xml`, `*.kts` | `git grep -l -i luna` |
| Remaining "macha" occurrences | 8 lines in 6 files (test asset, comments, lyrics user agent URL) | `git grep -i -n macha` |

### 2.3 Git history (verified)
- Commit `f72c219` (2026-12-08, "application shell, library screen, mini player") introduced `com.macha.app`.
- Commit `d2bd972` (2026-12-08, author `akshanshkohli73-hash`, "refactor: rename product identity from Macha to Luna") renamed the product. It changed 89 files. Packages moved from `com.macha.*` to `com.luna.*`, and `app_name` changed from "Macha" to "Luna". `git show d2bd972^` shows `applicationId = "com.macha.app"` and `app_name = Macha`.
- The GitHub repository is named `Macha`, and the Stage A and Stage B documents use Macha.

### 2.4 Frozen requirement (final state)
- **R-G8-1** User-visible text (app label, launcher, in-app text, notifications, About screen) reads "Macha".
- **R-G8-2** Documentation headings and product text use Macha. Historical references to "Luna" stay where they describe history (for example, the rename commit), and are labelled as history.
- **R-G8-3** The identity change must not change the signing configuration, the release channel, or the `applicationId`, unless a separate migration PR is approved (§2.6).
- **R-G8-4** The lyrics user agent and the notification icon name follow the Macha name in the same identity change as the label (see §2.6, Phase 1).

### 2.5 Acceptance criteria
- **AC-G8-01** `app_name` resolves to `Macha` in the built app (device check: launcher label reads "Macha").
- **AC-G8-02** No user-visible string reads "Luna" (UI scan of `res/values/*.xml` and Compose text; expected 0 hits, except intentional history text).
- **AC-G8-03** `applicationId` remains `com.luna.app` until the Phase 2 migration is approved and recorded (§2.6).
- **AC-G8-04** A release or debug artifact built after the identity change has the file name and release note text "Macha". Not yet evidenced.

### 2.6 Application-ID migration strategy (documented, NOT executed)
This section is a recommendation. Stage D does not change `applicationId`, namespace, manifest, signing or release identifiers.

| Phase | Change | Type | Recommendation | Risk |
|---|---|---|---|---|
| **Phase 1** (display identity) | `app_name` to Macha; UI and notification text; `ic_stat_luna` renamed; lyrics user agent to `Macha/…`; docs | Resource and string changes | Do first, as its own PR, after C.1 closure as the owner decides | Low. No data loss. The `AppIdentityEvidenceTest` expectations must change with it |
| **Phase 2** (`applicationId`) | `applicationId` `com.luna.app` to `com.macha.app` | Gradle and manifest identifier | Do as a separate PR, before the first public release, with explicit owner approval | **High for installed users.** Android treats it as a different app: no in-place upgrade. Room database and DataStore (playlists, likes, history, play counts, EQ, speed) are not carried over. No export or import path exists in the code. Users must uninstall and reinstall **Stage D.1:** the local database file is `luna.db`, the only release is a pre-release, and the data at risk is listed in audit §7.2. |
| **Phase 3** (Kotlin namespace) | `com.luna.*` packages to `com.macha.*` | Large refactor | Optional. Not recommended now. The 2026-12-08 rename touched 89 files; a second rename doubles review risk with no user benefit | Medium. Merge conflicts with every feature branch |

- **Recommended order:** Phase 1 now (with the next identity PR), Phase 2 only when the owner accepts the data-loss consequence and before a public release, Phase 3 not scheduled.
- **Fallback if Phase 2 is refused:** keep `com.luna.app` as a permanent internal identifier, change only the public name, and record that the identifier differs from the product name. This is acceptable only with the owner's written acceptance.
- **Pre-migration checklist (Phase 2):** update `AppIdentityEvidenceTest`, notification channel and icon references, the release asset name, `docs/BRAND_ICON.md`, `docs/C1_REMEDIATION_REPORT.md` (historical note only), intent filters, and any `FileProvider` authorities. Verify that no backup or migration path is expected (`allowBackup="false"` already).
- No store listing exists, so no store migration is needed.

## 3. D-N1 / D-N2 Navigation and Now Playing

### 3.1 Decision
- Bottom navigation with **five separate destinations, in this order: Library, Search, Playlists, History, Liked.** This is Option B (standard bottom navigation with separate destinations). It is not tabs inside Library.
- **D-N1 (kept):** Now Playing is a dedicated full-screen experience opened from the mini player. It is not replaced by a sheet or by a bottom-bar tab.
- Settings is reached from the top app bar (as recorded in `MACHA_COMPLETE_UI_ARCHITECTURE.md` §4.2).

### 3.2 Verified current state
- `app/src/main/kotlin/com/luna/app/ui/LunaApp.kt:46` defines `enum class LunaTab` with three entries: `Library`, `Liked`, `Playlists`. Order and count do not match D-N2.
- The Stage C record of D-N2 (Option B) matches the bar type (`NavigationBar`), but not the destination set.

### 3.3 Destination contract
| Order | Destination | Route (proposed name) | Data source (existing) | Behaviour |
|---|---|---|---|---|
| 1 | Library | `library` | MediaStore-backed local library (Room, `MusicDatabase` v1) | Local songs (default). Albums and artists as **segments inside Library** remain a question (§11, V1-REC-2) |
| 2 | Search | `search` | Local Room queries over songs, albums, artists (no network) | Genuine local-library search. Offline by definition |
| 3 | Playlists | `playlists` | `playlists`, `playlist_songs` tables | Existing behaviour |
| 4 | History | `history` | Existing history data layer (`HistoryEntities`) | Shows listening history from the existing layer. No new history source |
| 5 | Liked | `liked` | Existing liked persistence (`UserSongState` / likes) | Existing behaviour |

- **State restoration (required):** each destination keeps its own back stack and scroll position across configuration change and process death. Re-selecting the current destination scrolls to top. Switching destinations preserves the state of the others.
- **Mini player coexistence (required):** the mini player sits above the navigation bar on all five destinations. The list clearance is measured from the top of the bar so that a last row or footer is never covered. Now Playing is a full-screen overlay opened from the mini player; closing it returns to the same destination and scroll position.
- **Back behaviour:** Back from a non-Library destination returns to Library before leaving the app. Back from Now Playing closes it and returns to the previous destination.

### 3.4 Acceptance criteria
- **AC-N-01** Bottom bar shows exactly five items in the order Library, Search, Playlists, History, Liked, each with a label.
- **AC-N-02** Each destination restores its scroll position and its back stack after rotation and after process death.
- **AC-N-03** Now Playing opens full screen from the mini player and returns to the prior destination with its state.
- **AC-N-04** The mini player is visible on all five destinations, and the last row of every list is reachable above it.
- **AC-N-05** Search returns results from local data only, with airplane mode on and no network permission used.
- **AC-N-06** History shows rows from the existing history layer with no second source.
- **AC-N-07** Liked shows the same set as the existing like state, before and after restart.

### 3.5 Source files
`app/src/main/kotlin/com/luna/app/ui/LunaApp.kt`, `LibraryScreen.kt`, `NowPlayingScreen.kt`, `MiniPlayer.kt`; `core/data` DAOs (`MusicDaos.kt`); `core/data/src/main/kotlin/com/luna/core/data/local/entity/HistoryEntities.kt`.

### 3.6 Dependencies
C.1 gate for playback-touching navigation changes. Search and History depend on Room queries (existing schema, no migration expected). The five-destination bar is a UI change only.

## 4. D-V1 / D-V2 Visual theme

### 4.1 Decision
- **D-V1:** the app supports **artwork-derived (dynamic) themes** and **manual theme selection**. Both exist.
- **Precedence rule (frozen):**
  1. A manual theme chosen by the user (Macha dark, Macha light if enabled, AMOLED black) is always applied. Artwork colour never overrides it.
  2. If the user has selected the **artwork-derived** mode, the palette is taken from the current artwork.
  3. If the artwork is unavailable, or colour extraction fails or returns no usable colour, the **Macha palette** is used.
  4. **Android system dynamic colour (Material You, API 31+) never replaces the Macha palette automatically.** In V1 it is **not offered**: D-V1 allows extra modes only as recorded proposals (Stage D.1, Q-7 resolved). It can be proposed later.
- **D-V2:** a manual AMOLED-friendly dark option (true black surfaces) is provided. The default dark theme stays Macha dark.

### 4.2 Verified current state
- `core/design-system/.../theme/Theme.kt:19-24`: `LunaThemeConfig` has `useDynamicColor: Boolean = true` (default on, Android 12+). `MainActivity.kt:21` calls `LunaTheme { }` with defaults. **Current behaviour is therefore Android dynamic colour on by default, which violates the precedence rule above.** Recorded as a current-state gap.
- The `LunaThemeConfig` comment says preferences are "persisted in DataStore by the app layer". **No theme preference exists in the code**: no DataStore key for theme was found. Theme choice is not persisted. Recorded as a current-state gap.
- `ArtworkPalette` exists in `core/design-system/.../components` (artwork palette extraction is implemented).
- No Black (AMOLED) theme is built (`MACHA_COMPLETE_FEATURE_GAP_ANALYSIS.md`, F-79).

### 4.3 Persistence and consistency (required)
- Theme choice (manual theme, or artwork-derived mode, and the dynamic opt-in flag) is stored in DataStore and restored on app start before the first frame where possible.
- A change applies to every screen at once. No restart is required.

### 4.4 Accessibility and low-power rules (required)
- Body text contrast at least **4.5 : 1** and large text at least **3 : 1** on every built theme. Stage B measured `onSurface` at 16.28 : 1 on `#000000`, which is a recorded figure, not a test result.
- No heavy blur or transparency on low-power devices. The existing `GlassTierPolicy` already selects the blur tier only from API 31. The reduce-transparency setting forces the opaque tier.
- Artwork colour extraction runs off the main thread and is cached per artwork.

### 4.5 Acceptance criteria
- **AC-V-01** On a fresh install, the Macha palette is applied (not Android dynamic colour), on API 26 and on API 31+.
- **AC-V-02** Android dynamic colour is not applied unless the user enables the explicit opt-in.
- **AC-V-03** A manual theme choice survives app restart (DataStore).
- **AC-V-04** In artwork-derived mode, when artwork is missing or extraction fails, the Macha palette is shown and no crash occurs.
- **AC-V-05** The AMOLED option uses `#000000` for background surfaces.
- **AC-V-06** Contrast meets §4.4 on each built theme (measured, not inferred).
- **AC-V-07** Changing the theme updates all top-level screens and Now Playing without restart.
- **AC-V-08** Reduce-transparency forces the opaque glass tier.

### 4.6 Extra theme modes
Any further mode (for example a light theme for all screens, V-3) is a **recorded proposal only**. It is not implemented or offered until the owner decides and every top-level screen has been reviewed in that mode.

## 5. D-P2 Playback speed

### 5.1 Decision
- Speeds: **0.50, 0.75, 1.00, 1.25, 1.50, 1.75, 2.00** (0.5 to 2.0 in 0.25 steps; seven values).
- All seven are shown in the UI. The chosen speed is persisted and restored.
- **Pitch is always 1.0.** Speed changes tempo only.
- Controls fit in portrait and landscape.
- Verification checks the **actual playback parameters** (`Player.playbackParameters.speed` and `pitch`), not the chip state.

### 5.2 Verified current state
- `app/src/main/kotlin/com/luna/app/ui/NowPlayingPolicy.kt:12`: `SpeedSteps = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)` (five steps). Unit test `NowPlayingPolicyTest.kt:45` asserts the five-step list.
- `core/playback/.../PlaybackConnection.kt:243-264`: `MIN_SPEED = 0.5f`, `MAX_SPEED = 2.0f`, and `playbackParametersFor` uses pitch `1f`. The service range already matches D-P2.
- Persistence exists: `core/data/.../settings/PlaybackSettingsStore.kt` writes `playback_speed` (Float) to DataStore, read by `SpeedRestoreRule`.
- The UI renders the chips at `NowPlayingScreen.kt:427` from `SpeedSteps`.

### 5.3 Migration
- Saved values (0.75, 1.0, 1.25, 1.5, 2.0) are all members of the new set, so no stored value needs conversion.
- A stored value outside the set (for example from a future build) is clamped to the nearest member.

### 5.4 Acceptance criteria
- **AC-P-01** The Now Playing speed control shows seven options: 0.50, 0.75, 1.00, 1.25, 1.50, 1.75, 2.00.
- **AC-P-02** The selected speed is restored after app restart and after service restart (`playback_speed`).
- **AC-P-03** For every option, `Player.playbackParameters.pitch == 1.0` and `speed` equals the option.
- **AC-P-04** Speed controls are fully visible and tappable in portrait and in landscape, with no clipping (checked on device).
- **AC-P-05** The test reads the playback parameters from the player, not the chip selection state.

### 5.5 Gate
**C.1 gate applies.** Speed changes touch playback. Implementation waits for C.1 closure as recorded.

## 6. D-H1 Play count

### 6.1 Decision
A play is counted **after 30 seconds or 50 % of the track duration, whichever comes first.**

### 6.2 Verified current state
- `core/playback/.../PlayCountRule.kt:14-16`: a play counts on a media-item transition where `playWhenReady` is true and the reason is not repeat. **This is the transition rule, not D-H1.** Recorded as a current-state gap, and a behaviour change that the owner has approved.
- `PendingPlayCount` (class in `PlayCountRule.kt`) counts a track that was loaded paused the first time the user starts it.
- `LunaPlaybackService.onMediaItemTransition` calls `library.incrementPlayCount`.
- The Stage C record says the Vivi and Echo history rows use transition-based counting; D-H1 differs from both.

### 6.3 Interpretation (confirm)
The approved wording needs these interpretations to be testable. They do not change the decision.

| Case | Proposed rule (Interpretation, confirm) |
|---|---|
| What is measured | **Content time heard**: track audio advanced while playing, not media position and not wall-clock time. Corrected in Stage D.1 (audit §3.3): wall-clock time would mix units with the 50 % test |
| Threshold | `min(30 s, 50 % of duration)`. For a 20 s track the threshold is 10 s. For a 3-minute track it is 30 s |
| Unknown or zero duration | Use 30 s |
| Pause and resume | Pauses do not accumulate. Listened time continues on resume |
| Seek | A forward seek does not add listened time. The counter is not reset by a seek backward |
| Playback speed | Content time scales with speed: at 2× the threshold is reached in half the real time. Corrected in Stage D.1 (audit §3.3) |
| Repeat-one | The loop continues the same play. No second count within the same play (see D-H2 in §11) |
| Track change | Resets the counter. The new track starts its own count |
| Paused restore | A restored track loaded paused is counted only when the user starts it and the threshold is met |
| Once per play | A play is counted at most once |
| Process death | The counter is in memory. A restart during a track starts a new count. **Confirm** |

### 6.4 Consistency (required)
- `play_count` and the history row for the same play are written from the **same event**. They cannot disagree.
- Clear history (D-H3, §11) removes history rows only, and `play_count` is kept, as currently recommended.

### 6.5 Acceptance criteria
- **AC-H-01** A track of 3 minutes is counted once at 30 s of listened time.
- **AC-H-02** A track of 20 s is counted once at 10 s.
- **AC-H-03** Pausing does not advance the counter. Resuming continues it.
- **AC-H-04** A forward seek past the threshold does not count by itself.
- **AC-H-05** Repeat-one does not produce a second count in the same play. Until Q-2 is answered, a loop iteration is not counted and no second history row is written (audit §3.4).
- **AC-H-06** Changing track resets the counter.
- **AC-H-07** `play_count` and the history row are written from the same event (tested together).
- **AC-H-08** A restored, paused queue does not count until the user starts a track and the threshold is met.
- **AC-H-09** The threshold function is a pure JVM unit with tests for short, zero-duration, exact-threshold and long tracks.

### 6.6 Gate
**C.1 gate applies.** The counting rule runs in the playback service.

## 7. D-GF Deleted files

### 7.1 Decision
Missing files are **removed from the library automatically, only after a successful scan.** No deletion happens on an interrupted, failed, permission-lacking or incomplete scan. Playlists and liked data are preserved where possible, with a documented policy for references to removed tracks.

### 7.2 Verified current state
- `core/data/.../scan/MediaStoreScanner.kt:36-56`: `scan()` reads songs, upserts them, then upserts albums and artists. **It never removes a song that has disappeared.** Missing files stay in the library. Recorded as a current-state gap.
- `SecurityException` maps to `LunaError.AuthRequired` and returns failure. No deletion occurs on that path (correct).
- **Null cursor (verified, Stage D.1):** `readSongs()` wraps the query in `?.use`, so a null cursor returns an empty list with no error. It must become a failure (audit §4.2).
- **Cascade and likes (verified, Stage D.1):** `playlist_songs.song_id` cascades from `songs`, and `songs.liked` is on the song row. A hard delete would remove playlist memberships and likes, so removal must be soft (audit §4.2).
- No DAO `DELETE` for songs exists. The only deletes are for playlists and playlist songs (`MusicDaos.kt:99-108`) and a generic `@Delete` (`MusicDaos.kt:191`).
- `MusicDatabase` is Room **version 1** with `exportSchema = true`. Any new column or marker is a **schema change with a migration**, which Stage D does not perform.

### 7.3 Definition of a "successful scan" (Interpretation, confirm)
A scan is successful only if all of these hold:
1. MediaStore query completed without exception and returned a non-null cursor.
2. The scan ran to completion (not cancelled, not stopped by the process or the user).
3. Permission to read audio was granted for the whole scan.
4. **Partial-result guard:** if the previous library had songs and this scan returns zero rows, treat the scan as not successful (a MediaStore not yet populated, or a volume unmounted).

### 7.4 Removal policy (Interpretation, confirm)
- **Soft removal (recommended):** a song absent from a successful scan is marked missing (for example a `missing_since` timestamp) and hidden from Library, Search, History and Liked lists.
- **Playlists and likes are kept.** `playlist_songs` rows and like state keep their references. The playlist shows the entry as unavailable and can drop it on request.
- **Restore:** if a file with the same identity returns in a later successful scan, its marker is cleared and its references work again.
- **Hard purge:** not in Stage D. If the owner wants it, a later rule deletes long-missing rows, with its own decision.
- **Identity matching:** the MediaStore `_ID` with its content URI (Stage D.1, Q-6 resolved). No file path is stored, so a path fallback would need a schema change and is deferred (audit §4.3). Whether ids stay stable across rescans on target devices must be verified on device.

### 7.5 Scope and gates
- Requires a Room migration (version 1 to 2) with exported schema and migration tests. **Not performed in Stage D.**
- Scoped storage: the scan uses `READ_MEDIA_AUDIO` (API 33+) or `READ_EXTERNAL_STORAGE` (API 26 to 32, `maxSdkVersion 32` in the manifest). The permission path is already API-aware (`ui/Permissions.kt`).
- Repeat scans are idempotent: a second identical successful scan changes nothing.

### 7.6 Acceptance criteria
- **AC-GF-01** After a successful scan with a file removed from MediaStore, that song is hidden from every list and marked missing.
- **AC-GF-02** A failed, cancelled, permission-denied or incomplete scan changes no rows (asserted by row counts before and after).
- **AC-GF-03** Playlist entries and likes for a missing song are retained.
- **AC-GF-04** Two successful identical scans leave the database unchanged the second time.
- **AC-GF-05** A file that returns in a later successful scan is visible again, with its references intact.
- **AC-GF-06** A zero-row result after a non-empty library is not treated as successful.
- Tests: unit tests for the success predicate and removal planner (JVM); a Room instrumentation test for the marker and retained references; a device test with a removed file.

## 8. D-M1 Minimum API 26

### 8.1 Decision
Minimum Android API level is **26**.

### 8.2 Verified current state
| Module | Plugin | `minSdk` | Evidence |
|---|---|---|---|
| `:app` | Android application | 24 | `app/build.gradle.kts:15` |
| `:core:audio-dsp` | Android library | 24 | `core/audio-dsp/build.gradle.kts:17` |
| `:core:data` | Android library | 24 | `core/data/build.gradle.kts:13` |
| `:core:design-system` | Android library | 24 | `core/design-system/build.gradle.kts:12` |
| `:core:lyrics` | Android library | 24 | `core/lyrics/build.gradle.kts:14` |
| `:core:playback` | Android library | 24 | `core/playback/build.gradle.kts:19` |
| `:core:common`, `:core:domain`, `:core:dsp-core`, `:core:lyrics-core`, `:core:recommendations` | Pure Kotlin JVM (`kotlin.jvm`) | none | no `minSdk`; not Android modules, so not affected |

`compileSdk = 35` and `targetSdk = 35` in all Android modules. **Keep unchanged** (no reason to change them in this decision).

### 8.3 API-specific behaviour at API 26 (verified where stated)
- **Notifications:** API 26 requires a notification channel. The code does not create one explicitly (no `NotificationChannel` in `core/playback`). The Media3 default notification provider is expected to create it. **Unverified:** this must be checked on an API 26 device (Mi A2 is not verified).
- **Foreground service:** `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK` are declared (`AndroidManifest.xml:10-11`). The `foregroundServiceType="mediaPlayback"` is set on the service (`:40`). Already correct for API 29+ and needs no API 26 branch.
- **Audio permission:** `READ_EXTERNAL_STORAGE` for API 26 to 32 (`maxSdkVersion 32`), `READ_MEDIA_AUDIO` from API 33. Already handled in `ui/Permissions.kt`.
- **`POST_NOTIFICATIONS`:** API 33+ only at runtime. Already handled.
- **Glass tiers:** `GlassTier.TONAL` is used for API 24 to 30 today. After D-M1, **TONAL covers 26 to 30 and BLUR starts at 31** (unchanged). `GlassTierPolicyTest.kt` has cases for API 24 that must be reviewed (the test name and expected values for API 24 and 25 become unreachable).
- **Dead branches:** `GlyphSmallIconProvider.kt:55,64` checks `SDK_INT < O` (API 26). After D-M1 this check is always false, so it can be removed. Removal is a code change for implementation, not for Stage D.
- **Media3 1.4.1, Room 2.6.1, Compose BOM 2024.12.01, Coil 3.0.4, Haze 1.1.1:** all declare minSdk at or below 26 (Haze 1.1.1 declares 21, per `GLASS_RENDERING.md`). **Not verified against the library POMs in this stage.** Verify at implementation time.
- **Lint:** `InlinedApi` for `POST_NOTIFICATIONS` (API 33 on minSdk 24) is recorded in `C1_STATUS_MILESTONE_E.md`. It stays valid for code paths below API 33 and must be re-checked after the change.

### 8.4 Acceptance criteria
- **AC-M-01** `minSdk = 26` in `:app`, `:core:audio-dsp`, `:core:data`, `:core:design-system`, `:core:lyrics`, `:core:playback`.
- **AC-M-02** `compileSdk` and `targetSdk` remain 35.
- **AC-M-03** Lint passes with `minSdk 26` (not run in Stage D).
- **AC-M-04** The app installs and runs on an API 26 device or emulator (not verified; no API 26 evidence exists).
- **AC-M-05** No upgrade of unrelated dependencies (task constraint, D-M1 scope).

### 8.5 Gate
Recorded wording of D-M1 says "apply after C.1 closure, as its own PR". **Interpretation (confirm):** the approved decision stands. The gating wording is a sequencing rule, and the owner should confirm whether it still applies (§11). **Stage D.2:** Q-13 Option B means the minSdk change is not playback-touching and is not gated by C.1. Q-10 remains open as a wording confirmation.

## 9. Package identity findings (summary, for D-G8)
See §2. The application ID migration is **not executed**. Stage D changes no package name, namespace, manifest, Gradle identifier or signing setting.

## 10. Out of scope for Stage D (and for these decisions unless a separate decision says otherwise)
- Any Kotlin, Java, XML, Gradle or Room change; any APK build.
- Playback behaviour change (C.1 gate applies).
- Changing `applicationId`, namespace, signing or release identifiers.
- Upgrading dependencies to match reference projects (DEP-3).
- Crossfade, AutoMix, gapless, silence skip, normalisation (PB-2).
- InnerTube, JioSaavn and other online sources (SRC-1 to SRC-7 remain open).
- Deleting outdated documents (they are marked superseded instead).

## 11. Remaining questions (non-contradicting)

> **Stage D.1 status.** Each question is classified in `MACHA_STAGE_D1_AUDIT.md` §2. Q-6 is resolved (MediaStore `_ID`). Q-7 and Q-8 are resolved by D-V1 (not offered in V1). Q-4 and Q-5 are resolved as implementation rules. Q-1, Q-2 (default in place), Q-3, Q-9, Q-10, Q-11 and Q-12 remain owner decisions. New items are in §11.1.
These do not contradict the seven decisions. Each needs an owner answer before the related work.

| ID | Question | Related decision | Recommended |
|---|---|---|---|
| Q-1 | Are Albums and Artists segments inside Library (V1-REC-2) in V1? | D-N2 | Yes (Library shows Songs, Albums, Artists segments; still five destinations) |
| Q-2 | D-H2: repeat-one produces a new history row only when the threshold is met again on the loop? | D-H1 | Yes, as in Stage C register |
| Q-3 | D-H3: clear history keeps `play_count`? | D-H1 | Yes, as written in `V1_SCOPE_DECISIONS.md` |
| Q-4 | Confirm the §6.3 interpretations (real-time listened time, unknown duration = 30 s, process death resets) | D-H1 | As written |
| Q-5 | Confirm the §7.3 success predicate and §7.4 soft removal | D-GF | As written |
| Q-6 | MediaStore id versus path for identity across rescans | D-GF | Id plus content URI, path secondary |
| Q-7 | Is Android system dynamic colour offered at all as an explicit opt-in? | D-V1 | Not in V1 unless the owner asks |
| Q-8 | Light theme offered to users (V-3)? | D-V1 | Not until every top-level screen is reviewed in light mode |
| Q-9 | Phase 2 (applicationId) timing and acceptance of the uninstall and data-loss consequence | D-G8 | Before first public release, explicit approval |
| Q-10 | Does the D-M1 "after C.1 closure" wording still gate the minSdk PR? | D-M1 | Yes, until C.1 is decided **Stage D.2:** under Q-13 Option B the change is not C.1-gated. Owner wording confirmation still open. |
| Q-11 | DEP-1 unused dependencies (`shimmer`, `reorderable`, `material3-adaptive-navigation-suite`) | none | Owner decision (unchanged) |
| Q-12 | DEP-2 encrypted credential storage before M5 | none | Owner decision (unchanged) |

### 11.1 Added in Stage D.1

| ID | Question | Status | Blocks |
|---|---|---|---|
| R-1 | History shows only counted plays, or every play (D-H1 consistency) | Owner decision (audit §3.5) | History content |
| Q-13 | C.1 gate scope | **OWNER-APPROVED: Option B (Stage D.2).** C.1 gates playback-touching work only; independent UI and design work may proceed. See §13 | Closed |
| D-E1 | EQ persistence store (open in register) | Owner decision | Stage 5 |
| D-S1 | Sleep-timer UI in the Now Playing overflow (open in register) | Owner decision | Stage 5 |

## 12. Superseded items (Stage C to Stage D)
Each item below is marked superseded in the named document. No history is deleted.

| Stage C item | Stage C status | Stage D status | Where recorded |
|---|---|---|---|
| G8 product name | Open | **Decided: Macha (D-G8)** | Register §2; roadmap; this document §2 |
| N-1 destination set | Open | **Decided: five destinations (D-N1/D-N2)** | Register; UI spec; this document §3 |
| V-1 colour default | Open | **Decided by D-V1 precedence (Macha default; no automatic system dynamic colour)** | Register; visual system; §4 |
| V-2 Black theme | Open | **Decided: AMOLED option (D-V2)** | Register; visual system; §4 |
| P-1 / D-P2 speed steps | Open | **Decided: seven steps 0.50 to 2.00** | Register; UI architecture §5.3; §5 |
| D-H1 play-count rule | Open (proposal) | **Decided: 30 s or 50 %** | Register; V1_SCOPE_DECISIONS D-H1; §6 |
| G-F deleted files | Open | **Decided: automatic removal after successful scan only** | Register; roadmap; §7 |
| D-M1 minSdk | Approved target, not applied | **Decided: API 26 (applied later, not in Stage D)** | Register; roadmap; §8 |
| D-N2 conflict (A vs B) | Recorded conflict | **Resolved: Option B, five destinations** | `V1_SCOPE_DECISIONS.md` D-N2 row |

## 13. C.1 status and gate boundary (OWNER-APPROVED Option B, Stage D.2)

**C.1 remains NOT APPROVED.** Nothing in Stage D.2 approves it, and no owner approval of C.1 is implied.

**Q-13 (C.1 gate scope): OWNER-APPROVED, Option B.** C.1 gates playback-touching work only. Independent UI and design work may proceed. This is the authoritative boundary. The earlier wording "all feature implementation" (OD-8 as first recorded, roadmap G1) is superseded for scope only. C.1 approval itself is unchanged.

**Allowed before C.1 approval**
- Visual design system and theme foundation (palette, typography, tokens, components).
- UI-only layout changes, including responsive portrait and landscape layouts that change no behaviour.
- Navigation presentation and independent screen composition.
- Accessibility, responsive layouts and visual polish.
- UI components that do not change playback or database behaviour.
- Theme preference persistence in its own preference store (separate from playback settings and from Room). Stage 1 uses this.
- Read-only queries used as UI data sources (for example Search and History display), provided they add no write path and no schema change.
- Build configuration and tests that touch no playback code (for example the minSdk 26 PR, excluding playback-module source).
- Documentation and device verification planning (roadmap M1).

**Blocked until C.1 approval**
- Playback engine and MediaSession changes, including notification and session code in `core/playback`.
- Queue, transport and playback state changes, including wiring of transport, queue or speed controls to the player.
- Playback speed and play-count logic.
- Scanner and database reconciliation, Room schema changes and migrations, and any new write path to the database.
- Changes to playback lifecycle, playback persistence (queue, playback settings, play history writes) or other stability-sensitive logic.

**Isolation rule.** When a task crosses the boundary, split it. The UI-only part is implemented first, using inert state and callbacks where the logic is not yet allowed. The gated logic goes into a separate change that waits for C.1 approval. Gated logic must never be merged to make UI work compile.

**Clarifications recorded with Q-13 (interpretations, not new approvals)**
- The minSdk 26 change is not playback-touching. Removing the dead `SDK_INT < O` guards in `core/playback` (`GlyphSmallIconProvider.kt`) is a playback-module source change, so it stays out of the minSdk PR and is gated.
- Identity Phase 1: strings, launcher label, UI text and the lyrics user agent are allowed. The notification icon resource and its naming in `core/playback` are gated.
- Q-10 (wording of "apply after C.1 closure" for D-M1) remains an owner wording confirmation. Under Option B the change is not C.1-gated.
- Q-9 (Phase 2 application-ID timing) remains open and is unaffected.

**Compliance of other items with this boundary is verified in `MACHA_STAGE_D1_AUDIT.md` §11 and the implementation contract §0.**

## 14. Unverifiable items at this stage
- Mi A2 behaviour of any change in this document: **not verified**. The device's Android version must be recorded (`adb shell getprop ro.build.version.sdk`) before any claim.
- API 26 runtime behaviour: **not verified**. No API 26 device evidence exists in the repository.
- Lint, unit and instrumentation tests for the new acceptance criteria: **specified, not run**.
- Library minSdk values for Media3, Room, Coil and Haze at the pinned versions: **not verified** against POM files in this stage.
