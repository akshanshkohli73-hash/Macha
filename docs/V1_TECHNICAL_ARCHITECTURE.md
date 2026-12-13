# Macha V1 technical architecture

Status: **planning document. No code, Gradle or dependency change is made here.** Evidence labels follow `V1_PRODUCT_SPECIFICATION.md` §9. Source references are to the repository at `474b5e7` plus the discovery commit `efeb313`.

## 1. Module map (verified)

From `settings.gradle.kts`: `:app`, `:core:common`, `:core:domain`, `:core:design-system`, `:core:data`, `:core:playback`, `:core:dsp-core`, `:core:audio-dsp`, `:core:lyrics-core`, `:core:lyrics`, `:core:recommendations`.

| Module | Responsibility today | V1 change |
|---|---|---|
| `:app` | Activity, `LunaApp`, `LibraryScreen`, `LibraryViewModel`, permissions, manifest | New screens, navigation, view models |
| `:core:common` | Shared utilities including `LunaResult` and `LunaError` | None expected |
| `:core:domain` | `Song`, `Playlist`, `MusicSource` boundary, models in `MediaModels.kt` | Add `ListeningEvent` or similar only if needed; no source logic |
| `:core:design-system` | Theme, glass, `ArtworkPalette`, contrast, tokens | Minimal new components (§3.5) |
| `:core:data` | Room `MusicDatabase` (version 1, 9 entities), DAOs, mappers, `LibraryRepositoryImpl`, DI | Schema changes (§5), repository methods |
| `:core:playback` | `LunaPlaybackService` (Media3 `MediaSessionService`), `PlaybackConnection`, queue persistence, sleep timer, renderer factory | Expose shuffle, repeat and speed state; history threshold; pitch fix |
| `:core:dsp-core` | `ParametricEQ`, `BiquadFilter`, `EqPresets`, AutoEQ parser | None expected |
| `:core:audio-dsp` | `DspController`, `ParametricEqProcessor`, `EqComposer` | Persist state via a store (§6) |
| `:core:lyrics-core` | `LrcParser`, `LyricTrack`, `LyricLine` | None expected |
| `:core:lyrics` | `LyricsRepository`, `LrcLibProvider`, `LyricsModule` | Negative cache, remote-lookup setting, manual-lyric removal |
| `:core:recommendations` | `OnDeviceRecommender` | Not in V1 scope |

Module boundaries are already appropriate for V1. **No new module is required for the six approved features.** A new module (for example `:core:sources`) is proposed only for Stage B and only after approval (§7).

## 2. Data flow

```
UI (Compose)                 ViewModel                  Repository / Service              Storage
-----------                  ---------                  --------------------              -------
LibraryScreen  ----->  LibraryViewModel  ---->  LibraryRepository  ------------->  Room (songs, playlists,
Liked / History ---->  (per screen VM)   ---->  LibraryRepositoryImpl                 play_history, queue)
Playlist detail --->   PlaylistViewModel --->  (playlist methods)
Now Playing [gated] -> NowPlayingViewModel -> PlaybackConnection --(MediaController)--> LunaPlaybackService
Lyrics ----------->   LyricsViewModel   ---->  LyricsRepository  --(cache, LRCLIB opt-in)--> Room (lyrics)
Equalizer --------->  EqualizerViewModel ---->  DspController  -------> ParametricEqProcessor (renderer)
                                                    └─(persist)----------> Room (eq_profiles) / settings store
```

Rules:

1. UI never holds playback truth. It reads `PlaybackConnection.state` (`PlaybackUiState`) and sends commands.
2. Writes that change library state go through `LibraryRepository`, not directly through DAOs.
3. The playback service writes history and queue state through repositories and DAOs it owns; the UI does not write history.
4. Lyrics are read through `LyricsRepository` only.

## 3. Navigation

Current: none (single root composable). Options:

- **(a) Navigation Compose** (`androidx.navigation:navigation-compose`). Standard, testable, supports deep links later. It is **not in the current module or catalogue list** (verify in `gradle/libs.versions.toml` before any change). Adding it is a dependency change and needs approval (D-M1 family).
- **(b) Hoisted sealed state** in `LunaApp` with `AnimatedContent`. No new dependency. Adequate for ~8 destinations and a single back stack; back handling needs `BackHandler`.

Recommendation: **(b) for V1**, to avoid a dependency change during the minSdk and C.1 work. Revisit at Stage B if deep links are needed. Either option must keep the mini-player outside the destination content, as today.

## 4. Playback integration

### 4.1 Existing (verified in source)

- `LunaPlaybackService` builds an `ExoPlayer` with `LunaRenderersFactory(this, dsp.processor)`, which inserts the EQ processor into the `DefaultAudioSink` chain with float output disabled (`LunaRenderersFactory.kt`).
- The session callback exposes `SET_SLEEP_TIMER` as a custom command.
- `onMediaItemTransition` calls `library.incrementPlayCount` when `playWhenReady` is true and the reason is not `REPEAT` (`LunaPlaybackService.kt`). Restoring a queue does not count.
- Queue persistence saves state on transitions, play state changes, and every 10 seconds while playing (`QueuePersistence.kt`). The `QueueEntity` stores `repeat_mode`, `shuffle`, `position_ms`.
- `PlaybackConnection` exposes `setShuffle`, `setRepeat`, `setSpeed`, `addToQueue`, `playNext`, `removeFromQueue`, `moveInQueue`, `setSleepTimer` (`PlaybackConnection.kt` lines 81–130).

### 4.2 Required changes (V1)

| # | Change | Why | Evidence |
|---|---|---|---|
| P1 | Add `shuffle` and `repeat` to `PlaybackUiState`, derived from the controller's `shuffleModeEnabled` and `repeatMode` | UI must show state, not guess it | `PlaybackUiState` has `speed` and `sleepTimerRemainingMs` only |
| P2 | Set pitch explicitly in `setSpeed`: `PlaybackParameters(speed, 1f)` | Today speed also shifts pitch (`PlaybackParameters(s)`) | `PlaybackConnection.kt` line ~109 |
| P3 | Persist speed in the queue or a settings store, restore on launch | A4.5 | `QueueEntity` has no speed field |
| P4 | Move history writing behind a threshold: track played time per item, write one row when the threshold is met, with real `duration_ms` and `completed` | A3.2–A3.4 | Current `incrementPlayCount` writes `durationMs = 0`, `completed = false` on every transition |
| P5 | Keep the restore suppression covered by a test | A3.5 | Existing behaviour, untested in the list of unit tests |

P4 is the most sensitive change. It alters `play_count` semantics. Owner decision D-H1 comes first.

### 4.3 What is not changed

- Media3 version (1.4.1), the `MediaSessionService` structure, notification path and audio focus handling stay as they are. The playback-refactor exclusion in the spec applies.
- No crossfade, no gapless work, no ReplayGain in V1.

## 5. Persistence

### 5.1 Schema (verified)

Room `MusicDatabase`, `version = 1`, `exportSchema = false` (`MusicDatabase.kt` line 37). Entities: `SongEntity`, `AlbumEntity`, `ArtistEntity`, `PlaylistEntity`, `PlaylistSongEntity`, `PlayHistoryEntity`, `QueueEntity`, `LyricsEntity`, `EqProfileEntity`.

Key facts from source:

- `songs` has `liked`, `play_count`, `last_played_ms`.
- `playlists` has `is_smart` (no behaviour), `created_at`, `artwork_uri`.
- `playlist_songs` has a composite key with cascade foreign keys to playlists and songs, and a `position` column.
- `play_history` has `played_at_ms` index, `duration_ms`, `completed`, auto-increment `id`.
- `playback_queue` has a single slot (`slot = 0`).
- `lyrics` is keyed by `song_id`.
- `eq_profiles` exists with a DAO (`getAll`, `get`, `upsert`, `delete`), not used by `DspController`.

### 5.2 Schema work

| # | Change | Reason | Migration |
|---|---|---|---|
| S1 | **Turn on `exportSchema = true`** and commit the generated schema JSON | Without it, migrations cannot be tested (U-3 in `UNREQUESTED_FEATURE_DISCOVERIES.md`) | None; baseline export of version 1 |
| S2 | Add `deletePlaylist(id)` DAO method (cascade already handles memberships) | F2 delete | None (query only) |
| S3 | Add `renamePlaylist` and `setPlaylistDescription` (upsert works; add explicit update for clarity) | F2 rename | None |
| S4 | Add a "contiguous positions" repair step after reorder, or enforce via transaction | A2.5 | None |
| S5 | Add history columns usage (`duration_ms`, `completed`) and a new `position` or index if needed for "one row per play" | F3 | None if columns already exist (they do) |
| S6 | Duplicate prevention: `playlist_songs` already has a composite primary key on `(playlist_id, song_id)`. **No schema change needed.** The DAO insert uses `OnConflictStrategy.REPLACE`, so a repeated add would move the song to the new position. Change the add path to check membership first and report a no-op | A2.3 | None (code change in the repository and DAO, plus a test) |
| S7 | Store the active EQ state and speed | F4, F6 | Choose between a new table (`settings`) and existing `eq_profiles` (D-E1). Migration needed if a new table is added |
| S8 | Negative lyric cache: store "not found" with a timestamp | A5.5 | A `lyrics` column or table change; migration needed |

Migration policy: any schema change bumps the version, adds an explicit migration, and adds a Room migration test. Schema JSON is committed. This is a prerequisite for S6, S7 and S8 and is therefore sequenced first in `V1_IMPLEMENTATION_PLAN.md`.

### 5.3 Settings store

No settings store is confirmed in the current catalogue (not verified in this milestone). Options: a Jetpack DataStore (dependency change) or a small Room table (no dependency change). The recommendation is a Room table, to avoid a dependency change during V1 foundation work (D-E1).

## 6. DSP architecture

- `DspController` holds `State(baseEq, bassBoostDb, enabled)` in a `StateFlow`. Each update composes the effective EQ (`EqComposer.compose`) and submits it to `ParametricEqProcessor`. Disabled means flat.
- `ParametricEqProcessor` is a `BaseAudioProcessor`. It handles PCM 16 and float input paths, rebuilds filters on format change, and applies pending changes when safe (`applyPendingIfNeeded`).
- The processor sits in the renderer chain. Float output is disabled because Media3 1.4.1 would bypass the chain (documented in `LunaRenderersFactory.kt`). This is the reason the EQ affects all output and not only some formats.

V1 changes:

1. Persist `State` through a store (S7). On service start, restore the state before the first track.
2. Expose a UI-facing `EqualizerViewModel` over `DspController` (the controller already exposes `state`).
3. Add a profile store for named profiles (`eq_profiles`), with import from AutoEQ text via `ParametricEQParser`.
4. Device test: confirm the chain is active (measurable level change on a reference tone), on API 26 and API 34.

Not changed: filter maths, biquad implementation, presets (`EqPresets`).

Device compatibility limits to document: integer-PCM output path only (per the renderer note); behaviour on devices whose audio HAL resamples is not verified; no claim of bit-perfect output.

## 7. Online-source architecture (planning only; not part of the six features)

Full strategy: `ONLINE_SOURCE_STRATEGY.md`. Architecture constraints relevant to V1:

- **V1 has no online source.** The existing `MusicSource` interface in `:core:domain` is a boundary only. No implementation is needed for V1 to pass its acceptance criteria.
- **The playback service must not know about providers.** It plays a resolved `MediaItem` supplied by the library or a provider layer. This is the constraint that prevents tight coupling later.
- **Stage B (Navidrome, then Jellyfin)** adds a provider module, possibly `:core:sources`, with: a provider interface, a credential store (encrypted), and a resolver that returns a playable URL with an expiry. This needs approval before creation.
- **Credentials** are never in source, never in logs, and never in exports (COMPLIANCE §5.3–§5.4, §8).

## 8. Testing strategy

### 8.1 Existing test infrastructure (verified)

- JVM unit tests in 14 test files across `app` and `core` modules, including `PlaylistAssemblyTest`, `LrcParserTest`, `LrcLibProviderTest`, `EqComposerTest`, `ParametricEQParserTest`, `BiquadFilterTest`, `SleepTimerTest`, `OnDeviceRecommenderTest`, `ConvertersTest`.
- Instrumented device tests in `app/src/androidTest`: `PlaybackDeviceTest`, `MiniPlayerDeviceTest`, `MiniPlayerGestureFramesTest`, `GlassSurfaceScreenshotTest`, `NotificationPermissionTest`, `NavigationInsetDeviceTest`, `AppIdentityEvidenceTest`, `FocusGuard` (helper).
- CI: `android.yml` (build, unit, lint, device on API 29, 30, 34); `playback-repeat.yml` (repeat runs, D15 aggregator).

### 8.2 Gaps for V1

| Gap | Needed for | Approach |
|---|---|---|
| **No dedicated DAO or Room tests.** The unit list has none. Three device tests (`MiniPlayerDeviceTest`, `NavigationInsetDeviceTest`, `PlaybackDeviceTest`) mention DAOs or Room in some form, but they were not inspected in detail and are not DAO tests | F1, F2, F3 persistence, S2–S8 | Instrumented Room tests on device, or Robolectric if the catalogue has it (verify). Migration tests once `exportSchema` is on |
| No repository tests for history threshold | F3 | Unit tests with a fake clock and fake player events |
| No playback-state tests for shuffle, repeat, speed | F4, P1–P3 | Unit tests on `PlaybackUiState` mapping; device test for pitch (P2) |
| No lyrics UI tests | F5 | Compose UI tests with fixed `LyricTrack` fixtures |
| No EQ persistence tests | F6 | Unit tests on store round trip; device test for audible effect |
| No API 26 device in CI | X.3 | Add an API 26 device job after the minSdk change (or before, with an emulator image) |
| Repeat-test flake on API 34 | C.1 | Closed in Phase 0 (see plan) |

### 8.3 Acceptance mapping

Each acceptance criterion in `V1_PRODUCT_SPECIFICATION.md` §5 maps to at least one test. The mapping table is part of `V1_IMPLEMENTATION_PLAN.md` §5.

## 9. Dependency graph (technical)

```
C.1 closure (D2,D5,D6,D7,D8,D9,D10,D15, API 34 stable)
  └─> M0.2 minSdk 26 (separate PR; remove API 24–25 branches; add API 26 CI)
        └─> M1 foundation: S1 exportSchema, schema migration policy, DAO tests
              ├─> M2 likes and playlists data (S2, S3, S4, S6)
              │     └─> M3 likes/playlists UI (requires D-N2)
              ├─> M3a history threshold (P4, D-H1)
              │     └─> M3b history UI
              ├─> M4 playback state (P1, P2, P3), shuffle/repeat/speed UI
              │     └─> M5 Now Playing [gated: D-N1]
              │           ├─> lyrics tab (M6)
              │           └─> queue sheet
              ├─> M6 lyrics data (S8) → lyrics UI, remote setting (D-L1)
              └─> M7 EQ persistence (S7) → EQ UI and profiles
Stage B (after M0–M7 acceptance): Navidrome provider → Jellyfin provider
```

## 10. Upgrades

No upgrade is part of V1. Evaluations to schedule separately, each with evidence:

- Media3 1.4.1 → 1.7.1 (reference projects use 1.7.1). Value: unknown. Risk: playback regressions. Requires a playback regression run.
- Room 2.6.1 → 2.8.x. Value: minor. Risk: low; needs the migration tests first.
- Kotlin 2.0.21 → 2.3.x. Value: compiler. Risk: build changes. Separate.
- Haze 1.1.1 → 2.x. Value: visual. Risk: glass appearance changes; screenshot tests needed.

## 11. Decisions this document depends on

D-H1, D-H2, D-H3 (history); D-P1, D-P2 (speed); D-E1, D-E2 (EQ); D-L1, D-L2 (lyrics); D-N1, D-N2, D-N3 (UI); D-M1 (minSdk timing); D-C1 (compliance wording). See `V1_SCOPE_DECISIONS.md`.
