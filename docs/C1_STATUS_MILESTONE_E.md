# C.1 status and M0/M1 readiness (milestone E)

Status: **C.1 remains NOT APPROVED.** This document records evidence. It does not approve C.1 on the owner's behalf. Items marked PASSED below have direct evidence from CI; anything else is stated as open.

Branch `arena/b20fd95b-macha`. Code commit under test: `2c6ec34`. Docs-only commit on top: `c6c1fec`.

## 1. CI and repeat evidence on `2c6ec34`

| Check | Run | Result |
|---|---|---|
| Android CI (unit, lint, device tests API 29/30/34) | `49078727782` | success (all jobs) |
| Android CI on `c6c1fec` (docs commit) | `49080025294` | success |
| Playback repeat, normal, 5 runs per API | `49078727140` | success: API 29 5/5, API 30 5/5, API 34 5/5 |
| Playback repeat, selftest (`selftest=true`) | `49079991215` | failure, as designed: run 1 on each API is FAILED (missing test class); runs 2–5 PASSED |
| Aggregator unit tests (`tools/ci/test_aggregate_repeat.py`) | local | 17/17 OK |

Each repeat run reports `passed 8, failed 0, skipped 0`.

Limits of this evidence: 5 runs per API for one commit is a short batch. It does not prove long-term stability. The previous API 34 failure was on `3c70394` (run `48865176531`, 1 of 5 failed). Local Gradle and JDK are unavailable in this sandbox, so all build and test evidence comes from CI.

## 2. D8 / D15 (shade test)

- The 5-second title wait is split into two checks. The app-side media notification must show track two (15 s). SystemUI must then show track two in the shade (15 s).
- Timings are written to `shade-track2-timing-api<N>.txt`, found in the `ci-evidence/run-49078727782-api<N>` branches:
  - API 29: app notification 3 ms, shade 738 ms
  - API 30: app notification 2 ms, shade 1328 ms
  - API 34: app notification 7 ms, shade 1464 ms
- The SystemUI fatal and the cause of D8 are **not confirmed**. The change addresses the observed timing flake only. D8 stays open until a crash-free history is shown over a longer window.

## 3. C.1 open-item checklist

| Item | Status | Evidence / gap |
|---|---|---|
| D2 library footer under nav bar (API 29) | Emulator measured: no overlap | `nav-api{29,30,34}-*-measure.txt` in `49077740793`: footer bottom 2043 px vs nav bar top 2274 px on API 29/30 (2106 vs 2337 on API 34). Physical device not checked (D10). Not marked PASSED until owner visual review. |
| D5 swipe motion not assessed | Open | Frame sets exist (`swipe-api*`). No human motion review in this pass. |
| D6 88 `:app` lint warnings | Triaged, not fixed | Now 92 issues in CI `49078727782` lint summary (see §4). |
| D7 focus guard | Partly fixed (unchanged) | Per `C1_REMEDIATION_REPORT.md`. Not re-examined in this pass. |
| D8 SystemUI smallIcon fatal | Open (cause unconfirmed) | See §2. |
| D9 DSP setters without UI callers | Open | Not touched in this pass. |
| D10 physical-device verification | Open | No physical device available. |
| D15 repeats on API 29/30/34 | Met for this commit (15/15) | Short batch; see §1. |
| API 34 shade flake | Met for this commit (5/5 on API 34) | Same caveat as §1. |

Crash summaries on all three APIs show only a launcher-search ANR (`googlequicksearchbox`). The aggregator records it as a non-Luna event, which is correct.

## 4. Lint triage (CI `49078727782`, 92 issues, `:app` only)

- `GradleDependency` x78 and `AndroidGradlePluginVersion` x6: dependency age. These belong to a separate upgrade evaluation. No upgrade is made in this milestone.
- `OldTargetApi` x1: targetSdk. Belongs to the same evaluation.
- `ExportedService` x1 (`AndroidManifest.xml:37`): the playback service must stay exported for media browsing. Needs a review, not a blind change.
- `DataExtractionRules` x1 and `MonochromeLauncherIcon` x2: low risk. Original Macha artwork is out of scope, so the icon is not changed.
- `InlinedApi` x3 (`POST_NOTIFICATIONS`, API 33 on minSdk 24): valid for the API 24 code path. Relevant to the API 26 decision.

## 5. M0/M1 readiness

- Decisions D-C1 (resolved, `ACCOUNT_AUTH_ARCHITECTURE.md`), D-N1 and D-N2 (owner-approved).
- Owner trade-offs still open: Q1 (account or sync in V1; recommendation no) and Q2 (Subsonic server password storage; recommendation yes, encrypted and visible).
- M1 defects confirmed earlier, not yet fixed: speed changes pitch; history rows always `duration_ms = 0`; EQ state not persisted; `exportSchema = false`; no DAO tests; README "Inspired by" missing.
- M0 is effectively complete for documentation. M1 is ready to start. It has not been validated on a device.
- Gate: C.1 is still open on D5, D6, D7, D8, D9 and D10. C.1 should not be used as the gate for M1 work that does not touch those areas.
