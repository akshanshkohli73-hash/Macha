# Macha design system proposal (hybrid UI direction)

Status: proposal only. No design-system code was changed. Baseline: `docs/DESIGN_SYSTEM.md` ("Luna Fluid") and the code at `4721e2c`.
Principle: Macha keeps its own identity. Vivi contributes expressive visuals, artwork presentation and animation. Echo contributes Compose architecture, reusable components and adaptive layouts. Mochy contributes gestures, customisation and player interaction. None of the three is cloned or merged.

## 1. Current system (inspected)

| Token group | Current value (source) | Documented value (`DESIGN_SYSTEM.md`) | Match |
|---|---|---|---|
| Seed colour | `#6C5CE7` (`theme/Color.kt`) | `#6C5CE7` | Yes |
| Dark scheme | primary `C9BEFF`, surface `0E0E12` | — | — |
| Spacing | xs 4, s 8, m 12, l 16, xl 24, xxl 32, xxxl 48 dp (`Tokens.kt`) | 4 dp grid | Yes |
| Radii | Sm 12, Md 16, Lg 24 dp (`Tokens.kt`) | Three radii | Yes |
| Motion | `SCREEN_MS 300`, `REVEAL_STAGGER_MS 40`, `LYRIC_ADVANCE_MS 280` | ≤ 320 ms | Yes (values). No runtime guard. |
| Reduce motion | `LocalReduceMotion` in `Theme.kt` | Respects `reduceMotion` and animator scale 0 | Partly. Used by mini-player spring and marquee. Not applied to every animation. |
| Glass tiers | `BLUR` / `TONAL` / `OPAQUE`, `GlassTierPolicy.tierFor` (API 31 blur gate) | Same | Yes |
| Reduce transparency | Not implemented (`tierFor(..., reduceTransparency)` always passed `false`) | Option | Gap |
| Typography | `theme/Type.kt` (22 lines) | Type scale | Defined. Used broadly? Not measured. |
| Shared components | `LunaArtwork`, `LunaEmptyState`, `LunaCard`, `LunaSectionHeader`, `LunaLoadingBlock` (hand-written shimmer), `lunaContentPadding` in `LunaComponents.kt`; `LunaMiniPlayer`, `LunaGlassSurface` | Component list | Partial. No list row, chip, slider, sheet, dialog or settings row in the design system. `LunaSectionHeader` is used by Library and Liked. |

### Gaps against the design system

1. No shared list-row, section-header, chip, settings-row, sheet or dialog component. Screens build these inline (`SongRow`, `PlaylistNameDialog`, `ConfirmDialog` in `CollectionsScreens.kt`).
2. No token for the speed chip row or transport button sizes. These caused the clipping found on API 34 (speed chips clipped at bottom edge in portrait).
3. No adaptive size class is used. Two-column logic is a 600 dp check in `NowPlayingPolicy`. The adaptive dependency is declared but not used.
4. Motion has no single source of durations beyond three constants. Spring specs are inline.
5. No Reduce-transparency setting (`GlassTierPolicy` takes it as a parameter but it is never true).

## 2. Proposed token additions

These are additions, not replacements. Existing names stay.

### 2.1 Layout and sizing

| Token | Proposed value | Reason | Reference |
|---|---|---|---|
| `LunaSize.touchMin` | 48 dp | Minimum touch target (Material) | Platform |
| `LunaSize.transportPrimary` | 64 dp | Play/pause in Now Playing | Echo `Player.kt` (pattern only) |
| `LunaSize.transportSecondary` | 40 dp | Previous/next/shuffle/repeat | Pattern |
| `LunaSize.miniPlayerHeight` | 64 dp (existing in code) | Already in `LunaMiniPlayer` | Vivi adapted (Vivi 56 dp) |
| `LunaSize.artworkMini` | 48 dp | Mini player artwork | Pattern |
| `LunaSize.artworkRow` | 56 dp | List rows | Pattern |
| `LunaSize.artworkHero` | min(screen width − 2·l, 360 dp) | Now Playing artwork | Vivi `Thumbnail` (pattern) |
| `LunaSize.chipHeight` | 36 dp, with a content min height that is never clipped | Speed chip fix | Defect evidence |
| `LunaSize.navBar` | 80 dp (Material 3 default) | Bottom navigation | Platform |

### 2.2 Windowing (adaptive)

| Token / rule | Proposed | Notes |
|---|---|---|
| Compact | < 600 dp width | Single column |
| Medium | 600–839 dp | Two-column Now Playing allowed (matches current `twoColumnMinWidthDp = 600`) |
| Expanded | ≥ 840 dp | Two-column library and playlist panes; nav rail optional |
| Landscape phones | Height < 500 dp | Two-column Now Playing (current rule). Must keep transport above the fold (see defect). |

This uses `WindowSizeClass` from `material3-window-size-class` (add in a later phase only if approved; see §6). Until then, keep the `BoxWithConstraints` approach and the 600 dp threshold, which are already tested in `NowPlayingPolicyTest`.

### 2.3 Typography

Keep `Type.kt`. Add roles only where a screen needs them:

| Role | Use | Notes |
|---|---|---|
| `titleLarge` | Now Playing title | Existing role |
| `titleMedium` | Mini player title | Existing |
| `labelLarge` | Chips and transport labels | Check size against chip height |
| `bodyMedium` | Artist line, lyrics default | Lyrics use larger size in Now Playing; set in lyrics composable, not as a global |

### 2.4 Colour

Keep the seed and schemes. Proposed additions:

| Token | Use | Source concept |
|---|---|---|
| `LunaColors.artworkScrim` | Dark scrim over blurred artwork backdrop | Vivi `PlayerBlurBackdrop` "dark contrast scrim" |
| `LunaColors.accentFromArtwork` | Optional tint from `ArtworkPalette` | Existing `ArtworkPalette.kt` (already in code) |
| `LunaColors.destructive` | Delete/remove | Use `error` role; no new colour |

Artwork-derived colour must stay optional and contrast-checked (`ContrastTest` exists).

### 2.5 Shape and elevation

Keep the three radii. Add none unless a screen cannot use them. Chips use `LunaRadius.Sm` (12 dp), sheets use `Lg` (24 dp), cards use `Md` (16 dp).

### 2.6 Motion

| Token | Value | Rule |
|---|---|---|
| `LunaMotion.SCREEN_MS` | 300 ms (existing) | Screen and overlay open/close |
| `LunaMotion.REVEAL_STAGGER_MS` | 40 ms (existing) | List reveal |
| `LunaMotion.LYRIC_ADVANCE_MS` | 280 ms (existing) | Lyric line change |
| `LunaMotion.ARTWORK_CROSSFADE_MS` | 350 ms → **reduce to 320 ms** to meet the documented cap | Artwork change in backdrop |
| `LunaMotion.SWIPE_SETTLE` | spring `StiffnessMediumLow`, damping ratio 0.8 | Mini-player and row swipe settle (matches adapted value) |
| Reduce motion | All of the above collapse to 0 ms or a fade; springs replaced with `snap` | `LocalReduceMotion` |

Rule: every animated call site reads `LocalReduceMotion` (or the animator-scale check already in `Theme.kt`). A unit test should assert that no token exceeds 320 ms.

### 2.7 Glass

Keep `BLUR` / `TONAL` / `OPAQUE`. Add:

- `reduceTransparency` user setting that maps to `OPAQUE` (currently impossible; `DESIGN_SYSTEM.md` lists it as an option).
- Artwork backdrop (Vivi-style blur) is **not** a glass tier. It is a separate `ArtworkBackdrop` layer, with its own scrim, and is only used on Now Playing. Its blur uses a CPU/Bitmap path (Vivi `ArtworkBlurEngine`) so it works below API 31, which avoids the Haze gate.

## 3. Proposed shared components

Each component lists its purpose, the reference used as a pattern (not code), and its licence treatment (see `UI_SOURCE_LICENCE_AUDIT.md`).

| Component | Purpose | Pattern reference | Implementation |
|---|---|---|---|
| `LunaSongRow` | List row: artwork, title, artist, trailing like/more | Echo `Items.kt`, Mochy `Items.kt` | Reimplement (`SongRow` exists in `CollectionsScreens.kt`; move and generalise) |
| `LunaSectionHeader` | Section label | Echo `NavigationTitle.kt` | Exists already (in `LunaComponents.kt`, used by Library and Liked). Keep; extend only if needed. |
| `LunaChipRow` | Speed and filter chips | Echo `ChipsRow.kt` | Reimplement; height from `LunaSize.chipHeight` |
| `LunaTransportControls` | Prev / play-pause / next / shuffle / repeat | Vivi `Player.kt` (pattern) | Reimplement |
| `LunaSeekBar` | Drag-then-commit seek | Existing `SeekBar` in `NowPlayingScreen.kt` | Move to design system; keep logic |
| `LunaSettingsRow` | Switch, value, navigation row | Echo `Preference.kt`, Mochy `SettingsGroup.kt` | Reimplement |
| `LunaSheet` | Modal bottom sheet with handle | Echo `BottomSheet.kt`, Mochy `SheetHandle.kt` | Reimplement on Material 3 `ModalBottomSheet` |
| `LunaDialog` | Confirm / name dialogs | `ConfirmDialog`, `PlaylistNameDialog` (exist) | Move to design system |
| `LunaArtworkBackdrop` | Blurred artwork behind Now Playing | Vivi `PlayerBlurBackdrop` + `ArtworkBlurEngine` | Adapt (GPL header, manifest entry) or reimplement from the described approach. Decision in roadmap. |
| `LunaSwipeRow` | Swipe to queue / play next / remove | Mochy `SwipeActions` (idea) | Reimplement; uses `MiniPlayerSwipe` threshold logic |
| `LunaEmptyState` | Exists | — | Keep |
| `LunaArtwork` | Exists | — | Keep. Loading placeholder already exists as `LunaLoadingBlock` (hand-written shimmer). Do not add the shimmer library without approval (§6). |

## 4. Interaction model

Mochy patterns are the reference. Principles:

1. **Every gesture has a visible button equivalent.** Swipe to skip (mini player) is supplementary; the transport buttons and the queue are the primary route. This matches D-N1 and avoids hidden-only actions.
2. **Tap opens, swipe acts.** Tap the mini player opens Now Playing (implemented). Horizontal swipe skips (implemented). Vertical swipe up to open Now Playing is **not** implemented and is a candidate (see roadmap, decision D-UI-2).
3. **Haptics on commit only**, not on drag start. Use platform `HapticFeedbackType` (no custom engine).
4. **Long-press opens the song menu**; the menu is a `LunaSheet`. Not implemented in Macha today.
5. **Destructive actions confirm** through `LunaDialog`. Remove from queue, delete playlist, clear history.

## 5. Accessibility

- Every icon-only control has a `contentDescription` (already the case for transport; verify for chips and queue items).
- Minimum touch target 48 dp (§2.1).
- Speed chips and transport must not clip at any font scale. Test at 200% font scale on API 29 (not done today).
- Reduce motion and reduce transparency honoured (§2.6, §2.7).
- TalkBack custom actions exist on the mini player; extend to swipe rows.

## 6. Dependencies

This proposal adds no dependencies by default. Two are optional, each requiring owner approval before use:

| Candidate | Purpose | Status |
|---|---|---|
| `material3-window-size-class` (or the adaptive lib already declared) | Standard size classes | The adaptive navigation-suite alias is declared in `gradle/libs.versions.toml` and referenced by no module. Requires approval because it changes the build graph. |
| `com.valentinilk.shimmer` | Placeholder shimmer | Declared in `gradle/libs.versions.toml` (1.3.1) and referenced by no module. The app uses the hand-written `LunaLoadingBlock`. Keep that unless the owner approves a change. |

Constraint from the user: no dependency changes for the verification APK. The roadmap keeps dependency changes in separate phases.

## 7. Macha identity (what must not change)

- Colour seed `#6C5CE7` and the Luna Fluid name.
- The tab set (Library, Liked, Playlists) until a navigation decision is taken.
- Glass tiers as the way Macha expresses translucency.
- The mini player's place above the bottom bar.
- Now Playing as a full-screen overlay (D-N1), not replaced.

## 8. Decisions this proposal needs

Technical decisions are taken here where the evidence is sufficient. Product decisions are listed for the owner.

| ID | Type | Decision | Recommendation |
|---|---|---|---|
| D-UI-1 | Technical (taken) | Use token additions (§2) without renaming existing tokens | Taken |
| D-UI-2 | Product | Vertical swipe up on mini player to open Now Playing | Owner decides. Not required for the physical-device build. |
| D-UI-3 | Product | Add Search, Albums, Artists tabs or sub-screens | Owner decides. Affects navigation. |
| D-UI-4 | Product | Equaliser UI scope (basic presets only, or AutoEq) | Owner decides. DSP exists. |
| D-UI-5 | Technical (taken) | Artwork blur is CPU-based and API-independent | Taken. Evidence: Vivi `ArtworkBlurEngine` is pure Bitmap code. |
| D-UI-6 | Technical (taken) | Reduce motion and reduce transparency become enforced in a shared helper | Taken. Matches `DESIGN_SYSTEM.md`. |
