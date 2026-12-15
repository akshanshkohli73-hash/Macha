# Macha Stage 1 plan: theme and design foundation

> **Blocker resolution (2026-12-08).** T-1 and T-2 are answered by D-V1 and D-V2 (manual precedence, no automatic system dynamic colour, AMOLED included); see `MACHA_STAGE_1_BLOCKER_RESOLUTION.md` §3. T-3 is recommended as Settings → Appearance (§4 there). The environment is resolved: local Gradle cannot run in this sandbox, and the repository CI baseline on `6eaa1db` passed (§2 there). The M1 scope is in §6 there.

**Status:** plan only. Documentation, Stage D.2 Part B.
**Branch:** `arena/b20fd95b-macha`. **Base:** `d4cdfd3` (Stage D.2 closure).
**Gate:** Q-13 is OWNER-APPROVED Option B. Stage 1 is independent UI and design work, so it is not C.1-gated. C.1 remains NOT APPROVED. Stage 1 must not touch playback, queue, database or scanner code.
**Scope limit:** public identity is Macha. No Kotlin package or `applicationId` migration in Stage 1. Identity Phase 1 is a separate decision.

## 1. Current state (read from source)

| Area | File | Finding |
|---|---|---|
| Theme entry | `core/design-system/.../theme/Theme.kt` | `LunaTheme(config, content)`. Dark is `isSystemInDarkTheme()` unless `config.darkTheme` is set. Dynamic colour is on by default on API 31+ (`useDynamicColor = true`). Otherwise it uses `LunaDarkScheme` or `LunaLightScheme`. |
| Config | `Theme.kt` | `LunaThemeConfig(darkTheme: Boolean?, useDynamicColor: Boolean = true, density: UiDensity)`. It has a doc comment saying "persisted in DataStore by the app layer", but nothing persists it yet. |
| Caller | `app/.../MainActivity.kt` | Calls `LunaTheme { LunaApp() }` with defaults. The preference is never read, so the user cannot choose a theme. |
| Palette | `theme/Color.kt` | Seed `#6C5CE7`. Hand-tuned dark scheme with surface `#0E0E12`, not pure black. Light scheme with surface `#FCF8FF`. No AMOLED variant. |
| Motion and density | `theme/Tokens.kt` | `LunaSpacing` scaled by `UiDensity` (COMFORTABLE, COMPACT, SPACIOUS). `LunaMotion` durations. `LocalReduceMotion` reads `ANIMATOR_DURATION_SCALE`. |
| Shapes and type | `Tokens.kt`, `Type.kt` | `LunaShapes`, `LunaRadius`, `LunaTypography`. |
| Glass | `glass/GlassTier.kt` | BLUR at API 31+, TONAL below. `reduceTransparency` is hard-coded `false` because no setting exists. Haze is provided by the app shell. |
| Contrast | `glass/Contrast.kt` | WCAG `relativeLuminance` and `ratio`, with `AA_NORMAL_TEXT = 4.5`. Existing `ContrastTest` checks the dark and light glass bodies. |
| Artwork tint | `components/ArtworkPalette.kt` | `ArtworkPaletteLoader` (Palette API, 128 px decode, 32-entry LRU). `ArtworkTintPolicy` (weights 0.42/0.18 dark, 0.26/0.12 light). `rememberArtworkTint` derives dark from surface luminance. Used by the mini player only. |
| Preference storage | `core/data/.../settings/PlaybackSettingsStore.kt`, `DspSettingsStore.kt` | Each is a `preferencesDataStore` with its own file, `@Singleton`, and `@ApplicationContext`. This is the pattern to copy. These are data-layer files, so a theme store should be new and isolated, not an edit to playback stores. |
| Hard-coded colour | repo-wide | Zero `Color(0x…)` literals outside `theme/Color.kt`. Components already use the theme. |
| Tests | `core/design-system/src/test/...` | `ArtworkTintPolicyTest`, `MiniPlayerSwipeTest`, `ContrastTest`, `GlassTierPolicyTest`. Instrumented: `GlassSurfaceScreenshotTest` and `MiniPlayerGestureFramesTest` in `app/src/androidTest`, both forcing `useDynamicColor = false`. |
| Settings UI | `app/` | No Settings screen exists. The theme selector needs an entry point, which is a navigation decision. |

**Dependency note:** `shimmer` is declared in `gradle/libs.versions.toml` but unused (DEP-1). Stage 1 must not add a second animation library.

## 2. Stage 1 scope

Allowed in Stage 1:

1. **Theme preference model and persistence.** A new `ThemePreferenceStore` in `core/data` (or `core/design-system` if it stays UI-only), following the DataStore pattern. Keys: mode (system, light, dark), colour source (manual seed, artwork-derived, system dynamic), AMOLED on or off. Missing values use the defaults. Store only enums and booleans.
2. **Precedence rules**, as a pure, JVM-testable policy object. Proposed order:
   - Dynamic colour is used only when the user has chosen "system colour" and the device is API 31 or later.
   - Otherwise the user's manual choice applies.
   - Artwork-derived colour applies only when the user has chosen it and the source artwork exists. It falls back to the manual seed when the artwork is missing or decoding fails.
   - AMOLED changes only the dark background and surface tokens. It never changes text or accent colours, and it applies only when the resolved mode is dark.
   This ordering needs owner confirmation, because D-V1 says no dynamic-colour opt-in in V1. See §5.
3. **AMOLED dark scheme.** A variant of `LunaDarkScheme` with the surface container tokens set to near-black (for example `#000000` for surface, with a small step for containers) and the contrast test extended to cover it.
4. **Manual seed selection.** Start with the violet seed and a small, fixed set of accessible seeds. Each seed has its own dark and light scheme, checked against the contrast policy before it is offered.
5. **Artwork-derived selection.** Reuse `ArtworkPaletteLoader` and `ArtworkTintPolicy`. Do not add a new decoder. Move the seed derivation into a pure function that is tested on the JVM.
6. **Wiring.** `MainActivity` reads the preference from a `Flow` and passes it to `LunaTheme`. Read it before first composition, or accept one frame of the default. Choose and record which.
7. **Reusable design components** that do not touch playback, using existing components as the baseline: section header, settings row, theme swatch chip, and a preview card for the selector. Keep them stateless.
8. **Accessibility:** honour `LocalReduceMotion` in any new motion, add content descriptions to swatches, and keep touch targets at least 48 dp.
9. **Tests:** pure policy tests for precedence, AMOLED contrast, seed contrast, and fallback when artwork is missing. Store round-trip tests where practical.

Not allowed in Stage 1 (blocked by D.2 or by the existing decisions):

- Playback engine, MediaSession, queue, transport, playback state, speed, play-count logic.
- Scanner or database reconciliation, or any Room migration.
- `applicationId` or Kotlin package changes.
- Light theme or dynamic-colour opt-in as a V1 default, which conflicts with D-V1 (see §5).
- Online integrations, credentials, or upstream code copying.

## 3. Accessibility and contrast

- The existing WCAG 4.5:1 policy (`Contrast.AA_NORMAL_TEXT`) becomes the gate for every scheme and seed before it is offered. Add a test that fails when any offered combination is below the gate.
- AMOLED must keep `onSurface` and `onSurfaceVariant` above 4.5:1 against the black surface. Check these combinations in the test, not only the primary colours.
- Artwork-derived accents can be low-contrast on dark artwork. The policy must clamp or fall back to the seed when the resulting colour fails the gate.
- Reduce-motion and reduce-transparency are separate. `reduceTransparency` needs a real preference before `GlassTierPolicy` can use it, which is later than Stage 1.
- The screen reader labels for swatches and the theme selector are part of the acceptance criteria.

## 4. API 26 compatibility and minSdk

- Current `minSdk` is 24 in six modules. D-M1 approves 26 as the target, but it has not been applied, and it is gated on "after C.1 closure, as its own PR" (see freeze §13 interpretation and Q-10).
- Stage 1 must compile and run on API 26 without relying on API 31 features. The dynamic-colour branch uses `Build.VERSION.SDK_INT >= S` and is already guarded.
- Do not apply the minSdk change inside Stage 1. Confirm the Q-10 wording first. The one dead guard (`SDK_INT < O` in `GlyphSmallIconProvider.kt`) is in `core/playback` and is out of scope.
- Verification at API 26 is **not possible in this sandbox** (see §7).

## 5. Dynamic colour and the V1 decisions

- D-V1 and Q-7/Q-8 resolve that V1 has no light theme and no dynamic-colour opt-in by default. The current code still defaults `useDynamicColor = true` on API 31+, which is the conflict.
- Stage 1 must not silently change the default. Options for the owner:
  - **A.** Keep system colour as the default on API 31+ (current behaviour), and treat the manual seed and artwork options as additions.
  - **B.** Make the manual Macha seed the default, and offer system colour only as an explicit opt-in.
- This is a product decision, so it must be recorded as an owner decision before implementation. I have not assumed either answer. This plan records it as a new open item (see §8).

## 6. Mi A2 and performance risks

- The Mi A2 (Android 8.1 maximum, API 27) is the reference low-end device. It cannot run the Android 12 path, so the tonal fallback is what it will see. Verify this on the device when it is available, not from emulator results.
- Artwork decode is off the main thread and capped at 128 px (`MAX_SIDE_PX`). Keep the 150 ms debounce so fast skipping does not decode every track.
- `LunaSpacing.scaled` and the new theme `Flow` must not restart composition for every frame. Collect the preference once in `MainActivity`.
- Glass blur is API 31+ only. On the Mi A2 the tonal tier applies, so the AMOLED work must not depend on blur.
- Profile recomposition during theme change with the layout inspector. Do not claim a result without a trace.

## 7. Verification blockers (environment)

Checked on 2026-12-08 in this sandbox:

- `java` and `javac`: not installed. `JAVA_HOME`: unset.
- `ANDROID_HOME` and `ANDROID_SDK_ROOT`: unset. No `sdkmanager`, `adb`, or `gradle` on PATH. No `local.properties`.
- `services.gradle.org`, `dl.google.com`, `maven.google.com` and `repo1.maven.org`: **not reachable**. Only `registry.npmjs.org`, `pypi.org` and GitHub are allowed, so the Gradle wrapper (8.9) and the Android Gradle dependencies cannot be downloaded.

**Consequence:** Stage 1 implementation (Part C) cannot run a build, lint, unit tests, instrumented screenshot tests, or an emulator. Part C must stop at its first build step and report the blocker. It must not claim a build.

Unverified until a machine with the SDK and a physical Mi A2 is available: compilation, lint, unit tests, screenshots in portrait and landscape, API 26 runtime, DataStore persistence across process death, and all Mi A2 performance behaviour.

## 8. New open items for the owner

These are not approved. They are listed so they cannot be assumed.

| ID | Question | Why it matters |
|---|---|---|
| T-1 | Default colour source: system dynamic colour on API 31+ (A), or the Macha seed with system colour as an explicit opt-in (B)? | Conflicts with D-V1 and the current `useDynamicColor = true` default (§5). |
| T-2 | Is the AMOLED option a V1 setting, or deferred? | Not stated in the decision set. |
| T-3 | Where does the theme selector live: a Settings screen, or a section of an existing screen? | No Settings screen exists. This is a navigation decision. |
| T-4 | Is a Stage 1 build environment with the Android SDK and the Mi A2 available, and when? | Without it, Part C cannot be verified. |

## 9. Proposed increments (Part C, after the environment blocker is cleared)

1. Baseline: `./gradlew :core:design-system:testDebugUnitTest` and `:app:assembleDebug`, recorded as-is before any change.
2. Pure theme-policy types and tests (precedence, fallback, contrast gate). No UI change.
3. `ThemePreferenceStore` with round-trip tests.
4. AMOLED scheme plus contrast tests.
5. `MainActivity` wiring, so the saved preference is read.
6. Reusable settings components and the selector, portrait and landscape.
7. Accessibility pass: labels, touch targets, reduce motion.
8. Screenshot review across available emulator configurations.

Each increment is a separate commit. No increment changes playback, queue, database or scanner code, and no increment changes `applicationId` or package names.

## 10. Regression risks

- Changing `LunaTheme`'s default could change every screen at once. Keep the default identical until T-1 is answered.
- The mini player depends on `rememberArtworkTint` deriving dark from surface luminance. An AMOLED surface must still be classed as dark.
- `GlassSurfaceScreenshotTest` and `MiniPlayerGestureFramesTest` force `useDynamicColor = false`. Keep them passing, or update them explicitly.
- The `LunaThemeConfig` doc comment says it is persisted. It is not yet, so the comment must be corrected when persistence lands.
- No change may make a playback control or the mini-player gesture depend on the new theme state in a way that alters its hit testing.

## 11. Completion criteria for Stage 1

Stage 1 is complete only when all of these hold, with evidence:

- The preference persists across process death. (Needs a device or instrumented test.)
- Precedence matches the approved T-1 answer, and is covered by JVM tests.
- The AMOLED scheme and every offered seed pass the contrast gate in tests.
- Portrait and landscape screenshots are inspected for each supported mode.
- The build, lint and unit tests run, with results recorded. (Blocked until T-4.)
- Playback, queue, database and scanner regression evidence is recorded as "no changes made", with the diff proving it.
