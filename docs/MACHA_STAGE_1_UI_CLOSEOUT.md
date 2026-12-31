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

## 8. Later round: Now Playing AC-V-07, Settings over the mini player, API 26

Scope: test and CI-workflow commits only. No playback, queue, MediaSession, transport, scanner, database, `applicationId`, Listening History, play-count, repeat-one or AC-V-08 change. No test assertion was weakened.

### Commits (branch `arena/b20fd95b-macha`, after `be38750`)

| Commit | Change |
|---|---|
| `dd1a44f` | test(theme): AC-V-07 for Now Playing (theme changed on the same activity while Now Playing is open); `DeviceTestSupport.pixelArgb` |
| `f225abe` | test(settings): pixel check that Settings is painted over the mini player, with a screenshot |
| `b482ec1` | ci(theme): manual workflow adds API 26 (evidence only), the two new tests (expected 18), `installDebug`, cold-start timing (`tools/ci/measure-startup.sh`) |
| `552d936` | test: grant runtime permissions with `pm grant` below API 29 (`UiAutomation.grantRuntimePermission` is missing on API 26) |
| `f6c127e` | ci(theme): report lists failures first and splits output across notices (the old single notice cut off failures) |
| `3248f9c` | test: screenshots below API 29 write `Download/luna-evidence` directly (`MediaStore.Downloads` is API 29+) |
| `9b292f9` | ci(theme): generate and push the synthetic tones (the two new tests seed from `/sdcard/Music`; this workflow never did) |
| `6cb5f32` | ci(theme): retry the tone push, as `run-device-tests.sh` does (API 30 can refuse the second copy once) |
| `74d16c1` | ci(theme): tone push as single-line commands (the emulator runner runs each script line in its own shell) |
| `16292ce` | test(theme): AC-V-07 screenshot is taken before the AMOLED pixel check (evidence only; assertion unchanged) |
| `cfc3f19` | ci(theme): pull `Download/luna-evidence` into the artifact |

### Test results (manual theme workflow, latest run `52947322488` on `cfc3f19`)

Each API level ran 18 cases. Reported separately:

| API | Passed | Not passed | Failing case |
|---|---|---|---|
| 26 (emulator) | 17/18 | 1 | `changingTheThemeWhileNowPlayingIsOpenRepaintsItWithoutRestart` |
| 29 | 17/18 | 1 | same |
| 30 | 17/18 | 1 | same |
| 34 | 17/18 | 1 | same |

On every level `settingsIsPaintedOverTheMiniPlayer` **passes**. The earlier runs `52940775105` (API 29, 30, 34 failing at seed, and API 26 at permission grant) and `52943695658` (API 26 at screenshot, API 29 at the one AC-V-07 check) are superseded by the fixes above. Run `52944764126` failed on all levels at the tone push. Run `52945240903` (`16292ce`) gave the same 17/18 on all four levels.

Main Android CI `52945241527` (`16292ce`): build, lint and unit tests **success**. Device tests failed on API 30 and 29 (`NowPlayingThemeDeviceTest` line 96, the same AMOLED check). API 34 failed with the same check plus `NotificationPermissionTest.libraryRequestsNotificationPermissionWhenMissing` (launcher focus, the documented API 34 intermittent failure). Main CI is **red on this branch** because of the AC-V-07 Now Playing test. The test was not weakened.

### The open failure: AC-V-07 Now Playing, AMOLED check

- Assertion: after `setMode(AMOLED_BLACK)` with Now Playing open, the pixel at (2, height/2) must be `0xFF000000`.
- Observed: `0xFF141218` on API 26, 29, 30 and 34 manual runs and on API 29 and 30 main CI. That value is the Material 3 default dark background, which Macha dark uses (`LunaDarkScheme` sets no `background`). On API 34 main CI it was `0xFF08070A`, close to black but not black. The value changes between runs, so the frame is not stable within the 2.5 s settle.
- Code read: the theme is applied once in `MainActivity` via `LunaTheme`, and `NowPlayingScreen` paints `colorScheme.background`. Nothing in the code obviously keeps the old scheme. The Settings AMOLED test passes through the same `setMode` path.
- Cause: **not confirmed.** The screenshot is now taken before the check (`16292ce`), but the artifacts could not be downloaded from this sandbox (blob storage unreachable). The owner or a reviewer needs to open the `theme-device-api*` artifact, `nowplaying-theme-2-amoled-api*.png`, to see the frame.
- Status: **AC-V-07 for Now Playing is NOT verified.** It is a failing test on this branch, and it is not a flake.

### Other items

- **Settings over the mini player:** `settingsIsPaintedOverTheMiniPlayer` passes on API 26, 29, 30 and 34 (pixel check plus screenshot). The overlay is drawn above the mini player in `LunaApp.kt`. S01 does not specify this behaviour, so it is recorded as **observed behaviour, not a spec requirement**.
- **API 26:** 17/18 on the API 26 emulator, with the one AC-V-07 failure. This is emulator evidence only. The physical Mi A2 has not been run.
- **Real-track artwork (Task E):** still blocked. No permitted album-art fixture exists.
- **Cold-start timing (`tools/ci/measure-startup.sh`):** step added. Its output file `startup-timing.txt` is in the artifact when the run reaches it. No result has been read yet.

### Blockers after this round

- AC-V-07 for Now Playing: failing test, cause unconfirmed (the owner needs to see the screenshot).
- Main CI red on this branch because of that test.
- API 34 intermittent launcher-focus failures: still recorded as intermittent, not fixed.
- Everything in section 6 that this round did not change still applies.

Stage 1 formal closure: **still not possible** (see section 7).
