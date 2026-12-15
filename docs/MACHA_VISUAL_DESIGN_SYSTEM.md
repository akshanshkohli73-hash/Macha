# Macha visual design system (Stage B)

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

> **Stage C correction (2026-12-08).** Navigation is **Option B** (standard bottom navigation with separate destinations), as the owner directed. Where this document recommends replacing the bottom bar with tabs, that recommendation is withdrawn. The destination set is open (owner decision N-1 in `MACHA_OWNER_DECISION_REGISTER.md`). Other corrections: `MACHA_MASTER_PRODUCT_ROADMAP.md` §14.


Status: specification. No token, colour or component in the repository is changed by this document. Values marked **current** were read from source. Values marked **proposed** need owner approval (decision IDs refer to `MACHA_COMPLETE_UI_ARCHITECTURE.md` §5).

Scope of the redesign: visual only. It must not change playback, Room, DataStore keys, or navigation behaviour. Those are covered in the architecture document and the roadmap.

---

## 1. Direction in one paragraph

Macha should feel like a quiet, dark, music-first instrument: the artwork is the colour, the interface is near-black and calm, and motion is short and purposeful. It is not a glossy clone of another player and it does not copy a reference app's look. Three words guide decisions: **dark, precise, unhurried**. Light theme is a supported future option, not the default.

---

## 2. Colour

### 2.1 Current palette (verified in `core/design-system/.../theme/Color.kt`)

Seed `#6C5CE7` (`LunaSeed`). Hand-set schemes:

| Role | Dark (current) | Light (current) |
|---|---|---|
| primary | `#C9BEFF` | `#5A48D0` |
| onPrimary | `#2A1A7A` | `#FFFFFF` |
| primaryContainer | `#41329E` | `#E6DFFF` |
| onPrimaryContainer | `#E6DFFF` | `#1B0A60` |
| secondary | `#CAC3DC` | `#615B71` |
| onSecondary | `#332D41` | `#FFFFFF` |
| surface | `#0E0E12` | `#FCF8FF` |
| onSurface | `#E5E1E9` | `#1C1B1F` |
| surfaceVariant | `#2A2A33` | `#E6E0EC` |
| onSurfaceVariant | `#C9C5D0` | `#49454F` |
| outline | `#938F99` | `#7A757F` |
| error | `#FFB4AB` | `#BA1A1A` |

Only `primary`, `surface`, `onSurface`, `surfaceVariant` and `onSurfaceVariant` are used much in practice. Other roles fall back to the Material 3 defaults.

### 2.2 Contrast check (computed from the values above, WCAG 2.x)

| Pair | Ratio | Requirement | Result |
|---|---|---|---|
| Dark onSurface on surface | 14.93 | 4.5 (text) | Pass |
| Dark onSurfaceVariant on surface | 11.36 | 4.5 | Pass |
| Dark onSurfaceVariant on surfaceVariant | 8.38 | 4.5 | Pass |
| Dark primary on surface | 11.28 | 4.5 | Pass |
| Dark onPrimary on primary | 8.05 | 4.5 | Pass |
| Dark onPrimaryContainer on primaryContainer | 7.52 | 4.5 | Pass |
| Dark outline on surface | 6.08 | 3.0 (non-text) | Pass |
| Dark error on surface | 11.34 | 4.5 | Pass |
| Dark onSurface on pure black `#000000` (proposed Black theme) | 16.28 | 4.5 | Pass |
| Dark outline on pure black | 6.63 | 3.0 | Pass |
| Light onSurface on surface | 16.32 | 4.5 | Pass |
| Light onSurfaceVariant on surfaceVariant | 7.23 | 4.5 | Pass |
| Light onPrimary on primary | 6.42 | 4.5 | Pass |
| Light primary on surface | 6.11 | 4.5 | Pass |
| Light outline on surface | 4.28 | 3.0 (non-text) | Pass |

Result: the current palette passes at the default and at pure black. Contrast is not the reason to change colours.

### 2.3 Artwork-derived colour (visual direction)

- **Current:** `ArtworkPalette.kt` (`rememberArtworkTint`) is used only in the mini player. It produces a tint.
- **Proposed:** Now Playing uses an artwork-derived backdrop (§3.4), with the palette taken from the current artwork. Colours are extracted once per artwork and cached by URI. The result must be clamped so that text contrast stays ≥ 4.5 : 1 against the backdrop: if the extracted colour is too light or too saturated, darken or desaturate it until it passes. Text on the backdrop is always white or near-white, never the artwork colour.
- Fallback when no artwork: the static Macha seed (`#6C5CE7` family).

### 2.4 Theme options

| Option | Status | Notes |
|---|---|---|
| Dark (default) | Current | Surface `#0E0E12`. Keep as default. |
| Black (AMOLED) | Proposed (V-2) | Surface `#000000`, surfaceVariant unchanged so that cards still separate. Saves power on OLED. Pass on contrast (table above). **Stage D: OWNER-APPROVED (D-V2).** |
| Light | Current scheme, not user-selectable | Keep it as an option (S30). Not the default. Requires a visual review of every screen before it is offered. |
| Device colours (dynamic) | Current default on Android 12+ (I-1) | **Proposed change (V-1):** off by default, offered as a setting. Reason: with dynamic colour on, the Macha palette never reaches a modern device. **Stage D: SUPERSEDED (D-V1).** Android dynamic colour is never automatic. The precedence rule is in freeze §4. |

### 2.5 Colour rules

1. Accent colour is used for the play button, the selected tab or chip, the seek bar played part, and the like icon when on. Nothing else.
2. Error is red-tinted and used only for failures.
3. Never use colour alone to show state (for example, a liked heart also changes shape, and the selected speed chip also has a filled background).

---

## 3. Artwork presentation

### 3.1 Sizes and shapes (proposed)

| Context | Size | Radius | Shadow | Notes |
|---|---|---|---|---|
| Song row thumbnail | 48 dp | 8 dp | none | Current rows use the same thumbnail size (verify). |
| Mini player | 48 dp | 8 dp | none | Current. |
| Card (album, playlist, Home shelf) | 140 dp phone, 160 dp tablet | 16 dp | none | Square. |
| Album detail header | up to 240 dp | 16 dp | elevation 2 | Square. |
| Now Playing hero | up to 360 dp (phone), fits the height in landscape | 24 dp | elevation 4 | Square. Shrinks to keep transport visible on a 360×640 dp screen. |
| Artist thumbnail | 56 dp circle | full | none | Circle is used only for artists. |

Radius scale is the existing `LunaRadius` (12, 16, 24 dp), extended with 8 dp for small thumbnails (proposed token `radius.xs`).

### 3.2 Image quality

- Source: MediaStore album art (I-8). Request the largest size the device provides, and scale with Coil 3 (already declared, 3.0.4).
- A placeholder is shown when art is missing: a flat surfaceVariant square with a single music-note glyph. No random gradients.
- Never stretch artwork to fill a non-square container. Use `ContentScale.Crop` with a square container only.

### 3.3 Hero treatment (Now Playing)

The hero shows the artwork at its full square size with a soft shadow (elevation 4). It does not use a border, a stroke or an overlay. The artwork does not animate on play or pause. (Reference apps use a scale animation on play. That is not adopted: it is decorative and costs attention on a music screen.)

### 3.4 Backdrop (Now Playing, proposed)

- A blurred, darkened copy of the artwork fills the background behind the controls. Blur radius 60–80 dp, then a scrim (surface colour at 70% opacity, rising to 90% under the text areas).
- Implementation approach (no code copied): a Coil-loaded bitmap, downscaled to about 64 px, then blurred in a render effect on API 31+ or with a pre-blurred bitmap on API 26–30. Reference designs exist (see the licence audit). Implementation requires the licence step in `UI_SOURCE_LICENCE_AUDIT.md` first.
- Fallback for API 26–30 or reduce transparency: a flat tint from the palette (§2.3), with no blur. This matches the `GlassTier` idea already in code (`TONAL`).
- Reduce motion: no crossfade on track change; the backdrop changes instantly.

---

## 4. Typography

### 4.1 Current (verified)

`LunaTypography` (`Type.kt`) uses the platform default family, with weights Normal, Medium and SemiBold. No bundled fonts. Nine styles: display small 36 sp, headline medium 28 sp, headline small 24 sp, title large 20 sp, title medium 16 sp, body large 16 sp, body medium 14 sp, label large 14 sp, label small 11 sp.

### 4.2 Proposed scale

Keep the Material 3 roles, with these uses:

| Role | Size / line height | Use |
|---|---|---|
| display small | 36 / 44 | Now Playing title on tablets only |
| headline medium | 28 / 36 | Screen titles on large screens |
| headline small | 24 / 32 | Now Playing song title on phone (portrait) |
| title large | 20 / 28 | Top app bar titles, sheet titles |
| title medium | 16 / 24, Medium | Song titles in lists and shelves |
| body large | 16 / 24 | Lyrics (current line uses 24 / 32, see §4.3) |
| body medium | 14 / 20 | Artist names, subtitles |
| label large | 14 / 20, Medium | Buttons, chips |
| label small | 11 / 16 | Counts, times, section overlines |

Font family: keep the platform default family (the code names no font, so it is whatever the device provides; the family on the Mi A2 was not checked in this stage). Keep it because it is installed, free, and needs no licence step. A bundled font is an option for later (decision T-1, owner, low priority); if chosen, the font licence must be recorded in `NOTICE.md`.

### 4.3 Lyrics typography (proposed)

Current line: 24 sp, Medium, full opacity. Previous and next lines: 18 sp, 60% opacity. Other lines: 18 sp, 40% opacity. Line spacing 1.4×. Font size scales with the system font scale, and the layout must still fit at 200%.

### 4.4 Rules

- Tabular figures for times (`fontFeatureSettings = "tnum"`) so that the elapsed time does not jitter.
- Titles truncate with an ellipsis on one line in lists. Now Playing title may wrap to two lines on phone portrait; in landscape, one line with a marquee only when the title is longer than the space.
- Never use all caps for body text. Section overlines use `label small` with a letter-spacing of 0.8 sp and are allowed.

---

## 5. Spacing, layout and elevation

### 5.1 Spacing (current `LunaSpacing`)

4, 8, 12, 16, 24, 32, 48 dp. Keep. Usage:

- Screen horizontal padding: 16 dp phone, 24 dp tablet.
- Gap between list rows: 0 (rows own their padding, 12 dp vertical).
- Gap between shelf sections: 24 dp.
- Gap inside a card: 8 dp.

### 5.2 Density

`LunaThemeConfig.density` exists and scales spacing, but nothing sets it (I-2). Proposed: keep three levels (Comfortable is default, Compact and Spacious as options) in S30. Density scales only spacing, never type size, to protect touch targets (48 dp minimum regardless of density).

### 5.3 Speed chips (proposed P-1) **Stage D: SUPERSEDED.** Seven chips, 0.50 to 2.00 (D-P2; freeze §5).

Six chips: 0.5×, 0.75×, 1×, 1.25×, 1.5×, 2×. Each chip is at least 48 dp high and 56 dp wide. Six chips at 56 dp plus gaps need about 380 dp. On a 360 dp screen, the row must wrap to two rows of three, or use a horizontal scroller with the selected chip kept in view. Device defect D1 (chips clipped at the bottom in portrait) must be fixed by this change, with a bounds test. **Stage D: SUPERSEDED.** Seven chips (0.50 to 2.00, D-P2). Fit at 360 dp needs a scroller or two rows; see freeze §5.4 AC-P-04.

### 5.4 Elevation

Macha is dark. Use **tonal elevation** (surface colour lift), not shadows, for most surfaces:

| Level | Use | Tonal lift |
|---|---|---|
| 0 | Screen background | none (`surface`) |
| 1 | Cards, shelves | surfaceVariant at 50% |
| 2 | Mini player, sheets | surfaceVariant at 80% (plus glass tier) |
| 3 | Dialogs, menus | surfaceVariant |
| hero | Now Playing artwork | shadow 4 dp, no lift |

Shadows only on artwork and the mini player. Never on text.

---

## 6. Components

For each component: current status (verified), the proposed behaviour, and the Reuse decision from Stage A (`UI_SOURCE_AUDIT.md`). "Own" means written for Macha; "Adapt" means a manifest-recorded adaptation with headers kept; "Reference only" means behaviour is read, code is not copied.

| Component | Current | Proposed | Source of approach |
|---|---|---|---|
| `LunaButton` (primary, secondary, text) | Not present (Material defaults) | Single wrapper: 48 dp min height, label large, radius 24 dp pill for primary | Own |
| `LunaIconButton` | Material `IconButton` used directly | Wrapper that enforces 48 dp and content description | Own |
| Song row (`LunaSongRow`) | `SongRow` private in `CollectionsScreens.kt` | Extract. 64 dp row: 48 dp thumbnail, title medium, artist body medium, trailing duration and more button. Liked state as a small icon | Own (extract) |
| Album card (`LunaAlbumCard`) | None | Square artwork, title medium, artist label small, count. Radius 16 dp | Own |
| Artist row (`LunaArtistRow`) | None | Circle thumbnail 56 dp, name, counts | Own |
| Playlist row (`LunaPlaylistRow`) | Inline in `PlaylistsScreen` | Extract. Cover is first song's artwork or placeholder | Own (extract) |
| Artwork (`LunaArtwork`) | Exists in `LunaComponents.kt` | Keep. Add circle and hero variants | Own |
| Artwork hero (`LunaArtworkHero`) | None | 24 dp radius, elevation 4, shrinks to fit | Own |
| Backdrop (`LunaArtworkBackdrop`) | None | §3.4. Approach from reference reading only; no code copied until licence step | Reference only (Vivi blur approach, see L1/L2 in licence audit) |
| Mini player (`LunaMiniPlayer`) | Exists. Adapted from Vivi `AppleMiniPlayer` (manifest) | Keep the layout. Add progress edge and error line | Adapt (recorded) |
| Seek bar (`LunaSeekBar`) | Private `SeekBar` in `NowPlayingScreen.kt` (line 395), not extracted | Extract. 4 dp track, 16 dp thumb while dragging, played part in primary, buffered part in onSurface at 30% (when buffering state exists). Semantic value text | Own |
| Transport row (`LunaTransportRow`) | Inside Now Playing | Extract. Previous and next 48 dp, play or pause 72 dp (proposed, from 64) | Own |
| Chip row (`LunaChipRow`) | Private `SpeedRow` in `NowPlayingScreen.kt` (line 420) | Generic selectable chip row, used by speed and search filters. Selected state is a filled chip plus check icon | Own |
| Segmented control (`LunaSegmentedControl`) | None (tabs use `NavigationBar`) | Material 3 segmented button for Songs, Albums, Artists | Own |
| Tab row (`LunaTabRow`) | None | Only for segment-level content (Songs, Albums, Artists) if needed. Not a top-level control under Option B | Own |
| Top app bar (`LunaTopBar`) | None (text and icons inline) | Large title on top-level tabs, standard on detail, with search and settings icons on Library | Own |
| Bottom navigation | `NavigationBar` (3 items, Option B) | Kept. The destination set is owner decision N-1 | Own (existing) **Stage D:** five destinations (D-N2; freeze §3). The count of items is no longer three. |
| Dialog (`LunaDialog`) | `PlaylistNameDialog`, `ConfirmDialog` private | Extract. Material 3 AlertDialog, 560 dp max | Own |
| Sheet (`LunaSheet`) | `SongActionsSheet` private | Extract. Material 3 ModalBottomSheet, drag handle, 560 dp max width on tablet | Own |
| Sheet action (`LunaSheetAction`) | Inline | 56 dp row: icon, label, optional trailing | Own |
| Menu (`LunaMenu`) | Overflow not present | Material 3 DropdownMenu, used only where a sheet is too heavy (playlist overflow) | Own |
| Chip (filter) | None | `FilterChip` wrapper | Own |
| Loading block (`LunaLoadingBlock`) | Exists, hand-written shimmer, unused | Use it: skeletons match the final layout heights. Respect reduce motion (static block) | Own (existing; do not add the unused shimmer dependency for this) |
| Empty state (`LunaEmptyState`) | Exists | Keep. Always has a title, one line of text, and one action when one exists | Own |
| Error line (`ErrorLine`) | Private | Extract as `LunaStatusLine` with error and info variants | Own |
| Playback banner (`LunaPlaybackBanner`) | None | §S25 of the screen spec | Own |
| Progress line (`LunaProgressLine`) | None | 2 dp indeterminate or determinate line under the app bar | Own |
| Section header (`LunaSectionHeader`) | Exists (Library, Liked) | Add optional trailing action ("See all"). Heading semantics | Own (extend) |
| Card (`LunaCard`) | Exists, unused | Keep only if used by album and playlist cards. Otherwise remove in a cleanup commit | Own |
| Glass surface (`LunaGlassSurface`) | Exists, used by mini player only | Keep for mini player and sheets. Not for lists (performance) | Own (existing) |

Removed or not used by the proposal: none of the components are deleted in Stage B. Unused components (`LunaCard`, `LunaMotion` consumers) are either used or removed in a dedicated cleanup commit, never silently.

---

## 7. Motion

### 7.1 Current

`LunaMotion` (`Tokens.kt`) defines `SCREEN_MS = 300`, `REVEAL_STAGGER_MS = 40`, `LYRIC_ADVANCE_MS = 280`. **No code uses these tokens** (I-3). Animation durations are written inline elsewhere. `LocalReduceMotion` exists and is checked in the lyrics list and the Now Playing screen.

### 7.2 Principles

1. Motion explains a change (where something came from, where it goes). It never plays for decoration.
2. Short: nothing longer than 320 ms. Most transitions 200–300 ms.
3. One curve for enter, one for exit, one for shared elements. No bounce or overshoot on music screens.
4. Respect reduce motion: every animation has an instant or fade-only fallback.

### 7.3 Token table (proposed, all in `LunaMotion`)

| Token | Value | Use |
|---|---|---|
| `DURATION_SHORT` | 150 ms | Press feedback, chip select, fade fallbacks |
| `DURATION_MEDIUM` | 250 ms | Tab cross-fade, page swipe in Now Playing, sheet enter |
| `DURATION_LONG` | 320 ms | Mini player to Now Playing container transform, shared artwork |
| `SCREEN_MS` | 300 ms (existing) | Detail screen slide |
| `REVEAL_STAGGER_MS` | 40 ms (existing) | Shelf cards entering (max 6 staggered items, then no stagger) |
| `LYRIC_ADVANCE_MS` | 280 ms (existing) | Lyric line scroll |
| Easing enter | Emphasized decelerate | Things arriving |
| Easing exit | Emphasized accelerate | Things leaving |
| Easing standard | Standard | Everything else |

Current code uses inline values for some of these; the implementation step moves them to `LunaMotion` (no behaviour change intended).

### 7.4 Specific motions

| Motion | Spec | Reduce motion |
|---|---|---|
| Mini player to Now Playing | Container transform, artwork shared element, 320 ms | Fade, 150 ms |
| Now Playing close | Reverse, 280 ms; swipe down follows the finger | Fade |
| Play or pause | Icon cross-fades, 150 ms. No artwork animation | Instant |
| Track change | Hero artwork cross-fades 250 ms; backdrop cross-fades 320 ms | Instant |
| Like | Icon fills with a 150 ms scale to 1.1 and back | Instant |
| Seek | Thumb follows the finger; time text updates live | Same (direct manipulation) |
| Lyrics line advance | Scroll to centre, `LYRIC_ADVANCE_MS` | Jump to line |
| Shelf reveal | Stagger 40 ms, max 6 items | None |
| Sheet open | Standard modal bottom sheet | Fade |
| Loading skeleton | Static block (no shimmer) when reduce motion is on; a gentle 1.2 s pulse otherwise | Static |

Shimmer: the library `com.valentinilk.shimmer` is declared and unused. Recommendation: remove the declaration in a cleanup PR, or keep `LunaLoadingBlock`'s hand-written version. Do not adopt the library for the redesign (licence and dependency review first, and the redesign must not change dependencies).

---

## 8. Iconography

- **Current:** Material Icons (`material-icons-extended` or Material symbols, verify in Gradle before naming a set; this stage did not change dependencies). Icons appear in the bottom bar, the mini player and the playlist rows. Consistency across all screens was not audited in this stage.
- **Proposed:** one icon family across the app, Material Symbols Rounded style at 24 dp, filled for the active state and outlined for the inactive state. Icons are never decorative when they carry an action (they have a content description).
- **Size:** 24 dp icons in rows and bars, 28 dp in the transport row, 32 dp for play or pause inside a 72 dp button.
- **Custom glyphs:** `GlyphSmallIconProvider` (service notification icon) is a custom small icon for the status bar. Keep it.

---

## 9. Responsive layout

### 9.1 Breakpoints (proposed; current code uses 600 dp in `BoxWithConstraints`)

| Class | Width | Layout |
|---|---|---|
| Compact | < 600 dp | Single column. Now Playing stacked. |
| Medium | 600–839 dp | Two-column lists and grids. Now Playing stacked with a wider hero. |
| Expanded | ≥ 840 dp | List and detail side by side (Settings, Library). Now Playing two columns. |

Height class matters for landscape phones: below 480 dp height, Now Playing uses two columns regardless of width (fix for D2).

### 9.2 Landscape rules

- No control is ever below the fold on landscape phone. Verified by a bounds test (S20 tests).
- Two columns: artwork and title left; tabs and controls right.
- Cutout padding applied on the side with the cutout.

### 9.3 Font scale

Support up to 200% font scale. At 200%, lists grow, Now Playing scrolls only in its tab content, and transport never clips. The speed row wraps.

---

## 10. Accessibility (visual side)

- Contrast: §2.2 (all pass).
- Touch targets: 48 dp minimum for every interactive element.
- Colour is never the only cue (§2.5).
- Content descriptions and state descriptions on all icons and toggles (screen spec, S20).
- Focus order follows the visual order.
- Reduce motion and reduce transparency (S30) are honoured in every component that animates or blurs.
- TalkBack: seek bar and speed chips expose values and selection.

---

## 11. Light theme (future option)

- Scheme exists (§2.1). Not user-selectable until every screen has been reviewed in light mode with screenshots.
- Backdrop in light mode: a lighter scrim (surface at 80%) and dark text. Artwork tint clamp (§2.3) applies in both themes.
- Default stays dark.

---

## 12. Visual change list (what the redesign changes, separated from backend)

| Change | Visual only? | Notes |
|---|---|---|
| Dynamic colour off by default (V-1) | Visual | Changes what users see on Android 12+ **Stage D:** decided (D-V1). |
| Black theme option (V-2) | Visual | Settings-driven **Stage D:** decided (D-V2). |
| Speed chips to six (P-1) | Visual and policy | Policy change is UI only (`NowPlayingPolicy`) |
| Destination set of the bottom navigation (N-1) | Navigation (visual and behaviour) | Needs owner approval; the bar itself stays (Option B) |
| Backdrop in Now Playing | Visual | Uses existing artwork data |
| Motion tokens centralised | Code structure | No intended behaviour change |
| Component extraction | Code structure | No visual change intended; verified by screenshots |
| Settings store for appearance | Backend (small) | DataStore, no schema change |
| Playback error and buffering states | Backend (observer) and visual | Observer-only listener; needs approval (S25) |
| Album and artist counts | Backend (repository and scan) | Data fix, not visual |
| Scanner removing missing files | Backend (scan) | Data behaviour; needs approval because it deletes data from the library view (not the file) |

---

## 13. Screenshot evidence required per visual change

- Each screen: phone portrait at 360×800 dp, phone at 412×915 dp, landscape phone, tablet (≥ 600 dp), at 100% and 200% font scale.
- Each theme: Dark, Black, Light (when offered), Dynamic (when offered).
- Each motion: a before and after frame or a short recording held in the PR, not in Git (see the repository's artifact rules).
- Evidence is captured on the physical Mi A2 (API 29) and an API 34 emulator. Earlier CI screenshots (run `49559690744`) are a baseline only; API 29 and 30 screenshots were not reviewed in Stage A.
