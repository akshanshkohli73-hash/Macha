# Macha Stage 1 UI closeout

Status date: 2026-12-08. Branch `arena/b20fd95b-macha`. **C.1 NOT APPROVED. AC-V-08 NOT APPROVED. Phase 3 BLOCKED.**
Public identity: Macha (D-G8). `com.luna.app` and `luna.db`: unresolved, not changed here. 29 scaffold-era commits: authorisation UNKNOWN, not reverted. D-H2 and D-H3: OPEN. M2: APPROVED (`1ca4185`).

This record covers independent UI work only. No playback, MediaSession, queue, scanner, database, `applicationId`, minSdk, dependency, navigation-architecture or AC-V-08 change was made.

## 1. Completed work

| # | Task | Result |
|---|---|---|
| 1 | **D2**: AMOLED preview card edge invisible on black | Fixed. 1 dp `outlineVariant` border on the theme preview card. Visible in the AMOLED Settings frame (API 29). |
| 2 | **AC-V-07 (top-level tabs)**: no test checked that the live theme change reaches each tab | Added a device test. In one activity instance, AMOLED paints pure black on Library, Liked and Playlists; Macha dark does not. Stored value checked. Passed on API 29, 30 and 34. |
| 3 | **Readability**: section headers, empty-state titles, playlist-detail title and playlist names had no colour and rendered black on Macha dark (seen on the Playlists tab) | Fixed. Each now uses `onSurface`. Verified on Macha dark Playlists (API 29) and the Library header. |
| 4 | **Accessibility review (static)** | Done. See §4. No blocking defect found. |
| 5 | **Splash timing** | **Not measured.** Implementation checked (see §4). |

## 2. Commits

| Commit | Change |
|---|---|
| `44bbf47` | fix(settings): outline the theme preview card (D2) |
| `114a081` | test(theme): AC-V-07 top-level tab check; workflow expected count 15 → 16 |
| `7248018` | test(theme): save a frame per top-level tab (evidence only) |
| `997f2d0` | fix(ui): set titles to `onSurface` (readability) |

Files changed: `core/design-system/.../components/ThemeComponents.kt`, `core/design-system/.../components/LunaComponents.kt`, `app/src/main/.../ui/CollectionsScreens.kt`, `app/src/androidTest/.../DeviceTestSupport.kt`, `app/src/androidTest/.../ThemeModesDeviceTest.kt`, `.github/workflows/artwork-theme-device.yml`, and this document.

## 3. Test results (by API level)

**Final code commit `997f2d0`** (last verified state of the code):

| Run | API 29 | API 30 | API 34 |
|---|---|---|---|
| Manual theme workflow `52072326267` | success, 16/16 | success, 16/16 | success, 16/16 |
| Main Android CI `52072328065` | success (74 instrumented tests in the job) | success | success, **74 executed, 74 passed, 0 failed** |

Build, lint and unit tests on `997f2d0`: success (main CI `52072328065`).

**Intermediate commits, for the record:**

- `114a081`: manual `52067927999` 16/16 on API 29, 30 and 34. Main CI `52067923172` success on all levels.
- `7248018`: manual `52069630728` 16/16 on all levels. **Main CI `52069631565`: API 34 failed, 71 of 74 passed.** The three failures were `NotificationPermissionTest.libraryRequestsNotificationPermissionWhenMissing`, `NowPlayingDeviceTest.miniPlayerTapOpensNowPlayingAndBackClosesIt` and `MiniPlayerGestureFramesTest.swipeFrames`. In each the focused window was the launcher's "Pixel Launcher isn't responding" dialog, not the app. A rerun of the failed job (`161006209801`) failed the same three tests. This matches the documented API 34 intermittent instability. No test was weakened. The next push (`997f2d0`) passed 74/74 on API 34.

No change in this closeout touches the failing tests' code.

## 4. Screenshot evidence and review

Published to the `ci-evidence/run-<id>-api<level>` branches.

| Frame | Source | Reviewed result |
|---|---|---|
| `settings-appearance-amoled-portrait.png` | run `52067923172`, API 29 | D2 fixed: preview card outline visible on black. |
| `theme-tabs-2-liked-amoled.png` | run `52069631565`, API 29 | Liked, AMOLED: pure black, legible empty-state text. |
| `theme-tabs-4-playlists-macha.png` | run `52069631565`, API 34 | **Before fix:** "Playlists" and "No playlists yet" nearly invisible. |
| `theme-tabs-4-playlists-macha.png` | run `52072328065`, API 29 | **After fix:** both titles legible on Macha dark. |
| `theme-tabs-1-library-amoled.png` | run `52072328065`, API 34 | Library, AMOLED: "Library" header legible, list and nav clear. |

Portrait and landscape: the tab frames are portrait only. The landscape Settings frame from `1ca4185` is unchanged by this closeout.

**Accessibility (static review).** Icons without a content description sit beside a text label or inside a labelled control (for example the "New playlist" and "Play" buttons, the bottom-bar items, and the artwork next to a title). Screen readers still announce them, so they are not defects. The one control below 48 dp is the Now Playing button at 36 dp (`NowPlayingScreen.kt:345`). It belongs to the Now Playing screen, which is gated by the Now Playing approval (G3), so it is **not changed** here. Contrast of the Macha and AMOLED text colours is covered by the existing unit tests recorded for AC-V-06 (unit level).

**Splash timing.** `MainActivity` keeps the splash on screen while the saved theme is unknown (`setKeepOnScreenCondition { mode == null }`). That behaviour is implemented. No timing measurement was taken, so splash timing remains **unverified**.

## 5. Acceptance criteria

| Criterion | Status |
|---|---|
| AC-V-07 for Library, Liked and Playlists | **Verified** (API 29, 30, 34; named test, pixel check, screenshots) |
| AC-V-07 for Now Playing | **Not verified** (needs a playing track; not covered) |
| AC-V-08 | **Not implemented, not approved.** Unchanged. |
| D2 AMOLED preview boundary | **Fixed** (visual evidence on API 29) |
| Readability of titles on Macha dark | **Fixed** (visual evidence on API 29 and 34) |
| Accessibility review | Done (static). No blocking defect. One 36 dp control noted, not changed (Now Playing gate). |
| Splash timing | **Not verified** |

## 6. Remaining blockers

- **C.1 NOT APPROVED.** Playback-dependent work and Phase 3 stay blocked.
- **AC-V-08 NOT APPROVED.** Reduce-transparency row not implemented.
- **Now Playing:** AC-V-07 for Now Playing unverified; 36 dp button under the Now Playing gate (G3).
- **Mini-player layering** with Settings open: no test or frame covers it.
- **API 26** and **physical Mi A2**: not run. No emulator or device evidence.
- **Real-track artwork at app root**: unverified.
- **Splash timing**: unverified.
- **API 34 intermittent instability**: observed again on `7248018` (3 of 74, focus and launcher ANR), recovered on `997f2d0`. Still recorded as intermittent.
- **Identity** (D-G8 vs `com.luna.app`, `luna.db`): owner decision.
- **29 scaffold-era commits**: authorisation UNKNOWN.
- **D-H2 and D-H3**: OPEN.
- **Five-destination navigation (N-1)**: open owner decision; the bar still shows three tabs.

## 7. Can Stage 1 formally close?

**No.** The UI work listed above is complete with evidence, but Stage 1 cannot close while these remain open: API 26 and the physical Mi A2 are unverified; real-track artwork, splash timing, and AC-V-07 for Now Playing are unverified; AC-V-08 is not approved; and the identity and authorisation decisions are unresolved. Nothing unverified has been marked complete.
