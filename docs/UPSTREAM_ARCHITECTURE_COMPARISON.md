# Architecture comparison: Macha, Vivi Music, Echo Music, Mochy Music

Status: research record (Stage C), 2026-12-08. Measured at the latest release tag for each upstream (V `f2637c362`, E `f6cc39415`, M `c7c617d51`) and at Macha `HEAD` `8fbb5c7`. Read with `UPSTREAM_REPOSITORY_HISTORY.md` (scope and limits) and `UPSTREAM_FEATURE_CATALOG.md` (features).

Counts are from `git ls-tree` and `grep` on the trees named above. "Not measured" means the figure was not checked in this stage.

## 1. Scale and build

| Measure | Macha (`8fbb5c7`) | Vivi (`f2637c362`) | Echo (`f6cc39415`) | Mochy (`c7c617d51`) |
|---|---|---|---|---|
| Gradle modules (`include`) | 11 (`:app`, `:core:common`, `:core:domain`, `:core:design-system`, `:core:data`, `:core:playback`, `:core:dsp-core`, `:core:audio-dsp`, `:core:lyrics-core`, `:core:lyrics`, `:core:recommendations`) | 10 | 22 | 15 (plus `includeBuild` google-drive-backup) |
| Main Kotlin files | 71 (6,240 lines) | 639 (`*.kt`, all trees) | 988 (`*.kt`, all trees) | 1,559 (`*.kt`, all trees) |
| Test-named files | 26 unit + 16 instrumented | 10 | 110 | 76 + 2 `androidTest` |
| Native code | None (0 USB or native references) | `vibrafp` (recognition) | `vibrafp`, `usbaudio/src/main/cpp`, `rust/echo_dsp`, `rust/echo_usbaudio` | `cpp/fx`, `cpp/third_party/{flac, jamesdsp_eel2}` |
| `compileSdk` | 35 | 37 | 37 | 37 |
| `targetSdk` | 35 | 37 | 36 | 37 |
| `minSdk` | **24** (approved target 26, OD-5) | 26 | 26 (`defaultConfig`) | 24 (root) and 26 (some modules) |
| Kotlin | 2.0.21 | 2.3.10 | 2.5.0 (as declared) | 2.3.10 |
| AGP | 8.7.3 | not measured | not measured | not measured |
| Compose | BOM 2024.12.01 | compose 1.11.4 (catalogue) | compose 1.10.2 | compose 1.10.2 |
| Material 3 | 1.3.1 (stable) | 1.5.0-alpha27 | 1.5.0-alpha18 | 1.5.0-alpha18 |
| Media3 | 1.4.1 | 1.7.1 | 1.7.1 | 1.7.1 |
| Room | 2.6.1 | 2.8.4 | 2.8.5 | 2.8.4 |
| Hilt | 2.51.1 | 2.60.1 | 2.60.1 | 2.60.1 |
| Coil | 3.0.4 | 3.3.0 | 3.3.0 | 3.3.0 |
| Haze (blur) | 1.1.1 | 2.1.0 | 1.0.2 | own GL kit (no Haze) |
| Dependency injection | Hilt | Hilt | Hilt | Hilt |
| Serialization | kotlinx.serialization 1.7.3 (declared) | not measured | not measured | `kotlinx.serialization` (used in modules, per source) |

Notes:
- Upstream "compile" versions are the values in their version catalogues at the tag. Macha's are the values in `gradle/libs.versions.toml`.
- Upstream Material 3 and Compose versions are alpha or newer than Macha's. This is not a reason to upgrade Macha (task constraint, `UPSTREAM_REUSE_AND_LICENCE_REPORT.md` §4.1).
- Macha's `minSdk` 24 and the approved target 26 differ. Vivi and Echo target 26. Mochy targets 24 at the root.

## 2. Playback architecture

| Aspect | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|
| Service class | `LunaPlaybackService` extends `MediaSessionService` (`core/playback`) | `MusicService` with `MediaLibrarySessionCallback` (`MediaLibraryService` in manifest) | `MediaLibrarySessionCallback` in `playback/` and `app/…/playback/`; media library session | `MediaSession`-based service with modules; `PackSandboxService` (earlier research) |
| Browse tree (Android Auto) | None | Yes (`MediaLibrarySessionCallback`) | Yes (`AutomotiveArtwork*`) | Yes (`MochyCarAppService`, car app) |
| Player | ExoPlayer via Media3 1.4.1 | ExoPlayer with `ResolvingDataSource` (video id to stream) | ExoPlayer; `UsbDacAudioSink` for bit-perfect | ExoPlayer plus native FX chain and FLAC decoding |
| Audio processing | `ParametricEqProcessor` in the renderer chain (`LunaRenderersFactory`) | `CustomEqualizerAudioProcessor`; crossfade (engine not traced) | `CustomEqualizerAudioProcessor`, `SpatialReverbAudioProcessor`, `StereoWidenerAudioProcessor`, `AutomixDuckAudioProcessor`, `SilenceDetectorAudioProcessor`, `UsbDacAudioSink`, `AutomixPlanner` | `AudioFxService`, `ReverbSettings`, EEL2 liveprog, native FX |
| Session to UI bridge | `PlaybackConnection` (`MediaController`, polling ticker, `StateFlow<PlaybackUiState>`) | Player connection and `PlayerConnection` (not traced) | `PlayerConnection` and `MusicFlow` player (not traced in detail) | Not traced in detail |
| Custom session commands | Speed, sleep timer | Not traced | Like, shuffle, repeat, radio (note 1.2.5 fix) | Not traced |
| Queue persistence | `QueuePersistence`, Room `playback_queue` (single slot) | Not traced | Not traced | Not traced |
| Play counting | `PlayCountRule` (transition-based), `PendingPlayCount` | Not traced | `SongPlayStatsRepository` (not traced in detail) | Not traced |
| Sleep timer | `SleepTimer` in service | `playback/SleepTimer.kt` | `playback/…/SleepTimer.kt` | `playback/SleepTimer.kt` |
| Audio focus | `handleAudioFocus = true` (`setAudioAttributes`) | Not traced | Not traced | Not traced |
| Error handling | No `onPlayerError` listener (I-7) | Not traced | Fallback on 403 and lossless addon (notes 1.4, 1.4.8) | Not traced |

## 3. Data layer

| Aspect | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|
| Database | Room `MusicDatabase`, version 1, `exportSchema = true`, schemas in `core/data/schemas` | Room (version not traced) | Room (version not traced) | Room (version not traced) |
| Entities | songs, albums, artists, playlists, playlist_songs, play_history, playback_queue, lyrics, eq_profiles | Many (`db/entities/`, e.g. `LyricsEntity`, `PlaylistEntity`, `RecognitionHistory`, `SearchHistory`, `HistorySource`) | Many (not counted) | Many (not counted) |
| Migrations | None yet (version 1) | Not counted (0 `Migration(` literal hits; Room auto-migrations may exist) | Not counted | Not counted |
| Settings | DataStore (`PlaybackSettingsStore`, `DspSettingsStore`) | Preferences (`PreferenceKeys.kt`) | Preferences (`PreferenceKeys.kt`) | Not traced |
| Scanning | `MediaStoreScanner` (MediaStore query, upsert, keeps user state) | Local files (notes) | `LocalSongScanSheet` | `local` import module |
| Backup | `allowBackup=false`, none | Backup (note 3.0.8) | Backup and restore (note 1.2.1) | Cloud backup (Drive module) |

## 4. Online layer

| Aspect | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|
| Online source abstraction | `MusicSource` interface in `core/domain`, **no implementation** | Per-service modules: `innertube`, `jiosaavn`, `spotify`, `lastfm`, `kizzy`, `shazamkit`, `lyricsProvider`, `artistvideo`, `Motionartwork` | Per-service modules: `innertube`, `lrclib`, `kugou`, `paxsenixlyrics`, `betterlyrics`, `unison`, `simpmusic`, `youlyplus`, `shazamkit`, `artistvideo`, `canvas`, `echomusiccanvas`, `applecanvas`, `cloud/` (Jellyfin, Navidrome) | Pack-based modules under `modules/`: `api`, `pack`, `bridge`, `applemusic`, `applemusic-pack`, `spotify`, `spotify-pack`, `navidrome`, `navidrome-pack`, `monochrome`, `jiosaavn`; signed catalogue `essentials.json.sig` |
| Lyrics | `LyricsRepository` (cache, then providers), one provider (LRCLIB) | Several providers (BetterLyrics, Musixmatch, Paxsenix, Unison, Bini) | Seven providers (see above) | Multiple providers (Musixmatch module, scraping per notes) |
| Remote code | None | None found | None found (extension sources are in-app) | Signed code modules and script modules with a security warning (note 8.5.1; commit `d3e4e2f1`) |

Interpretation: Macha's `MusicSource` seam is the right place for Stage B adapters (Navidrome, Jellyfin). The upstream module model is not adopted (remote packs excluded; `MASTER_ROADMAP` §4).

## 5. UI architecture

| Aspect | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|
| Navigation | Bottom `NavigationBar` (3 destinations) in `LunaApp.kt`; no `NavHost`; `when (tab)` | Not traced in detail (NavigationRail, floating navbar options) | `FloatingTabBar`, collapsing bottom bar (note 1.4.9) | Floating sheets, floating navigation (note 8.4.1) |
| Now Playing | Full-screen overlay (D-N1), `NowPlayingScreen.kt` (591 lines) | Player (Apple-style, Motion artwork, many variants) | Player with Music Flow and Song DNA sheet (notes 1.4.4, 1.4.7) | Player with customisation, Stream Info, Signal Path |
| Design system | `core/design-system`: `LunaTheme`, `LunaComponents`, `LunaMiniPlayer`, glass tiers | Material 3 Expressive app-level design | "Liquid Glass" system, `GlassEffect`, `backdrop/` (Apache-2.0 header) | Own GL kit, AGSL shaders, module blur |
| Glass or blur | `GlassTierPolicy`: BLUR on API 31+, TONAL below (Haze 1.1.1 optional) | Blur engine (`ArtworkBlurEngine`) | `RenderEffect` glass, API gate at 31 | AGSL shader; blur not available on Android 8–11 and an AGSL issue on Android 12–13 lyrics (note 7.0.0) |
| Adaptive layout | `BoxWithConstraints` at 600 dp; landscape defects (D2) | NavigationRail for tablets (note 4.0.0), tablet UI (5.0.3) | Tablet work claimed (note 1.2.5, not verified) | Foldable and tablet layouts (commit `4579f702`) |
| Motion | `LunaMotion` tokens defined, unused (I-3) | Animations (notes 4.0.1) | Haptic tick, animated lyrics | Animation modifier (note 8.3.0) |
| Tests | 26 unit, 16 instrumented, CI runs device tests on API 29, 30, 34 | 10 test-named files; CI runs unit tests, lint, detekt, ktlint; no device tests | 110 test-named files; CI runs unit tests; no device tests | 76 test-named files; CI runs unit tests; 2 `androidTest` not in CI |

## 6. Quality and CI

| Aspect | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|
| CI workflows | `android.yml`, `playback-repeat.yml` | `build.yml`, `build_pr.yml`, `beta_release.yml`, `nightly.yml`, `release.yml`, `stale.yml` | `android-build.yml`, `contributors.yml`, `issue-responder.yml`, `labeler.yml`, `stale-issues.yml` | `build.yml`, `build_pr.yml`, `pages.yml`, `release.yml`, `stale.yml` |
| Static analysis | Lint (baseline 93 issues, CI run 49559690744) | Lint, detekt, ktlint | Not in workflows | Not in workflows |
| Device tests in CI | Yes (API 29, 30, 34) | No | No | No |
| Crash reporting | None (COMPLIANCE §8) | Crash log collector (note 4.0.8) | `CrashHandler` (note 1.4.10) | Not traced |
| Analytics | None | Not traced | Not traced | Not traced |

## 7. What Macha should take from the architecture (no copying)

1. **Keep the Macha seams.** `PlaybackConnection`, `LibraryRepository`, `DspController`, `LyricsRepository`, `MusicSource` are the right seams. Echo's separation of a pure, unit-tested DSP core from a Media3 layer (its `dsp-core` vs `audio-dsp`) is the pattern Macha already follows. The idea is noted; the code is not copied.
2. **Do not adopt an upstream module or pack system.** Remote packs and signed remote modules are excluded (`MASTER_ROADMAP` §4, `COMPLIANCE`). Macha's `MusicSource` adapter is the compliant alternative.
3. **Keep Macha's navigation shape (Option B).** The upstreams use floating and collapsing navigation. Those are OD-7 locked and not adopted.
4. **Use Media3 1.4.1 for now.** The upstreams use 1.7.1. No dependency upgrade is proposed for the redesign. A Media3 upgrade is a separate evaluation, because it touches the playback service.
5. **Plan the Android Auto path.** Upstreams use `MediaLibraryService` with a browse tree. Macha uses `MediaSessionService`. Moving to a browse-capable service is a playback-service change and needs approval (PB-1).
6. **Build honest test coverage.** Upstream CI runs unit tests only, except Macha's device tests. Macha's device test suite is the stronger part of its evidence and should grow with each milestone.
7. **Keep native code out of V1.** Every native component in the upstreams (DSP, FLAC, USB, recognition) is excluded by COMPLIANCE §6.

## 8. Architecture risks surfaced by the comparison

| Risk | Where | Note |
|---|---|---|
| minSdk drift | Macha 24 vs approved 26 | D-M1 separate PR (`UPSTREAM_REPOSITORY_HISTORY.md` shows upstreams at 26) |
| Single-slot queue | `playback_queue` holds one row (`slot = 0`) | Sufficient for restore; a multi-queue or "Playing from" model needs design (no schema change in V1) |
| Playback error silence | No `onPlayerError` | I-7; observer-only fix needs approval (G-E) |
| In-memory EQ profile DAO | `EqProfileDao` unreferenced | Named profiles need wiring (no schema change) |
| Scanner never deletes | `MediaStoreScanner` | I-5; approval needed (G-F) |
| Theme config not persisted | `MainActivity` uses defaults | I-1 |
| No migrations yet | Room v1 | Any schema change needs a migration plan and owner approval |
| Upstream Material 3 alpha | Upstreams | Do not follow alpha for Macha |
