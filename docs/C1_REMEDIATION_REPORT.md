# C.1 remediation report (NOT APPROVED — awaiting owner decision)

Branch: `arena/b20fd95b-macha`. Code head: `3c70394`. C.1 is **not** approved. Critical CI is not fully green on the
repeat workflow: API 34 normal repeat failed 1 of 5 runs, so stability on API 34 is not shown.

## Commits this session
- `ee464a5` D8 bitmap small icon (`GlyphSmallIconProvider`), D15 aggregator rewrite, D7 focus guard, app-identity test.
- `857f335` repeat matrix adds API 34.
- `dc47c33`, `3c70394` shade icon test checks the posted bitmap by pixels (fixes a compile error and a test that read `resId`).

## Status by item
| Item | Status | Evidence |
|---|---|---|
| D8 SystemUI fatal from `MediaDataManager` | Mitigated, cause **not confirmed** | Posted icon is `RESOURCE com.luna.app ic_stat_luna`. One of three fatals lines up with `deletePackageX` (run 48833374749). Fix: bitmap icon on API 26+, so SystemUI does not resolve `com.luna.app` resources. Latest repeat logs: no SystemUI fatal on API 29, 30, 34 (crash-summary empty for 48863094664 on 30 and 34). API 24–25 keep the resource icon (exposure remains). |
| Icon appearance | Visually checked on API 30 only | `ci-evidence/run-48863094664-api30` `notification-shade-api30-playing.png` shows the monochrome glyph beside "Luna". API 29/34 shade screenshots exist but were not reviewed. |
| D15 aggregation | Done | Per-run logcat; SystemUI fatal, app crash, launcher ANR, SystemUI starts counted separately; verdicts FAILED / ENVIRONMENTAL / PASSED; 17 fixture tests pass locally. |
| D7 focus | Partly fixed | Main CI `3c70394`: swipe, permission and app-identity pass on API 29, 30, 34. Focus is checked before the swipe and permission steps. The app-identity test reads the installed label from PackageManager. |
| D15 repeats | **Not stable on API 34** | Normal repeat `48865176531`: API 29 and 30 green; API 34 failed run 1 (see below). |
| Selftest | Red as designed | `48867566013`: run 1 fails with `DoesNotExistSelfTest` on API 29, 30, 34. Runs 2–5 pass. |

## Open defects
- **API 34 shade-update flake (new, unresolved):** run 1 of `48865176531` failed `notificationShadeButtonsPauseResumeAndSkip` ("shade did not show track two"). The node dump taken after the 5 s wait does contain `luna-test-tone-b` and the Previous button. This points to a timing race in the exact-title wait, not a missing icon. Not fixed: loosening the wait would hide it.
- D2 gesture mode on API 30/34: unverified.
- D5, D6, D9, D10: not touched in this remediation; still open.
- Shade test `3d9779f` (match card by prefix) weakens the title check. It still asserts the queue index separately and does not replace a full shade test.
- Swipe: the 70% finger-distance fix is not proven as a real fix; it passes in CI on all three APIs.
- media3 1.4.1 `seekToPrevious` 3 s rule: still unverified.
- Launcher ANRs on API 29/34 are recorded as non-Luna (for example Google Quick Search Box, carrier config). They are not counted as Luna failures.

## Not done (scope lock)
No FloatingNav, no full-screen Now Playing, no mini-player redesign, no artwork changes, no unrelated playback refactors.

## Asked of owner
Decide whether C.1 can be approved, or whether API 34 must reach stable repeats (for example 5 of 5 green) first. Local Gradle builds were not possible in this sandbox (no JDK, Gradle distribution not on the allowlist); all build/test evidence is from CI.
