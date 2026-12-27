# Macha Stage 1 M2: acceptance record

Status date: 2026-12-08. Branch `arena/b20fd95b-macha`.

## 1. Decision

**M2 (Settings → Appearance) is APPROVED by the owner.** Accepted implementation commit: `1ca4185`.

Scope as approved: Settings opened from the Library header; Appearance with three choices (Macha dark, AMOLED black, Artwork); manual choice takes precedence over artwork; switching applies without restart and is saved in the existing `ThemeSettingsStore`. No system dynamic colour, no placeholder toggles, no light theme.

## 2. Evidence

| Item | Result |
|---|---|
| Main Android CI on `1ca4185` | Run `52064404146`: build, lint and unit tests pass; device tests pass on API 29, 30 and 34. |
| Manual theme workflow on `1ca4185` | Run `52064402914`: 15 of 15 cases PASSED on API 29, 30 and 34 (named results in the job notice). |
| Screenshots | Published on `ci-evidence/run-52064404146-api29`, `-api30`, `-api34` (72 files each). Key frames: `screens/settings-appearance-amoled-portrait.png`, `settings-appearance-artwork-no-track-portrait.png`, `settings-appearance-landscape.png`, `theme-cold-amoled-portrait.png`, `theme-live-1-macha.png`. |

Reviewed frames: AMOLED black portrait (API 29, 30); Artwork with no track portrait (API 29); Macha dark landscape (API 34). Selection indicators, spacing and typography were clear, with no clipping.

## 3. Defects

| ID | Defect | Status |
|---|---|---|
| D1 (blocking) | Settings back arrow had no tint and was invisible on AMOLED black. Status-bar icons were dark on dark. | **FIXED** in `1ca4185`. Back arrow uses the theme's on-surface colour. Light status-bar icons are set while Settings is open and restored on exit. Verified on AMOLED (API 29, 30) and Artwork (API 29) frames. |
| D2 | AMOLED "Now playing" preview card has no visible boundary on black. | **OPEN.** Not changed in M2.1, as instructed. |

## 4. Outstanding verification (not verified; not marked complete)

- Mini-player layering with Settings open. No existing test opens Settings during playback, and no frame shows the overlay over the mini player or the bottom bar.
- Settings opened from Library and back navigation: device tests pass on API 29, 30 and 34. No screenshot of the transition.
- Status-bar contrast in landscape after D1: the API 34 landscape frame shows no status bar. API 29 and 30 landscape frames were not reviewed after the fix.
- API 26 (no emulator in CI).
- Physical Xiaomi Mi A2.
- Real-track artwork at app root.
- Splash timing on device.
- AC-V-07: theme change updating all top-level screens and Now Playing without restart. Not verified beyond the Library and Settings paths.
- AC-V-08: user-facing reduce-transparency. Not implemented. Deferred in code to a later milestone.
- API 34 intermittent instability: `settingsOpensFromTheLibraryHeaderAndBackReturnsToLibrary` failed once on `730dcb7` with no failure text captured. It passed on `5aad3fa`, `1ca4185` and the main CI runs. Recorded as intermittent, not as fixed.
- Five-destination bottom navigation (N-1, AC-N-01). The bar still shows three tabs (Library, Liked, Playlists). This is existing navigation, not an M2 change, and the destination set remains an owner decision.

## 5. Repository boundary check (Stage 1 M1 and M2)

Commits from `6eaa1db` through `1ca4185` (Stage 1 documentation, M1, M1.1, M2 and M2.1) were checked against these protected paths:

- `core/playback`
- `core/data/src/main/kotlin/com/luna/core/data/scan`
- `core/data/src/main/kotlin/com/luna/core/data/local` (entities, `MusicDatabase.kt`)
- `core/data/schemas`
- `app/build.gradle.kts` and `gradle/libs.versions.toml`

**Result: no changes.** `applicationId` is `com.luna.app`. `minSdk` is still 24; the approved API 26 target (D-M1) is not applied.

**Separate integrity note for the owner.** Earlier commits on this branch, before Stage 1 (for example `43839d3`, `b9dfd52`, `b7f9d07`, `b73701e` and others), modify playback, scanner and database code. C.1 is NOT APPROVED. This report does not judge those commits. The owner should confirm whether they were authorised.

## 6. Carry-forward

- C.1 remains NOT APPROVED. Q-13 Option B remains authoritative.
- D-M1 (minSdk 26) remains approved as a target and is not applied.
- AC-V-08 and the five-destination navigation remain open.
- M3 has not been started. See `docs/MACHA_M3_PLANNING_REPORT.md`.
