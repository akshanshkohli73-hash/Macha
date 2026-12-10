# Liquid Glass rendering: Haze behaviour by Android version, and Luna's tiers

Status: **source-verified, not device-verified.** Everything in §1 was read from the Haze source at
the commits listed. No Android device or emulator was used. §4 lists the device tests that must run
before any claim about how it looks or performs.

## 1. What the Haze source does, by Android version

### 1.1 Haze 1.1.1 (commit `0cd75ba`; the version Luna's toolchain can build)

Toolchain: Kotlin 2.0.21, AGP 8.7.3, Compose Multiplatform 1.7.1. These match Luna's
(Kotlin 2.0.21, AGP 8.7.3, Compose BOM 2024.12.01). Haze 1.1.1 `minSdk` is 21.

| Android | Blur | What is drawn instead | Source |
|---|---|---|---|
| 12+ (API 31+) | Yes: `RenderEffect` on a hardware canvas | — | `haze/src/androidMain/.../RenderEffect.android.kt:40` (`< 31` returns `null`) |
| 10 (API 29) and 11 (API 30) | **No.** `createRenderEffect` returns `null` | A **tint scrim**, drawn with `fallbackTint`, or a boosted tint. A `mask` brush can make it a gradient. | `HazeChildNode.kt:288` (call) and `:370` (`drawEffectWithScrim()`); `HazeChild.kt:53` (`mask: Brush?`) |

Blur is on by default from API 32 (`HazeNode.android.kt:14`). On API 29 the content behind a
glass surface is **not blurred at all**. Only the scrim changes it.

**Required by Haze 1.1.1 (found on device, not in the docs):** the blur path throws
`IllegalArgumentException: backgroundColor not specified` unless `HazeStyle.backgroundColor` is set.
Haze's own documentation asks for an opaque colour, typically `colorScheme.surface`. The first BLUR
build crashed on API 34 for this reason (CI run 48558242445, fixed in `945f72d`). Every `HazeStyle`
in Luna sets an opaque `backgroundColor`.

The Haze 1.1.1 API Luna would use: `HazeState()`, `Modifier.haze(state)` on the content behind the
glass, and `Modifier.hazeChild(state, style)` on each glass surface, with `HazeStyle(backgroundColor,
tint, blurRadius, noiseFactor)` and `fallbackTint`.

### 1.2 Haze 2.2.0 (commit `0810060`; not buildable with Luna's toolchain today)

Toolchain: Kotlin **2.4.21**, AGP **9.5.3**, Compose Multiplatform **1.13.0**. Building it needs a
toolchain upgrade across the whole project, which is a separate decision (§5).

| Android | Blur | What is drawn | Source |
|---|---|---|---|
| 12+ (API 31+) | Yes, by default | Hardware `RenderEffect` | `haze-blur/.../BlurVisualEffect.android.kt:19` |
| 11 and below (API ≤ 30) | **Off by default.** Blur only if `blurEnabled` is set. | If enabled: **RenderScript** blur (software capture, see below). If RenderScript fails: a scrim. | `HazeBlurDefaults.android.kt:12` (`>= 31`); `BlurVisualEffect.android.kt:27-49` |

The RenderScript path (API ≤ 30, when enabled): content is captured in software into an
`Allocation`, and blurred with a maximum radius of 25 px. Larger radii are emulated by scaling the
capture (`RenderScriptBlurVisualEffectDelegate.kt:132-146` (cap at line 137)). The ADR `docs/adr/0004-…` says
screenshots were checked on Android API 28, 32 and 35, and that the adaptive default is designed
for performance. **Its frame cost on API 29 has not been measured here.**

So Haze 2 can produce a real blur on Android 10, but at a software cost. Haze 1.1.1 cannot.

### 1.3 Consequence for Luna

- **Milestone C uses Haze 1.1.1.** It builds with the current toolchain. On Android 10 it gives a
  tinted scrim, not a blur. Luna must design that fallback on purpose (§3).
- Vivi's `AppleMiniPlayer.kt` and `FloatingNav.kt` use the **Haze 2 API** (`HazeInput.Sources`,
  `hazeBlur`, `HazeBlurStyle`, `HazeColorEffect`). Adapting them means translating to the 1.x API
  (`haze`, `hazeChild`, `HazeStyle`). That is a real porting step, not a copy.
- `gradle/libs.versions.toml` lists `haze-blur` at `1.1.1`. **That module does not exist in 1.1.1.**
  It is not used by any build file yet. Milestone C must remove that entry.

## 2. Luna's glass tiers

Tier is chosen by a pure function of `Build.VERSION.SDK_INT`, so it can be unit-tested:

| Tier | Condition | Look |
|---|---|---|
| `BLUR` | API ≥ 31 | Haze blur (1.1.1 `RenderEffect`) + tint + highlight rim + soft shadow |
| `TONAL` | API 24–30 (includes Android 10) | No blur. Haze scrim with a gradient `mask` for depth, plus Luna-drawn tonal layering, highlight and shadow |
| `OPAQUE` | User "reduce transparency" (planned, Milestone G, a real preference) | Solid tonal surface, no tint alpha, no highlight |

Tier and the user's per-surface switches are separate. A user can turn glass off on a surface, and
then that surface uses the same tonal look as `TONAL` without any Haze call.

## 3. The Android 10 presentation (`TONAL` tier)

The goal is to avoid a flat Material look. Depth comes from light and tone, not blur. Each layer
below is a Luna-drawn modifier, not a Haze feature:

1. **Tonal body.** Vertical gradient from the scheme's `surfaceContainerHigh` (top) to
   `surfaceContainer` (bottom), at 88–92% alpha. Dark theme keeps the near-black base from the
   design system (`#0E0E12`-leaning, not pure black).
2. **Haze scrim** (from the library) on top of the content behind it, using `fallbackTint` and a
   gradient `mask`. It makes content behind the surface recede. It does not blur it.
3. **Highlight rim.** A 1 dp border with a brush from `Color.White` at about 0.35 alpha (top-left)
   to about 0.04 alpha (bottom-right). Only on pills and the mini player, never on large surfaces.
4. **Depth.** A shadow of 4–6 dp, low spread, clipped to the shape. Only on surfaces that float
   (mini player, nav bar). Not on cards.
5. **Artwork tint (optional).** The mini player and the full-screen player may tint the body with a
   colour from the artwork. This is a palette calculation, and it is off below the contrast threshold
   (§6).

What `TONAL` cannot do, and Luna will not pretend it can: real refraction, real background blur, and
the moving highlight of the API 33+ path. The visual difference between `BLUR` and `TONAL` is
expected and should be shown to the user in the settings description, not hidden.

## 4. Device tests required before claiming the look

These cannot be done in this sandbox. Each needs a real or emulated device.

- **API 29 (the owner's Android 10 phone):** screenshot of the mini player and nav bar on a
  scrolling list; confirm the scrim, gradient and rim render; measure frame time over 10 s of scroll.
- **API 30:** same as API 29, to confirm nothing differs.
- **API 31 and 34 (emulator):** `BLUR` tier renders; compare frame time with `TONAL`.
- Add API 29 to the CI device matrix in Milestone C (`google_apis`, x86_64). The current matrix is
  API 30 and 34.

Pass criteria are written before the test: text contrast ≥ 4.5:1 on every glass surface, no dropped
frames in a 10 s scroll on the owner's device compared with a plain surface, and no crash on a
device with no GPU acceleration (software canvas).

## 5. Decisions for review

1. **Haze 1.1.1 now, Haze 2.x later.** 2.x needs Kotlin 2.4.21, AGP 9.5.3 and Compose MP 1.13. That
   is a separate, approved toolchain migration. My recommendation is to keep 1.1.1 for Milestone C
   and D, and to decide the migration after the first device results.
2. **Android 10 uses `TONAL`, not RenderScript blur.** RenderScript blur is available in Haze 2 but
   needs a toolchain upgrade and has an unmeasured software cost on API 29. I recommend trying it
   only after device measurements exist.
3. **"Reduce transparency" is a setting**, not an automatic system flag. It must be a real
   preference, implemented in Milestone G.

## 6. Contrast and performance rules

- Text on glass: the text colour must meet 4.5:1 against the rendered tint, computed from the
  scheme. A unit test checks the token pairs. Artwork-derived tints fall back to the scheme when the
  contrast check fails.
- Glass surfaces are never inside a `LazyColumn` item. Lists stay plain for scrolling performance.
- At most two glass surfaces are visible at once (mini player and nav bar). The full-screen player
  uses an artwork-derived gradient backdrop, not a live blur, on every API level.
- A Haze source node wraps the root content once (in the shell, Milestone D). Feature screens do not
  each create their own capture.
