# Source integration manifest

This file lists every Luna file that contains code adapted from another project, with its original
location, the commit it was taken from, the original header, and what Luna changed. It is the record
that the NOTICE file refers to. Update it in the same commit as any adaptation.

Licence of all adapted code here: **GPL-3.0** (Vivi Music). Luna is GPL-3.0-or-later.

## Adapted files

Correction (Stage C): entry 2 (`MiniPlayerSwipe.kt`) is idea-level inspiration, not an adaptation. The file header says so, and its code is Luna's own. Entry 1 (`LunaMiniPlayer.kt`) is the only adapted file. The statement in this manifest that the mini-player tap is not wired was not present in this file; the stale row was in `UI_AUDIT.md` and is corrected there.

### 1. `core/design-system/src/main/kotlin/com/luna/core/designsystem/components/LunaMiniPlayer.kt`

| Field | Value |
|---|---|
| Original repository | https://github.com/vivizzz007/vivi-music |
| Original path | `app/src/main/kotlin/com/music/vivi/ui/player/AppleMiniPlayer.kt` |
| Commit inspected | `66cae8d` (shallow clone, 2026-12) |
| Original header (kept verbatim in the Luna file) | `vivimusic Project (C) 2026` / `Licensed under GPL-3.0 \| See git history for contributors` |
| Authorship (from git history, recorded in UI_INTEGRATION_REPORT §B3.1) | Created by `vivizzz007` (first commit `3ff66481`, 2026-08-07). Authors in the file's history: `vivizzz007` (10 commits, one under the name `vivi`), `DavidPv07` (1 commit). The GPL header was added across the codebase by `0c94fdc0` (2026-09-27). The header names no individual holder. Luna does not invent one. |
| Adapted parts | The layout idea of a glass pill with progress and play/pause/next; the horizontal swipe that skips tracks with a spring-back `Animatable` offset; the `basicMarquee` title; the artwork with fallback; the tablet width limit (Vivi uses 500 dp in landscape, Luna 560 dp). |
| Luna modifications | No Cast (`castConnectionHandler`), Listen Together (`LocalListenTogetherManager`), crossfade (`manualSkipTo…WithCrossfade`) or Vivi preferences (`rememberPreference`). `isLetterboxedYtThumbnail` dropped (YouTube-specific). State is plain parameters, not `PlayerConnection`. Icon from Material, not `com.music.vivi.ui.component.Icon`. Background is Luna's tiered `LunaGlassSurface` (Haze 1.x), not Haze 2 `hazeBlur`. Bar height 64 dp (Vivi 56 dp). Shape is a 16 dp rounded rectangle (Vivi is a circle). Swipe velocity is taken from the drag (`draggable` `onDragStopped`), not from total distance over time. Spring stiffness `StiffnessMediumLow` (Vivi `StiffnessLow`). Reduce motion disables the spring and the marquee. TalkBack custom actions added. Test tag added. Bar taps are not wired (full-screen player is Milestone F). |
| Resources | None copied. Icons come from `material-icons-extended`. Vivi drawables (`ic_player_play`, `cast_connected`, `volume_up`, and others) are not used. |
| Licence status | GPL-3.0 adaptation, header retained. |

### 2. `core/design-system/src/main/kotlin/com/luna/core/designsystem/components/MiniPlayerSwipe.kt`

| Field | Value |
|---|---|
| Original repository | https://github.com/vivizzz007/vivi-music |
| Original path | `app/src/main/kotlin/com/music/vivi/ui/player/AppleMiniPlayer.kt`, the `detectHorizontalDragGestures` block and the `onDragEnd` decision (lines around 164–225 at `66cae8d`) |
| Adapted parts | The rule for committing a skip: a distance threshold plus a velocity threshold, and a swipe direction that only changes track when a track exists in that direction. |
| Luna modifications | Written as a pure function, so it is unit-tested (`MiniPlayerSwipeTest`). Distance threshold is 25% of the bar width (Vivi uses 50 px and an auto-swipe threshold from a sensitivity curve). Velocity is the drag fling velocity in px/s. Damped movement (`dampedStep`) replaces Vivi's "can return to centre" branch. |
| Licence status | Idea-level inspiration only (milestone F review). No Vivi code is in this file; the Luna file says so. Listed here for transparency, not as a code adaptation. |

## Files reviewed and not adapted

| Source | Decision | Reason |
|---|---|---|
| Vivi `FloatingNav.kt` | Not adapted yet. Next candidate after review (Milestone D). | Milestone C is limited to the mini player and the glass components. |
| Echo `GlassEffect.kt` and vendored `backdrop/` | Not used. | The upstream of `backdrop/` (Kyant0) could not be verified. See UI_INTEGRATION_REPORT §B3.3. |
| Mochy `GlFallbackSurfaces.kt` | Not used. | No upstream attribution; licence review pending. |

## Dependencies (not source adaptation)

| Library | Licence | Use |
|---|---|---|
| `dev.chrisbanes.haze:haze` 1.1.1 | Apache-2.0 | Blur and scrim for glass surfaces. Its licence does not change any Luna file. |

## Milestone C.1 additions

| Luna file | Origin | Notes |
|---|---|---|
| `core/design-system/.../components/ArtworkPalette.kt` | **Independent implementation, design inspiration from Vivi. Not copied.** Vivi source inspected at `66cae8d`: `app/src/main/kotlin/com/music/vivi/ui/player/MiniPlayer.kt`, `MiniPlayerColorExtractor` (lines 1055–1109) and `MiniPlayerBackgroundLayer` (lines 1111–1200), both under the header \"vivimusic Project (C) 2026, Licensed under GPL-3.0\". Vivi takes the extracted colours from a `LaunchedEffect` keyed on the media id, uses `maximumColorCount(8)`, `resizeBitmapArea(100*100)`, a `PlayerColorExtractor.extractGradientColors` helper, and no cache or debounce. It never clears the colours when a track has no thumbnail, so the previous track's gradient stays. Luna's file shares only the `androidx.palette` API, and it differs in every rule: decode by `inSampleSize`, 16 colours, Luna's own tint weights, an LRU cache by URI, a 150 ms debounce, a reset to null when the URI changes, and a 450 ms colour animation. No Vivi line appears in this file. | `androidx.palette` 1.0.0 (Apache-2.0), already in the version catalog. The weights are Luna's own. |
| `core/design-system/.../components/MiniPlayerSwipe.kt` | Inspired by the commit decision in Vivi `AppleMiniPlayer.kt` (GPL-3.0, `66cae8d`), which uses a sigmoid distance threshold. Luna does not use that formula. Luna uses a fixed 25% of the bar width, plus a fling velocity of 600 dp/s. The code is Luna's own. | No code taken. The comparison is by reading only. |
| `app/src/main/res/values/themes.xml`, `app/src/main/kotlin/com/luna/app/MainActivity.kt` | Luna's own. Uses AndroidX `core-splashscreen` 1.0.1 (Apache-2.0), added to `libs.versions.toml`. | The splash shows the exact Macha artwork (`@mipmap/ic_launcher`) on `#0E0E12`. The pre-Android 12 window drawable and its 384 px artwork copy were removed, because the library draws the same splash on API 24–30. |
| `app/src/main/res/mipmap-*/ic_launcher*.png`, `drawable-nodpi/ic_launcher_foreground.png` | Derived from the supplied Macha artwork (`brand/macha-icon-original-1254.png`), by `tools/brand/make_icons.py`. | Not from Vivi or Echo. Brand asset supplied by the project. |
| `core/playback/src/main/res/drawable/ic_stat_luna.xml` | Hand-drawn for Luna. | Not from any upstream. |
| `app/src/androidTest/assets/macha-artwork-512.png` | Downscaled copy of the brand artwork. | Test-only. Not in the production APK. |

Vivi `AppleMiniPlayer.kt` remains the only adapted component, together with its swipe decision in `MiniPlayerSwipe.kt`.
Its GPL-3.0 header is kept in `LunaMiniPlayer.kt`. `ArtworkPalette.kt` is an independent implementation (see row above).

