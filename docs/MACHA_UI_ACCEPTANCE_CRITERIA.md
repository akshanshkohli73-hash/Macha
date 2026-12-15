# Macha UI acceptance criteria (Stage B)

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

> **Stage C correction (2026-12-08).** Navigation is **Option B** (standard bottom navigation with separate destinations), as the owner directed. Where this document recommends replacing the bottom bar with tabs, that recommendation is withdrawn. The destination set is open (owner decision N-1 in `MACHA_OWNER_DECISION_REGISTER.md`). Other corrections: `MACHA_MASTER_PRODUCT_ROADMAP.md` §14.


Status: specification. A criterion is met only when its evidence exists in the pull request (test name, CI run, or screenshot path). Criteria marked **Manual** are checked by a person on the Mi A2 (API 29) and recorded in the PR. No criterion is met by a README or by a screenshot taken outside the build it describes.

Standard evidence for every screen criterion:
- phone portrait 360×800 dp and 412×915 dp,
- landscape phone,
- tablet (≥ 600 dp),
- 100% and 200% font scale,
- API 29 (Mi A2 target) and API 34 (CI emulator).

Global criteria apply to every stage.

---

## G. Global criteria (every stage)

| ID | Criterion | Evidence |
|---|---|---|
| AC-G-01 | No placeholder control: every visible control calls a working function, or is absent. | Review checklist per PR; device test per new control |
| AC-G-02 | No playback behaviour change unless the stage names one and the owner approved it. Existing playback tests pass unchanged. | CI: `PlayCountRuleTest`, `PendingPlayCountTest`, `PlayHistoryTrackerTest`, `SpeedRestoreRuleTest`, `RepeatModeMappingTest`, `PlaybackStateDeviceTest` |
| AC-G-03 | No schema change. `core/data/schemas` is unchanged, and `MusicDatabase` version stays at 1 unless an approved migration PR says otherwise. | Diff review |
| AC-G-04 | No dependency change in a redesign PR. `gradle/libs.versions.toml` and Gradle files are unchanged. | Diff review |
| AC-G-05 | Visual and backend changes are in separate PRs, or the PR states which part is which. | PR description |
| AC-G-06 | Every touched screen has a row in `MACHA_SCREEN_BY_SCREEN_SPEC.md` whose status is updated. | Diff review |
| AC-G-07 | Minimum touch target 48 dp for every new interactive element. | Device test (`boundsInRoot` or semantics size) |
| AC-G-08 | Every icon-only button has a content description; every toggle exposes its state. | Device test (semantics) and review |
| AC-G-09 | With reduce motion on, no animation longer than 150 ms plays, and nothing blurs. | Device test with the setting, or unit test on the policy |
| AC-G-10 | No APK or build is described as the redesign. Verification builds are labelled "physical-device testing build". | PR and release text |
| AC-G-11 | C.1 is not marked approved and its work is not in a redesign PR. | Diff review |
| AC-G-12 | No reference code is copied without a licence entry and retained headers. | Licence audit entry per file |

---

## NP. Now Playing

| ID | Criterion | Evidence |
|---|---|---|
| AC-NP-01 | Speed chips: six values (0.5, 0.75, 1, 1.25, 1.5, 2) are all inside the screen bounds in portrait 360×640 and landscape 640×360, at 100% and 200% font scale. | Device test with `boundsInRoot`; screenshots **Stage D: SUPERSEDED.** Criterion is now seven speed values, 0.50 to 2.00 in 0.25 steps (D-P2; freeze AC-P-01, AC-P-04). |
| AC-NP-02 | Landscape phone: every transport, shuffle, repeat and speed control is inside the screen without scrolling (D2). | Device test: visibility, not only enabled state |
| AC-NP-03 | Selecting a speed calls `setSpeed` and the selected chip has a selected semantic state. Pitch is unchanged (1.0). | Device test; unit test on `playbackParametersFor` |
| AC-NP-04 | Seek bar: dragging shows the dragged value; release seeks once; the value has a semantic description. | Device test (existing `seekShuffleRepeatAndSpeedChangePlayback` plus value check) |
| AC-NP-05 | Shuffle and repeat announce their state (for example "Repeat: all"). | Device test on semantics |
| AC-NP-06 | Mini player to Now Playing transition plays for 320 ms (or fades with reduce motion). Back and close return to the mini player. | Device test; screen recording in PR (manual) |
| AC-NP-07 | The hero artwork is square, at most 360 dp, with 24 dp radius, and shrinks so that transport and tabs stay visible at 360×640. | Device test on bounds; screenshots |
| AC-NP-08 | Backdrop: text contrast ≥ 4.5 : 1 against the backdrop for title, artist and time, for at least 10 sample artworks (light and dark). | Unit test on the palette clamp; contrast table in PR |
| AC-NP-09 | Backdrop falls back to a flat tint on API 26–30 and when reduce transparency is on. | Unit test on the tier selection |
| AC-NP-10 | Previous restarts the track when more than 3 s have played, otherwise goes to the previous item (only if P2 approved). | Unit test on the policy |
| AC-NP-11 | The Queue, Lyrics and Now tabs are reachable by tap and by horizontal swipe. | Device test |
| AC-NP-12 | Overflow contains only working actions (AC-G-01). | Device test per entry |

---

## MP. Mini player

| ID | Criterion | Evidence |
|---|---|---|
| AC-MP-01 | Progress edge shows position within 1 s of the true position during playback. | Device test with timing tolerance |
| AC-MP-02 | Playback error appears as a single line on the mini player, with a way to dismiss it. | Device test (Stage 6) |
| AC-MP-03 | The shade-pause step of `MiniPlayerDeviceTest` passes on API 29 in three consecutive CI runs (flake resolved) before the mini player changes. | CI run links |
| AC-MP-04 | Tap on the text area opens Now Playing; tap on a control does not open it. | Device test |

---

## PB. Playback states

| ID | Criterion | Evidence |
|---|---|---|
| AC-PB-01 | When a file fails, the banner names the track ("Couldn't play <title>"), never a path or URL. | Device test with a broken fixture; unit test on the message |
| AC-PB-02 | Skip after an error plays the next item. Dismiss removes the banner without changing playback. | Device test |
| AC-PB-03 | Buffering shows on the play button; controls stay enabled; the state clears on ready. | Device test if a slow fixture exists; otherwise NOT VERIFIED and listed |
| AC-PB-04 | The queue-finished state appears when the last item ends with repeat off, and play restarts from the first item. | Device test |
| AC-PB-05 | The observer adds no change to play counts: `PlayCountRule` and `PlayHistoryTracker` results are identical with and without the observer for the same event sequence. | Unit or integration test |

---

## QU. Queue

| ID | Criterion | Evidence |
|---|---|---|
| AC-QUEUE-01 | Move up and move down change the playback order (`moveInQueue`) and the next item follows the new order. | Device test |
| AC-QUEUE-02 | Reordering never changes the current item. | Device test |
| AC-QUEUE-03 | Remove keeps the current item playing; removing an upcoming item updates the list. | Device test (existing remove path plus check) |
| AC-QUEUE-04 | "Playing from <source>" shows the source when playback started from a list, and "Queue" otherwise. Not persisted. | Unit test; device test |
| AC-QUEUE-05 | A restored queue stays paused after reordering or any queue change in the UI. | Device test (regression R-9) |

---

## LY. Lyrics

| ID | Criterion | Evidence |
|---|---|---|
| AC-LYR-01 | Synced lyrics: the current line is highlighted at the known time for each fixture line (boundaries included). | Unit test on `lineIndexAt`; device test with fixture |
| AC-LYR-02 | Tapping a synced line seeks to its time. | Device test |
| AC-LYR-03 | With the remote toggle off, no network request is made for lyrics. | Unit test on `allowRemote` plus a fake provider count |
| AC-LYR-04 | Plain text, empty and error states each show their message and, where applicable, Try again. | Device test (existing empty state plus new fixtures) |

---

## LIB. Library, songs, albums, artists, history

| ID | Criterion | Evidence |
|---|---|---|
| AC-LIB-01 | A file removed from the device no longer appears in Songs, Liked, Albums, Artists or playlist views after a rescan, without deleting the file. (Requires G-F.) | Device test with a removed test file; unit test **Stage D:** D-GF decided. Removal happens only after a successful scan, and playlist and like references are kept (freeze §7.6). |
| AC-LIB-02 | The scan status line shows "Scanning…" during a scan and the count and time after it. | Device test |
| AC-LIB-03 | Album and artist counts match the number of songs in the library (no zeros when songs exist). | Unit test on the scan result; device test |
| AC-LIB-04 | Albums grid shows artwork and counts; tapping opens the album; Play starts track 1; Shuffle turns shuffle on. | Device test |
| AC-LIB-05 | Artist detail plays all songs by the artist. A song with a null artist id still appears under its artist name. | Unit test; device test |
| AC-LIB-06 | History lists played songs by day; Clear removes history rows and leaves play counts unchanged. | Unit test (grouping); device test |
| AC-LIB-07 | Recently added lists songs by `date_added`, newest first. | Unit test; device test |
| AC-LIB-08 | Sort (title, artist, album, recently added, most played) changes order and is kept while the screen is open. | Unit test on comparators; device test |

---

## NAV. Navigation and shell

| ID | Criterion | Evidence |
|---|---|---|
| AC-NAV-01 | Bottom destinations match the owner-approved set (N-1, Option B). The selected destination is announced with its selected state. | Device test; owner approval recorded **Stage D: SUPERSEDED in part.** Five destinations in order Library, Search, Playlists, History, Liked (D-N2; freeze AC-N-01). |
| AC-NAV-02 | Back from a detail returns to its list with the scroll position kept; back from a non-default tab goes to the default tab; back from the default tab exits. | Device test |
| AC-NAV-03 | Back from Now Playing closes to the mini player; back from a sheet closes the sheet first. | Device test |
| AC-NAV-04 | Launch restores the last tab (new preference; no schema change). | Device test **Stage D note:** consistent with freeze AC-N-02, which requires per-destination state restoration across process death. |

---

## SRCH. Search

| ID | Criterion | Evidence |
|---|---|---|
| AC-SEARCH-01 | Results appear within 150 ms of typing on a library of 2,000 songs (measured on the Mi A2). | Manual measurement recorded |
| AC-SEARCH-02 | Matching ignores case and common diacritics (for example "cafe" matches "café"). Limits outside this are listed. | Unit test on normalisation |
| AC-SEARCH-03 | No result set ever comes from an online source. `MusicSource.search` is not referenced. | Grep check in review; unit test |

---

## SET. Settings

| ID | Criterion | Evidence |
|---|---|---|
| AC-SET-01 | Every settings row opens a working screen or changes a stored value that the app reads. | Device test per row |
| AC-SET-02 | Remote lyrics is off on a fresh install and is disclosed before it can be turned on. | Device test |
| AC-SET-03 | Licences (`LICENSE`, `NOTICE`) open offline. | Device test with airplane mode (manual) |
| AC-SET-04 | Theme and density changes apply without restart. | Device test |

---

## EQ. Equaliser and audio

| ID | Criterion | Evidence |
|---|---|---|
| AC-EQ-01 | The honesty line ("Applies to all audio. Not bit-perfect.") is shown on the equaliser screen before any control. | Device test |
| AC-EQ-02 | Switching the equaliser off disables processing; the saved band settings are kept. | Device test; existing DSP tests |
| AC-EQ-03 | A preset survives an app restart. Bass boost clamps to 0–9 dB. | Device test; unit test on `EqComposer` |
| AC-EQ-04 | The audio info sheet shows the format once playback starts, and "Unknown" before. | Device test |

---

## SLP. Sleep timer

| ID | Criterion | Evidence |
|---|---|---|
| AC-SLP-01 | Choosing a duration shows a countdown on Now Playing. | Device test |
| AC-SLP-02 | Off cancels the timer and removes the countdown. | Device test; `SleepTimerTest` extended |
| AC-SLP-03 | When the timer ends, playback pauses (current behaviour is pause; confirm). | Unit test on the timer; manual check |

---

## PERM. Onboarding and permissions

| ID | Criterion | Evidence |
|---|---|---|
| AC-PERM-01 | With no audio permission, Songs shows the permission card and no empty list. | Device test on API 29 and 34 |
| AC-PERM-02 | "Denied permanently" shows "Open settings", which opens the app's system settings page. | Device test (manual on API 34) |
| AC-PERM-03 | Notification permission is requested with a reason and is not required to play music. | Device test; `NotificationPermissionTest` |

---

## AND. Android integration (manual unless stated)

| ID | Criterion | Evidence |
|---|---|---|
| AC-AND-01 | Notification shows title, artist and working previous, play or pause, and next controls. | Manual on Mi A2 (API 29), screenshot |
| AC-AND-02 | Lock screen shows the same controls and artwork when available. | Manual, screenshot |
| AC-AND-03 | A call or another app's focus request pauses playback, and playback does not resume by itself. | Manual on Mi A2 |
| AC-AND-04 | Unplugging wired headphones pauses playback. | Manual |
| AC-AND-05 | Headset or Bluetooth play or pause button toggles playback. | Manual |

---

## INS. Insets and landscape

| ID | Criterion | Evidence |
|---|---|---|
| AC-INS-01 | No content sits under the status bar, the gesture bar or a cutout on any top-level screen. | `NavigationInsetDeviceTest` extended; screenshots |
| AC-INS-02 | Landscape: each top-level screen and Now Playing is usable without losing a control. | Screenshots; bounds tests |
| AC-INS-03 | Tablet (≥ 600 dp): list and detail screens use the wider layout; no stretched single-column text beyond the reading width. | Screenshots |

---

## THEME. Appearance

| ID | Criterion | Evidence |
|---|---|---|
| AC-THEME-01 | Default is the Macha palette, with dynamic colour available as an option (V-1). | Device test; owner approval **Stage D: SUPERSEDED.** Macha palette is the default, and Android dynamic colour is an explicit opt-in, never automatic (D-V1; freeze AC-V-01, AC-V-02). |
| AC-THEME-02 | Black theme uses surface `#000000` and keeps all text contrast ≥ 4.5 : 1 (§2.2 of the visual system). | Unit test on the scheme; screenshot **Stage D:** the AMOLED option is decided (D-V2; freeze AC-V-05). |
| AC-THEME-03 | Reduce transparency removes blur on every glass surface. | Unit test on `GlassTierPolicy`; device test |
| AC-THEME-04 | Light theme is not offered until every top-level screen and Now Playing has been reviewed in light mode. | Screenshot review recorded **Stage D:** still open (freeze Q-8). |

---

## Stage exit checklist (copy into each PR)

- [ ] Screen IDs touched listed
- [ ] Acceptance IDs claimed listed, each with evidence
- [ ] Unit tests added or updated; all pass
- [ ] Device tests added or updated; all pass on API 29 and API 34
- [ ] Screenshots: phone portrait, landscape, tablet, 200% font (before and after where visual)
- [ ] No placeholder controls (AC-G-01)
- [ ] No schema, dependency, playback or C.1 changes (or the PR is the separate approved one)
- [ ] Licence entry exists for any reused or adapted file (AC-G-12)
- [ ] Manifest and status documents updated (AC-G-06)
- [ ] Verification APK labelled physical-device testing build, if one is built
