# Unrequested discoveries

Things found during discovery that the owner did not ask for. Each is recorded, not acted on. No code or UI was changed for any of them.

## Found in Macha

| # | Finding | Evidence | Suggested handling |
|---|---|---|---|
| U-1 | Smart-playlist flag exists in the data model and the domain model but no rule engine uses it | `PlaylistEntities.kt` (`is_smart`), `MediaModels.kt` | Keep it as a placeholder for Phase 2.3. Do not expose it as a feature until the engine exists |
| U-2 | `docs/SOURCE_MANIFEST.md` lists a `FloatingNav` source adapted from Vivi as "not adapted yet" | Macha `docs/SOURCE_MANIFEST.md`, Vivi `ui/component/FloatingNav.kt` | The owner has locked FloatingNav out. Consider removing the manifest entry in a later docs cleanup |
| U-3 | Room database is at version 1 with `exportSchema = false`, so there is no schema history and no migration test | Macha database module | Turn on schema export before the first schema change, so migrations can be tested |
| U-4 | `allowBackup="false"` means local library state (likes, playlists, history) is lost on reinstall | Manifest | Relevant to Phase 2.5. Decide the backup policy with the owner before enabling Auto Backup |
| U-5 | Play count is written, but nothing reads it | `LunaPlaybackService` and `songs.play_count` | Phase 1.3 would use it. No change now |
| U-6 | `LunaPlaybackService` has a sleep-timer custom command, but no UI sends it | `LunaPlaybackService.kt`, `SleepTimer.kt` | Phase 1.7 |
| U-7 | Macha's CI runs three API levels (29, 30, 34) but targets API 35 and supports API 24 onward | `android.yml`, `build.gradle.kts` | Matrix coverage gap. The owner should decide whether to add API 24–25 or 35 to CI |
| U-8 | `playback-repeat.yml` is the workflow that runs repeated device tests and carries the D15 aggregator. `android.yml` runs single device passes | Workflow files | Keep the repeat workflow as a gate for Phase 0 |
| U-9 | The "Inspired by" credit for VIVI, Echo and Mochy is required in the README, and no such section was found in the README at this commit | Macha `README.md`, `COMPLIANCE.md` | Add the section with the next approved docs change. Not added in discovery |

## Found in reference projects (classification only)

| # | Finding | Evidence | Why it matters |
|---|---|---|---|
| R-1 | Vivi hard-codes a DES-ECB key to decrypt JioSaavn stream URLs | `jiosaavn/.../crypto/SaavnCrypto.kt` | Access-control circumvention. Not to be ported or referenced in code |
| R-2 | Vivi includes PoToken generation and bot-detection mitigation | `utils/potoken/PoTokenGenerator.kt`, `utils/BotDetectionMitigator.kt` | Anti-bot circumvention. Not to be ported |
| R-3 | Mochy's Spotify module uses an `sp_dc` cookie and an unofficial token endpoint | `modules/spotify/.../SpotifyModule.kt` | Session-cookie capture. Not to be ported |
| R-4 | Mochy's Navidrome module supports lossless streaming through the Subsonic API | `modules/navidrome/.../NavidromeModule.kt` | Permitted route (official API on a user-owned server). Candidate for Phase 4. Mochy's own claim, not verified by running it |
| R-5 | Echo sends listening events to a remote endpoint (`FlowNeuroengineApi.analyzeEvent`) | `app/.../api/FlowNeuroengineApi.kt` | Remote analysis of listening data conflicts with the no-analytics principle. Remote host and purpose not verified. Do not adopt |
| R-6 | Echo's Unison lyrics provider calls a third-party host | `unison/Unison.kt` (`https://unison.boidu.dev/`) | Operator and licence unidentified. Do not adopt until verified |
| R-7 | Mochy ships a signed remote-pack system for loading providers | `modules/pack/`, `MochyPackReader.kt` | Remote code loading. Blocked for v1 |
| R-8 | Mochy's JioSaavn module describes its output as plain AAC with "no drm" | `modules/jiosaavn/.../JioSaavnModule.kt` | Mochy's own description. Not verified. The access-control question is about the source, not only DRM |
| R-9 | Vivi and Echo target newer toolchains (Kotlin 2.3.x, Media3 1.7.1, SDK 36–37) | Each project's Gradle files | Any port needs an upgrade decision for Macha, separate from features |
| R-10 | Echo has a bit-perfect USB DAC path | `usbaudio/` | Out of v1 (native and USB host). Unverified internals |

## Research gaps

- Reference features marked "Not inspected" in `FEATURE_COMPARISON.md` were not traced. They are not confirmed absent.
- No reference project was built or run. Every "implemented" claim about them is source-level only.
- The research snapshots are at specific commits (listed in `RESEARCH_EVIDENCE.md`). They may have changed since.
