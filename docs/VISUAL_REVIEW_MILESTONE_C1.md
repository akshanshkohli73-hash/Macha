# Milestone C.1 visual review

Status: **not approved, not closed.** This file records what was actually inspected, what was not, and
what remains open. A screenshot that exists is not treated as proof of a visual property.

Evidence source: CI run `48597745308` (commit `579e536`, with test changes up to `ba58bdf`).
Published to `ci-evidence/run-48597745308-api{29,30,34}`.

## Verification statuses used below

- **PASS**: a captured image or test assertion confirms the property.
- **FAIL**: a captured image or log shows the property is wrong.
- **NOT VERIFIED**: no evidence, or the evidence is invalid (for example, identical frames).

## A. Screenshot inventory and validity

| Capture set | Count | Valid? | Reason |
|---|---|---|---|
| `miniplayer-api*-01-playing`, `-02-after-next` | 2 per API | Yes, except see below | Real app. Library screen with the real mini player. |
| `frame-api*-next-0..3` | 4 per API | **Partly** | Taken 120 ms apart. On API 30, frames 0–2 are byte-identical, and frame 3 equals `02-after-next`. The 450 ms cross-fade is not resolved by these captures. |
| `frame-api*-paused`, `-resumed` | 1 each per API | Captured; not reviewed | Play/pause step of the real mini player. |
| `swipe-api*-1-rest`, `-2-drag-held`, `-3-release`, `-4-settled` | 4 per API | **No** | All four frames are byte-identical on every API. The bar does not move in any capture. |
| `notification-api*` | 1 per API | Captured on all three APIs | The test asserts the shade shows the playing title before capture (see §F). |
| `02-notification-playing`, `03-background` | 2 per API | **No** | Legacy captures from `PlaybackDeviceTest`. On API 29 and 30 they duplicate `01-playing`, which is the Library screen. They are not notification evidence and must not be used as such. |
| `appinfo-api*` | 1 per API | Captured | Application-information screen. Test asserts "Luna" text. |
| `glass-*`, `mini-artwork-*` | 3–4 per API | Captured; partly reviewed | See §D. |

The evidence gate (`tools/ci/verify-evidence.py`) rejected run `48597745308` on API 30, API 29 and
API 34 because of the identical swipe frames. The gate is correct to fail; the evidence was
still published by the always-run step.

## B. Brand identity (what was inspected)

- **Original artwork:** `brand/macha-icon-original-1254.png`, 1254×1254 RGBA, unmodified (SHA-256 in
  `docs/BRAND_ICON.md`). Not re-inspected in this pass.
- **Mini-player artwork:** the artwork shown in the bar on API 29 (`miniplayer-api29-01-playing`) is
  the supplied Macha artwork, read through the real playback metadata path. It is recognisable and
  not stretched. **PASS for artwork presence in real playback.**
- **Launcher icon at actual size, adaptive icon, circle and squircle masks, splash:** **NOT VERIFIED**
  in this pass. The launcher grid is not captured by CI (defect D11). Previews from
  `docs/evidence/milestone-c/icon/` are renders of the resources, not device captures.
- **Application information (`appinfo-api*`):** captured on all three APIs. The label and icon were
  not reviewed in this pass.
- **Splash screen:** **NOT VERIFIED.** Not captured.

## C. Artwork-aware gradient (ArtworkPalette)

- Real playback artwork reaches the bar: track A carries test artwork through `MediaMapping`, and the
  bar shows it on API 29 (`miniplayer-api29-01-playing`). Track B has no artwork (`02-after-next`).
  This is the fallback case. **Partly verified:** the transition frames are not reliable (see §A), so
  the cross-fade is **NOT VERIFIED**.
- Palette changes with track: asserted by the frames only in the sense that track B differs;
  the palette change itself was not measured.
- Missing artwork fallback: the bar renders the plain tonal body when there is no artwork. Seen on
  track B in `02-after-next`.
- Extraction is cached per URI (`ArtworkPaletteLoader`), and recomputation is keyed on `uri`. Not
  profiled.
- Liquid Glass conflict: not assessed on device beyond the API 29 tonal captures.

## D. Mini-player and Liquid Glass

- **API 29 real playback** (`miniplayer-api29-01-playing`): the bar shows the artwork, title
  `luna-test-tone-a`, `<unknown>` artist, pause and skip controls, aligned on one row. The bar
  overlays the Library list and sits above the navigation bar. **PASS for layout and control
  alignment on API 29.** Typography and spacing were read from this capture; no pixel measurement.
- **Footer (D2):** the footer text that overlapped the bar in run `48591793376` is **not present** in
  this run's capture, and there is no text overlapping the bar. Because the footer is absent from the
  capture, the footer clearance is **not verified**. D2 stays open.
- **API 34 Library with mini player** (`miniplayer-api34-01-playing`): the bar shows title and
  controls; no footer text is visible. Same caveat as API 29.
- **Glass over content (`glass-*`, `mini-artwork-*`):** the scene behind the bar is high-contrast
  lyric lines (teal and amber bands). On API 34, `swipe-api34-2-drag-held` shows the bar over the
  lyric bands with its artwork, the lyric text under the bar is partly visible through the
  glass, and the bar's own text (`Swipe test track`, `Luna`) reads clearly. **PASS for text
  readability on API 34.** Whether this is real Haze blur or only tonal layering was not separated
  from the frame; see §D below.
- **API 34 blur:** Haze 1.1.1 blur is an API 31+ path (`GlassTier.BLUR`). The capture was not
  compared against an unblurred reference, so **actual blur is NOT VERIFIED**.
- **API 29 tonal fallback:** `glass-tonal-*-api29` captured. Not compared against a reference. The
  tonal body, rim and shadow are documented in `docs/GLASS_RENDERING.md`; the visual difference from
  the stock surface is **NOT VERIFIED**.
- **Surface depth:** **NOT VERIFIED** as a separate check.

## E. Animations

- **Swipe beginning, mid-drag, release, settled:** **NOT VERIFIED.** The four frames are byte-identical
  on API 29, 30 and 34, so no motion is visible in the captures. The gesture callback did fire
  (`nextCalls == 1` assertion passed), so the gesture is recognised but its visual change is not
  captured. Likely cause: the capture is taken while the pointer is down inside the Compose
  test's `performTouchInput` block, and the frame is not re-presented. Not proven; open.
- **Artwork transition:** see §C. **NOT VERIFIED** as motion.
- **Play/pause and next/previous:** functional, not visual. Verified by assertions in
  `MiniPlayerDeviceTest` (see §F/§H). Frames captured (`frame-api*-paused`, `-resumed`); not reviewed.
- **Spring return:** **NOT VERIFIED.**

## F. Notification and playback (see also §H)

- The notification test asserts that the shade shows the playing track's title, then captures
  `notification-api*`, then uses the shade's Pause and Play actions and asserts the real player state.
  In run `48597745308` the test passed on all three APIs. The screenshots were not reviewed in this pass.
- On API 34 in run `48593918541`, the shade screenshot shows the monochrome note glyph in the status
  bar and in the media card, with the title `luna-test-tone-a`. **PASS on API 34.**
- On API 30 in run `48591793376`, a SystemUI `smallIcon` crash was logged. It did not recur in run
  `48597745308`, but the cause is not identified (D8 stays open).

## G. Documentation status

- `docs/BRAND_ICON.md`: corner radius and adaptive-mask measurements are recorded. The notification
  and verification sections are updated to match this review.
- `docs/SOURCE_MANIFEST.md`: the `ArtworkPalette.kt` line previously said "No code copied". That
  claim has not been verified line by line against Vivi. It is corrected to say the concept is
  adapted and the comparison is outstanding.
- `NOTICE.md`, `docs/FEATURE_MATRIX.md`: updated only for statements that are verified.

## H. Test matrix

See the matrix in the final report to the user. The authoritative status for each item is the one
above, not the CI green/red status.

## I. Open defects

- D2 footer overlap: open. Footer not visible in the latest capture; clearance unverified.
- D5 swipe motion: open. Frames identical on every API.
- D8 SystemUI smallIcon crash: open. Seen on API 30 once; not reproduced in the latest run.
- D15 playback after skipping: open. Failed in two earlier runs (API 29 and 30); passed in run
  `48597745308` on all three APIs. Not closed on one passing run. See the report.
- D6, D7, D9, D10: unchanged. See the report.
