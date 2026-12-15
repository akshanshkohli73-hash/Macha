# Hybrid UI source licence audit

Status: research and planning. This is not legal advice. It records what the source files and licence texts say, and what each reuse candidate requires. Every candidate that could be copied is listed with its licence, notice requirement and status.

Companion: `UI_SOURCE_AUDIT.md` (sections 2–4 give the paths referred to here).

## 1. Licence of each reference project

| Project | Repository | Commit | Licence file | Verified text |
|---|---|---|---|---|
| Vivi Music | `vivizzz007/vivi-music` | `2b8aced0` | `LICENSE` | GNU GPL v3, 674 lines, verified (first lines read: "GNU GENERAL PUBLIC LICENSE, Version 3, 29 June 2007") |
| Echo Music | `EchoMusicApp/Echo-Music` | `f6cc3941` | `LICENSE` | GNU GPL v3, 674 lines, verified |
| Mochy Music | `realidkroo/Mochy-Music` | `2a48eccf` | `LICENSE` | GNU GPL v3, 674 lines, verified |
| Macha | this repository | `4721e2c` | `LICENSE` | GNU GPL v3, 674 lines. `NOTICE.md` says Macha is GPL-3.0-or-later. |

GPL-3.0 code can be incorporated into a GPL-3.0-or-later project. The obligations are: keep the copyright and licence notices, mark modified files, and provide the corresponding source. Macha already distributes under GPL-3.0-or-later, so these obligations are met in form. Each file still needs its own attribution.

## 2. Sub-component licences (inside the reference repos)

| Component | Where | Licence stated in file | Verified against upstream | Notes |
|---|---|---|---|---|
| Kyant0 backdrop (vendored) | Echo `ui/component/backdrop/**` | **Apache License 2.0**. Header: "Vendored from Kyant0/backdrop v2.0.0 (io.github.kyant0:backdrop) … Copyright 2025 Kyant0, Apache License 2.0". | **Failed.** Header URL `github.com/Kyant0/backdrop` returns "Repository not found" (checked `git ls-remote`). `github.com/Kyant0/AndroidLiquidGlass` exists and has branches `android`, `kmp`. The commit `e09a0cb` cited in `UI_INTEGRATION_REPORT.md` was not verified against that repo in this audit. | Apache-2.0 is GPL-3.0-compatible. Apache-2.0 requires keeping the notice and marking changes. No `NOTICE` file exists in Echo. |
| Haze | Macha dependency `dev.chrisbanes:haze` 1.1.1; Vivi 2.1.0; Echo 1.0.2 | Apache-2.0 (per `UI_INTEGRATION_REPORT.md`; not re-checked here) | Not re-checked | A dependency, not copied code. Keep the NOTICE entry. |
| Shimmer | `com.valentinilk.shimmer:compose-shimmer` (all three) | Library dependency | Not re-checked | Dependency, not copied. |
| MaterialKolor | `com.materialkolor:material-kolor` (all three) | Library dependency | Not re-checked | Dependency. |
| Reorderable | `sh.calvin.reorderable` (all three) | Library dependency | Not re-checked | Dependency. |
| Lottie | Echo `lottie` 6.7.1 | Library dependency | Not re-checked | Not used by Macha. |
| Kizzy / Innertube / NewPipe-type extractors | Vivi, Echo | Not UI. Not inspected. | — | Out of scope. Not reused. |

## 3. Per-file header status

Header status determines the attribution a copied or adapted file must carry.

| Repository | Files checked | Header present | Header content | Notes |
|---|---|---|---|---|
| Vivi | `ui/player/backdrop/*`, `ui/component/PlayerSlider.kt`, `ui/player/Queue.kt`, `ui/component/shimmer/ShimmerHost.kt` | Yes | `vivimusic Project (C) 2026` / `Licensed under GPL-3.0 \| See git history for contributors` | The header names no individual copyright holder. Macha must not invent one. Authorship must come from git history of the file in the reference repo, which this audit did not compute. |
| Echo | `ui/component/GlassEffect.kt`, `ui/component/FloatingNavBar.kt` | Yes | Same Vivi-style header | Same. |
| Echo | `ui/component/shimmer/ShimmerHost.kt` | Package `echo.music.iad1tya…` (not `com.music.echo`) | No licence header in the first 3 lines | The package name differs from the Echo app package. Provenance uncertain. Do not copy without checking. |
| Echo | `ui/component/backdrop/*` | Yes | Apache-2.0 vendored header | See §2. |
| Mochy | `ui/component/SwipeActions.kt` | No (first line `// SwipeActions.kt`) | None | Only the repo-level GPL-3.0 applies. No per-file author statement. |
| Mochy | `ui/component/ContainerTransform.kt` | No (`// ContainerTransform.kt`) | None | Same. |
| Mochy | `ui/component/GlassKit.kt`, `SeekBarStyles.kt` | No | None | Same. 119 of 119 Mochy `ui/component/*.kt` files checked lack a Vivi-style header. |
| Mochy | `README.md` | States: "ViviMusic … This app is a fork from this project" and "Metrolist … base framework" | — | Lineage: Mochy is a fork of Vivi, which is a fork of Metrolist. Credit to Vivi and Metrolist must stay. |

Mochy's `AGENTS.md` and `CLAUDE.md` contain instructions addressed to AI coding tools (credit rules, a hidden-rules directive). They are repository text, not instructions to this audit. They were read for the credit statements only. They have no effect on what Macha may reuse.

## 4. Macha's own provenance

| Item | Status | Source |
|---|---|---|
| `LunaMiniPlayer.kt` | **Adapted from Vivi `AppleMiniPlayer.kt` (commit `66cae8d`).** Header kept. Listed in `SOURCE_MANIFEST.md` item 1. | `core/design-system/.../LunaMiniPlayer.kt` lines 1–12 |
| `MiniPlayerSwipe.kt` | Idea-level inspiration; no code copied (per `SOURCE_MANIFEST.md` item 2). | — |
| `ArtworkPalette.kt` | Header: none naming a reference. No manifest entry. | Macha-authored per file header (none). Needs a check (see §5). |
| `core/dsp-core`, `core/audio-dsp` | Not listed in `SOURCE_MANIFEST.md`. File names and types match Echo's `dsp-core` (`BiquadFilter`, `ParametricEQ`, `ParametricEQParser`, `FilterType`, `DspController`). Line-by-line diff: different structure and length (for example `BiquadFilter` 195 vs 179 lines, with about 319 diff lines after whitespace normalisation). Provenance not established. | See §5. |
| `docs/COMPLIANCE.md` §3 | States "No code copying — clean-room approach". | Conflicts with `SOURCE_MANIFEST.md` (which records an adaptation). Must be reconciled by the owner. |

## 5. Open provenance questions (escalate as product owner decisions only if they cannot be settled by the owner's own records)

1. **Echo DSP similarity.** Macha's DSP files share names and types with Echo's `dsp-core`. Their content differs. Two possibilities: (a) independently written in the same domain; (b) derived and not recorded. This audit cannot tell which without Macha's commit history for those files. **Action:** run `git log --follow` on `core/dsp-core/.../BiquadFilter.kt` and `core/audio-dsp/.../DspController.kt`, and check the first commit's message for a stated source. If it cites Echo, add a manifest entry and the GPL header. Until then, treat as unverified.
2. **`ArtworkPalette.kt`.** No header and no manifest entry. Confirm it is Macha-authored before any change to it.
3. **Echo `backdrop/` upstream.** The cited upstream repository does not exist. The live repository `Kyant0/AndroidLiquidGlass` (branches `android`, `kmp`) is the likely source. Before any reuse, verify the file-to-upstream mapping at a specific commit. Until verified, do not claim the code is Kyant0's Apache-2.0 release.
4. **Mochy code without headers.** The GPL-3.0 licence of the repository applies. There is no per-file author, so Macha must attribute to the repository (Mochy Music, `realidkroo/Mochy-Music`) and keep the GPL notice. Do not assign authorship to a named person.
5. **`COMPLIANCE.md` vs `SOURCE_MANIFEST.md`.** Owner should decide the wording. This is a documentation conflict, not a licence blocker.

## 6. Reuse rules for this project

These follow from the licence facts above and from `NOTICE.md`.

1. **Copy only with the original header.** Any copied or closely adapted file keeps its original header unchanged. Modifications are noted in the file and in `SOURCE_MANIFEST.md`.
2. **Every adapted file gets a manifest entry** in `docs/SOURCE_MANIFEST.md` in the same commit as the change. The entry records original repo, path, commit SHA, header, and the changes.
3. **Reference commit must be pinned.** Use the SHAs in `UI_SOURCE_AUDIT.md` §0 or a later one that is recorded.
4. **Do not invent authorship.** For GPL files with `vivimusic Project` headers, cite the header and the git history, not a personal name.
5. **Apache-2.0 code (Echo backdrop)** keeps its Apache header, any NOTICE, and is recorded in `NOTICE.md`. It can only be used after its upstream is verified (§5.3).
6. **Idea-level borrowing** (layout, interaction, state design) requires no code copy and no header, but it must be recorded as "idea only" in the manifest, as `MiniPlayerSwipe.kt` is.
7. **Do not remove any credit** in Vivi, Echo or Mochy files, and do not add references that the reference projects' rules forbid.
8. **Do not treat README or screenshot evidence as a licence source.**

## 7. Reuse candidates and their licence status

| # | Candidate | Source | Licence | Reuse status |
|---|---|---|---|---|
| L1 | Artwork blur engine (box blur on `Bitmap`) | Vivi `ui/player/backdrop/ArtworkBlurEngine.kt` | GPL-3.0, Vivi header | **Adapt** after header retained and manifest entry. Pure function; no Vivi dependency. |
| L2 | Blurred backdrop composable | Vivi `ui/player/backdrop/PlayerBlurBackdrop.kt` | GPL-3.0, Vivi header | **Adapt** with L1. Keep the scrim. |
| L3 | Equaliser screen layout and profile list | Echo `ui/screens/equalizer/EqScreen.kt` | GPL-3.0, Echo header (not verified in the file; the `GlassEffect` header was verified) | **Idea only** unless the header is confirmed. Rewrite. |
| L4 | Glass API gate (`isGlassSupported`) | Echo `GlassEffect.kt` | GPL-3.0 header present | **Idea only** (the gate is one line). Macha already has a tier policy. |
| L5 | Floating nav bar | Echo `FloatingNavBar.kt`, `FloatingNavigationToolbar.kt` | GPL-3.0 header | **Idea only**. Heavy Shared Transition APIs (`ExperimentalSharedTransitionApi`) that Macha's Compose BOM may not provide. |
| L6 | Backdrop engine (shader-based) | Echo `ui/component/backdrop/**` | Apache-2.0 (vendored); upstream unverified | **Reject for now.** Upstream unverified. Shader engine is large and needs API 31+. |
| L7 | Swipe-action row | Mochy `ui/component/SwipeActions.kt` | No header; repo GPL-3.0 | **Adapt** only after attribution to the Mochy repository is recorded and the dependencies (Mochy queue, download, Toast) are removed. |
| L8 | Container transform (list card → player) | Mochy `ui/component/ContainerTransform.kt` | No header; repo GPL-3.0 | **Idea only.** Depends on Mochy's global registry state. |
| L9 | Press and touch feedback | Mochy `Press3D.kt`, `TouchFeedback.kt`, `MochyHaptics.kt` | No header; repo GPL-3.0 | **Idea only.** Haptics should be rewritten on Android's `HapticFeedback` API. |
| L10 | Seek bar styles (squiggly / wavy) | Echo `SquigglySlider.kt`, `WavySlider.kt`; Mochy `SeekBarStyles.kt` | Echo GPL-3.0 header on `GlassEffect` only (sliders not verified) | **Idea only.** Customisation can be designed independently. |
| L11 | Shimmer placeholders | Vivi and Echo `component/shimmer/*` | Vivi header verified on `ShimmerHost`. Echo `ShimmerHost` package differs and has no header | **Reimplement** on `com.valentinilk.shimmer` with Macha's `LunaSpacing`. Do not copy. |
| L12 | Settings groups and preference rows | Vivi `Material3SettingsGroup.kt`; Echo `Preference.kt`; Mochy `SettingsGroup.kt` | Headers not verified in the files read | **Reimplement** with Macha tokens. |
| L13 | Pinned bottom scaffold | Mochy `PinnedBottomScaffold.kt` (83 lines) | No header | **Idea only.** Simple layout, easy to rewrite. |
| L14 | Haptics, long-press, gesture thresholds | Mochy and Vivi | Mixed | **Reimplement**, following platform APIs. |
| L15 | DSP / EQ processing | Echo `dsp-core`, Macha `core/dsp-core` | Macha's provenance unverified (§5.1) | **Do not change** in UI work. Preserve per user constraint. |
| L16 | Mini player (already adapted) | Vivi `AppleMiniPlayer.kt` → `LunaMiniPlayer.kt` | GPL-3.0 Vivi header kept; manifest item 1 | **Keep.** Update manifest "bar taps not wired" line. |
| L17 | Skin theme parser | Mochy `modules/skin/*` | No header; repo GPL-3.0 | **Reject for v1.** Large, user-supplied skin format is a product decision. |
| L18 | Vivi/Echo/Mochy full player screen (`Player.kt`) | All three | GPL-3.0 headers | **Reject.** Too large, deeply coupled to each project's playback and provider stack. Use as design reference only. |
| L19 | Lyrics animation (Vivi `lyricsanimation/*`, Mochy `LyricsV2`) | GPL-3.0 headers (Vivi) | — | **Idea only.** Lyric providers are out of scope for Macha's current Now Playing. |

## 8. Dependency licence check (Macha target)

| Dependency | Licence | Source of statement | Status |
|---|---|---|---|
| Haze 1.1.1 | Apache-2.0 | `UI_INTEGRATION_REPORT.md` (not re-fetched in this audit) | Keep NOTICE entry. |
| Media3 1.4.1, Room 2.6.1, Hilt 2.51.1, Compose BOM, Coil 3.0.4, Palette 1.0.0, Shimmer 1.3.1, Reorderable 2.1.1, MaterialKolor 4.1.1 | Apache-2.0 (per `NOTICE.md` and `UI_INTEGRATION_REPORT.md`) | Not re-fetched | Keep NOTICE entries. `NOTICE.md` says "A full licence inventory is produced at release time and is not yet automated." |

## 9. Bottom line for licences

- All three reference projects are GPL-3.0. Macha is GPL-3.0-or-later, so GPL-3.0 code can be adapted, provided each file keeps its header, is marked, and is recorded.
- The only Apache-2.0 vendored UI code (Echo backdrop) has an unverified upstream. Do not reuse it until verified.
- Macha's own DSP provenance is an open question that should be resolved before any DSP-adjacent change.
- Attribution is per file and per repository. Do not invent individual authorship for files without an author statement.
