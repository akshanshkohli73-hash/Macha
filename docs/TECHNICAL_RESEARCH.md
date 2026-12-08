# Technical Research — Macha

Deep-dive engineering notes gathered by inspecting the source of VIVI, Echo, and Mochy. Each
section states **what was found**, **how it works**, **quality**, and **Macha's adopted approach**.

---

## 1. Playback Engine

### Findings
- **All three** use AndroidX **Media3** (`media3-exoplayer`, `media3-session`,
  `media3-datasource-okhttp`). The playback surface is a `MediaLibraryService` subclass
  (`MusicService`) exposing a `MediaSession`; UI binds via `MediaController` / `MediaBrowser`.
- **VIVI** builds `ExoPlayer` with a custom `DefaultRenderersFactory`, a disk `SimpleCache`
  wrapped in `CacheDataSource` (`FLAG_IGNORE_CACHE_ON_ERROR`), an OkHttp `ResolvingDataSource`
  that resolves a video/song id → stream URL, `AudioFocusRequest` handling, `LoudnessEnhancer`,
  `SilenceSkippingAudioProcessor`, `SonicAudioProcessor` (speed/pitch), `AnalyticsListener` +
  `PlaybackStatsListener`, and `AudioDeviceCallback` for output-device changes.
- **Echo** adds `AutomixDuckAudioProcessor` for smooth transitions and a clean separation between
  the service (transport) and the DSP controller (effects).
- **Mochy** routes through an `AudioFxChainProcessor` and uses AIDL to a separate FX process.

### Quality
- VIVI's service is the most *feature-complete* transport. Echo's is the most *maintainable*.
- Mochy's AIDL split is powerful but adds complexity/bind lifecycle risk.

### Macha approach — **BEST (VIVI) + IMPROVE**
Adopt the `MediaLibraryService` + `ExoPlayer` + `SimpleCache` + `OkHttp`/`ResolvingDataSource`
pattern. Keep the service **transport-only** (no DSP logic inline — that lives in `:audio-dsp`).
Wire audio focus, loudness enhancer, speed/pitch, silence skip, and analytics listeners.
Crossfade is implemented at the sink level in phase 6 (see §5).

---

## 2. DSP / Equalizer / Audio Laboratory

### Findings
- **Echo's `dsp-core` (pure Kotlin, unit-tested)** is the standout:
  - `BiquadFilter` — direct-form-1 biquad (peaking/low-shelf/high-shelf/low-pass/high-pass).
  - `ParametricEQ` model + `ParametricEQParser` (parses AutoEQ-style text profiles).
  - `FilterType`, `SavedEQProfile` value objects.
  - **Tests:** `BiquadFilterTest`, `ParametricEQParserTest` (real JUnit).
- **Echo's `audio-dsp`** implements Media3 `AudioProcessor`s: `CustomEqualizerAudioProcessor`
  (applies `ParametricEQ` via `BiquadFilter`s, with **zipper-noise-free in-place gain updates**),
  `SpatialReverbAudioProcessor`, `StereoWidenerAudioProcessor`, `AutomixDuckAudioProcessor`, and a
  `DspController`/`DspControllerImpl` that observes settings and swaps processors on the active sink.
  Tests: `CustomEqualizerAudioProcessorTest`, `StereoWidenerAudioProcessorTest`, `DspControllerTest`.
- **VIVI** has a functionally similar `CustomEqualizerAudioProcessor` but it lives inline in `:app`
  and is **not** isolated/tested. `ParametricEQ`/`ParametricEQBand` data classes mirror Echo's.
- **Mochy** implements the chain in native C++ (`cpp/fx`, JamesDSP EEL2) — highest fidelity but
  heaviest maintenance and license/audit burden.

### Quality
- Echo wins on **testability, clarity, and Kotlin-only portability**. Native (Mochy) wins on
  fidelity but loses on auditability and build cost.

### Macha approach — **BEST (Echo) + IMPROVE**
Port Echo's `dsp-core` design (pure, tested) and `audio-dsp` Media3 integration, then extend:
- AutoEQ profile import (parser already supports it).
- Presets repository (`EQProfileRepository`).
- Add bass boost (low-shelf + `LoudnessEnhancer`), stereo widener, and a Kotlin spatial reverb.
- All effects are **Media3 `AudioProcessor`s** chained on the `DefaultAudioSink`, toggled by a
  single `DspController` driven by DataStore settings. **No native code in v1.**

---

## 3. Lyrics Ecosystem

### Findings
- **VIVI** has 8+ providers (`BetterLyricsProvider`, `BiniLyricsProvider`, `GeniusLyricsProvider`,
  `KuGouLyricsProvider`, `LrcLibLyricsProvider`, `LrcCxLyricsProvider`, `LrcRedLyricsProvider`,
  `BetterLyricsPortatoLyricsProvider`) with a `LyricsHelperEntryPoint` aggregator and graceful
  fallback. Translation via DeepL/Mistral/OpenRouter (API-key based).
- **Echo** focuses on *rendering*: `Lyrics.kt`, `LyricsV2.kt`, `MetroLyrics.kt`,
  `EchoMusicLyrics.kt` with smooth karaoke advance, 50 ms sampling, per-song offset, reduced-motion.
- **Mochy** adds `EmbeddedLyrics` (from file tags), `FloatingLyrics`/`PillLyrics` (overlay), and
  automatic offset calibration.

### Quality
- VIVI = best *coverage*; Echo = best *rendering*; Mochy = best *integration* (embedded + floating).

### Macha approach — **COMBINE**
- A pure `:lyrics-core` module: **LRC parser** (handles `[mm:ss.xx]` and enhanced
  `[mm:ss.xx] <word times>` word-level tags), timing model, and a **karaoke highlighter** (pure,
  unit-tested).
- A `LyricsRepository` that tries providers in order (configurable) and falls back to embedded
  local LRC. Translation is **optional**, behind a user-supplied API key (never hardcoded).
- Word-by-word highlight + manual offset (tap-to-sync) + auto-offset heuristic.

---

## 4. Discovery, Search & Recommendations

### Findings
- **VIVI** personalized home, search suggestions, search history; YT Music "radio"/mood chips.
- **Echo** "Music Flow" vertical swipe discovery + "Echo Brain" on-device momentum analysis that
  injects tracks into the queue + Jellyfin/Navidrome browse.
- **Mochy** fast search, library categories, profile-driven discovery.

### Quality
- Echo's *on-device* recommendation approach is the privacy-respecting model to copy.

### Macha approach — **IMPROVE**
- Personalized home: Recently Played, Frequent, Recommended (computed on-device from Room history),
  Moods/Genres, Search History. No cloud profiling. Recommendation engine is a pure, testable
  module (`recommendations`) using play-count + recency weighting.

---

## 5. Crossfade, Gapless & Audio Sink

### Findings
- Crossfade exists in Mochy (FX) and Echo (automix duck). Gapless is "best effort" via Media3
  seamless mode when the source exposes continuous samples.
- Native (Mochy) crossfade had known bugs with reverb (per their roadmap).

### Macha approach — **IMPROVE / OPTIONAL**
- Crossfade implemented with **two `ExoPlayer` instances** + a crossfade `AudioProcessor` on the
  sink, or Media3's experimental gapless/crossfade when stable. Exposed as a setting (off / 1–12 s).
- Gapless enabled when the source format supports it; otherwise nearest-neighbor. Honest about
  limitations.

---

## 6. Source Modularity (interoperability)

### Findings
- **Mochy** has the most advanced model: `modules/*` + signed `.mochypck` service packs + a
  `PackSandboxService` + `ServiceIntegrationBackend`/`ServiceLinkResolver`. Sources are pluggable
  behind a sandboxed API with a signed `essentials.json` catalog.
- **VIVI/Echo** bake sources into modules (`innertube`, `jiosaavn`, `spotify`, Jellyfin/Navidrome).

### Quality
- Mochy's sandboxing is robust but heavy (signing, pack runtime). For v1 the *concept* matters most:
  a clean `MusicSource` provider interface.

### Macha approach — **COMBINE (concept)**
- Define `MusicSource` (search, getStreamUrl, getAlbum, getArtist, getPlaylist). Ship **local
  MediaStore source** by default. Provide **one** optional stream source behind the interface,
  enabled via a config flag, with **no bundled credentials and no access-control bypass**. Document
  how to add more sources without forking the core.

---

## 7. Design System

### Findings
- **Echo** = most distinctive: *Liquid Glass* (RenderEffect pipeline, 33% backdrop scaling, edge
  refraction, vibrancy) + translucent layered surfaces (`surfaceVariant.copy(alpha=0.3f)`) +
  large radii (24–28 dp) + custom floating tab bars + grouped iOS-style settings lists. Strong
  `DESIGN.md` that *forbids* arbitrary M3 defaults.
- **VIVI** = Material You color morphing to album art, animated canvas.
- **Mochy** = heavy blur customization, density, gesture, monochrome.

### Macha approach — **IMPROVE (own identity)**
- **"Macha Fluid"** design language: Material-3 foundation, but a *distinct* spacing scale, corner
  system (12/16/24 dp), translucent layered surfaces, artwork-driven dynamic palette, glassmorphic
  player/mini-player, and a bespoke motion spec. Full tokens in [`DESIGN_SYSTEM.md`](./DESIGN_SYSTEM.md).

---

## 8. Native Code & Licensing (critical)

### Findings
- Mochy bundles `libflac`, JamesDSP `EEL2`, `libusb`, protobuf, and prebuilt `jniLibs`. These
  carry permissive-but-varied licenses (BSD/LGPL/GPL) and supply-chain weight.
- VIVI/Echo bundle `cpp/vibrafp` (their own DSP) + prebuilt `jniLibs` (Echo).

### Macha approach — **DEFER native**
- v1 is **100% Kotlin + Compose + Media3** (Media3 already decodes FLAC/MP3/AAC via bundled
  codecs). Native DSP/EEL2 is a documented later enhancement. This keeps the build reproducible,
  auditable, and license-clean. See [`COMPLIANCE.md`](./COMPLIANCE.md).

---

## 9. Testing Posture

### Findings
- **Echo** is the only one with a real pure-core test suite (`dsp-core`, `audio-dsp` tests).
- VIVI/Mochy have CI (build/lint) but few isolated unit tests for the hard logic.

### Macha approach — **IMPROVE (Echo)**
- Every pure module (`dsp-core`, `lyrics-core`, `recommendations`, `queue`, `database` mappers)
  ships JUnit tests. Instrumented (Espresso/Macrobenchmark) tests are added in phase 10. CI runs
  lint + `testDebugUnitTest` + `assemble` on every PR.

---

## 10. Reliability & Lifecycle

### Findings
- Common pitfalls across all three: notification channel creation on Android 8+, foreground-service
  types (`mediaPlayback`), `MediaSession` token lifecycle, cache eviction, and battery optimization
  prompts.
- VIVI handles `AudioDeviceCallback` and connectivity changes; Mochy handles import archival.

### Macha approach
- Centralize lifecycle in the `MediaLibraryService`; cache via `SimpleCache` with a size cap and
  `CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR`; request `POST_NOTIFICATIONS` and ignore-battery
  prompts via a single, well-tested onboarding flow.
