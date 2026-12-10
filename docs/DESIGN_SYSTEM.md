# Design System — "Luna Fluid"

> Built **before** screens, per the design-quality mandate. All tokens live in
> `:core:design-system` as Compose values so every screen shares one source of truth.

## 1. Principles
1. **Premium hierarchy** — one clear focal action per surface; generous, consistent spacing.
2. **Layered translucency** — depth via tonal layers plus glass where the platform allows it.
   Glass tiers and the Android 10 fallback are specified in `docs/GLASS_RENDERING.md`.
3. **Artwork is the hero** — album art drives palette, backdrop, and motion.
4. **Calm motion** — physics-based, short (≤320 ms), always respecting `reduceMotion`.
5. **Honest states** — thoughtful empty/loading/error; never a fake button or placeholder art.

## 2. Color
- Base on Material-3 roles (`primary`, `onPrimary`, `surface`, `surfaceVariant`, `onSurface`,
  `outline`, …) generated from a **seed**.
- **Dynamic seed**: Android 12+ → system dynamic color; else `materialKolor` from a fixed brand seed;
  **in-player** → `Palette` from the current album art scopes a temporary theme.
- Brand seed (default, pre-Android 12): `#6C5CE7` (Luna violet) → harmonized ramp.
- **Semantic accents** (configurable in settings): violet (default), teal, amber, rose, blue.
- All surfaces define light + dark variants; dark is the *primary* mode (music apps are used in the
  dark), light is a first-class equal.

## 3. Typography
- `MaterialTheme.typography` with a tuned type ramp. Display/headline **bold & expressive**; body
  **high-legibility** (18–20 sp on players). One display family + one text family (variable font
  where available). No more than 4 weights in active use.

## 4. Spacing & layout (the Luna scale)
`xs=4 · s=8 · m=12 · l=16 · xl=24 · 2xl=32 · 3xl=48`. Baseline grid 4 dp. Content max-width on
tablet via `NavigationSuiteScaffold`. Lists use consistent 16 dp leading padding; cards 16 dp internal.

## 5. Shape (corner radii)
Unified radii: **`radiusSm=12`**, **`radiusMd=16`**, **`radiusLg=24`**. Player & sheets `24`+; chips
`full`; buttons `16`. No mixing of arbitrary radii.

## 6. Elevation & blur
- Flat-by-default: glass surfaces use `elevation 0.dp`; depth comes from tone, a highlight rim and
  a soft shadow on floating surfaces only (mini player, nav bar).
- Glass tiers: `BLUR` (API 31+, Haze 1.1.1), `TONAL` (API 24–30, including Android 10, no blur),
  `OPAQUE` (user "reduce transparency"). Full spec: `docs/GLASS_RENDERING.md`.
- Elevated only for transient surfaces (menus, sheets) with soft, low-spread shadows.

## 7. Motion spec
- Screen transitions: shared-element (artwork → player). Duration 300 ms, easing `FastOutSlowIn`.
- List reveal: staggered 40 ms/row, fade+8 dp rise.
- Lyric advance: 280 ms slide/fade, reversible; `reduceMotion` → instant.
- Respect `Settings.Global.ANIMATOR_DURATION_SCALE == 0` (disable all motion).

## 8. Iconography
- Material Symbols / `material-icons-extended` + a small set of bespoke Luna vector drawables
  (logo, equalizer, lyrics). Consistent 24 dp grid, 2 px stroke. `contentDescription` on every icon.

## 9. Components (shared library in `:core:design-system`)
- `LunaCard` (translucent, radiusLg), `LunaTopBar`, `LunaFloatingTabBar`, `LunaSegmented`,
  `LunaSwitch`, `LunaSlider`, `LunaEmptyState`, `LunaLoadingShimmer`, `LunaArtwork`
  (rounded + palette extraction), `LunaMiniPlayer`, `LunaSheet`.

## 10. Accessibility
- Minimum 48 dp touch targets; visible focus rings; TalkBack custom actions on the player pager
  (play/pause, next/prev); text contrast ≥ 4.5:1; `reduceMotion` honored globally; dynamic-type
  respects system font scaling.

## 11. Dark theme quality bar
- True black-leaning `#0E0E12` surfaces (not pure black to avoid OLED smear), artful scrims, and
  artwork-driven accents that never reduce text contrast below threshold.

## 12. Player interaction model (distinct from references)
- Persistent **mini-player** at bottom; tap → full-screen **player** via shared-element artwork.
- Player: artwork-derived gradient backdrop on every API level (live blur only on the `BLUR` tier),
  centered art (24 dp radius), title/artist, and an action row whose items are all real features
  (queue, lyrics, sleep timer, add to playlist, share). **No download action** until downloads exist
  (deferred). 2 dp progress with 8 dp thumb.
- Lyrics-first overlay reachable without leaving the player.

## 13. Status
- Milestone B (architecture and mapping) is specified in `docs/UI_INTEGRATION_REPORT.md` and
  `docs/GLASS_RENDERING.md`. No UI code has been written for it. Tokens in §2–§5 are the current
  values in `:core:design-system`; any change to them is a Milestone C change.
