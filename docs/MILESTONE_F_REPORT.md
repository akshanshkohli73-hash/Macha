# Milestone F: M1 foundation remediation (report)

Branch `arena/b20fd95b-macha`. Starting commit `2f62ace` (milestone E). C.1 is **not approved** and is not changed by this milestone.

## Work packages

| # | Package | Result | Commits |
|---|---|---|---|
| 1 | Playback speed changed the pitch | **Fixed.** `PlaybackParameters(speed)` set pitch = speed. `PlaybackConnection.playbackParametersFor(speed)` now uses pitch 1.0 and clamps to 0.5–2.0. | `c9b2346` |
| 2 | History duration was always 0 | **Fixed.** One row per play, written when the play ends, with the listened position (`duration_ms`) and a `completed` flag. The play count is still counted at start. Rules are in `PlayHistoryTracker`; the service wiring handles Media3's event order. | `c6e0952`, `b73701e` |
| 3 | EQ state not persisted | **Fixed.** `EqStateCodec` (exact text codec), `DspController.restore` (no write-back, ignored after a user change), `DspSettingsStore` (DataStore). The service restores once at start and saves each change. | `dde8d2c`, `73fb48b`, `151ba63` |
| 4 | Room schema export and migration discipline | **Done.** `exportSchema = true`; schema v1 committed (identity `cb0f44376456`); rules in `docs/DATABASE_MIGRATIONS.md`. | `1542155`, `bb26949` |
| 5 | DAO tests for likes, playlists and history | **Done.** `LibraryDaoDeviceTest`: 12 instrumented tests on in-memory Room. Duplicate add was a real bug (`REPLACE` moved the song), now a no-op. | `06120ce`, `2efd934` |
| 6 | README "Inspired by" and licensing | **Done.** README section added. Two records corrected: COMPLIANCE §10 claimed a CI header check that does not exist; SOURCE_MANIFEST overstated `MiniPlayerSwipe.kt` as an adaptation. | `ff1372d` |
| 7 | DSP setters and UI integration points | **Inspected, not redesigned.** Integration points and findings in `docs/EQ_INTEGRATION_POINTS.md`. Setters still have no UI caller (D9). | `8f7da95` |

Also: `CHANGELOG.md` entries under Unreleased (`9f0c137`).

## Tests added

| Kind | Where | Count | Result (CI) |
|---|---|---|---|
| JVM: speed parameters | `core/playback/.../PlaybackSpeedTest.kt` | 2 | pass |
| JVM: history tracker | `core/playback/.../PlayHistoryTrackerTest.kt` | 12 | pass |
| JVM: EQ codec | `core/audio-dsp/.../EqStateCodecTest.kt` | 7 | pass |
| JVM: controller restore and change callback | `core/audio-dsp/.../DspControllerRestoreTest.kt` | 4 | pass |
| Device: DataStore EQ round trip | `app/.../DspSettingsDeviceTest.kt` | 1 | pass (3 APIs) |
| Device: likes, playlists, history over in-memory Room | `app/.../LibraryDaoDeviceTest.kt` | 12 | pass (3 APIs) |
| Device: speed through `PlaybackConnection` keeps pitch 1.0 | `app/.../PlaybackDeviceTest.kt` | 1 | pass (3 APIs) |
| Device: finished track writes a history row with listened duration | `app/.../PlaybackDeviceTest.kt` | 1 | pass (3 APIs) |

No existing C.1 test was weakened. The history device test found a real defect on its first CI run (see below).

## CI evidence

Final code: `b73701e` (device and unit code), with the schema JSON on `bb26949`. CI run `49084497948` on `bb26949`:

- Build, lint and unit tests: **success**. JVM unit tests: 157 tests, 0 failures, 0 errors, across 9 modules. Lint: 92 issues, unchanged (see C.1 blockers).
- Device tests: **success** on all three APIs. API 29: 34 passed, 1 skipped. API 30: 34 passed, 1 skipped. API 34: 35 passed, 0 skipped. The skipped test is `NotificationPermissionTest` on the APIs where it does not run.

Earlier attempts on the same code, reported as they happened:

- Run `49081771096` (`c10bf09`): build failed on a missing `core:audio-dsp` test dependency. Fixed in `151ba63`.
- Run `49082007894` (`151ba63`): unit tests passed. History device test failed on all three APIs. Traced to the replaced-queue rule: a restart of the same song id was treated as the same play, so one long play was recorded. Fixed in `b73701e`.
- Run `49083246132` (`b73701e`): API 30 green (34 passed, 1 skipped). API 29 failed only at "Verify required screenshots": the gesture and three-button footer frames were byte-identical (see limitations). API 34 failed two tests with the launcher unresponsive ("Pixel Launcher isn't responding"). Judged environmental (D7), not a code failure; `FocusGuard.kt` is the test helper that handles focus. Both did not repeat on run `49084497948`.
- A `workflow_dispatch` rerun on `b73701e` (`49084452651`) was cancelled by the concurrency group when the schema commit was pushed. It has no result and is not counted.

The Room schema generated in CI is byte-identical to the committed baseline (run `49084497948`).

## Known limitations

- **Speed:** no UI calls `setSpeed` yet. The speed value is not persisted across restarts (M1.5).
- **History:** a play is written only when it ends. If the process is killed mid-track, that play is lost. Play counts still count at start, as before. A replaced queue ends the open play with the last known position, which is refreshed every 10 seconds, so that one case is approximate by up to 10 s. `recentlyPlayed` now includes a track only after it ends.
- **EQ:** no EQ screen exists, so nothing changes the state yet. The state is restored in the service's `onCreate`, not at app launch, so a UI that opens earlier shows the default state. The device test writes and reads the DataStore file; it does not kill the process, so an actual restart is not tested on CI.
- **EQ profiles:** the `eq_profiles` table and DAO exist but no repository or UI uses them.
- **Navigation evidence (D2):** on run `49083246132`, the API 29 gesture and three-button footer frames were identical, and both measured a 126 px navigation bar. The NavigationInsetDeviceTest checks that the `navigation_mode` setting was written, not that the bar changed. On run `49084497948` the frames differed. This is intermittent evidence, and the test should check that the inset actually changed.
- **Room:** only v1 exists, so no migration or migration test exists yet. The rules are in place.
- **DAO tests** run in the device stage only, not in `core/data`. Pure logic is covered by JVM tests.
- Local Gradle and JDK are unavailable in the sandbox. All build and test evidence is from CI.

## C.1 blockers (unchanged, not approved)

- D2: navigation evidence as above; visual review and a physical device (D10) are still needed.
- D5: swipe motion has not been assessed by a person.
- D6: 92 `:app` lint issues. Most are dependency and target-level warnings (separate upgrade evaluation). `ExportedService` at `AndroidManifest.xml:37` needs review.
- D7: launcher ANR can take focus and fail tests (environmental, as recorded by FocusGuard). Not fixed.
- D8: SystemUI fatal cause still unconfirmed.
- D9: DSP setters have no UI caller; integration points are documented.
- D10: no physical-device verification.

## Remaining M1 items (from the plan)

- M1.3: shuffle and repeat in `PlaybackUiState` (they are in `NowPlaying`).
- M1.5: speed persistence and restore on launch.
- M1.6: JVM tests for the restore suppression of play counts (the service logic is not yet extracted to be testable).

## Next milestone

**Milestone G: finish M1, then start M2.** Scope: M1.3, M1.5 and M1.6; tighten the navigation-inset device check (D2) so it proves the mode changed; then M2 (likes and playlists): `deletePlaylist`, rename, and the Liked and Playlists screens, as planned in `V1_IMPLEMENTATION_PLAN.md`. C.1 stays open until its blockers are closed.
