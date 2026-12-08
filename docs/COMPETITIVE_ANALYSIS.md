# Competitive Analysis — Macha (Unified Music Application)

> **Purpose.** This document records the in-depth comparative analysis of three open-source
> Android music applications that form the research baseline for **Macha**. It is the first
> deliverable of the build mission and precedes any product/implementation decision.
>
> **Methodology.** Each repository was cloned and inspected at the source level: build
> configurations (`build.gradle.kts`, version catalogs), module graphs (`settings.gradle.kts`),
> the playback engine (`*Service.kt`, Media3 wiring), the data layer (Room schemas/DAOs),
> the lyrics systems (`*LyricsProvider*`, LRC parsers), the DSP/EQ layer (`*AudioProcessor*`,
> `dsp-core`, native `cpp/`), the design system (Compose theme, glass/blur), and the
> discovery/recommendation code paths. Findings below are grounded in those files, not just READMEs.

---

## 1. Subject Applications

| # | Project | License | Language / UI | Module count | Notable native code |
|---|---------|---------|--------------|--------------|---------------------|
| A | **VIVI Music** (`vivizzz007/vivi-music`) | GPL-3.0 | Kotlin + Jetpack Compose (M3) | 10 (app, innertube, kizzy, lastfm, shazamkit, artistvideo, Motionartwork, jiosaavn, spotify, lyricsProvider) | `cpp/vibrafp` (vibration/FP DSP), protobuf |
| B | **Echo Music** (`EchoMusicApp/Echo-Music`) | GPL-3.0 | Kotlin + Jetpack Compose (custom) | 12+ (app, core, domain, audio-dsp, dsp-core, betterlyrics, canvas, applecanvas, echomusiccanvas, …) | `cpp/vibrafp`, prebuilt `jniLibs` |
| C | **Mochy Music** (`realidkroo/Mochy-Music`) | GPL-3.0 | Kotlin + Jetpack Compose (custom) | 12+ (app, providers/*, modules/* packs) | `cpp/flac`, `cpp/fx` (JamesDSP EEL2, reverb, plugins), `cpp/stage`, libusb, AIDL |

### 1.1 What each project is, technically

**VIVI Music** is a streaming-first client built on YouTube Music (via an `innertube`
extractor module), with additional sources (JioSaavn, Spotify import) and LastFM metadata. It
leans on `MediaLibraryService` + `ExoPlayer` with a disk `SimpleCache` and an OkHttp
`ResolvingDataSource` that swaps a video id for a playable stream URL. Its signature features are
a Material-You color engine, animated canvas artwork, and a large ecosystem of lyrics providers
(BetterLyrics, Bini, Genius, KuGou, LrcLib, LrcCx, LrcRed). It ships privacy-forward claims
(local DB, no trackers) and an in-app OTA updater model.

**Echo Music** is the most architecturally disciplined of the three. It cleanly separates a
**pure, unit-tested DSP core** (`dsp-core`: `BiquadFilter`, `ParametricEQ`, `ParametricEQParser`,
`FilterType`, `SavedEQProfile`) from a **Media3 integration layer** (`audio-dsp`:
`CustomEqualizerAudioProcessor`, `SpatialReverbAudioProcessor`, `StereoWidenerAudioProcessor`,
`AutomixDuckAudioProcessor`, `DspController`/`DspControllerImpl`, `EQProfileRepository`). It
introduces a distinctive *Liquid Glass* (RenderEffect-based glassmorphism) design language, a
vertical *Music Flow* discovery surface, *Echo Wrapped* stats, and **Echo Connect** — a local
Wi-Fi (mDNS) cross-device continuity/handoff protocol. It also supports self-hosted servers
(Jellyfin, Navidrome) and exposes Quick Settings tiles and home-screen widgets.

**Mochy Music** is the broadest in surface area and the heaviest in native code. It is a
lineage fork (Vivi → Metrolist) but has grown its own **module/pack plugin system**
(`modules/*` + `.mochypck` service packs, a signed `essentials.json` catalog, and a
`PackSandboxService`) that loads music sources (innertube/YT Music, Spotify, Apple Music,
Navidrome, JioSaavn, monochrome) behind a sandboxed API. It embeds a full native audio stack:
FLAC decoding, an FX chain with reverb and JamesDSP EEL2 scripting, and an Android Auto
`CarAppService`. It adds floating/embedded lyrics, local file import, automatic lyrics-offset
calibration, Discord presence, and a wide theming/blur customization surface.

---

## 2. Strengths & Weaknesses by Project

### VIVI Music
- **Strengths:** Mature streaming engine; broad lyrics-provider coverage with graceful fallback;
  strong privacy posture; polished animated artwork; large localization effort (Crowdin).
- **Weaknesses:** EQ/DSP is inline in the `:app` module (less reusable, untested in isolation);
  large monolith makes onboarding harder; OTA-update model adds maintenance surface; feature
  breadth can dilute focus.

### Echo Music
- **Strengths:** **Best** module boundaries and test discipline (DSP core has real unit tests);
  most distinctive, coherent design system (Liquid Glass, translucent layering); clean
  cross-device protocol design; good accessibility intent (TalkBack custom actions); server
  (Jellyfin/Navidrome) support.
- **Weaknesses:** 320 kbps / "lossless" are delivered as *separate, optional extensions* (the base
  build does not bundle them) — a nuance that must not be misrepresented; native DSP `jniLibs`
  are prebuilt binaries (supply-chain/auditability concern); complex RenderEffect glass has
  device/API fallbacks to maintain.

### Mochy Music
- **Strengths:** Widest source interoperability via the pack system; richest native audio
  capabilities (FLAC, reverb, EEL2); Android Auto; floating lyrics; strong customization; active
  community and roadmap discipline.
- **Weaknesses:** Very large codebase (1,344 Kotlin files) with significant C++ that raises
  build/maintenance cost; lineage forks carry inherited technical debt; broad scope risks
  "everything everywhere" UX; native dependencies (libusb, JamesDSP) need careful license review.

---

## 3. Feature-by-Feature Verdict (summary)

Full detail is in [`FEATURE_MATRIX.md`](./FEATURE_MATRIX.md). The headline adopt/improve decisions:

| Feature area | Adopt from | Improve / Combine |
|--------------|-----------|-------------------|
| Playback engine (Media3 service, cache, audio focus) | VIVI pattern + Echo robustness | Unified `MediaLibraryService` + `SimpleCache` + `AudioFocus` + `LoudnessEnhancer` |
| DSP / Equalizer | **Echo** (`dsp-core` + `audio-dsp`) | Adopt pure-core + tests; add AutoEQ import, reverb, stereo widen, bass boost |
| Lyrics (synced + word-by-word) | VIVI (provider breadth) + Echo (rendering) | Multiple providers + local LRC parser + karaoke word highlight + manual offset |
| Design system | **Echo** (Liquid Glass, translucent layering) | Macha "Fluid" system: distinct spacing, M-seed palette, own motion spec |
| Discovery / Home | VIVI + Echo (Music Flow) | Personalized home, recently played, recommendations from local history |
| Cross-device | **Echo** (Echo Connect) | DEFER to a later phase (Wi-Fi/mDNS) — document protocol |
| Source modularity | **Mochy** (pack system) | ADOPT the *concept* (pluggable `MusicSource` interface) but ship only local + one stream source behind a clean provider boundary |
| Native audio (FLAC/EEL2) | Mochy | DEFER native; use Media3's codecs first; document as a later enhancement |
| Android Auto | Mochy | DEFER to phase 9 (investigate `CarAppService`) |
| Recognition (ShazamKit) | VIVI/Mochy | OPTIONAL/DEFER — requires an external recognition API; build behind a config flag |

---

## 4. Risk & Compliance Notes (detail in [`COMPLIANCE.md`](./COMPLIANCE.md))

- **All three reference projects are GPL-3.0.** Macha is built as an **independent
  implementation** (no copied source), so it is not a derivative in the code sense; nonetheless we
  license Macha under **GPL-3.0-or-later** to stay consistent with the ecosystem and to honour the
  copyleft spirit. We do **not** relicense or strip notices.
- **No music source is bundled by default that requires credentials or bypasses access controls.**
  Macha ships an **offline-first local library** and a clearly-documented, optional streaming
  provider boundary. We never implement DRM bypass, login scraping, or subscription circumvention.
- **We never advertise lossless/Hi-Res unless a configured source genuinely provides it.** The
  app reports the *actual* stream bitrate/codec from Media3 `Format` metadata — no fabricated badges.
- **Native dependencies (libusb, JamesDSP, FLAC)** carry their own licenses and supply-chain
  weight; Macha defers them and documents their evaluation.

---

## 5. Conclusion

The "best of all three" is not a single app — it is a **synthesis**:

- Echo's *architecture discipline* (pure, tested DSP core; clean module seams).
- VIVI's *feature breadth done right* (multi-provider lyrics, privacy posture, polished artwork).
- Mochy's *interoperability ambition* (pluggable sources, Android Auto, floating lyrics) — adopted
  as concepts and scoped responsibly.

Macha takes Echo's layered architecture as the skeleton, VIVI's streaming/lyrics maturity as the
feature reference, and Mochy's pluggability as the extensibility target — then wraps them in a
distinct, premium **Macha Fluid** design identity.
