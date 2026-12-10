# Luna source-level UI integration report (Milestone A and B input)

Status: **research deliverable, awaiting review.** No UI code has been changed for this report.
Scope: static reading of the source of Echo Music, Vivi Music and Mochy Music, and of Luna's current
code. Nothing here was built, run or listened to. Each claim below comes from a file that was read,
and the file path is given so it can be checked.

## 0. Method and snapshot

| Project | Clone (depth 1) | Licence | Kotlin files | Compose files |
|---|---|---|---|---|
| Echo Music (`EchoMusicApp/Echo-Music`) | `1be767c` | GPL-3.0 (`LICENSE`) | 912 | 240 |
| Vivi Music (`vivizzz007/vivi-music`) | `66cae8d` | GPL-3.0 (`LICENSE`) | 646 | 213 |
| Mochy Music (`realidkroo/Mochy-Music`) | `2769248` | GPL-3.0 (`LICENSE`) | 1469 | 666 |

Upstream libraries checked directly:

| Library | Source | Licence | minSdk |
|---|---|---|---|
| Haze (`dev.chrisbanes.haze`) | `chrisbanes/haze` `0810060`; latest tag `2.2.0` | Apache-2.0 | 24 (`gradle/build-logic/.../Versions.kt`) |
| Kyant backdrop module | `Kyant0/AndroidLiquidGlass` `e09a0cb` (module `backdrop/`) | Apache-2.0 | 21 (`backdrop/build.gradle.kts`) |

Luna baseline: `main` at `5f3ff5b` and the branch head at the time of writing (see `git log`).

## 1. Best actual UI components, by repository

### Echo Music: primary visual direction (Liquid Glass)

| Component | Original path (under `app/src/main/kotlin/com/music/echo/`) | Size | Notes |
|---|---|---|---|
| Glass modifier and config | `ui/component/GlassEffect.kt` | 194 lines | `Modifier.liquidGlass(config, shape, applyEdgeEffects, blurRadiusDp)`. Config model (`GlassEffectConfig`), per-component switches (`GlassComponent.PLAYER / MINI_PLAYER / NAV_BAR`), resolution scaling, and API gating (`isGlassSupported()` = API 31+). This is the most reusable piece of design logic. |
| Backdrop engine (vendored) | `ui/component/backdrop/Backdrop.kt`, `BackdropEffectScope.kt`, `DrawBackdropModifier.kt` (425 lines), `Platform.kt`, `RuntimeShader.kt`, `RuntimeShaderCache.kt` | ~697 lines total | Vendored from Kyant's backdrop library (Apache-2.0). Provides blur, lens refraction, highlight and shadow through `RenderEffect` and AGSL. See section 2 for the attribution problem. |
| Floating nav bar | `ui/component/FloatingNavBar.kt` | 231 lines | Glass pill nav, uses `ui/screens` routes. |
| Floating nav toolbar | `ui/component/FloatingNavigationToolbar.kt` | 767 lines | Larger toolbar version. |
| Full player | `ui/player/Player.kt` | 4,034 lines | `BottomSheetPlayer`, `InlineLyricsView`, `PlayerTopPill`, background video. Heavy coupling (see section 3). |
| Mini player | `ui/player/MiniPlayer.kt` | 1,442 lines | `MiniPlayer`, `NewMiniPlayer`, `LegacyMiniPlayer`, colour extraction. |
| Floating mini player | `ui/player/FloatingMiniPlayer.kt` | 311 lines | Swipe-thumbnail mini player. |
| Queue | `ui/player/Queue.kt` | 1,501 lines | `Queue(...)` with `sh.calvin.reorderable`. |
| Lyrics | `ui/component/Lyrics.kt` (1,749), `EchoMusicLyrics.kt` (377), `LyricsV2.kt`, `ui/player/PlayerSyncedLyricsView.kt` (170) | | Lyrics UI depends on the lyrics package (`LyricsUtils`, about 20 imports). |

Echo's visual direction is consistent with the brief: blur plus lens and a restrained tint, with separate
switches per surface, which avoids "glass everywhere".

### Vivi Music: functional components

| Component | Original path (under `app/src/main/kotlin/com/music/vivi/ui/`) | Size | Notes |
|---|---|---|---|
| Apple-style mini player | `player/AppleMiniPlayer.kt` | 441 lines | Uses Haze (`dev.chrisbanes.haze`) for blur. Good candidate for the Luna mini-player shell. |
| Floating nav | `component/FloatingNav.kt` | 267 lines | Uses Haze. |
| Mini player | `player/MiniPlayer.kt` | 1,204 lines | Coupled to Vivi's data layer (33 Vivi imports). |
| Full player | `player/Player.kt` | 5,179 lines | 89 Vivi imports. Too coupled to reuse as-is. |
| Queue | `player/Queue.kt` | 1,448 lines | 32 Vivi imports. |
| Lyrics | `component/Lyrics.kt` (3,364), `component/MetroLyrics.kt` (901) | | `Lyrics.kt` has 89 Vivi imports. |
| Home | `screens/HomeScreen.kt` | 1,886 lines | 59 Vivi imports. |
| Album | `screens/AlbumScreen.kt` | 1,136 lines | |
| Artist | `screens/artist/ArtistScreen.kt` | 1,102 lines | Uses `com.music.innertube` (streaming backend). |
| Library | `screens/library/LibraryMixScreen.kt` | 1,626 lines | |
| Local search | `screens/search/LocalSearchScreen.kt` | 300 lines | Smallest search screen with no streaming imports. Candidate. |
| Online search | `screens/search/OnlineSearchScreen.kt`, `SearchScreen.kt`, `OnlineSearchResult.kt` | | Use `com.music.innertube`. Not for Luna. |
| Equaliser | `screens/equalizer/axion/AxionEqScreen.kt` | 1,119 lines | Uses `racra.compose.smooth_corner_rect_library`, whose licence has not been checked. |

### Mochy Music: components and interaction research

| Component | Original path (under `app/src/main/kotlin/com/mochyy/mochymusic/`) | Size | Notes |
|---|---|---|---|
| Player sheet | `ui/player/BottomSheetPlayer.kt` | 2,377 lines | Large. Research value only. |
| Morphing cover | `ui/player/MorphingCover.kt` | 2,127 lines | Interaction research. |
| Glowing lyric line | `ui/player/LyricsGlowLine.kt` | 2,346 lines | Interaction research. |
| Lyrics screen | `ui/player/LyricsScreen.kt` | 1,050 lines | |
| Skin/style system | `ui/player/styles/StyleKit.kt` (911), `AlternatePlayerStyles.kt` (917), `SkinSurface.kt` (926), `ExpressiveText.kt` (1,132) | | A skin system is a feature Luna does not yet have. Do not adopt in this milestone. |
| GLES fallback glass | `ui/component/GlFallbackSurfaces.kt` | 938 lines | Own GLES 3.0 glass path for Android 12 and below. Not a library. High risk (section 5). |
| Touch feedback | `ui/component/TouchFeedback.kt` | 213 lines | Custom indication. Small and self-contained. Candidate for research. |
| Bottom sheet | `ui/component/BottomSheet.kt` (1,179), `PopupSheet.kt` (903) | | Settings and config sheets. |
| Navigation | `ui/screens/NavigationBuilder.kt` | 941 lines | Route builder. Research only. |
| Home | `ui/screens/HomeScreen.kt` | 1,961 lines | |
| Hero carousel | `ui/component/HeroCarousel.kt` | 2,122 lines | |
| Floating pill | `floating/PillWindow.kt`, `PillLook.kt`, `PillControls.kt` | | Uses `TYPE_APPLICATION_OVERLAY` windows; the manifest requests `SYSTEM_ALERT_WINDOW` (confirmed). **Excluded**: out of scope and a privacy-sensitive permission. |

## 2. Reuse and licence assessment

| Source | Licence | What Luna may do | Obligation |
|---|---|---|---|
| Echo, Vivi, Mochy source | GPL-3.0 | Reuse or adapt, because Luna is GPL-3.0-or-later | Keep licence headers and copyright notices. Mark modified files. Ship the licence. Provide source (the repository already does). |
| Haze (`dev.chrisbanes.haze`) | Apache-2.0 | Depend on it as a library. Apache-2.0 is GPL-3.0-compatible. | Keep the NOTICE if the library has one. Record the dependency in `NOTICE.md`. No vendoring needed. |
| Kyant backdrop (vendored in Echo) | Apache-2.0 | Reuse the code. Keep the Apache-2.0 header and any NOTICE. | Echo's header links to `github.com/Kyant0/backdrop`, which returned "not found". The real upstream is `Kyant0/AndroidLiquidGlass`. Echo's copy also changed the original ("to add a backdrop resolution"), and those changes are not documented. |

Points that need a decision:

1. **Attribution in Echo's headers.** Echo's `GlassEffect.kt` and `Player.kt` (and Vivi's `Player.kt`)
   say `vivimusic Project (C) 2026`. That is the copyright line on those files. Luna must keep
   every existing copyright line exactly as it is, and must not replace it with Luna's own line.
   Where Luna adapts a file, it adds its own copyright line below the original, and does not
   remove the original one.
2. **Shared lineage.** Echo and Vivi share 158 filenames under `ui/`, but no file is byte-identical.
   Echo's `ui/player/Player.kt` and Vivi's differ by roughly 8,500 changed diff lines. The
   relationship is not a simple copy, but it means the attribution must follow each file's own
   header and history, not a guess.
3. **Mochy's `AGENTS.md`** contains instructions addressed to AI coding tools (for example, asking
   them to add rules to a hidden file). Those instructions are not followed here. Separately, the
   file asks for Mochy credit to be kept on any fork or adaptation. That is a legitimate GPL-3.0
   attribution request, and Luna will credit Mochy in `NOTICE.md` for anything taken from it.
4. **Unknown licence:** `racra.compose.smooth_corner_rect_library` (used in Vivi's
   `AxionEqScreen.kt`). Do not depend on it until its licence is checked.

Not allowed under any option: copying screens whose data and state wiring cannot be reproduced
honestly, removing headers, or claiming a clean-room implementation for adapted code.

## 3. Component dependency analysis

Import counts were measured on each file. "Echo-internal" means imports from the application's own
packages, which are the cost of reuse.

| File | Lines | Own-app imports | Other coupling | Reuse verdict |
|---|---|---|---|---|
| Echo `ui/component/GlassEffect.kt` | 194 | 7 (`ui.component.backdrop`) | Compose, `MaterialTheme` | **Adapt.** Keep the config model and API gating. Rebind to Luna's preferences. |
| Echo `ui/component/backdrop/*` | ~697 | Internal only | Compose, `RenderEffect`, AGSL | **Integrate with licence headers**, or replace with Haze (section 4). |
| Echo `ui/component/FloatingNavBar.kt` | 231 | 5 (`ui.screens`, `ui.player`) | Glass modifier | **Adapt.** Replace the route type with Luna's. |
| Echo `ui/player/Player.kt` | 4,034 | 68 (components, theme, utils, menus, preferences) | `com.music.innertube` (streaming), video background | **Do not reuse as a whole.** Take layout ideas only. |
| Echo `ui/player/MiniPlayer.kt` | 1,442 | 32 (incl. `PlayerConnection`) | Coil | **Adapt** one variant. Replace `PlayerConnection` with Luna's `PlaybackConnection`. |
| Echo `ui/player/Queue.kt` | 1,501 | 29 | `sh.calvin.reorderable` | **Adapt.** Rebind to queue commands Luna already has. |
| Echo `ui/component/Lyrics.kt` | 1,749 | 70 (about 20 from `LyricsUtils`) | Coil | **Research.** Too coupled to the first pass. |
| Vivi `ui/player/AppleMiniPlayer.kt` | 441 | 14 | Haze | **Adapt** (preferred mini-player shell candidate). |
| Vivi `ui/component/FloatingNav.kt` | 267 | 2 | Haze | **Adapt** (preferred nav candidate). |
| Vivi `ui/screens/search/LocalSearchScreen.kt` | 300 | 22 | none outside Vivi | **Adapt.** Rebind to Luna's search. |
| Vivi `ui/screens/HomeScreen.kt` | 1,886 | 59 | Coil | **Research.** |
| Vivi `ui/screens/AlbumScreen.kt` | 1,136 | 32 | Coil | **Adapt** the layout. |
| Vivi `ui/screens/artist/ArtistScreen.kt` | 1,102 | 45 | `com.music.innertube` | **Adapt** the layout, remove the streaming part. |
| Vivi `ui/screens/library/LibraryMixScreen.kt` | 1,626 | 43 | Coil | **Research.** |
| Mochy `ui/component/TouchFeedback.kt` | 213 | 0 | Compose | **Adapt** if the interaction is wanted. Small. |
| Mochy `ui/component/GlFallbackSurfaces.kt` | 938 | 0 | GLES, `Handler`, `Surface` | **Do not adopt now** (section 5). |

Common dependencies needed by any adapted component: Coil 3 (already in Luna's catalog), Material 3,
and Compose animation. Haze is the only new library proposed.

## 4. Proposed Luna screen architecture

Luna already has the data and playback layers. The UI has to attach to them; it must not own state.

```
:app (UI shell)          app/ui/LunaApp.kt  -> NavHost (navigation-compose 2.8.5, already in catalog)
  Home / Songs / Albums / Artists / Playlists / Search / Settings / Downloads / Audio Lab
  Now Playing (full screen), Queue, Lyrics  (sheets or routes over the shell)
  MiniPlayer (bottom, above nav)           app/ui/MiniPlayer.kt
:core:design-system      theme/ (tokens, Color, Type), components/ (Glass surface, Artwork, EmptyState, Loading)
:core:domain            models + LibraryRepository + MusicSource (unchanged)
:core:data              Room + MediaStore scanner (unchanged)
:core:playback          PlaybackConnection.state (StateFlow) and commands (unchanged)
:core:audio-dsp         DspController (unchanged; UI wiring is new work)
:core:lyrics            LyricsRepository (unchanged)
```

Data each screen can use today:

| Screen | Data already available | Gap |
|---|---|---|
| Home / Discover | `recentlyPlayed`, `mostPlayed` | No recommendations UI yet (`core:recommendations` exists, not wired). |
| Songs | `songs()` | None. |
| Albums | `albums()` | Album detail needs a songs-by-album query. |
| Artists | `artists()` | Artist detail needs a songs-by-artist query. |
| Playlists | `playlists()`, add/remove/reorder | `playlists()` uses a one-shot `songIdsFor()` and does not re-emit on membership change. Known latent bug. Must be fixed before the screen goes live. |
| Now Playing | `PlaybackConnection.state` (track, position, format) | Seek and shuffle and repeat exist. Queue and sleep timer exist. |
| Mini player | `PlaybackConnection.state` | None. |
| Queue | `addToQueue`, `playNext`, `removeFromQueue`, `moveInQueue`, `seekToQueueItem` | None. |
| Lyrics | `LyricsRepository.lyricsFor`, `saveManualLyrics` | Synced-line highlighting needs a position subscription. |
| Search | `SearchResult` sealed type | **No query implementation.** Must be written. |
| Audio Lab / EQ | `DspController.setBaseEq`, `setBassBoostDb`, `setEnabled` | **No UI callers yet** (known). |
| Settings | DataStore dependency is in the catalog | No settings store or screens yet. |
| Downloads | nothing | **Not feasible as a real feature yet.** Luna plays local files. Downloads would need a source, storage policy and a legal review. Do not show a button for it. |

## 5. Proposed Liquid Glass design system

**Recommendation: use Haze as the blur layer, and use Echo's design rules.** Do not vendor the whole
backdrop engine yet.

Reasons:

- Haze is Apache-2.0, is a maintained library (latest tag `2.2.0`), and its minSdk (24) matches Luna's
  minSdk (24). Vivi already uses it for the same surfaces.
- Echo's vendored backdrop is an old copy with undocumented changes and a broken upstream link. It
  also needs API 31+ for glass and API 33+ for lens refraction.
- Mochy's GLES fallback is about 940 lines of hand-written GL with lifecycle code. It is hard to audit
  and it is not needed for a first version.

Luna's glass rules (proposed, for review):

| Token | Value (proposed) |
|---|---|
| Glass surfaces | Mini player, nav bar, and sheet headers only. Not every card. |
| Blur | Mini player 8 dp; nav 8 dp; full-screen player background 32 dp, with the artwork as the base. |
| Tint | Theme-adaptive surface colour at 40% opacity (Echo's default `surfaceOpacity`). |
| Text on glass | Always on a solid or tinted layer with a minimum 4.5:1 contrast. Never raw body text on blur. |
| Edge effects | Highlight rim on pills only. No drop shadow on large surfaces (Echo's own rule). |
| Fallback | Below API 31 (Haze blur unavailable): a solid tinted surface with the same shape. This is a deliberate visual downgrade, not a broken state. |
| User control | A toggle per surface (player, mini, nav), matching Echo's `GlassComponent` idea, plus a reduce-motion path already present in `LunaTheme`. |

Typography, spacing and icons stay Luna's own (`core/design-system/theme/Type.kt`, `Tokens.kt`).
Copy only the ideas, not the values, from Echo and Vivi.

## 6. Migration plan that preserves playback

The playback path is not changed by any milestone below. Each milestone is a separate commit set.

- **A. Audit (this report).** No code change. Output: this file.
- **B. Design-system architecture.** Add the glass surface wrapper in `:core:design-system` using Haze
  (or the fallback). Add the token file. Tests: unit tests for the config and the API gate
  (`requiredRuntimePermissions`-style pure functions). No playback change.
- **C. Foundational components.** Glass surface, artwork, empty and loading states (already partly in
  `LunaComponents.kt`). Verify with `ComponentsSmokeTest` and new component tests.
- **D. App shell.** `NavHost`, bottom nav, mini player on top of the shell. Verify that
  `AppStartupTest` and `PlaybackDeviceTest` still pass unchanged. Those tests are the playback guard.
- **E. Library screens** (Songs, Albums, Artists, Playlists). Use the existing repository flows. Fix
  `playlists()` re-emission first.
- **F. Full-screen player and queue.** Bind to `PlaybackConnection.state`. Queue actions must call the
  existing commands only.
- **G. Lyrics, search, Audio Lab, settings.** Search needs a query implementation first. Audio Lab
  needs `DspController` wired and tested (the setters currently have no UI callers).
- **H. Visual regression, accessibility, performance, device tests.** Screenshots from CI, plus the
  physical-device check. Note that screenshots are not proof of working behaviour.

Each milestone must: build (CI), run its unit and instrumented tests, keep the playback tests green,
capture screenshots from the app, record the files changed and their attributions, and be committed
only when verified.

## 7. Risks, conflicts and unresolved questions

1. **Glass on API 24–30.** Most of the glass look is unavailable below Android 12. Decide whether the
   solid fallback is acceptable to the product owner. Luna's minSdk stays at 24 unless a decision says otherwise.
2. **Echo's Player is 4,034 lines and depends on the streaming backend.** Reusing its layout means
   rewriting most of its state wiring. Estimate the effort before committing to it.
3. **Echo's vendored backdrop has no traceable diff** against Kyant's upstream. Either audit it, or use
   Haze, which avoids the question.
4. **Attribution headers.** The "vivimusic Project" copyright lines on Echo and Vivi files must stay as
   they are. Luna needs a clear rule for how adapted files are headed. Needs owner decision.
5. **Haze version.** Luna's catalog pins `haze 1.1.1`. Vivi uses `2.1.0` and upstream is at `2.2.0`.
   Choose one, and check it against Luna's Compose version before adding dependencies.
6. **Search has no backend.** Local search can be built from the Room data. Any online search is out of
   scope for Luna's local-first design, and must not be presented as available.
7. **Downloads has no backing feature.** Not to be shown until there is one.
8. **Mochy's floating pill** needs `SYSTEM_ALERT_WINDOW`, which the manifest requests. Excluded.
9. **Untested claims.** Nothing in this report has been built or run. Each adopted component needs a
   build, a test, and a screenshot before it is claimed.
10. **Audibility and lock-screen behaviour** remain for physical-device checks, as in
    `docs/VERIFICATION.md`.

## 8. Decisions requested before Milestone B

1. Approve Haze as the blur layer (recommended) versus vendoring the Kyant backdrop engine.
2. Approve the solid-surface fallback for Android 11 and below, or ask for a different minSdk.
3. Approve Vivi's `AppleMiniPlayer.kt` and `FloatingNav.kt` as the first adaptation candidates, with
   the Haze dependency.
4. Confirm the attribution rule for adapted files (keep original copyright lines; add Luna's line below).
5. Confirm that Downloads and Settings are deferred until their backing features exist.

---

# Milestone B: design-system architecture and mapping

Status: **design only. No UI code was written.** Awaiting review before Milestone C. Glass rendering
detail (Haze behaviour by API level, tiers, the Android 10 presentation) is in
`docs/GLASS_RENDERING.md`. Tokens are in `docs/DESIGN_SYSTEM.md`.

## B1. Decisions taken in this milestone

| # | Decision | Basis |
|---|---|---|
| D1 | **Haze 1.1.1** is the glass library for Milestones C–D. | It builds with Luna's current toolchain (Kotlin 2.0.21, AGP 8.7.3, Compose MP 1.7.1). Haze 2.2.0 needs Kotlin 2.4.21, AGP 9.5.3, Compose MP 1.13.0, which is a separate toolchain migration. |
| D2 | **Android 10 (API 29) and 11 use the `TONAL` tier** (scrim, gradient mask, tonal layering, highlight, depth). No blur. | Haze 1.1.1 draws no blur below API 31 (`RenderEffect.android.kt`, `HazeChildNode.kt:288`). Haze 2.x would blur on API 28–30 only through RenderScript, which is off by default there and has an unmeasured cost on API 29. |
| D3 | **AppleMiniPlayer: adapt**, not integrate. | It is 441 lines with coupling to Vivi's player connection, Cast, Listen Together, Vivi preferences, Vivi resources, and Haze 2 API. Only the layout and the gesture/animation logic are reusable. §B4. |
| D4 | **FloatingNav: adapt**, after AppleMiniPlayer. | It is presentational: it takes `currentRoute`, a list of items, and `onItemClick`. Its `Screens` type and `apple_library` drawable are Vivi-specific and must be replaced. §B4. |
| D5 | **Echo `GlassEffect.kt` is not reused** until the backdrop provenance is resolved. Luna writes its own glass modifier on top of Haze. | §B5. |
| D6 | **Mochy `GlFallbackSurfaces.kt` is not adopted.** No upstream attribution, and a licence review is required first. The user has not decided. | Standing rule. |
| D7 | **Downloads are deferred.** No download entry in navigation, player, or settings. | Standing rule. |
| D8 | **Settings start with real preferences only** (glass tier override, reduce transparency, density, accent). Each one must change real behaviour when Milestone G lands. | Standing rule. |

## B2. Design-system architecture

Layers, from lowest to highest. A layer may depend only on layers below it.

```
:app  (LunaApp shell, navigation graph, feature screens while they are in :app)
  │
  ├── glass      (Milestone C)  LunaGlassSurface, GlassTier, LunaGlassState, Haze wiring
  ├── components (Milestone C)  LunaTopBar, LunaFloatingNav, LunaMiniPlayer, LunaArtwork,
  │                             LunaEmptyState, LunaErrorState, LunaLoadingState, LunaSwitch,
  │                             LunaSegmented, LunaSlider, LunaSheet, LunaSettingRow
  ├── theme      (exists)       LunaTheme, LunaDarkScheme/LunaLightScheme, LunaTypography,
  │                             LunaSpacing, LunaRadius, LunaShapes, LunaMotion, UiDensity
  └── tokens     (exists)       Color.kt, Type.kt, Tokens.kt
```

Rules:

- All of `glass`, `components` and `theme` live in `:core:design-system`. The module is already
  minSdk 24 and has no playback dependency.
- `:core:design-system` must not import any `com.luna.app` or playback type. Components take plain
  values (`title`, `artwork: Any?`, `isPlaying`, lambdas). They never read `PlaybackController`.
- Glass tier is computed once, from `Build.VERSION.SDK_INT` and the user preference, and provided
  with `LocalGlassTier`. Components read the tier. They do not check the SDK.
- The Haze source (`HazeState`) is created once in the app shell and provided with
  `LocalHazeState`. Only the shell and the mini player/nav bar read it.
- Feature screens own their own ViewModels and state. They use components. They do not use Haze
  directly.

Module placement does not change. A new `:core:design-system` package layout for Milestone C:

```
core/design-system/src/main/kotlin/com/luna/core/designsystem/
  theme/      Color.kt Type.kt Tokens.kt LunaTheme.kt (existing)
  glass/      GlassTier.kt  GlassTierPolicy.kt (pure, testable)  LunaGlassSurface.kt  GlassHighlight.kt
  components/ LunaTopBar.kt LunaFloatingNav.kt LunaMiniPlayer.kt LunaComponents.kt (has LunaArtwork)
              LunaStates.kt (empty/error/loading)  LunaSettingRow.kt LunaSegmented.kt
```

## B3. Component dependency and source mapping

Every reusable component, its source, its dependencies and its decision. "Source" paths are inside
the cloned repositories at the commits named in §1 of this report.

### B3.1 Vivi `AppleMiniPlayer.kt`

| Field | Value |
|---|---|
| Repository and path | `vivizzz007/vivi-music` (`66cae8d`) · `app/src/main/kotlin/com/music/vivi/ui/player/AppleMiniPlayer.kt` |
| Name | `AppleMiniPlayer` (Composable) |
| Size | 441 lines |
| Framework | Jetpack Compose, Material 3 |
| Glass | Haze 2.x: `HazeInput.Sources(hazeState!!)`, `Modifier.hazeBlur`, `blurRadius(18.dp)`, tint alpha 0.65 |
| Resources | drawables `ic_player_play`, `ic_player_pause`, `ic_player_next`, `cast_connected`, `volume_up`, `volume_off`, `replay`; string `error_playing` |
| Coupling, removed or replaced | `LocalPlayerConnection`, `playerConnection.service.castConnectionHandler` (Cast: **dropped**), `LocalListenTogetherManager` (Listen Together: **dropped**), `manualSkipToNextWithCrossfade` / `…PreviousWithCrossfade` (Vivi crossfade: **dropped**; Luna uses `next()`/`previous()`), `rememberPreference` / `rememberEnumPreference` (**replaced** by Luna's own preference store), `isLetterboxedYtThumbnail` (YouTube-specific: **dropped**), `com.music.vivi.ui.component.Icon` (**replaced** by Material icons) |
| Reusable | Swipe-offset `Animatable` with spring, `detectHorizontalDragGestures` logic, `basicMarquee` title, `AsyncImage` artwork layout, the three-control row |
| Navigation and state | Reads `LocalNavHazeState`; state from `PlayerConnection` (replaced by Luna `NowPlaying` from `LibraryViewModel.playbackState`) |
| Header and history | Header "vivimusic Project (C) 2026 / GPL-3.0" on HEAD; authors from git log: `vivizzz007` (10 commits, plus one as "vivi"), `DavidPv07` (1). The GPL header was added across the codebase by `0c94fdc0` (2026-09-27, "add GPL-3.0 license header to all Kotlin source files"). The header names no individual copyright holder, so **none is invented here**. Attribution in Luna will name the repository and the commit range, and keep the original header in the file. |
| Licence | GPL-3.0 (Vivi). Luna is GPL-3.0-or-later, so adaptation is licence-compatible. |
| Decision | **Adapt.** New file `LunaMiniPlayer.kt` in `:core:design-system`. Keep the Vivi header with an added adaptation note. Haze blur through Luna's glass tier. |

### B3.2 Vivi `FloatingNav.kt`

| Field | Value |
|---|---|
| Repository and path | `vivizzz007/vivi-music` (`66cae8d`) · `app/src/main/kotlin/com/music/vivi/ui/component/FloatingNav.kt` |
| Name | `FloatingNavigationBar` (Composable), private `FloatingNavItem`, `isRouteSelected` |
| Size | 267 lines |
| Framework | Compose, Material 3; `animateDpAsState`, `animateColorAsState` for the selection indicator |
| Glass | Haze 2.x `hazeBlur` on a `CircleShape` pill; tint `containerColor` alpha 0.65; fallback is a plain background |
| Resources | `R.drawable.apple_library` (Vivi asset; **not reused**, Luna supplies its own icon); string resources through `Screens` |
| Coupling | `com.music.vivi.ui.screens.Screens` (route type), `com.music.vivi.R`. The rest is presentational. |
| Reusable | Selection indicator animation, route-prefix matching (`currentRoute.startsWith("$route/")`), slim and full tab widths, optional search long-press |
| Licence and header | GPL-3.0; header "vivimusic Project (C) 2026" on HEAD. Authors from git log: `vivizzz007` (3 commits). |
| Decision | **Adapt.** Replace `Screens` with Luna's typed destinations. Replace the icon. Remove the search long-press until Search exists (Milestone G). |

### B3.3 Echo `GlassEffect.kt` (not reused)

| Field | Value |
|---|---|
| Repository and path | `EchoMusicApp/Echo-Music` (`1be767c`) · `app/src/main/kotlin/com/music/echo/ui/component/GlassEffect.kt` |
| Package | `echo.music.iad1tya.ui.component` |
| Depends on | vendored `backdrop/` (claimed Kyant0, Apache-2.0, upstream `v2.0.0` **not reachable**: `Kyant0/backdrop` returned "repository not found"), and `haze 1.0.2` |
| History | 5 commits. The first, `e205685` (2026-08-28), is a squashed "Initial commit of Echo Music" with no contributor credit. Later commits, including `57f05a3` (2026-12-07), are by the Echo maintainer. |
| Headers | `GlassEffect.kt`: "vivimusic Project (C) 2026, GPL-3.0". `backdrop/*.kt`: Kyant0 copyright lines (`Backdrop.kt`, `DrawBackdropModifier.kt`, `RuntimeShader.kt`). |
| Decision | **Not reused.** Reason: the vendored `backdrop` code's upstream cannot be verified, so its licence and copyright cannot be confirmed. `GlassEffect.kt` itself inherits that uncertainty. Luna builds its glass on Haze (Apache-2.0, verified upstream) instead. Echo remains the design reference for the visual principles only: layered translucency, highlight rim, soft depth. |
| Action to resolve | Ask the Echo maintainers, through an issue, for the upstream source of `backdrop/`. Until an answer exists, Luna must not copy `backdrop` or the shader code. |

### B3.4 Haze (library dependency)

| Field | Value |
|---|---|
| Repository | `chrisbanes/haze` · Apache-2.0 |
| Version chosen | **1.1.1** (`0cd75ba`). Catalog currently lists `haze-blur` 1.1.1, which **does not exist** in 1.1.1. Milestone C removes it and uses `dev.chrisbanes.haze:haze`. |
| Alternative | 2.2.0 (`0810060`): needs a toolchain upgrade. See D1. |
| Decision | **Integrate directly** as a dependency. |

### B3.5 Mochy `GlFallbackSurfaces.kt`

| Field | Value |
|---|---|
| Repository and path | `realidkroo/Mochy-Music` (`2769248`) · `GlFallbackSurfaces.kt` (938 lines, GLES 3.0) |
| Licence | GPL-3.0. **Header has no upstream attribution**; the file's authorship is unknown. |
| Decision | **Not adopted.** Requires a licence review. The Android 10 presentation in `GLASS_RENDERING.md` §3 is designed without it. The user has not decided on this file. |

### B3.6 Mochy and Echo components studied, not yet mapped to files

Used for research only in this milestone; each becomes a row in the manifest only when its code is
adapted in a later milestone.

| Area | Source | Note |
|---|---|---|
| Navigation architecture | Mochy `ui/` structure | Interaction patterns only. |
| Library and source UI | Vivi library/album/artist layouts | Mapped in Milestone E. |
| Full-screen player layout | Vivi `Player.kt` (5,179 lines, 89 Vivi imports), Mochy `BottomSheetPlayer.kt` (2,377) | Too coupled to copy. Milestone F: re-derive structure from state, borrow layout ideas only. |
| Lyrics | Vivi `Lyrics.kt` (3,364), Echo karaoke | Milestone G. Multi-provider lyrics already exists in Luna's `:core:lyrics`. |
| Queue | Vivi `Queue.kt` (1,448) | Milestone F. |
| Search | Vivi search screens | Milestone G. |

## B4. Mini-player integration plan (Milestone D)

**Current Luna state (verified in `MiniPlayer.kt` and `LunaApp.kt`):** a Material `Surface` in a
`Scaffold` `bottomBar`, a 44 dp artwork, title, artist, play/pause and next. It is shown only while
a song is loaded. It is not glass. The shell is a single `LibraryScreen` with no navigation.

**Target:**

1. `LunaMiniPlayer` in `:core:design-system`, with parameters
   `(title, artist, artwork: Any?, isPlaying, progress: Float, canSkipNext, onTap, onPlayPause,
   onNext, onSwipeDismiss?)`. No Luna types inside the component.
2. Glass per tier: `BLUR` = Haze blur + tint + rim + shadow; `TONAL` = Luna tonal body + scrim +
   rim + shadow. `OPAQUE` = solid tonal body.
3. Gesture behaviour adapted from `AppleMiniPlayer`: horizontal swipe with a spring `Animatable`
   offset → **next/previous** (not Vivi crossfade). Swipe is off until the transport functions are
   verified on device. Tap opens the full-screen player (Milestone F; until then, tap does nothing and
   the control is hidden, not a fake button).
4. Progress: a 2 dp bar along the top edge, real `positionMs / durationMs`.
5. Title: `basicMarquee` only when the title overflows.
6. Accessibility: TalkBack custom actions "Play or pause", "Next track", "Open player"; the whole
   bar has a `contentDescription` of the title and artist.
7. Reduce motion: swipe spring and marquee are disabled when
   `Settings.Global.ANIMATOR_DURATION_SCALE == 0`.
8. The playback path does not change. `MiniPlayer` calls only the existing
   `togglePlayPause`, `next`, and the `NowPlaying` state.

## B5. Navigation structure (Milestone D)

Mochy's navigation is used as the architecture reference; Vivi's `FloatingNav` is the bar. Luna's
shell is `Scaffold` + `NavHost` with typed destinations (Navigation Compose, type-safe routes).

| Destination | Milestone | Real state it depends on | Bottom bar |
|---|---|---|---|
| Home (Discover) | E | Recommendations (`:core:recommendations`), recent plays | yes |
| Songs | E | `LibraryViewModel` (MediaStore scan) | yes |
| Albums, Album detail | E | Library albums | yes (Albums), detail hides bar |
| Artists, Artist detail | E | Library artists | yes (Artists), detail hides bar |
| Playlists | E | Room playlists (fix `playlists()` re-emission first) | yes |
| Search | G | Library search | yes (floating search) |
| Now Playing (full screen) | F | `NowPlaying`, queue, lyrics | no; opened from mini player |
| Queue | F | Media3 timeline | sheet from Now Playing |
| Lyrics | G | `:core:lyrics` | pane in Now Playing |
| Audio Lab (EQ) | G | `:core:dsp-core`, `:core:audio-dsp` | in Settings, not in the bar |
| Settings | G | Real preferences only | top bar icon |
| Downloads | **deferred** | — | not present |

- The bar has **five** items at most: Home, Songs, Albums, Artists, Playlists. Search is a floating
  action on the bar (Milestone G). Settings is reached from the top bar, not the bar.
- Tablet and wide screens: `NavigationRail` above 600 dp width, via `NavigationSuiteScaffold`.
- The mini player sits above the bar. The bar hides on detail screens, not the mini player.
- Back from Now Playing closes the sheet. Predictive back is honoured on API 34+.

## B6. Glass surface and fallback specifications

Summary; details in `docs/GLASS_RENDERING.md`.

| Surface | BLUR (API 31+) | TONAL (API 24–30, incl. 29) | OPAQUE (user) |
|---|---|---|---|
| Mini player | Haze blur, tint `surfaceContainer` @ 0.65, rim 0.35→0.04 alpha, shadow 6 dp | Gradient body `surfaceContainerHigh`→`surfaceContainer` @ 0.9, Haze scrim with gradient mask, rim, shadow 4 dp | Solid `surfaceContainerHigh`, no rim |
| Floating nav bar | Same as mini player, pill shape | Same as mini player, pill shape | Solid pill |
| Sheet (queue, EQ) | Haze blur, tint @ 0.7 | Gradient body, no Haze scrim | Solid |
| Full-screen player | **No live blur** on any tier; artwork-derived gradient backdrop | Same | Same |
| List rows and cards | Plain tonal surface, **no glass** | Same | Same |

Maximum two glass surfaces visible at once. Text on glass is checked to 4.5:1.

## B7. Typography, spacing, iconography, animation

**Typography.** Keep the existing `LunaTypography` ramp (`Type.kt`). Two families when licensed
variable fonts are added; until then system family. Player title 22 sp SemiBold, artist 16 sp,
mini-player title 16 sp Medium. No more than four weights. Body text on glass uses full
`onSurface`, never a reduced alpha.

**Spacing.** `LunaSpacing` (4/8/12/16/24/32/48). Screen horizontal padding 16 dp (`l`). List row
height 64 dp (`xl` is not used for rows). Mini player height 64 dp with 12 dp inset. Touch targets
48 dp minimum. Density (`UiDensity`) scales list rows and paddings, not touch targets below 48 dp.

**Radii.** `Sm` 12 for chips and small artwork, `Md` 16 for mini player and nav pill (pill is
`CircleShape`), `Lg` 24 for sheets and the full-screen artwork. No other radii.

**Iconography.** Material Symbols (`material-icons-extended`) for transport and navigation. Luna
bespoke vectors only for the logo and Audio Lab. Every icon has a `contentDescription`, or
`null` when it is decorative and next to a label. Vivi's icons are not used.

**Animation.** Durations stay within `LunaMotion` (≤ 320 ms). Screen transitions: 300 ms
`FastOutSlowIn`, shared element from artwork to full-screen player (Milestone F). List reveal:
40 ms stagger, 8 dp rise. Mini-player swipe: spring with medium-low stiffness. All motion is
disabled when the system animator scale is 0.

## B8. Accessibility and performance

**Accessibility.**
- Text contrast ≥ 4.5:1 for body, ≥ 3:1 for large text, on every tier (unit-tested token pairs).
- Touch targets ≥ 48 dp. Visible focus indicator on keyboard navigation.
- TalkBack: every glass surface has a role and state description. The mini player has custom
  actions. Bottom bar items announce selected state.
- Font scaling up to 200% must not clip the mini player; the title truncates first.
- Reduce motion and reduce transparency are honoured (§B7, §B6).
- No information is conveyed by blur or tint alone.

**Performance.**
- At most two Haze source nodes in the visible tree (one shell, one per glass surface kind).
- No glass inside lazy list items.
- Haze on API 31+ uses `RenderEffect`, which is GPU-side. On API 24–30, Luna uses no blur, so
  there is no per-frame blur cost there.
- Frame-time check: 10 s scroll on the owner's API 29 device, with the mini player visible. Compare
  against the same screen with a plain surface. A drop of more than 10% of frames is a failure.
- Startup: the shell does not wait for artwork palette extraction.

## B9. Milestone C file list (expected changes)

These are expected files. Paths are relative to the repository root. Nothing in this list is
written yet.

| Action | File | Purpose |
|---|---|---|
| Edit | `gradle/libs.versions.toml` | Remove `haze-blur` (no such module at 1.1.1). Keep `haze` 1.1.1. Add `androidx.navigation:navigation-compose` only if Milestone D needs it (decision then). |
| Edit | `core/design-system/build.gradle.kts` | Add `haze`. |
| Create | `core/design-system/.../glass/GlassTier.kt` | `enum GlassTier { BLUR, TONAL, OPAQUE }`, `LocalGlassTier`. |
| Create | `core/design-system/.../glass/GlassTierPolicy.kt` | Pure `fun tierFor(sdkInt: Int, userOpaque: Boolean): GlassTier`. Unit-tested. |
| Create | `core/design-system/.../glass/LunaGlassSurface.kt` | Tier-aware surface: Haze blur or scrim, gradient body, rim, shadow. |
| Create | `core/design-system/.../glass/GlassHighlight.kt` | Rim brush and shadow helper. |
| Create | `core/design-system/.../components/LunaMiniPlayer.kt` | Adapted from Vivi `AppleMiniPlayer.kt` (with header). |
| Create | `core/design-system/.../components/LunaFloatingNav.kt` | Adapted from Vivi `FloatingNav.kt` (with header). |
| Create | `core/design-system/.../components/LunaStates.kt` | Empty, error, loading states. |
| Edit (optional) | `core/design-system/.../components/LunaComponents.kt` | `LunaArtwork` already lives here (not in `:app`). Leave in place unless splitting it helps; no move is required. |
| Create | `core/design-system/src/test/.../GlassTierPolicyTest.kt` | Tier rules by SDK. |
| Create | `core/design-system/src/test/.../ContrastTest.kt` | Token-pair contrast ≥ 4.5:1. |
| Edit | `app/src/main/kotlin/com/luna/app/ui/MiniPlayer.kt` | Delegates to `LunaMiniPlayer`. Public signature preserved, so `LunaApp` does not change in C. |
| Edit | `app/src/main/kotlin/com/luna/app/ui/LunaApp.kt` | Provides `LocalGlassTier`. No navigation change in C. |
| Edit | `.github/workflows/android.yml` | Add API 29 emulator to the device matrix (see `GLASS_RENDERING.md` §4). |
| Edit | `NOTICE.md` | Correct "no code copied" to list the adapted files, once C adapts code. |
| Create | `docs/SOURCE_MANIFEST.md` | Luna file → original file, repo, commit, modifications, licence, header. |
| Edit | `CHANGELOG.md`, `docs/VERIFICATION.md` | Record Milestone C. |

Not in Milestone C: navigation changes, library screens, full-screen player, settings, downloads,
Echo `GlassEffect` or `backdrop`, Mochy `GlFallbackSurfaces`.

## B10. Pre-existing issues found in this milestone

These are facts from the repository, not decisions:

1. `gradle/libs.versions.toml` lists `haze-blur` 1.1.1, which does not exist. Not used yet; it must
   be removed before anything depends on it.
2. `NOTICE.md` states "Research only; no code copied". Adapting Vivi's `AppleMiniPlayer.kt` and
   `FloatingNav.kt` makes that statement false. It must be corrected in the same commit as the first
   adaptation, and `docs/SOURCE_MANIFEST.md` must exist then.
3. `docs/DESIGN_SYSTEM.md` §6 and §12 were out of date with Milestone A decisions (download action,
   API 31 blur only). Corrected in this milestone.

## B11. Open items for review

1. Approve D1 (Haze 1.1.1 for C–D) and defer the toolchain migration.
2. Approve D2 (Android 10 = `TONAL`, no blur). This is the main visible trade-off for the owner's
   primary device.
3. Confirm the Android 10 device test is possible: the owner's device, USB debugging, or an API 29
   emulator in CI.
4. Mochy `GlFallbackSurfaces.kt`: keep rejected, or start a licence review?
5. Echo `backdrop/` provenance: approve the issue to Echo maintainers (no code reused until answered).
6. Confirm the adaptation approach for Vivi `AppleMiniPlayer` and `FloatingNav`: adapt with header
   kept, Luna state substituted, Cast/Listen Together/crossfade dropped.
7. Still open from earlier milestones: API 34 first-launch ANR and SystemUI `smallIcon` crash; 88
   `:app` lint warnings; `playlists()` re-emission; DSP setters without UI; which release APK
   (`49014902…` or `6f67245a…`) matches the owner's installed build.
