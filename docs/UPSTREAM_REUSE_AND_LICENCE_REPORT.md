# Upstream reuse and licence report (Vivi, Echo, Mochy, design references)

Status: research record (Stage C), 2026-12-08. **No upstream code is copied by this document, and none may be copied on the strength of it.** A reuse decision here is a decision about *what to consider next*, not permission to copy. Every reuse still needs the steps in §7.

Companion documents: `UPSTREAM_FEATURE_CATALOG.md`, `MACHA_FEATURE_PRIORITY_MATRIX.md`, `UI_SOURCE_LICENCE_AUDIT.md` (Stage A), `COMPLIANCE.md`, `ONLINE_SOURCE_STRATEGY.md`.

## 1. Licence facts (verified)

| Project | Root licence (verified at latest tag) | Licence notice in source | Verified third-party or vendored components |
|---|---|---|---|
| Vivi Music | GPL-3.0 (`LICENSE`, GPL v3 text) | Header in `jiosaavn/…/SaavnCrypto.kt`: "vivimusic Project (C) 2026. Licensed under GPL-3.0" | `app/src/main/cpp/vibrafp/` (README: "C++ implementation of Shazam's audio fingerprinting algorithm based on Vibra"); `jiosaavn/jiosaavn.md` adds **attribution and UI-credit conditions beyond GPL-3.0** (see §3.2) |
| Echo Music | GPL-3.0 (`LICENSE`, GPL v3 text) | `app/…/ui/component/backdrop/*.kt` header: "Copyright 2025 Kyant0, Apache License" citing `https://github.com/Kyant0/backdrop` (not found on GitHub) | `app/src/main/cpp/vibrafp/` (no own licence file found); `rust/echo_dsp`, `rust/echo_usbaudio` (no licence file found); `app/…/data/sources/extra/ExtraAudioSources.kt` header says it is "adapted from Mochy Music's JioSaavn and Monochrome modules" |
| Mochy Music | GPL-3.0 (`LICENSE`, GPL v3 text) | Not sampled in full | `app/src/main/cpp/third_party/flac/COPYING.Xiph` (Xiph/libFLAC licence text); `app/src/main/cpp/third_party/jamesdsp_eel2/LICENSE-libjamesdsp-GPL2` (**GPL version 2 text**); `app/src/main/cpp/third_party/libusb/COPYING` (licence text not read) |
| Macha (this repo) | GPL-3.0 text in `LICENSE`; `NOTICE.md` declares **GPL-3.0-or-later** | `NOTICE.md` lists Vivi, Echo, Mochy as references and Haze (Apache-2.0) as a dependency | Haze (runtime dependency, Apache-2.0 per `NOTICE.md`) |
| Material 3 / AndroidX Compose | Apache-2.0 (GitHub API: `androidx/androidx`, `material-components/material-components-android`) | — | Used by Macha through Gradle (already a dependency) |
| React Bits (`DavidHDev/react-bits`) | **MIT with a Commons Clause condition** (`LICENSE.md`, title "MIT + Commons Clause License Condition v1.0"). GitHub reports `NOASSERTION` | — | Web (React) components only |
| Uiverse (`uiverse-io/galaxy`) | MIT (the galaxy tool repository, GitHub API). Individual community elements carry their own licences | — | HTML/CSS elements from authors |

Verification notes:
- The Vivi, Echo and Mochy root `LICENSE` files were read at the latest tags and are GPL v3 text.
- The React Bits `LICENSE.md` was read directly from the GitHub API. Its title and the grant are quoted in §4.
- Individual Uiverse elements were not checked.

## 2. What the licences mean for Macha

1. **GPL-3.0 code can be used in a GPL-3.0-or-later app**, provided the copyright notices and licence headers are kept, the changed files are marked, and the source is provided. Macha's manifest (`docs/SOURCE_MANIFEST.md`) is the place to record each adapted file.
2. **Additional terms are a problem.** GPL-3.0 §7 allows only certain additional terms (for example, keeping reasonable author attributions). Vivi's JioSaavn note adds a rule to label the UI "JioSaavn (via vivimusic)". Whether that is an allowed §7 term is a legal question. It is not decided here.
3. **GPL-2.0-only code cannot simply be combined with GPL-3.0 code.** The JamesDSP EEL2 component in Mochy ships a GPL-2 licence file. Whether it is "GPL-2.0-only" or "GPL-2.0-or-later" is not verified here. Any use of it needs a legal check. It is a further reason not to reuse that component.
4. **The Commons Clause is incompatible with GPL freedoms.** It restricts commercial use, so MIT-with-Commons-Clause code cannot be incorporated into a GPL-3.0-or-later application in the same way as plain MIT code. React Bits code is therefore not reusable.
5. **An unverified licence is treated as no licence.** This applies to the Echo backdrop component (the upstream URL in its header does not resolve) and to bundled native libraries whose licence text was not read.

## 3. Compliance and provenance: what each upstream feature may and may not bring

### 3.1 Classes (from `ONLINE_SOURCE_STRATEGY.md` §2)

- **A** official API, playback permitted; **B** user-owned server (documented API); **C** official API, metadata or user data only; **D** licensed service with a documented third-party route (only under written agreement); **E** undocumented, restricted or circumventing access (not permitted).

### 3.2 Specific upstream routes checked

| Route | Evidence (latest tag) | Class | Decision for Macha |
|---|---|---|---|
| JioSaavn media access | V `jiosaavn/` (`SaavnCrypto.kt` decrypts media URLs with a fixed-key cipher); E `ExtraAudioSources.kt` (constant key for the media URL path; value not reproduced here); M `modules/jiosaavn/` calls `jiosaavn.com/api.php` and CDN hosts. JioSaavn's API policy (fetched 2026-12-08) says the API is private, restricts access to JioSaavn and licensed affiliates, and calls access without JioSaavn-issued credentials "Unauthorised Use" and "circumvention of technological protection measures" | **E** | **Reject.** Remains an objective (OD-4). Also the policy prohibits mixing JioSaavn audio with other audio (cl. E.4), analysing the content (E.9) and integrating its streams with other services (E.2) |
| YouTube / InnerTube playback | V `innertube/`, `InnerTubeXPlayer.kt`, `YTPlayerUtils.kt`; anti-bot PoToken or BotGuard code in V (11 files), E (15), M (4) | **E** | **Reject** until an express or contractual route exists (OD-3, OD-9, G7) |
| Spotify cookie routes | `sp_dc` referenced in V (2 files), E (4), M (4); E uses `accounts.spotify.com/login` | **E** | **Reject.** D-C1 forbids WebView login and cookie capture |
| Discord gateway with user token | V `kizzy/…/DiscordWebSocket.kt`: the token is sent in the IDENTIFY payload | **E** (undocumented user-token use) | **Reject** |
| Shazam-format fingerprinting | V and E `app/src/main/cpp/vibrafp/` (V README: "C++ implementation of Shazam's audio fingerprinting algorithm"; E `signature.cpp` writes `audio/vnd.shazam.sig`) | **E** (reproduces a third-party algorithm) | **Reject** |
| Canvas or motion artwork from streaming services | V note 5.0.9 (Apple Music and Tidal canvas), E `applecanvas/`, `echomusiccanvas/`, M note 10.0.0 | **E** | **Reject** for streamed sources |
| Lossless provider host (Monochrome) | E `ExtraAudioSources.kt`, host `tracks.monochrome.st`; M `modules/monochrome/` | **E** (unofficial host) | **Reject** |
| Self-hosted Navidrome, Subsonic, Jellyfin | E `cloud/`, M `modules/navidrome*`, documented APIs | **B** | **Permitted.** Stage B. Use token-and-salt or API key, never plain password |
| Last.fm | Documented API with an API key and an official auth flow | **C-like** (documented) | Permitted in principle. Needs a project API key and a privacy review. Terms not re-verified in this stage |
| ListenBrainz | Documented open API | **C-like** | Permitted in principle. Terms not re-verified in this stage |
| YouTube Data API (metadata, own playlists via OAuth) | Official API; upstreams do not use it for playback | **C** | Metadata only. Does not satisfy the playback objective (OD-9). Owner decision (OD-6) |
| Spotify official Web API with user OAuth | Not used by any upstream route checked | Not evaluated | **Research item.** Not decided here |
| Apple ShazamKit SDK | Official SDK (not used by the three upstreams' fingerprint code); Vivi and Mochy have ShazamKit modules | Not evaluated | **Research item.** Its own terms apply |

### 3.3 Policies that restrict features beyond access

- **JioSaavn clauses E.2, E.4, E.9** affect crossfade, AutoMix, Crossmix and any analysis of JioSaavn audio, even if the access route were permitted. Any future per-source gating of transitions must exclude JioSaavn audio.
- **COMPLIANCE §5.2 (as amended, D-C1)** allows OAuth 2.0 with PKCE in an external browser or user-issued credentials only, with no WebView login and no cookie capture.
- **COMPLIANCE §6** excludes native C/C++ from V1. This excludes the upstream DSP, FLAC, USB, libusb and vibrafp code.
- **COMPLIANCE §8** excludes analytics and crash reporting from V1. This excludes the upstream crash collectors and telemetry.

## 4. Design references

### 4.1 Material 3 (m3.material.io/components)

- Fetched 2026-12-08. The components index lists buttons, icon buttons, segmented buttons, cards, chips, dialogs, lists, menus, navigation bar, navigation rail, navigation drawer, bottom sheets, sliders, switches, tabs and text fields, with guidance pages.
- Licence of the **guidance** is not stated on the pages read in this stage. Its use as a *reference* for behaviour and layout is normal practice. **Code** from Material is the Compose Material 3 library (Apache-2.0, §1), which Macha already uses.
- Macha uses Material 3 1.3.1 (stable). The upstreams use 1.5.0 alpha releases. The task constraint forbids upgrading dependencies to match the references. Decision: **Adopt the stable component set and its guidance; do not adopt alpha APIs.**
- Performance on API 29: Material components are the native path, so no extra cost is expected. Not measured.

### 4.2 React Bits (reactbits.dev)

- Fetched 2026-12-08. The site lists 237 React components (animated backgrounds, text animations, galleries, menus), with Pro upsell links, and a note that components are installed by a registry command into a React project.
- Licence: `DavidHDev/react-bits` root `LICENSE.md` reads "MIT + Commons Clause License Condition v1.0" with a grant "as part of an application, website, or product". The Commons Clause restricts selling software whose value derives from the software. GitHub's licence detection reports `NOASSERTION`.
- Platform: React and web (CSS, JS). Not portable to Compose without a rewrite.
- Decision: **Reject code reuse.** **Use as inspiration for motion ideas only**, and rebuild in Compose from first principles, with no copied code, values or structure beyond general motion concepts. Attribution is not required when nothing is copied, but the design notes must not present a React Bits effect as Macha's copied work.
- Performance on API 29: web effects (WebGL, large canvases) would be costly on a Mi A2. Any motion idea must be checked on device with the reduce-motion rules in the visual system.

### 4.3 Uiverse (uiverse.io)

- Fetched 2026-12-08. The site advertises "7,484" community elements and "free for personal and commercial use", with "Get code" links to HTML/CSS/Tailwind/React/Figma exports per element.
- Licence: the galaxy tool repository is MIT (GitHub API). Each element's licence is set by its author. The site claim is not a per-element licence. Not verified element by element.
- Platform: HTML and CSS. Not portable to Compose.
- Decision: **Inspiration only** for component ideas (buttons, toggles, loaders). **No copying** of element code or CSS. If an element is ever used as a direct visual reference, the author's licence must be read first.
- Performance on API 29: not applicable (no code used).

## 5. Component-level reuse decisions (upstream candidates)

Decisions: **Reuse** (copy with notices, after §7), **Adapt** (rewrite using the source as a reference, with a manifest entry), **Reimplement** (write from the described behaviour, no source reading beyond the public description), **Reject**, **Defer** (decide later).

| Candidate | Upstream path | Licence | Decision | Reason |
|---|---|---|---|---|
| Artwork blur engine | V `ArtworkBlurEngine.kt` | GPL-3.0 | **Adapt** (later, for the Now Playing backdrop) | Licence fits. It depends on Coil 3 (Macha has Coil 3.0.4). Keep headers; add to `SOURCE_MANIFEST.md`. Read against the Stage A design first |
| Player blur backdrop | V `PlayerBlurBackdrop.kt` | GPL-3.0 | **Adapt** (later) | Same as above. Vivi's player is too large to port whole (`Player.kt` 5,179 lines, Stage A) |
| Parametric EQ (biquad, RBJ) | Macha `core/dsp-core` (own); E `dsp-core/` | Macha's own (see provenance) | **Keep Macha's**, reimplement only if needed | Macha's scaffold cites the RBJ Audio EQ Cookbook (commit `8b5c1ba`, `BiquadFilter.kt` comments). Provenance vs Echo is unresolved (Stage A G-6). No upstream DSP code is to be copied |
| Automix ducking | E `AutomixDuckAudioProcessor.kt` | GPL-3.0 | **Reject** for now | Transitions are not approved; JioSaavn clauses E.4 and E.9 |
| Silence detector | E `SilenceDetectorAudioProcessor.kt` | GPL-3.0 | **Defer** | Playback change; needs approval (C.1). Reimplement from the behaviour when approved |
| Stereo widener, spatial reverb | E `StereoWidenerAudioProcessor.kt`, `SpatialReverbAudioProcessor.kt` | GPL-3.0 | **Reject** for V1 | Out of V1 scope (COMPLIANCE §6 native/DSP scope); later reimplementation only |
| USB DAC sink | E `UsbDacAudioSink.kt`, `usbaudio/`, `rust/echo_usbaudio` | GPL-3.0 (licence file for Rust not found) | **Reject** | Native and hardware-specific; excluded from V1 |
| Lan sync (device handoff) | E `lansync/LanSyncManager.kt` | GPL-3.0 | **Reimplement** (later, design only) | Network protocol design and privacy review needed first |
| Backdrop library (Kyant0) | E `ui/component/backdrop/*.kt` | Apache-2.0 header; upstream URL does not resolve | **Defer** | Cannot verify provenance or the upstream. Stage A's live candidate `Kyant0/AndroidLiquidGlass` must be checked first |
| Vivi JioSaavn module | V `jiosaavn/` | GPL-3.0 plus extra attribution terms | **Reject** | Class E access; extra terms need legal review |
| Mochy JioSaavn module | M `modules/jiosaavn/` | GPL-3.0 (module) | **Reject** | Class E access |
| Vivi Discord gateway | V `kizzy/` | Not verified | **Reject** | User-token use |
| Vibrafp recognition | V and E `app/src/main/cpp/vibrafp/` | Not verified | **Reject** | Reproduces a third-party recognition algorithm |
| Mochy libFLAC | M `cpp/third_party/flac/` | Xiph licence (BSD-style text) | **Defer** | Native code excluded from V1 |
| Mochy JamesDSP EEL2 | M `cpp/third_party/jamesdsp_eel2/` | Ships a **GPL-2** licence file | **Reject** | GPL-2 compatibility question; script execution is a security risk |
| Mochy AutoEQ fitter and repository | M `eq/autoeq/AutoEqFitter.kt`, `AutoEqRepository.kt` | GPL-3.0 (module); AutoEQ data licence not verified | **Reimplement** the local-file parts | Local file import needs only the text format. Online database terms are not verified |
| Echo playlist MP3 export | E `export` code | GPL-3.0 | **Reimplement** (later, local only) | Only local playlists; no streamed audio |
| Vivi and Echo home widgets | V `widget/`, E `widget/` | GPL-3.0 | **Reimplement** (later) | Android API work; post-V1 |
| Echo Quick Settings tile | E `quicksettings/MusicRecognizerTileService.kt` | GPL-3.0 | **Reject** | Tile performs recognition (see vibrafp) |
| Echo Music Flow (vertical reel) | E `musicflow/` | GPL-3.0 | **Reject** | Depends on online sources; not in V1 |
| Vivi Android Auto session callback | V `MediaLibrarySessionCallback.kt` | GPL-3.0 | **Defer** (Later, Auto) | Macha needs a `MediaLibraryService`; that is a playback-service change that needs approval |
| Mochy car app service | M `car/MochyCarAppService.kt` | GPL-3.0 | **Defer** | Car App Library and platform review needed |
| Mochy scrobbler (ListenBrainz) client | M `scrobble/ListenBrainzClient.kt` | GPL-3.0 | **Reimplement** (later) | Documented API; write from the API docs |
| Mochy turntable and visualiser | M (commit notes) | GPL-3.0 | **Reimplement** (later, optional) | Visual only; low priority |
| React Bits motion | React Bits components | MIT + Commons Clause | **Reject code; inspiration only** (§4.2) | Commons Clause |
| Uiverse elements | uiverse.io | Per element | **Inspiration only** (§4.3) | Per-element licence not verified |
| Compose Material 3 | androidx | Apache-2.0 | **Use** (already a dependency) | Stable components; no alpha |
| Haze | `dev.chrisbanes.haze` | Apache-2.0 (per `NOTICE.md`) | **Keep 1.1.1** | Upstreams use 2.x; no upgrade for references |
| Coil 3 | Coil | Apache-2.0 (common licence; not fetched in this stage) | **Keep 3.0.4** | Upstreams use 3.3.0 (no upgrade) |
| `com.valentinilk.shimmer` | Macha catalogue | Not checked | **Remove or keep** (owner dependency decision) | Declared, unused |
| `sh.calvin.reorderable` | Macha catalogue | Not checked | **Owner decision** if drag reorder is wanted | Declared, unused |

## 6. Macha's own provenance (what the repository can and cannot show)

- `core/dsp-core` and `core/audio-dsp` first appear in Macha's scaffold commit `8b5c1ba` (2026-12-08), which also introduced `BiquadFilter.kt`, `ParametricEQ.kt`, `ParametricEQParser.kt` and `FilterType.kt`. The file headers and comments cite the RBJ Audio EQ Cookbook (`BiquadFilter.kt`: "Coefficients follow the RBJ Audio EQ Cookbook, normalized so a0 = 1"). That is a public formula source, not an upstream code import.
- Filename matches with Echo's `dsp-core` and `audio-dsp` modules were noted in Stage A. Stage A also measured content differences. Git history alone cannot prove the absence of influence. The honest statement is: **no upstream import is recorded in Macha's history, and the cited formula source is public.** The question stays open (Stage A G-6) and is listed in the decision register.
- Macha's own name identity: the code renamed to "Luna" in commit `d2bd972` (2026-12-08). This affects attribution text in `NOTICE.md` and the manifest. See the decision register.

## 7. Required steps before any reuse (from `UI_SOURCE_LICENCE_AUDIT.md`, updated)

1. **Licence entry.** For each candidate, record the upstream commit SHA, file path, licence text and header, and the Macha file that would receive it.
2. **Header retention.** Keep the upstream copyright and licence header in each copied file. Do not remove or rewrite them.
3. **Manifest.** Add the entry to `docs/SOURCE_MANIFEST.md` (adapted files), with the upstream SHA and date.
4. **Attribution.** Add the upstream project to `NOTICE.md` (already listed for the three projects). Do not invent credits or copy credit text that is not in the source.
5. **Extra terms.** Where the upstream adds terms beyond GPL-3.0 (for example Vivi's JioSaavn module), obtain a legal view before reuse. Until then, the candidate is rejected.
6. **Compatibility.** Confirm each licence is GPL-3.0-compatible (GPL-2.0-only components are excluded).
7. **Dependencies.** A candidate that brings a new dependency needs an owner decision. Nothing is added to Gradle as part of a reuse without that decision.
8. **Compliance class.** Any candidate touching an online source must first pass the class check in §3.
9. **Review.** A reviewer compares the Macha file with the upstream file to confirm that the change is an adaptation, not an undisclosed copy.

## 8. Performance and compatibility notes (API 26–30, Mi A2 at API 29)

- **Blur and glass:** Vivi and Echo use `RenderEffect` (API 31+). Mochy notes that blur is unavailable on Android 8–11 and broken on some 12–13 shader paths (its note 7.0.0). Macha's `GlassTierPolicy` already gates blur at API 31. The fallback (tonal) must be used on API 26–30.
- **Native code:** all upstream native code (`vibrafp`, `usbaudio`, `rust/`, `cpp/fx`, `cpp/third_party`) is excluded from V1, so no NDK build risk enters Macha in V1.
- **Media3:** Macha uses Media3 1.4.1 (code) and the upstreams use 1.7.1. No upgrade is proposed for the redesign. Any upgrade is a separate, evaluated change.
- **Compose:** Macha's BOM 2024.12.01 is older than the upstreams' Compose 1.10–1.11. No upgrade for the references.
- Performance numbers for any reused motion or blur are **not measured** in this stage. They must be measured on the Mi A2 before a claim is made.

## 9. Summary of decisions

- **Reuse now:** none. Nothing is copied by this stage.
- **Adapt later (after §7):** the artwork blur engine and player backdrop from Vivi (GPL-3.0), for the Now Playing backdrop.
- **Reimplement later:** local playlist export, the AutoEQ text import, the ListenBrainz client, LAN handoff (design first), widgets, the car service (after approval).
- **Reject:** JioSaavn modules (both), Discord user-token gateway, vibrafp recognition, JamesDSP EEL2 component (GPL-2 and scripting), the Automix and spatial DSP for V1, React Bits code, Echo Music Flow and the recognition tile.
- **Defer:** the Echo backdrop library (provenance), libFLAC and USB DAC (native), Android Auto session code (playback-service approval).
