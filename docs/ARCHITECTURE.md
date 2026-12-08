# Macha — Product Identity & Architecture

## Part A — Product Identity (Phase 3)

| Element | Decision |
|---------|----------|
| **Name** | **Macha** |
| **Tagline** | "Every sound, one soul." |
| **Category** | Offline-first, privacy-respecting Android music player with an optional, clearly-documented streaming boundary. |
| **Design language** | **Macha Fluid** — a Material-3 foundation expressed through a distinct spacing scale, translucent layered surfaces, artwork-driven dynamic color, glassmorphic player, and a bespoke motion spec. |
| **Wordmark / icon** | A continuous, looping soundwave that resolves into an "M" — a single, ownable mark (vector asset in `app/src/main/ic_launcher`). |
| **Navigation** | Persistent bottom navigation (Home · Search · Library) + an always-present **mini-player** that expands via a shared-element transition into a **full-screen player**. Settings reachable from the app bar. No drawer-with-everything. |
| **Differentiators** | (1) Unified, tested audio-DSP core. (2) Multi-provider synced lyrics with word-by-word karaoke. (3) On-device recommendations & stats — zero cloud profiling. (4) Honest audio-quality reporting (no fabricated lossless badges). (5) Pluggable `MusicSource` so the app is never locked to one catalog. |
| **Why not a clone** | Macha borrows *ideas and architecture patterns* from VIVI/Echo/Mochy but is an independent implementation with its own name, navigation, design tokens, and module graph. It does not reproduce any reference interface. |

---

## Part B — Technical Architecture (Phase 5)

### B.1 Module graph (Gradle)

```
:app                      // Android application, navigation, DI wiring, manifests
:core:design-system       // Compose theme tokens, Material-You seed, components
:core:domain             // Pure models + repository interfaces (no Android deps)
:core:data               // Room DB, DataStore, repository impls, MediaStore scan
:core:playback           // MediaLibraryService, ExoPlayer graph, queue, audio focus
:core:dsp-core           // PURE Kotlin: BiquadFilter, ParametricEQ, parsers (UNIT-TESTED)
:core:audio-dsp          // Media3 AudioProcessor impls + DspController (UNIT-TESTED)
:core:lyrics-core        // PURE Kotlin: LRC/word parser, karaoke model (UNIT-TESTED)
:core:lyrics             // LyricsRepository (provider aggregation + embedded + fallback)
:core:recommendations    // PURE Kotlin on-device recommender (UNIT-TESTED)
:core:common             // utils, coroutines, result types, extensions
```

Rationale: pure modules (`:*-core`, `:recommendations`, `:domain`) have **no Android dependency**
so they compile and test on the JVM in seconds — directly addressing Echo's best-in-class test
discipline. Android-dependent modules depend inward only.

### B.2 Layered flow

```
UI (Compose)  ──▶ ViewModels (Hilt) ──▶ UseCases ──▶ Repositories (interface in :domain)
                                                     │
                        ┌────────────────────────────┴───────────────────────────┐
                        ▼                            ▼                            ▼
                  :core:data (Room/         :core:playback (Media3)        :core:lyrics / :core:dsp
                   DataStore/MediaStore)     MediaLibraryService            (driven by settings)
```

### B.3 Playback subsystem

- `PlaybackService : MediaLibraryService` owns a single `ExoPlayer` instance built with a
  `DefaultRenderersFactory`, `DefaultMediaSourceFactory`, and a `DefaultAudioSink` whose
  `AudioProcessor` chain is supplied by `DspController`.
- A disk `SimpleCache` + `CacheDataSource` (`FLAG_IGNORE_CACHE_ON_ERROR`) backs offline/cached
  playback; an OkHttp `ResolvingDataSource` resolves item ids → URLs for optional sources.
- `PlayerController` (a Hilt-provided wrapper) exposes a **reactive** `PlayerState` (current media,
  position, isPlaying, repeat, shuffle, queue) to Compose via `StateFlow`.
- Audio focus via `AudioFocusRequest` with `AUDIOFOCUS_LOSS_TRANSIENT` → pause, and
  `AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK` → duck (integrates with Echo's automix-duck idea).
- Foreground `mediaPlayback` service + `MediaSession` + `DefaultMediaNotificationProvider` for
  lock-screen / notification / headset controls.

### B.4 DSP pipeline (`DspController`)

```
DataStore(DspSettings) ──observe──▶ DspController ──sets──▶ DefaultAudioSink.setAudioProcessors(
     [EqualizerProcessor, BassBoostProcessor, StereoWidenerProcessor, ReverbProcessor, AutomixDuckProcessor]
)
```
All processors are Media3 `AudioProcessor`s. `ParametricEQ` profiles parsed by `dsp-core`. Changes
are applied with **zipper-noise-free in-place gain updates** where possible.

### B.5 Lyrics pipeline

```
LyricsRepository.getLyrics(song) ──▶ [providers in priority order] ──▶ embedded LRC ──▶ none
        │
        ▼ parsed by :lyrics-core  ──▶ LyricTrack(lines + optional word timings) ──▶ UI karaoke
```
Manual offset (tap-to-sync) and auto-offset calibration adjust the displayed timeline.

### B.6 Theming (Material You)

- Android 12+ uses system dynamic color; older devices and fallback use `materialKolor` to derive
  a palette from a fixed seed. In the player, the **album art palette** (AndroidX `Palette`) seeds a
  scoped dynamic theme so the whole surface morphs to the artwork — VIVI's idea, applied within the
  Macha Fluid token system.

### B.7 Persistence

- **Room** for library: songs, albums, artists, playlists (+ entries), queue, history, lyrics cache,
  EQ profiles, settings mirrors.
- **DataStore (Preferences)** for lightweight settings (theme, DSP toggles, playback prefs).
- **MediaStore** for local-library discovery (scoped storage compliant).

### B.8 Extensibility — `MusicSource`

```kotlin
interface MusicSource {
    val id: String
    suspend fun search(query: String): List<SearchResult>
    suspend fun resolve(item: MediaId): StreamUrl          // no credentials bundled
    suspend fun getAlbum(id: String): Album
    suspend fun getArtist(id: String): Artist
    suspend fun getPlaylist(id: String): Playlist
}
```
v1 ships `LocalMusicSource` (MediaStore) by default. One optional streaming source can be enabled
via a config flag and **only** using supported, permitted APIs (documented; no auth bypass).

---

## Part C — Decisions Log (Phase 2 framework applied)

| Decision | Rationale |
|----------|-----------|
| **BEST Echo's DSP-core separation + tests** | Highest reliability & maintainability; enables fast JVM tests. |
| **COMBINE VIVI streaming + Echo rendering for lyrics** | Coverage + UX without reinventing either. |
| **IMPROVE crossfade as a setting** | User control; implemented at the sink, not via fragile native FX. |
| **DEFER native audio (FLAC/EEL2)** | Auditability, build reproducibility, license cleanliness. Media3 decodes FLAC natively. |
| **DEFER cross-device (Echo Connect), Android Auto, podcasts** | Out of v1 scope; documented as phase 9 investigations with no fake buttons. |
| **OPTIONAL AI translation** | Requires a user API key; never hardcoded; off by default. |
| **GPL-3.0-or-later license** | Consistent with the GPL-3.0 reference ecosystem; copyleft, privacy-aligned. |
