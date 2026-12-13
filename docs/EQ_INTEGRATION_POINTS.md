# EQ and DSP: integration points (milestone F, work package 7)

Scope: inspection only. The EQ screen is not redesigned here. The approved navigation and Now Playing
decisions (D-N1, D-N2) decide where the controls go, and that is the future UI milestone.

## What exists

| Piece | Where | State |
|---|---|---|
| Processor (Media3 `AudioProcessor`, parametric biquads) | `core/audio-dsp/.../ParametricEqProcessor.kt` | Used. Inserted into the renderer by `LunaRenderersFactory`. Applies to all playback. |
| Controller (single process-wide instance) | `core/audio-dsp/.../DspController.kt`, provided in `core/playback/.../PlaybackModule.kt` | Used by the service. Shared with the app through the Hilt singleton. |
| Setters | `setBaseEq`, `setBassBoostDb`, `setEnabled` | **No UI caller** (this is the D9 finding). They work, and are reached only by tests. |
| Observable state | `DspController.state: StateFlow<State>` | Ready for a ViewModel to collect. No consumer yet. |
| Persistence | `EqStateCodec` (text codec, `:core:audio-dsp`) and `DspSettingsStore` (DataStore, `:core:data`) | New in milestone F. The service restores the state once in `onCreate` and writes every user change. |
| Saved named profiles | `EqProfileEntity` and `EqProfileDao` (Room, `LyricsEntity.kt`) | **Unused.** No repository or UI reads or writes them. Presets are in `EqPresets` (`dsp-core`) and are not connected to the UI either. |
| Bass boost | `EqComposer.compose`: a low-shelf band at 100 Hz, up to 9 dB | Visible as a band, as designed. |

## Integration points for the UI milestone

1. **ViewModel:** inject `DspController` and collect `state`. Call `setBaseEq`, `setBassBoostDb` and `setEnabled` from user actions. Do not create a second controller.
2. **Restore timing:** the state is restored when `LunaPlaybackService` starts. A UI that opens before the service has started
   shows the default state until the restore completes. The UI should read `state` after the service is connected, or the restore
   should move earlier (for example to the Application). Choose this in the UI milestone.
3. **Bypass:** `setEnabled(false)` pushes a flat EQ and keeps the user's settings, so the screen can offer a bypass switch without losing bands.
4. **Named profiles:** the table exists, but its storage format (`bands_json`) differs from the text codec used for the live
   state. Pick one format before wiring profiles. Do not add a second format silently.
5. **Limits:** the processor applies the EQ to the decoded PCM. Its maximum gain is clamped by `EqComposer` and the codec
   (bass 0–9 dB, bands capped at 32 in persisted state).

## Not done in this milestone

- No EQ screen, no profile UI, no preset selection UI.
- No change to the processor or the Media3 pipeline.
- No migration: the saved state lives in DataStore, so Room's schema does not change.
