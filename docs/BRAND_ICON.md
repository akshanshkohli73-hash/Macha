# Macha / Luna brand icon

## Authoritative asset

- Original, unmodified: `brand/macha-icon-original-1254.png` (1254×1254 RGBA, SHA-256
  `c113f1f3ce19cb9b6efff27794a135a95be9753a168490a8bba1ab71c2e9d939`). Its rounded-square
  outline is transparent; the artwork is not stretched, recoloured or filtered.
- Every Android resource below is derived from that file by `tools/brand/make_icons.py`. Run it
  again after changing the source; do not edit the generated PNGs by hand.

## Android resources

| Resource | What it is | Size |
|---|---|---|
| `mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher.png` | Square artwork, for launchers before API 26 | 48–192 px |
| `mipmap-{...}/ic_launcher_round.png` | Circular crop of the artwork, for the same launchers | 48–192 px |
| `drawable-nodpi/ic_launcher_foreground.png` | Adaptive foreground: the artwork at 56 dp on a 108 dp canvas | 432 px |
| `values/colors.xml` `ic_launcher_background` | Adaptive background: the artwork's edge colour | `#656D37` |
| `mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml` | Adaptive icon: background colour plus foreground | — |
| `core/playback/src/main/res/drawable/ic_stat_luna.xml` | Notification small icon: single-colour glyph, hand-drawn | 24 dp |
| `drawable-nodpi/luna_launch_artwork.png` | Artwork for the pre-Android 12 window background (384 px) | — |
| `drawable/luna_launch_background.xml` | Window background before Android 12 (artwork centred, 160 dp) | — |
| `values-v31/themes.xml` | Android 12+ system splash: the adaptive icon on `#0E0E12` | — |

The manifest uses `@mipmap/ic_launcher` and `@mipmap/ic_launcher_round`. The package name
`com.luna.app` is unchanged.

## Adaptive icon design

- Canvas 108 dp. The visible circle is 72 dp and the safe circle is 66 dp.
- Artwork: 56 dp square, centred. Measured from the alpha channel of the original: the corner
  radius is about 17% of the side. The farthest corner point is then about 35.7 dp from the centre,
  against a 36 dp visible radius. The margin is only about 0.3 dp, so the circle mask barely
  touches the corners. Shrinking the art to 54 dp would give more room, but it would also make the
  illustration smaller in the launcher.
- Background: the artwork's own edge colour, so the tile blends into the mask. This was chosen
  over a contrasting colour to keep the illustration the focus.
- Monochrome layer (Android 13 themed icons): **not provided.** A silhouette of the character
  would need a new, approved design or a segmentation step. The lint notice about the missing
  monochrome tag remains open.

## Resource qualifier trap

`mipmap-anydpi-v26` matches every device at API 26 or above, including 29 and 30. So
`@mipmap/ic_launcher` is an adaptive-icon XML there, not a PNG. A `<bitmap>` cannot load XML, which
crashed the launch on API 29 and 30 (run 48587155951). Pre-Android 12 splash therefore uses a
`drawable-nodpi` PNG.

## Notification icon

The notification uses a dedicated monochrome small icon, `ic_stat_luna`, on the Media3
`DefaultMediaNotificationProvider` (`setSmallIcon(int)`, public in Media3 1.4.1). The full-colour
launcher artwork is not used for it, because Android draws small icons as an alpha mask.

The SystemUI `smallIcon` crash seen on API 30 has an unknown root cause. The provider change is
the fix candidate. It is **not** closed until a device run shows no `smallIcon` line in the log.

## Verification status (run 48597745308, see docs/VISUAL_REVIEW_MILESTONE_C1.md)

- Source check: the generator asserts 1254×1254 input and reads the file as-is.
- Previews rendered from the generated resources: `docs/evidence/milestone-c/icon/`. These are renders
  of the resources, not device captures.
- On-device: application-information screen captured on API 29, 30 and 34 (`appinfo-api*`). Not yet
  reviewed for the icon at launcher size. The launcher grid is not captured by CI.
- Notification small icon: on API 34 the shade shows the monochrome note glyph (run 48593918541).
  On API 29 and 30 the notification test asserts the title and captures the shade; those captures
  were not reviewed in this pass.
- **Not verified:** the splash on a real device; the adaptive mask on a physical device or a
  third-party launcher; the squircle and circle masks at launcher scale on a device.
- Adaptive-mask limitation: the farthest corner point is about 35.7 dp against a 36 dp visible
  radius, so a circle mask touches the artwork corners with very little margin.
