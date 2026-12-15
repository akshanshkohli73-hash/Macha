# UI implementation roadmap (hybrid direction)

Status: plan. No implementation has started under this roadmap. Companion: `UI_SCREEN_REDESIGN_PLAN.md`, `MACHA_DESIGN_SYSTEM_PROPOSAL.md`, `UI_REGRESSION_RISK_MATRIX.md`, `UI_SOURCE_LICENCE_AUDIT.md`.

## 1. Recommendation: how to begin safely

Start with work that changes no behaviour and can be checked by existing tests. Do not start with reference code. In order:

1. **Correct the stale documents (docs only).** Fix `UI_AUDIT.md` (tap-to-open Now Playing is COMPLETE), `SOURCE_MANIFEST.md` ("bar taps are not wired"), and `COMPLIANCE.md` §3 ("no code copying") so they agree with the code and with each other. Low risk, and it clears the record the next steps rely on.
2. **Resolve the two provenance questions before any copy.** (a) Git history of Macha's `core/dsp-core` and `core/audio-dsp` files (did they come from Echo?). (b) Confirm `ArtworkPalette.kt` is Macha-authored. Until resolved, do not add reference code to the DSP or palette areas.
3. **Fix the two P0 Now Playing defects with layout-only changes and bounds-based tests.** This is the only item that is a user-visible defect on the physical-device build. Keep `NowPlayingPolicy`, the ViewModel and every playback call unchanged.
4. **Separate the minSdk 26 change into its own PR.** It is approved (M0.2) and not applied. It removes API 24–25 branches and adds an API 26 CI job. It must not be mixed with UI changes, because it changes behaviour on the lowest API levels.
5. **Extract behaviour-neutral shared components** (`LunaSongRow`, `LunaDialog`, `LunaSheet`, `LunaSeekBar`, `LunaChipRow`) from existing code. No new behaviour. Existing device tests must pass unchanged.
6. **Only then add new screens** (Settings, Albums, Artists, Equaliser, Lyrics polish, Queue actions), each behind its own decision where the owner has not decided.
7. **Adopt reference code only last, and only where the matrix says Adapt.** Start with the artwork backdrop (C1, C2), which is self-contained, Coil 3 based, and the largest visual gain.

Do not begin with a port of any reference player screen, a navigation rewrite, or a DSP change. Those are rejected in the matrix.

## 2. Phases

Each phase lists its exit criteria. A phase is not complete until its device tests pass on API 29, 30 and 34 (CI), and the screenshot review is recorded.

### Phase R0 — Documentation and provenance (no code)

| Task | Output | Exit |
|---|---|---|
| Fix stale rows in `UI_AUDIT.md`, `SOURCE_MANIFEST.md`, `COMPLIANCE.md` §3 | Corrected docs | Docs agree with each other and with `4721e2c` |
| Git history check for DSP and palette provenance | Note in `UI_SOURCE_LICENCE_AUDIT.md` §5 | Each open question has a recorded answer or "unresolved" |
| Verify Echo backdrop upstream (`Kyant0/AndroidLiquidGlass` at a specific commit) | Note in licence audit | Mapped or left "unverified" (no reuse either way) |
| Record `ci-evidence` API 29 and 30 screenshot review | Note in `UI_AUDIT.md` | All 21 screenshots reviewed |

### Phase R1 — Physical-device build and P0 defects

Goal: a build that can be installed on the Mi A2 for verification, labelled as a physical-device testing build (not a production release). No new features, no UI redesign, no dependency changes.

| Task | Change scope | Tests |
|---|---|---|
| D1: speed chips clipped | `NowPlayingScreen.kt` `SpeedRow` height and padding | New assertion: each chip's `boundsInRoot` lies inside the root |
| D2: landscape transport below the fold | `NowPlayingScreen.kt` landscape layout | New assertion: play/pause `boundsInRoot` lies inside the screen; existing "enabled" check kept |
| Shade flake on API 29 (`MiniPlayerDeviceTest` at "shade Pause") | Test code only, after investigation | Root cause recorded; no product change without evidence |
| Stale doc fixes from R0 | Docs | — |
| APK for the Mi A2 | Debug or release-signed build from CI, labelled "physical-device testing build" | `gh` release notes state it is not a production release and that full UI is not complete |

Exit: CI green on API 29, 30, 34; both defects reproduced before the change and passing after; screenshot review shows no clipping in portrait or landscape.

Verification constraints (from the user):
- The APK must be explicitly labelled a physical-device testing build. Do not claim the UI is complete.
- No new features, no redesign, no dependency change for this APK.
- C.1 stays NOT APPROVED.

### Phase R2 — minSdk 26 (separate PR)

| Task | Scope | Exit |
|---|---|---|
| Set `minSdk = 26` in `app/build.gradle.kts` and `core/*` | 6 Gradle files | Build passes |
| Remove `SDK_INT < O` guard in `GlyphSmallIconProvider` and API 24–25 test branches | Source and tests | Unit tests pass |
| Check `GlassTierPolicy` tests (no change to tiers; API 26 is still TONAL below 31) | Tests | Pass |
| Add an API 26 CI device job | CI workflow | Job green |

Note on the API 26 CI job: it changes the CI workflow and adds a device run. That is a CI change, which the user has not approved in this session. Raise it before starting R2.

### Phase R3 — Shared components (behaviour-neutral)

| Task | Source | Exit |
|---|---|---|
| `LunaSongRow` | Extract from `SongRow` in `CollectionsScreens.kt` | Liked, Playlist detail and Library use it; device tests unchanged and green |
| `LunaDialog` | Extract `PlaylistNameDialog`, `ConfirmDialog` | Same |
| `LunaSheet` | Extract `SongActionsSheet` shell | Same |
| `LunaSeekBar` | Move `SeekBar` from `NowPlayingScreen.kt` | Seek device test green |
| `LunaChipRow` | New, using `LunaSize.chipHeight` | Used by speed row; D1 test green |
| Tokens: `LunaSize`, `LunaMotion` guard test (no token over 320 ms) | `Tokens.kt` plus unit test | Test green |

### Phase R4 — Now Playing completion

| Task | Notes | Exit |
|---|---|---|
| Artwork backdrop (C1, C2) | Adapt with manifest entry and header kept. Crossfade ≤ 320 ms. Respect reduce-motion. | Backdrop device test; contrast test on text; screenshot review |
| Queue actions: reorder (`moveInQueue`), remove (`removeFromQueue`), play next (`playNext`) | Existing playback API only | Device tests per action; queue order matches the playback queue |
| Lyrics: plain and synced rendering (fixtures) | Reimplement from E7 pattern | Fixture tests; current-line highlight test |
| Sleep timer in overflow menu (`setSleepTimer`) | Visible only if it works; shows `sleepTimerRemainingMs` | Device test: set, see countdown, cancel |
| Overflow menu entry for equaliser | Links to R6 | Visible only when R6 exists |

### Phase R5 — Library, Liked, Playlists, Search

| Task | Notes | Exit |
|---|---|---|
| Album and artist screens | `albums()`, `artists()` exist | Device tests; empty state tests |
| Playlist header with Play and Shuffle | Existing `play`, `setShuffle` | Device test |
| Remove from playlist in song menu | `removeFromPlaylist` exists | Device test; confirm first |
| Local search (D-UI-7, if approved) | Filter over loaded songs only; no `MusicSource.search` | Unit test on the filter; device test |
| Playlist drag reorder (D-UI-13, if approved) | `reorderPlaylist` exists | Device test |

### Phase R6 — Equaliser and Settings

| Task | Notes | Exit |
|---|---|---|
| Equaliser: enable, bass boost, presets | Calls `DspController` methods only. DSP state restore-on-start gap must be understood first (`EQ_INTEGRATION_POINTS.md`). | Device test: setting survives service restart |
| Settings: "Reduce transparency" → `GlassTier.OPAQUE` | Uses DataStore pattern (`DspSettingsStore`) | Device test |
| Playback settings and audio output | Deferred (D-UI-11) | — |

### Phase R7 — Onboarding and permissions

| Task | Notes | Exit |
|---|---|---|
| Permission-denied state verified on API 29 and 34 | Existing flow | Recorded |
| One first-run card in Library | No multi-page onboarding; no account step | Device test |

### Phase R8 — Verification and release hardening

| Task | Notes |
|---|---|
| Font scale 200% on API 29 | Chips, transport, list rows |
| Dark and light themes on device | Both schemes |
| TalkBack pass on Now Playing and mini player | Custom actions listed |
| Licence inventory produced (`NOTICE.md` says not automated) | Release-time task |

## 3. Dependencies and approvals required

| Item | Phase | Approval |
|---|---|---|
| minSdk 26 change | R2 | Approved in principle (G2). Separate PR. |
| API 26 CI device job | R2 | Needs owner approval (CI change). |
| Window size classes (adaptive lib) | R5 or later | Owner decision D-UI-12. |
| Shimmer library (`com.valentinilk.shimmer`) | Not planned | Macha has `LunaLoadingBlock`. |
| Any new online service | — | Not planned. Excluded by user constraint. |

## 4. Exit criteria for the whole roadmap

- Every screen area in `UI_SCREEN_REDESIGN_PLAN.md` is COMPLETE, or explicitly PARTIAL with the reason, or NOT IMPLEMENTED with the decision that deferred it.
- No control exists without a working backend call.
- Every adapted file has a header, a manifest entry and a licence note.
- minSdk 26 is applied, or the decision to keep 24 is recorded.
- C.1 approval is a separate owner action. This roadmap does not claim it.

## 5. What this roadmap does not do

- It does not start a mass refactor. Each phase is independently mergeable.
- It does not change playback, the service, MediaSession, `PlaybackConnection`, Room schema or migrations, likes, playlists, history, play counts, queue persistence, audio focus, shuffle/repeat/speed persistence, or DSP.
- It does not claim InnerTube or JioSaavn integration. Neither is in scope.
- It does not discard the existing Now Playing implementation (D-N1 is not reopened).
