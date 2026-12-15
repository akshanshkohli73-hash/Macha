# Hybrid UI source audit: Vivi, Echo, Mochy → Macha

Status: research and planning only. No application source, dependency, database, or playback code was changed to produce this document.
Branch: `arena/b20fd95b-macha` (base `5f3ff5bc`, Macha HEAD at audit time `4721e2c`).
Companion documents: `UI_SOURCE_LICENCE_AUDIT.md`, `MACHA_DESIGN_SYSTEM_PROPOSAL.md`, `UI_SCREEN_REDESIGN_PLAN.md`, `UI_IMPLEMENTATION_ROADMAP.md`, `UI_REGRESSION_RISK_MATRIX.md`.

## 0. How this audit was done

- Three reference repositories were shallow-cloned from GitHub (`--depth 1`) and read as source. READMEs were used only for lineage and credit statements.
- Pinned reference SHAs:

| Project | Repository | Commit inspected |
|---|---|---|
| Vivi Music | `vivizzz007/vivi-music` | `2b8aced051e36246c4614cddd84046df958e1725` |
| Echo Music | `EchoMusicApp/Echo-Music` | `f6cc3941507b216294e01b873a33dad4f26675be` |
| Mochy Music | `realidkroo/Mochy-Music` | `2a48eccf29589afd93382899a87e86ba1312d926` |

- Macha was read at `4721e2c`.
- Note: the earlier `SOURCE_MANIFEST.md` cites Vivi commit `66cae8d`. That is a different (older) Vivi commit. The `LunaMiniPlayer.kt` adaptation was made from that commit, not from `2b8aced0`. Both are recorded here.

### Labels used

- **INSPECTED**: source files were opened and read in the pinned clone.
- **SAMPLED**: only the file header, a grep of signatures, or line counts were read.
- **NOT INSPECTED**: the item was not opened. Nothing below relies on it.

### What was not inspected

- Runtime behaviour, performance, or visual output of any reference app. No reference app was built or run.
- Reference test suites (only file names were listed).
- Every file in the reference repositories. The audit covers UI, theme, component, and the audio-adjacent files named in the matrices.
- The Macha device screenshots from `ci-evidence/*` were reviewed earlier (API 34 only). They are not re-verified in this audit.

## 1. Macha current state (inspected at `4721e2c`)

### 1.1 Size and structure

| Area | Files | Lines (approx) | Notes |
|---|---|---|---|
| `app/.../ui/` | 11 `.kt` files | ~2,800 | `LunaApp.kt` 308, `NowPlayingScreen.kt` 591, `CollectionsScreens.kt` 462, `LibraryScreen.kt` 161, `NowPlayingViewModel.kt` 111, `CollectionsViewModel.kt` 98, `NowPlayingPolicy.kt` 57, `LibraryViewModel.kt` 58, `MiniPlayer.kt` 41, `Permissions.kt` 23 |
| `core/design-system` | 10 main files | ~800 | `LunaMiniPlayer.kt` 287, `LunaComponents.kt` 181, `ArtworkPalette.kt` 147, `LunaGlassSurface.kt` 116, `Theme.kt` 59, `Tokens.kt` 47, `Color.kt` 41, `GlassTier.kt` 41, `Type.kt` 22, `Contrast.kt` 30, `MiniPlayerSwipe.kt` 52 |

Reference scale (file count and approximate lines of UI-layer `.kt` files, from `find`):

| Project | UI-layer files | Largest UI files |
|---|---|---|
| Vivi | ~235 under `ui/` | `Player.kt` 5,179; `Lyrics.kt` 3,364; `Queue.kt` 1,448; `MiniPlayer.kt` 1,204; `Thumbnail.kt` 1,121; `HomeScreen.kt` 1,886 |
| Echo | ~200+ under `ui/` | `Player.kt` 4,537; `PlayerMenu.kt` 2,348; `Queue.kt` 1,690; `MiniPlayer.kt` 1,550; `Thumbnail.kt` 1,045 |
| Mochy | ~350 under `ui/screens` plus `ui/component` | `Items.kt` 1,546; `BottomSheet.kt` 1,248; `HeroCarousel.kt` 2,155; `ModuleNavBar.kt` 901; `GlassKit.kt` 819 |

Macha's UI is roughly one-fiftieth of Vivi's by file size. A port of any reference screen would be a large change. Reimplementation with reference reading is the cheaper route for most areas.

### 1.2 Navigation (inspected)

- `LunaApp.kt` declares `enum class LunaTab(label)` with three entries: Library, Liked, Playlists. Bottom `NavigationBar` built from `LunaTab.values()`.
- No `NavHost` and no navigation library in use. Screen selection is a `when(tab)`. Playlist detail is a nullable `openPlaylistId` state with a `BackHandler`.
- `NowPlayingRoute(onClose)` is a full-screen overlay controlled by `nowPlayingOpen`. The mini player is hidden while it is open.
- Grep for `Search`, `Album`, `Artist`, `Settings`, `Equaliser`, `Onboarding`, `Queue` in `app/src/main` finds no screen code. `Artist` and `Album` appear only in mapping, entry-point, and display strings.
- The `material3-adaptive-navigation-suite` alias exists in `gradle/libs.versions.toml` but is **not referenced** from any module build file. Adaptive layout today is `BoxWithConstraints` at 600 dp (`NowPlayingPolicy.twoColumnMinWidthDp`).

### 1.3 Mini player (inspected)

- `LunaMiniPlayer.kt` renders a `LunaGlassSurface` bar with horizontal `draggable` swipe on the whole surface. Skip commit uses `MiniPlayerSwipe.kt` (pure function, unit-tested).
- Tap-to-open is wired in `MiniPlayer.kt` / `LunaApp.kt` and covered by `miniPlayerTapOpensNowPlayingAndBackClosesIt`. **`docs/UI_AUDIT.md` still says "NOT IMPLEMENTED"; that row is stale** and needs correcting.
- The adapter `MiniPlayer.kt` renders nothing without a song.

### 1.4 Now Playing (inspected)

- `NowPlayingScreen.kt`: stateless `NowPlayingScreen` plus Hilt `NowPlayingRoute`. Two columns at ≥600 dp or landscape. Lyrics and Queue tabs (`LyricsPanel`, `QueuePanel`). Speed chips via `SpeedRow`. Seek bar with drag-then-commit (`SeekBar`).
- Known visual defects (from CI screenshots, API 34): speed chips clipped at the bottom edge in portrait; landscape transport and speed controls sit below the fold.
- Lyrics: `NowPlayingViewModel` uses `LyricsRepository.lyricsFor(song, allowRemote = false)`. Remote lyrics are not used. Synced-line rendering is not verified (no fixtures).
- Queue: display and "tap to seek" implemented. Reorder, remove and playNext are not in the UI, although `PlaybackConnection` exposes `moveInQueue`, `removeFromQueue`, `playNext`.

### 1.5 Design system (inspected)

- `Tokens.kt`: `LunaSpacing` (xs 4, s 8, m 12, l 16, xl 24, xxl 32, xxxl 48), `LunaRadius` (Sm 12, Md 16, Lg 24).
- `GlassTier` (`BLUR`, `TONAL`, `OPAQUE`) and `LunaGlassSurface` (Haze 1.1.1). `GlassTierPolicy` and `ContrastTest` exist.
- `Theme.kt`: `LocalReduceMotion`; animator scale 0 respected per `DESIGN_SYSTEM.md`.
- `ArtworkPalette.kt`: palette-based tint (`ArtworkTintPolicyTest` exists). Used by the mini player or Now Playing only where noted in the file.
- `LunaComponents.kt`: `LunaArtwork`, `LunaEmptyState`. These are the only shared content components.

### 1.6 Gradle and SDK facts (inspected)

| Item | Macha value (source) | Documented target | Discrepancy |
|---|---|---|---|
| `minSdk` | `24` in `app/build.gradle.kts` and all `core/*` modules | 26 (`V1_IMPLEMENTATION_PLAN.md` M0.2, `MASTER_ROADMAP.md` G2 "approved as target; not applied") | **Yes.** Decision approved; code not changed. API 24–25 branches still present (e.g. `SDK_INT < O` guard in `GlyphSmallIconProvider`). |
| `targetSdk` | `35` | "Mi A2 API 29 target" and CI API 29/30/34 | None for target. CI covers 29, 30, 34 but not 26–28. |
| `compileSdk` | `35` | — | — |
| Compose | BOM `2024.12.01` (Compose 1.7 line) | Vivi Compose 1.11.4, Echo 1.10.2, Mochy 1.10.2 | Reference code written against newer Compose APIs may not compile unchanged. |
| Media3 | `1.4.1` | Vivi/Echo/Mochy `1.7.1` | Playback and renderer API differences; do not port playback code. |
| Haze | `1.1.1` | Vivi `2.1.0`, Echo `1.0.2`, Mochy not listed | Haze 2 API differs. Macha's `GLASS_RENDERING.md` already records 1.1.1 vs 2.2.0 behaviour. |
| Coil | `3.0.4` | `3.3.0` | Artwork loading differences. |
| Kotlin | `2.0.21` | Vivi/Echo/Mochy `2.3.x` | — |
| Adaptive navigation | Declared, unused | Vivi/Echo use adaptive libs | Declared dependency with no consumer. |

Reference SDK levels, from their build files: Vivi `minSdk 26, targetSdk 37`; Echo `minSdk 26, targetSdk 36`; Mochy `minSdk 24, targetSdk 37`.

Gradle conclusion: the approved **minSdk 26** decision is not applied. Any reuse from Vivi or Echo (which already require 26) is not blocked by SDK level, but Macha's API 24–25 paths will need to be kept working or removed as part of the minSdk PR. The Mi A2 device (API 29) is covered by CI.

## 2. Reference: Vivi Music (`2b8aced0`)

Vivi is the source of the existing `LunaMiniPlayer` adaptation. The `vivimusic Project (C) 2026` header is on UI files.

| Area | Path (under `app/src/main/kotlin/com/music/vivi/ui/`) | Inspected | Notes |
|---|---|---|---|
| Player (full screen) | `player/Player.kt` (5,179 lines) | SAMPLED (structure and imports) | Tightly bound to Vivi's `PlayerConnection`, YouTube, Listen Together. Not portable as-is. |
| Mini player | `player/MiniPlayer.kt` (1,204), `player/AppleMiniPlayer.kt` (441) | SAMPLED | `AppleMiniPlayer` is the Macha-adapted source. |
| Artwork backdrop | `player/backdrop/PlayerBlurBackdrop.kt` (67), `player/backdrop/ArtworkBlurEngine.kt` (156) | INSPECTED | Pure Compose and Android `Bitmap` box blur (`applyBoxBlur`, `boxBlurPass`). Depends on Coil and Compose only. |
| Thumbnail / artwork carousel | `player/Thumbnail.kt` (1,121), `player/ThumbnailSnapUtils.kt` (108) | SAMPLED | Snap and carousel logic. |
| Lyrics | `component/Lyrics.kt` (3,364), `component/MetroLyrics.kt` (901), `player/lyricsanimation/*` | SAMPLED | Animated lyric lines and clock. Heavy coupling to providers. |
| Queue | `player/Queue.kt` (1,448) | SAMPLED | Reorder UI. |
| Palette / colour | `theme/PlayerColorExtractor.kt`, `component/AlbumGradient.kt` (100) | SAMPLED | Album gradient, palette extraction. |
| Shimmer placeholders | `component/shimmer/*` (5 files, 26–69 lines each) | INSPECTED | Small and self-contained. Uses the `com.valentinilk.shimmer` library. |
| Slider | `component/PlayerSlider.kt` (139) | SAMPLED | — |
| Settings group | `component/Material3SettingsGroup.kt` (415), `component/ExpressiveSettingGroup.kt` (190) | SAMPLED | Expressive grouped rows. |
| Bottom sheet | `component/BottomSheet.kt` (357), `BottomSheetMenu.kt` (156), `BottomSheetPage.kt` (93) | SAMPLED | — |
| Dialogs | `component/Dialog.kt` (382), `DialogBasic.kt` (96), `CreatePlaylistDialog.kt` (135), `EnumDialog.kt` (68) | SAMPLED | — |
| Library/search | `component/Library.kt` (294), `LibrarySearchBar.kt` (164), `SearchBar.kt` (249) | SAMPLED | — |
| Navigation | `component/AppNavigation.kt` (274), `screens/NavigationBuilder.kt` (513) | SAMPLED | Navigation Compose based. Not a reuse candidate; Macha has no NavHost. |
| Theme | `theme/Theme.kt`, `theme/Type.kt`, `theme/Font.kt`, `theme/PlayerSliderColors.kt` | SAMPLED | Uses MaterialKolor. |
| Equaliser | `eq/EqualizerService.kt` (170), `eq/audio/CustomEqualizerAudioProcessor.kt` (313) | SAMPLED | DSP, not UI. Out of scope for UI reuse. |
| Home / library / search / album / artist / playlist screens | `screens/HomeScreen.kt` (1,886), `AlbumScreen.kt` (1,136), `artist/*`, `playlist/*` | SAMPLED | Content-heavy, YouTube-backed. Patterns useful, code not. |

Vivi highlights for Macha:
- Artwork blur and crossfade backdrop (`PlayerBlurBackdrop`), with a dark contrast scrim so controls stay legible.
- Long-press and drag patterns in the mini player (already adapted).
- Palette-driven gradients (`AlbumGradient`).

## 3. Reference: Echo Music (`f6cc3941`)

| Area | Path (under `app/src/main/kotlin/com/music/echo/`) | Inspected | Notes |
|---|---|---|---|
| Glass surface | `ui/component/GlassEffect.kt` (194) | INSPECTED | `liquidGlass` modifier. **Requires `Build.VERSION_CODES.S` (API 31)** via `isGlassSupported`. Uses a `backdrop` library and runtime shaders. |
| Vendored backdrop library | `ui/component/backdrop/**` (~40 files) | SAMPLED (headers, structure) | Vendored from **Kyant0/backdrop v2.0.0, Apache-2.0**. Shader-based. |
| Floating nav | `ui/component/FloatingNavBar.kt` (278), `FloatingNavigationToolbar.kt` (796), `floatingtabbar/FloatingTabBar.kt` (1,158) | SAMPLED | Floating toolbar and tab bar. |
| Player | `ui/player/Player.kt` (4,537), `MiniPlayer.kt` (1,550), `FloatingMiniPlayer.kt` (408), `Thumbnail.kt` (1,045), `Queue.kt` (1,690), `PlayerSyncedLyricsView.kt` (176), `PlaybackError.kt` (190) | SAMPLED | `PlaybackError.kt` (190) is the closest reference for the playback-error state Macha lacks. |
| Seek / slider | `ui/component/PlayerSlider.kt` (127), `BigSeekBar.kt` (50), `SquigglySlider.kt` (281), `WavySlider.kt` (137) | SAMPLED | Wavy and squiggly sliders are expressive styling. |
| Equaliser | `ui/screens/equalizer/EqScreen.kt` (386), `EQViewModel.kt` (106), `axion/AxionEqScreen.kt` (773), `axion/CircularEqControl.kt` (210), `axion/AutoEqBottomSheet.kt` (155) | SAMPLED | Full EQ screen with presets, profiles, and an AutoEq sheet. |
| Adaptive / responsive | `ui/component/AppNavigation.kt` (349), `GlassEffect.kt` (`isGlassSupported`) | SAMPLED | Echo uses adaptive navigation. |
| Lyrics | `ui/component/Lyrics.kt` (1,820), `LyricsV2.kt` (241), `EchoMusicLyrics.kt` (377) | SAMPLED | — |
| Library | `ui/screens/library/*` (LibraryScreen 622, LibrarySongsScreen 366, LibraryAlbumsScreen 345, LibraryArtistsScreen 319, LibraryPlaylistsScreen 508) | SAMPLED | Library tabs are the closest analogue to Macha's Library. |
| Settings | `ui/component/Preference.kt` (347), `Material3SettingsGroup.kt` (272), `ui/screens/SettingDialoge.kt` (492) | SAMPLED | — |
| Shimmer | `ui/component/shimmer/*` (5 files) | INSPECTED | Same shape as Vivi's shimmer set. |
| Dialog and sheet | `ui/component/Dialog.kt` (371), `BottomSheet.kt` (361), `BottomSheetMenu.kt` (158), `BottomSheetPage.kt` (81) | SAMPLED | — |
| Playback | `playback/PlayerConnection.kt` (784) | SAMPLED | Not UI. Out of scope. |
| DSP | `dsp-core/*`, `audio-dsp/*` | SAMPLED | Same domain as Macha's `core/dsp-core` and `core/audio-dsp`. See licence audit §4 (provenance question). |

Echo highlights for Macha:
- Equaliser screen layout and profile list (`EqScreen`, `EQProfileItem`, `NoEqualizationItem`).
- Library tab structure (songs, albums, artists, playlists as sub-screens).
- Floating mini-player and playback-error presentation.
- Explicit API gate for the glass effect (`isGlassSupported`), relevant to Macha's API 24–30 range.

## 4. Reference: Mochy Music (`2a48eccf`)

| Area | Path (under `app/src/main/kotlin/com/mochyy/mochymusic/`) | Inspected | Notes |
|---|---|---|---|
| Swipe actions | `ui/component/SwipeActions.kt` (763) | SAMPLED (`SwipeActionsBox` line 244, `SwipeAction` class line 111, action factories) | Per-row swipe to queue, play next, download. Depends on Mochy queue and download APIs. |
| Container transform | `ui/component/ContainerTransform.kt` (445) | SAMPLED (`containerTransformSource`, `containerTransformTarget`, `armContainerTransformKey`) | Shared-element style transition from list card to player. |
| Shared element | `ui/component/SharedElementTransition.kt` (44) | SAMPLED | — |
| Page wipe | `ui/component/PageWipe.kt` (282) | SAMPLED | — |
| Press / touch feedback | `ui/component/Press3D.kt` (88), `TouchFeedback.kt` (213), `MochyHaptics.kt` (331) | SAMPLED | Haptic feedback used in 69 files. |
| Glass kit | `ui/component/GlassKit.kt` (819), `ModuleGlass.kt` (233), `GlFallbackEngine.kt` (1,031), `GlFallbackSurfaces.kt` (938), `FrostedGlass.kt` (190) | SAMPLED | Custom GL fallback. Large and bespoke. |
| Bottom sheet / popup | `ui/component/BottomSheet.kt` (1,248), `PopupSheet.kt` (910), `SheetHandle.kt` (177), `PlaylistSheetKit.kt` (582) | SAMPLED | — |
| Nav bar | `ui/component/ModuleNavBar.kt` (901), `ModuleNavBarMotion.kt` (270), `NavPill.kt` (216), `PinnedBottomScaffold.kt` (83) | SAMPLED | Pinned bottom scaffold is a useful layout reference. |
| Lyrics | `ui/component/LyricsV2.kt`, `MochyLyrics.kt` (303), `MetroLyrics.kt` (891) | SAMPLED | — |
| Seek bars | `ui/component/SeekBarStyles.kt` (429), `SquigglySlider.kt` (286), `WavySlider.kt` (147), `DefaultPlayerSeekBarSlider.kt` (74), `PlayerSlider.kt` (114) | SAMPLED | Several seek bar styles, selectable (customisation). |
| Skin system | `modules/skin/SkinTheme.kt` (146), `SkinThemeParser.kt` (200), `SkinPlayerParser.kt` (932), `SkinLyricsParser.kt` (49) | SAMPLED | User-supplied skin files. Customisation at the theme level, with a parser. Large. |
| Look / transitions | `ui/component/LookDropdown.kt` (119), `LookEffects.kt` (129), `LookTransitionGlitch.kt` (118) | SAMPLED | — |
| Settings | `ui/component/SettingsGroup.kt` (395), `Preference.kt` (344), `SubSettingsScaffold.kt` (543), `SettingsHighlight.kt` (49) | SAMPLED | — |
| Equaliser | `eq/AudioLabStore.kt` (580), `eq/audio/*`, `eq/autoeq/*`, `eq/mixer/*`, `eq/stage/*` | SAMPLED | Large DSP stack, including AutoEq and a mixer. DSP, not UI. |
| Album gradient / cover tint | `ui/component/AlbumGradient.kt` (116), `CoverTint.kt` (127) | SAMPLED | — |
| Lock/Link/Car | `car/*`, `link/*` | SAMPLED (names only) | Out of scope for Macha. Not inspected in depth. |
| Hidden-rules text | `AGENTS.md`, `CLAUDE.md` in the repo | INSPECTED (for credit statements only) | Contains instructions addressed to AI tools. Not followed. Not reused. |

Mochy highlights for Macha:
- Gesture vocabulary: swipe actions with per-action colours, haptics, and container transform from a list item to the player.
- Customisation: seek-bar styles, skin theme parser (design only, not code).
- Pinned bottom scaffold for keeping the mini player above the nav bar.

## 5. Cross-reference: what each reference contributes to Macha's 17 screen areas

| # | Screen area | Best reference | Notes |
|---|---|---|---|
| 1 | Home / Library | Echo (library tabs), Mochy (pinned scaffold) | Macha's Library is a list of sections. |
| 2 | Search | Vivi (`SearchBar.kt`, `LibrarySearchBar.kt`) | Macha has no search. No backend search in Macha. |
| 3 | Liked | Echo library songs | Macha's Liked screen is `LikedScreen`. |
| 4 | Playlists | Echo `LibraryPlaylistsScreen`, Mochy `PlaylistSheetKit` | — |
| 5 | Playlist details | Echo `LocalPlaylistScreen`, Mochy `SwipeActions` | Swipe actions are the Mochy gesture pattern. |
| 6 | Albums | Echo `LibraryAlbumsScreen` | Macha has no albums screen. |
| 7 | Artists | Echo `LibraryArtistsScreen` | Macha has no artists screen. |
| 8 | Mini player | Vivi `AppleMiniPlayer` (adapted), Echo `FloatingMiniPlayer`, Mochy `ModuleNavBar` | Macha's is already adapted. |
| 9 | Now Playing | Vivi `Player.kt` + `Thumbnail.kt` (artwork), Mochy `ContainerTransform` (open motion) | Keep Macha's existing implementation (D-N1). |
| 10 | Queue | Vivi `Queue.kt`, Echo `Queue.kt` | Reorder via `moveInQueue` exists in playback. |
| 11 | Lyrics | Vivi `MetroLyrics`, Echo `PlayerSyncedLyricsView`, Mochy `LyricsV2` | Macha uses `LyricTrack`; synced rendering unverified. |
| 12 | Equaliser | Echo `EqScreen` + `AxionEqScreen`, Mochy `SeekBarStyles` (UI only) | DSP exists in Macha (`DspController`). UI absent. |
| 13 | Settings | Echo `Preference.kt`, Vivi `Material3SettingsGroup`, Mochy `SettingsGroup` | — |
| 14 | Playback settings | Mochy `SubSettingsScaffold` | — |
| 15 | Audio / output settings | Echo `EqScreen`, Mochy `AudioLabStore` UI | — |
| 16 | Onboarding / permissions | Echo `WelcomeDialog.kt`, Macha `Permissions.kt` | Macha has runtime permission code, no onboarding UI. |
| 17 | Dialogs, sheets, menus | Echo `BottomSheet.kt`, Mochy `PopupSheet.kt`, Vivi `EnumDialog` | — |

## 6. Corrections to earlier Macha documents

- `docs/UI_AUDIT.md` row "Tap to open Now Playing": **change from NOT IMPLEMENTED to COMPLETE**, citing `miniPlayerTapOpensNowPlayingAndBackClosesIt`.
- `docs/SOURCE_MANIFEST.md`: states "Bar taps are not wired". Stale; needs an update in the same commit as the next adaptation change.
- `docs/COMPLIANCE.md` §3 says "No code copying — clean-room approach", while `SOURCE_MANIFEST.md` records an adapted file. The two statements conflict and need reconciling (see licence audit).
- `docs/V1_IMPLEMENTATION_PLAN.md` M0.2 says minSdk 26 is planned; `app/build.gradle.kts` is still 24.

## 7. Top findings

1. Macha's UI is small (~2,800 lines in the app layer). Reference screens are 1,000–5,000 lines each and tied to their own playback and provider code. **Reimplement the screen structure; adapt small, self-contained components only.**
2. The reference UI code is GPL-3.0 (see licence audit). Macha is GPL-3.0-or-later, so GPL reuse is licence-compatible, but **every adapted file must carry its original header, be listed in `SOURCE_MANIFEST.md`, and be attributed**. The Apache-2.0 backdrop code in Echo has its own notice requirements.
3. The biggest gap in Macha's UI is absent screens (Search, Albums, Artists, Settings, Equaliser, Onboarding, Queue as a dedicated screen). Those need design and state work, not copying.
4. The Gradle minSdk discrepancy (24 in code, 26 approved) is a real conflict. It must be resolved before any reused code that assumes API 26+ is merged.
5. Macha has `ArtworkPalette` and a glass system already. The reference artwork blur (Vivi) and the glass gate (Echo) are the strongest visual references, and both are small enough to rewrite cleanly.

## 8. Component matrix

Columns: **Ref** = reference project (Vivi / Echo / Mochy). **Path** is relative to the reference repo's `app/src/main/kotlin/`. **Inspected**: INSPECTED (body read), SAMPLED (signatures or structure read), LISTED (file name and size only). **Licence**: header found in the file, or repo-level GPL-3.0 only (see licence audit §3). **Compat** is against Macha's current stack (Compose BOM 2024.12, Media3 1.4.1, Haze 1.1.1, Coil 3.0.4, minSdk 24 in code / 26 approved). **Decision**: Reuse (copy with header), Adapt (copy then change, with manifest entry), Reimplement (write new code from the pattern), Reject.

| # | Ref | Path (file) | Class / composable | Inspected | Dependencies | Licence | Compat | Decision | Reason |
|---|---|---|---|---|---|---|---|---|---|
| C1 | Vivi | `ui/player/backdrop/ArtworkBlurEngine.kt` | `rememberArtworkBlurBitmap`, `applyBoxBlur`, `boxBlurPass` | INSPECTED | Android `Bitmap`, Coil 3 (`coil3.imageLoader`, `toBitmap`), Compose runtime | GPL-3.0 header (Vivi) | Good: Coil 3 is in Macha; no Haze; works below API 31 | **Adapt** | Self-contained artwork blur; fills the missing Now Playing backdrop; no playback coupling. |
| C2 | Vivi | `ui/player/backdrop/PlayerBlurBackdrop.kt` | `PlayerBlurBackdrop` composable | INSPECTED | C1, Compose `Crossfade`, `Brush` | GPL-3.0 header | Good | **Adapt** | Crossfade on track change plus dark scrim, which is the legibility rule Macha needs. Reduce-motion must be added. |
| C3 | Vivi | `ui/player/AppleMiniPlayer.kt` | `AppleMiniPlayer` | SAMPLED (already adapted) | Vivi `PlayerConnection` (removed in Macha) | GPL-3.0 header kept | Done | **Adapt (done)** | Already in Macha as `LunaMiniPlayer.kt`. Manifest item 1. |
| C4 | Vivi | `ui/player/Player.kt` (5,179 lines) | `Player` and helpers | SAMPLED | Vivi playback, YouTube, Cast, Listen Together | GPL-3.0 header | Poor | **Reject** | Too large and coupled; use as design reference only. |
| C5 | Vivi | `ui/player/Thumbnail.kt` (1,121) | artwork carousel | SAMPLED | Vivi player state, `ThumbnailSnapUtils` | GPL-3.0 header | Medium | **Reimplement** | Carousel pattern (swipe between artworks); rewrite on Macha `LunaArtwork`. |
| C6 | Vivi | `ui/player/Queue.kt` (1,448) | queue list with reorder | SAMPLED | Vivi queue model, Reorderable library | GPL-3.0 header | Medium (`sh.calvin.reorderable` 3.0.0 vs Macha has 2.1.1 in catalogue) | **Reimplement** | Reorder interaction pattern only; Macha's `moveInQueue` already exists. |
| C7 | Vivi | `ui/component/Lyrics.kt` (3,364), `MetroLyrics.kt` (901), `player/lyricsanimation/*` | lyric views and animation | SAMPLED | Vivi lyric providers, LyricClock | GPL-3.0 header | Poor | **Reject** (code); idea for line animation | Tied to Vivi providers; Macha has `LyricTrack`. |
| C8 | Vivi | `ui/component/shimmer/ShimmerHost.kt` (+ 4 placeholders) | shimmer host and placeholders | INSPECTED (`ShimmerHost`) | `com.valentinilk.shimmer` | GPL-3.0 header | Good | **Reimplement** | Macha already has `LunaLoadingBlock`; no need to copy. |
| C9 | Vivi | `ui/component/PlayerSlider.kt` (139) | seek slider | SAMPLED | Compose Material | GPL-3.0 header | Good | **Reimplement** | Macha's `SeekBar` already implements drag-then-commit; keep Macha's logic. |
| C10 | Vivi | `ui/component/AlbumGradient.kt` (100) | album gradient | SAMPLED | Palette | GPL-3.0 header | Good | **Reimplement** | Macha has `ArtworkPalette`; use that. |
| C11 | Vivi | `ui/component/Material3SettingsGroup.kt` (415), `ExpressiveSettingGroup.kt` (190) | settings group rows | SAMPLED | Material 3 | GPL-3.0 header | Good | **Reimplement** | Pattern for `LunaSettingsRow`. |
| C12 | Vivi | `ui/component/BottomSheet.kt` (357), `BottomSheetMenu.kt` (156) | bottom sheet and menu | SAMPLED | Material 3 | GPL-3.0 header | Good | **Reimplement** | Build `LunaSheet` on Material 3 `ModalBottomSheet`. |
| C13 | Vivi | `ui/component/Dialog.kt` (382), `CreatePlaylistDialog.kt` (135), `EnumDialog.kt` (68) | dialogs | SAMPLED | Material 3 | GPL-3.0 header | Good | **Reimplement** | Macha already has `PlaylistNameDialog` and `ConfirmDialog`. |
| C14 | Vivi | `ui/component/SearchBar.kt` (249), `LibrarySearchBar.kt` (164) | search bar | SAMPLED | Vivi search state | GPL-3.0 header | Medium | **Reimplement** (if D-UI-7 approved) | Local filter only. |
| C15 | Vivi | `eq/EqualizerService.kt` (170), `eq/audio/CustomEqualizerAudioProcessor.kt` (313) | EQ service and processor | SAMPLED | Media3 processors | GPL-3.0 header | Medium | **Reject** | DSP. Out of scope for UI work and must not replace Macha's DSP. |
| C16 | Vivi | `ui/player/PlaybackError.kt` (174) | playback error UI | LISTED | Playback error state | GPL-3.0 header (not checked) | Blocked | **Reject for now** | Macha has no playback-error signal (`Listener` has no `onPlayerError`). Needs a playback change, which is out of scope. |
| E1 | Echo | `ui/component/GlassEffect.kt` (194) | `liquidGlass` modifier, `isGlassSupported` | INSPECTED | Backdrop library (E2), runtime shaders, `Build.VERSION_CODES.S` gate | GPL-3.0 header | Poor: API 31+ only; Macha's blur tier is already API 31 | **Reject** (code); idea for the API gate | Macha's `LunaGlassSurface` and `GlassTierPolicy` already cover this. |
| E2 | Echo | `ui/component/backdrop/**` (~40 files, vendored) | shader backdrop engine | SAMPLED | Shaders, RenderEffect, Compose | **Apache-2.0** (vendored). Upstream URL dead (`Kyant0/backdrop` not found); live repo is `Kyant0/AndroidLiquidGlass` | Poor | **Reject for now** | Upstream unverified; large; API 31+. Revisit only if the owner wants a shader glass. |
| E3 | Echo | `ui/component/FloatingNavBar.kt` (278), `FloatingNavigationToolbar.kt` (796) | floating nav | SAMPLED | `ExperimentalSharedTransitionApi` | GPL-3.0 header | Medium | **Idea only** | Macha keeps the three-tab bottom bar (D-N2). |
| E4 | Echo | `ui/component/floatingtabbar/FloatingTabBar.kt` (1,158) | floating tab bar | LISTED | — | GPL-3.0 header (not checked) | Poor | **Reject** | Same reason as E3. |
| E5 | Echo | `ui/screens/equalizer/EqScreen.kt` (386) | `EqScreen`, `EqScreenContent`, `EQProfileItem`, `NoEqualizationItem` | SAMPLED | `EQViewModel`, `EQState`, Echo DSP | GPL-3.0 header (not checked in this file) | Medium | **Reimplement** | Layout pattern (presets list, "none" item); binds to Macha's `DspController`. |
| E6 | Echo | `ui/screens/equalizer/axion/AxionEqScreen.kt` (773), `CircularEqControl.kt` (210), `AutoEqBottomSheet.kt` (155) | advanced EQ, circular control, AutoEq | SAMPLED | Echo AutoEq and DSP | Not checked | Poor | **Reject for v1** | Scope (D-UI-4). |
| E7 | Echo | `ui/player/PlayerSyncedLyricsView.kt` (176) | synced lyric view | SAMPLED | Echo lyric model | Not checked | Medium | **Reimplement** | Synced-line pattern; Macha's `LyricTrack.lineIndexAt` is the model. |
| E8 | Echo | `ui/component/Items.kt` (1,865) | list items | SAMPLED | Echo models, Coil | Not checked | Poor (size) | **Reimplement** | Pattern for `LunaSongRow`. |
| E9 | Echo | `ui/component/Preference.kt` (347) | preference rows | SAMPLED | Echo prefs | Not checked | Medium | **Reimplement** | Pattern for `LunaSettingsRow`. |
| E10 | Echo | `ui/screens/WelcomeDialog.kt` (330) | first-run dialog | SAMPLED | Echo prefs | Not checked | Medium | **Reimplement** | Idea for the one-card first run (not multi-page). |
| E11 | Echo | `ui/screens/library/LibraryScreen.kt` (622) | library tabs | SAMPLED | Echo library models | Not checked | Poor | **Idea only** | Macha's library is one list until Albums and Artists exist. |
| E12 | Echo | `ui/component/shimmer/ShimmerHost.kt` | shimmer | INSPECTED | — | **No licence header; package `echo.music.iad1tya`** | — | **Reject** | Provenance uncertain; Macha has its own loading block. |
| E13 | Echo | `dsp-core/*`, `audio-dsp/*` | `BiquadFilter`, `ParametricEQ`, `ParametricEQParser`, `FilterType`, `DspController` | SAMPLED (diff of 5 files) | Echo DSP | GPL-3.0 (repo) | Same domain as Macha | **Reject** (no change) | Macha's DSP must be preserved (user constraint). Provenance question open (licence audit §5.1). |
| E14 | Echo | `ui/component/AppNavigation.kt` (349), `screens/NavigationBuilder.kt` (720) | nav graph | SAMPLED | Navigation Compose | GPL-3.0 header | Poor | **Reject** | Macha uses a `when(tab)` shell and has no nav graph. |
| M1 | Mochy | `ui/component/SwipeActions.kt` (763) | `SwipeActionsBox`, `SwipeAction`, `queueSwipeAction`, `playNextSwipeAction`, `downloadSwipeAction` | SAMPLED (structure, action factories) | Mochy queue, download, `Toast`, `androidx.annotation` | **No file header**; repo GPL-3.0 | Medium | **Reimplement** (pattern) | Gesture vocabulary only. Macha's queue and playback actions differ. Adapt would need attribution and dependency removal (licence audit L7). |
| M2 | Mochy | `ui/component/ContainerTransform.kt` (445) | `containerTransformSource`, `containerTransformTarget`, `armContainerTransformKey` | SAMPLED | Global registry state | **No header** | Medium | **Idea only** | Open-motion idea for Now Playing; global state is not acceptable in Macha's design. |
| M3 | Mochy | `ui/component/SharedElementTransition.kt` (44) | shared element helper | LISTED | Compose shared transition | No header | Medium | **Idea only** | Same as M2. |
| M4 | Mochy | `ui/component/Press3D.kt` (88), `TouchFeedback.kt` (213), `MochyHaptics.kt` (331) | press feedback, haptics | SAMPLED | Platform haptics | No header | Good | **Reimplement** | Use Android `HapticFeedback` on commit only. |
| M5 | Mochy | `ui/component/GlassKit.kt` (819), `GlFallbackEngine.kt` (1,031), `GlFallbackSurfaces.kt` (938), `FrostedGlass.kt` (190) | custom glass and GL fallback | SAMPLED | GL, bespoke | No header | Poor | **Reject** | Duplicates Macha's tiered glass; large GL code is a maintenance risk. |
| M6 | Mochy | `ui/component/SeekBarStyles.kt` (429), `SquigglySlider.kt` (286), `WavySlider.kt` (147) | seek bar styles | SAMPLED | Compose | No header | Good | **Idea only** | Customisation idea; keep Macha's default bar. |
| M7 | Mochy | `ui/component/PinnedBottomScaffold.kt` (83) | pinned bottom layout | SAMPLED | Compose | No header | Good | **Reimplement** | Keeps mini player above the bar; Macha does this today with `miniClearance`. |
| M8 | Mochy | `ui/component/SubSettingsScaffold.kt` (543), `SettingsGroup.kt` (395) | settings scaffold and groups | SAMPLED | Mochy prefs | No header | Medium | **Reimplement** | Pattern for Settings and Playback settings. |
| M9 | Mochy | `ui/component/SheetHandle.kt` (177) | sheet handle | LISTED | — | No header | Good | **Reimplement** | Trivial; Material 3 provides a handle. |
| M10 | Mochy | `ui/component/HeroCarousel.kt` (2,155), `ModuleNavBar.kt` (901) | hero carousel, module nav | LISTED | Mochy modules | No header | Poor | **Reject** | Module concept is not Macha's; out of scope. |
| M11 | Mochy | `modules/skin/*` (SkinTheme 146, SkinThemeParser 200, SkinPlayerParser 932) | skin system | SAMPLED | Skin file format | Repo GPL-3.0 | Poor | **Reject for v1** | Product decision; large format parser. |
| M12 | Mochy | `eq/AudioLabStore.kt` (580), `eq/autoeq/*`, `eq/mixer/*`, `eq/audio/*` | DSP stack | SAMPLED | Media3, native code | Repo GPL-3.0 | Poor for UI | **Reject** | DSP, not UI. Out of scope. |
| M13 | Mochy | `AGENTS.md`, `CLAUDE.md` | AI-tool rules | INSPECTED (credit lines only) | — | Repo text | — | **Reject** | Instructions to AI tools; not followed. Not code. |
