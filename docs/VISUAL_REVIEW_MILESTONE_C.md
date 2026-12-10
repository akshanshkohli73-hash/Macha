# Milestone C visual review: status and findings

Status: **not approved**. The first review gate is open. This report records what the screenshots
show, what they do not show, and the defects still open. It does not claim that the glass look is
finished.

## 1. Evidence

Source: CI run `48578130223` on commit `9a3fda5` (device job). All three emulator jobs passed.
Screenshots are full-device-frame PNGs taken with `UiAutomation.takeScreenshot()` in the test
process and copied out through the `Download/luna-evidence` folder (see `tools/ci/run-device-tests.sh`).
Copies are in `docs/evidence/milestone-c/`. Emulator: `google_apis x86_64`, `pixel_6` profile,
1080×2400 frame, shown at reduced size. These are emulator captures, not physical-device captures.

| File | Scene | API | Tier | Status |
|---|---|---|---|---|
| `miniplayer-api29-01-playing.png` | Real app: library with mini player after playback starts | 29 | TONAL | valid |
| `miniplayer-api29-02-after-next.png` | Real app: after Next | 29 | TONAL | valid |
| `miniplayer-api34-01-playing.png` | Real app: library with mini player after playback starts | 34 | BLUR | valid |
| `miniplayer-api34-02-after-next.png` | Real app: after Next | 34 | BLUR | valid |
| `glass-tonal-dark-api29.png` | Test harness: glass bar on dark background | 29 | TONAL | valid, but no content behind the bar (see §3) |
| `glass-tonal-light-api29.png` | Test harness: glass bar on light background | 29 | TONAL | same limitation |
| `glass-blur-dark-api34.png` | Test harness: glass bar | 34 | BLUR | same limitation |
| `glass-blur-light-api34.png` | Test harness: glass bar | 34 | BLUR | same limitation |
| `glass-opaque-dark-api29.png`, `glass-opaque-dark-api34.png` | Opaque comparison | 29, 34 | OPAQUE | valid, reference only |

**Excluded.** `01-playing`, `02-notification-playing` and `03-background` from `PlaybackDeviceTest`
show the **Android launcher home screen**, not Luna, on API 34. Those three captures are not
evidence for the UI and are not used here. The cause is unknown. The test is taken after the app
has left the foreground, and this was not investigated further.

## 2. Visual quality review

Each row states what the screenshot shows. Items marked "not assessable" need a live or video
capture (swipe, animation) or real artwork.

| Criterion | API 29 (Android 10, TONAL) | API 34 (Android 14, BLUR) |
|---|---|---|
| Mini-player proportions | 64 dp bar, 44 dp artwork square, two text lines, two 48 dp buttons. Balanced in the frame. | Same geometry. Balanced. |
| Artwork quality and cropping | **Not assessable.** The test tones have no embedded artwork, so the grey fallback square shows. No real cover was seen. | Same. |
| Typography and metadata hierarchy | Title is larger and darker; artist is smaller and muted. Clear hierarchy. | Same. |
| Button sizing and spacing | Pause and Next are 48 dp touch targets. Visually spaced but close to the right edge. | Same. |
| Surface depth and transparency | Tonal body, faint rim and soft shadow. Reads as a raised surface. | Light surface, slight translucency. On the library screen the background is near-white, so the blur has nothing visible to act on. |
| Gradient and edge highlights | Faint rim is visible. No gradient beyond the tonal body. | Same. |
| Background integration | Good on the library. | Good on the library. Blur not demonstrated (see §3). |
| Swipe feedback | **Not assessable** from stills. Code: 25% width or a 600 dp/s fling commits, with damping when there is no next track. | Same. |
| Animation smoothness | **Not assessable** from stills. | **Not assessable.** |
| Contrast and accessibility | Text on the tonal body is light on dark, and dark on light. The ContrastTest unit tests check the scheme pairs, not the rendered pixels. No on-device measurement exists. | Same. |

**API 29 against API 34.** On API 29 the tonal fallback reads as a raised, layered surface with a
rim, which is what the glass spec asks for. On API 34 it looks almost the same, because the BLUR tier
has no visible backdrop to blur in these screenshots. Their look is therefore not clearly different,
and the screenshots do not show the blur doing anything.

## 3. Problems the screenshots show

1. **The glass test does not test glass over content.** In `GlassSurfaceScreenshotTest` the lyric
   text ends about 400 px above the bar. The blur has nothing under the bar to blur. The images
   show a bar on empty background. To count as evidence, the test needs content placed behind
   the bar, for example a column of lyric lines that runs under it. This is a test defect and it is
   fixed in the next step.
2. **Library footer collides with the system navigation bar on API 29.** In
   `miniplayer-api29-01-playing.png`, "Found 2 songs on this device" sits under the three-button
   navigation bar, and the back and home buttons overlap the text. The library's bottom inset does not
   include the navigation-bar inset on this API level. This is a **real defect** and is open.
   API 34 uses gesture navigation and does not show it, so the API 34 frames do not reveal it.
3. **No artwork.** The test media has no cover art, so artwork quality cannot be judged.
4. **Blur not demonstrated.** The API 34 BLUR frames show no visible blur. The fix is item 1.
5. **Light surface on the library.** Over the near-white library background, the light bar has low
   edge contrast. This is not a measured contrast failure. It is a visual concern.

## 4. Source adaptation: Vivi `AppleMiniPlayer`

**Original.** `vivizzz007/vivi-music`, commit `66cae8d`, file
`app/src/main/kotlin/com/music/vivi/ui/player/AppleMiniPlayer.kt` (441 lines, GPL-3.0). Header:
"vivimusic Project (C) 2026 / Licensed under GPL-3.0 | See git history for contributors". Its
authors are `vivizzz007`, `DavidPv07` and `vivi`, from git history. No individual copyright holder
is named in the header, so none is claimed here.

**Retained (adapted).**
- The horizontal swipe to skip, with a spring offset that returns to rest.
- The idea of a commit threshold on drag distance, and its use in the swipe decision.
- The bar layout idea: artwork, two text lines, play/pause and next.

**Changed.**
- The commit threshold is no longer driven by Vivi's sensitivity preference through the sigmoid.
  Vivi at its default (0.73) commits at about 400 px. Luna commits at a fixed 25% of width
  (`MiniPlayerSwipe.DISTANCE_FRACTION`) or at a 600 dp/s fling. Luna also refuses to commit when
  there is no next or previous item.
- The velocity comes from the drag gesture, not from total distance divided by time.
- Its state is plain parameters (`NowPlaying` mapped by `MiniPlayer.kt`), not `PlayerConnection`.
- The glass comes from Luna's `LunaGlassSurface` (tiers BLUR, TONAL, OPAQUE), not Vivi's Haze 2.x
  `hazeBlur` calls. Haze is 1.1.1.
- Accessibility: the swipe is exposed as two named custom actions, "Previous track" and "Next track".
- Progress is a 2 dp bar along the top edge.

**Removed.**
- Cast (`CastConnectionHandler`) and its state.
- Listen Together, including the guest swipe lock.
- Crossfade and the Vivi preferences (pure black, crop album art, frosted mini player, background style,
  dark-mode preference, swipe sensitivity, swipe thumbnail).
- The YouTube letterbox thumbnail handling.
- The gradient-from-artwork background (`gradientColors`, which Vivi derives from artwork).
- Vivi's `Icon` component and its drawables.

**Not yet adapted.** The artwork-derived gradient background is the largest visual gap. Vivi
derives it from album art; Luna does not, so the "artwork-aware background" requirement is not
met. This is a known open item.

**Connection to real state (checked in code).**
- `MiniPlayer.kt` renders only when `NowPlaying.song` is non-null. Title, artist and artwork come from
  `song`. Progress is `positionMs / durationMs`.
- Play/pause calls `onTogglePlayPause`, Next calls `onNext`, Previous calls `onPrevious`. These are
  wired in `LunaApp.kt` to the existing playback connection. The device test
  `MiniPlayerDeviceTest` checks that tapping Next changes the track, on API 29, 30 and 34.
- Next is enabled only when `nowPlaying.next != null`. Previous only when `previous != null`.
- Tapping the bar itself does nothing yet. The full-screen player is Milestone F, and no control is
  shown before its action exists.

## 5. Defect tracker

| # | Item | Status | Evidence / note |
|---|---|---|---|
| D1 | Haze blur on API 31+ threw `backgroundColor not specified` | **Fixed** in `945f72d` | Run 48558242445. Verified green on API 34 in later runs. |
| D2 | Library footer under the system navigation bar on API 29 | **Open** | `miniplayer-api29-01-playing.png` |
| D3 | Glass screenshot test has no content behind the bar | **Open, fix in progress** | §3 item 1 |
| D4 | Artwork-aware background (Vivi gradient) not adapted | **Open** | §4 |
| D5 | Swipe feedback and animation smoothness not assessed | **Open** | Needs video or a live capture |
| D6 | 88 `:app` lint warnings | **Open, not triaged** | Run 48558242445 |
| D7 | API 34 first-launch ANR | **Open, not reproduced as a Luna ANR** | Run 48569358472 (API 34). The `NotificationPermissionTest` failed because a system dialog was in front: "Close app / Wait" for `NexusLauncherActivity`. The logcat reads "Input dispatching timed out (Application does not have a focused window)", with `system_server` lock contention and load average 7.7. This was the launcher, starved on an emulator, not Luna. Not closed. |
| D8 | SystemUI `smallIcon` crash (API 30) | **Open** | Not seen in runs since the change. Root cause unknown. Not closed. |
| D9 | DSP setters (`setBaseEq`, `setBassBoostDb`, `setEnabled`) have no UI callers | **Open** | Audio Lab is out of scope for this milestone |
| D10 | Physical-device verification | **Open** | No device or adb access. The emulator is the only evidence. |
| D11 | Playback screenshots show the launcher, not Luna | **Open** | §1. Test-side, not investigated |
| D12 | Artifact downloads fail from the review sandbox | **Worked around** | Screenshots reach git via `ci-evidence/run-<id>-api<level>` branches. |
| D13 | API 30 build step failed once with no message, then passed on rerun | **Watch** | Run 48569358472. Not reproduced in later runs. |

Items D7 and D8 must not be marked resolved because they did not appear in the latest run.

## 6. Stop condition

FloatingNav and the remaining screens are not started. The mini player and glass components are
built and CI-tested, but the visual look has not been approved. Next steps before approval:

1. Rebuild the glass test so content runs under the bar, then recapture BLUR and TONAL.
2. Fix D2, the navigation-bar inset on API 29 library.
3. Capture a short video or a sequence of frames during a swipe, so D5 can be judged.
4. Decide on D4, the artwork-aware background, with the user.
