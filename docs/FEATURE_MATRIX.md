# Feature Matrix — Macha

Legend: ✅ implemented in reference · 🟡 partial / different approach · ➖ absent · ⛔ rejected

Decision codes (per the product decision framework):
**BEST** = adopt strongest impl · **COMBINE** = merge ideas · **IMPROVE** = build better ·
**OPTIONAL** = configurable · **DEFER** = later phase · **REJECT** = avoid.

| # | Category | VIVI (A) | Echo (B) | Mochy (C) | Macha decision | Notes |
|---|----------|----------|----------|-----------|----------------|-------|
| 1 | **Streaming catalog** | ✅ YT Music (innertube) | ✅ YT Music + Jellyfin/Navidrome | ✅ YT/Spotify/Apple/Navidrome/JioSaavn (packs) | COMBINE → pluggable `MusicSource` | Ship local-first; one optional stream provider behind interface |
| 2 | **Offline / downloads** | ✅ cache + download | ✅ offline downloads | ✅ downloads + storage mgmt | BEST (C) + IMPROVE | Download manager w/ progress, quality settings, storage mgmt |
| 3 | **Local library scan** | 🟡 | 🟡 | ✅ LocalImportService | BEST (C) + IMPROVE | MediaStore scan, metadata, import/export |
| 4 | **Home / discovery** | ✅ personalized | ✅ Music Flow + Wrapped | ✅ | COMBINE | Personalized home: recently played, recommended, moods/genres, search history |
| 5 | **Search** | ✅ + suggestions | ✅ | ✅ fast | IMPROVE | Query suggestions, history, filters, debounce |
| 6 | **Recommendations** | 🟡 | ✅ Echo Brain (on-device) | 🟡 | IMPROVE | On-device engine from local listen history (no cloud) |
| 7 | **Albums & artists** | ✅ | ✅ | ✅ | BEST | Standard entity browse + discography |
| 8 | **Playlists** | ✅ | ✅ | ✅ | IMPROVE | CRUD, reorder (reorderable), import/export, smart playlists |
| 9 | **Queue management** | ✅ | ✅ | ✅ | IMPROVE | Up-next, history, shuffle order, persistence |
| 10 | **Mini player** | ✅ | ✅ (incl. floating) | ✅ | IMPROVE | Persistent mini + optional floating + lock-screen |
| 11 | **Full-screen player** | ✅ | ✅ Liquid Glass | ✅ | IMPROVE (B design) | Macha Fluid player w/ shared-element transition |
| 12 | **Background playback** | ✅ | ✅ | ✅ | BEST (A) | `MediaLibraryService` + foreground notification |
| 13 | **Notification / lock-screen** | ✅ Media3 | ✅ Media3 | ✅ Media3 | BEST | `MediaSession` + `DefaultMediaNotificationProvider` |
| 14 | **Audio focus** | ✅ | ✅ | ✅ | BEST | `AudioManager` focus + duck/duck-pause handling |
| 15 | **Gapless playback** | 🟡 | 🟡 | 🟡 | OPTIONAL | Media3 `setAudioAttributes` + seamless mode when source allows |
| 16 | **Crossfade** | 🟡 | 🟡 (automix duck) | 🟡 (crossfade FX) | IMPROVE | Configurable crossfade via two ExoPlayer instances / `AudioSink` |
| 17 | **Playback speed** | ✅ | ✅ | ✅ | BEST | `PlaybackParameters` + pitch control |
| 18 | **Sleep timer** | ✅ | ✅ | ✅ | BEST | Timer + fade-out |
| 19 | **Equalizer (graphic)** | ✅ | ✅ | ✅ | BEST (B dsp-core) | Pure-core biquad EQ, unit-tested |
| 20 | **Parametric EQ** | ✅ | ✅ | ✅ | IMPROVE (B) | AutoEQ profile import, presets |
| 21 | **Bass boost** | 🟡 | 🟡 | 🟡 | IMPROVE | `LoudnessEnhancer` + low-shelf band |
| 22 | **Stereo widener** | ➖ | ✅ (`StereoWidenerAudioProcessor`) | 🟡 | BEST (B) | Adopt tested processor |
| 23 | **Reverb / spatial** | ➖ | ✅ (`SpatialReverbAudioProcessor`) | ✅ (native) | BEST (B, Kotlin) | Avoid native; use B's Kotlin reverb |
| 24 | **Audio FX chain** | 🟡 | ✅ `DspController` | ✅ `AudioFxChainProcessor` | BEST (B) | Observer-based DSP pipeline |
| 25 | **Audio quality selection** | 🟡 | 🟡 (ext as opt) | ✅ | IMPROVE | Per-source quality; honest bitrate reporting |
| 26 | **Synchronized lyrics** | ✅ (8+ providers) | ✅ | ✅ | COMBINE (A providers + B render) | Multi-provider w/ fallback + local LRC |
| 27 | **Word-by-word karaoke** | ✅ | ✅ | ✅ | IMPROVE | Per-word timestamps, highlight, manual offset |
| 28 | **Lyrics translation** | ✅ (AI: DeepL/Mistral/OpenRouter) | 🟡 | 🟡 | OPTIONAL | Behind user API key (config, never hardcoded) |
| 29 | **Manual lyrics sync** | 🟡 | ✅ | ✅ (auto offset) | IMPROVE | Tap-to-sync + auto-offset calibration |
| 30 | **Full-screen lyrics** | ✅ | ✅ | ✅ | IMPROVE | Immersive lyrics view |
| 31 | **Dynamic / animated artwork** | ✅ Motionartwork | ✅ canvas | ✅ | COMBINE | Blurred backdrop + optional animated canvas (config) |
| 32 | **Themes (dark/light)** | ✅ M3 | ✅ M3 + glass | ✅ M3 + blur | BEST | Material You + custom seed |
| 33 | **Dynamic accent (Material You)** | ✅ materialKolor | ✅ materialKolor | ✅ | BEST | Artwork palette → seed (materialKolor) |
| 34 | **Custom accents** | ✅ | ✅ | ✅ | IMPROVE | Hue picker, persist |
| 35 | **UI density / spacing** | 🟡 | 🟡 | ✅ | IMPROVE (C) | Density toggle |
| 36 | **Animations / motion** | ✅ | ✅ (glass) | ✅ | IMPROVE | Shared-element + physics; reduced-motion respect |
| 37 | **Accessibility** | 🟡 | ✅ TalkBack actions | 🟡 | IMPROVE (B) | Content descriptions, focus, reduced motion |
| 38 | **Listening history** | ✅ | ✅ | ✅ | BEST | Room-backed history |
| 39 | **Listening stats** | ✅ Wrapped | ✅ Wrapped | 🟡 | IMPROVE | On-device stats (vico charts) |
| 40 | **Music recognition** | ✅ ShazamKit | ✅ ShazamKit + QS tile | ✅ ShazamKit | OPTIONAL / DEFER | Behind external API config |
| 41 | **Cross-device sync / handoff** | ➖ | ✅ Echo Connect (mDNS) | 🟡 PhoneLink | DEFER | Document protocol; phase 9 |
| 42 | **Android Auto** | ➖ | ➖ | ✅ CarAppService | DEFER | Phase 9 investigation |
| 43 | **Podcasts** | ➖ | ✅ (Jellyfin/Navidrome) | ➖ | DEFER | Phase 9 |
| 44 | **Discord / social presence** | 🟡 | 🟡 | ✅ | OPTIONAL | Phase 9, user-opt-in |
| 45 | **Widgets / QS tiles** | 🟡 | ✅ widgets + QS | 🟡 | OPTIONAL | Phase 9 |
| 46 | **Database / persistence** | ✅ Room | ✅ Room (`:core` schemas) | ✅ Room | BEST | Room + DataStore prefs |
| 47 | **Dependency injection** | ✅ Hilt | ✅ Hilt | ✅ Hilt | BEST | Hilt + EntryPoints |
| 48 | **Automated testing** | 🟡 | ✅ DSP unit tests | 🟡 | IMPROVE (B) | Expand pure-core + JVM tests; instrumented later |
| 49 | **CI / build** | ✅ GitHub Actions | ✅ Actions | ✅ Actions | BEST | Reusable CI (lint, build, test) |
| 50 | **Privacy posture** | ✅ local DB, no trackers | ✅ | ✅ | BEST | No analytics; local-first |

### Adoption tally (raw)

- **BEST adopted as-is / primary model:** rows 12,13,14,18,19,20,22,23,24,38,46,47,49,50 + design 32,33.
- **COMBINE (merge multiple):** 1,4,26.
- **IMPROVE (build better):** 2,3,5,7,8,9,11,16,17,21,27,29,30,31,34,35,36,37,39.
- **OPTIONAL (configurable):** 15,25,28,44,45.
- **DEFER (later phase):** 40 (recognition), 41 (cross-device), 42 (Auto), 43 (podcasts).
- **REJECT:** none outright — every feature is either adopted, improved, or deferred with rationale.

> See [`TECHNICAL_RESEARCH.md`](./TECHNICAL_RESEARCH.md) for the engineering detail behind each row,
> and [`ARCHITECTURE.md`](./ARCHITECTURE.md) for how the decisions map to modules.
