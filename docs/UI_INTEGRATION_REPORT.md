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
