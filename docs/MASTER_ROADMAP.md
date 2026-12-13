# Master roadmap (proposal)

Status: proposal only. No phase is approved. Each phase starts only after owner approval. Phases are ordered by dependency and risk, not by estimated effort (no estimates are given because none were measured).

Hard gates that apply to every phase:

- C.1 remains NOT APPROVED until the owner approves it (`docs/C1_REMEDIATION_REPORT.md`).
- No phase changes UI without owner approval of that UI.
- No phase adds an integration without a documented API, licence and auth entry (`COMPLIANCE.md` §10).
- Each phase ends with a recorded test run or a documented manual check.

## Phase 0: Stabilise the base (blocks everything)

Work that is already underway or required by the C.1 brief.

| Item | Source | Exit criterion |
|---|---|---|
| Close C.1 defects D2, D5, D6, D9, D10 | `C1_REMEDIATION_REPORT.md` | Each defect has a test or evidence, and the owner approves |
| D7: focus and window guard for gestures and dialogs | `FocusGuard.kt` (uncommitted) | Verified on API 29, 30 and 34 |
| D8: notification icon | `GlyphSmallIconProvider.kt` (uncommitted) | Icon checked in the actual shade on 29, 30 and 34. API 24–25 keep the resource icon |
| D15: SystemUI fatal detection and repeat-run classification | `tools/ci/aggregate-repeat.py` (uncommitted) | Aggregator tests pass. Repeat job fails on a confirmed fatal |
| API 34 repeat stability | `playback-repeat.yml` | Repeat runs pass with no unexplained shade failures |
| Commit and push the uncommitted remediation work | this branch | Pushed; CI green on the critical jobs |

## Phase 1: Expose existing features (needs UI approval)

All of these are implemented and unit-tested in source. Each needs a UI decision from the owner.

1. Liked songs and a Liked view (`songs.liked`, `SongDao`).
2. Local playlists: create, rename, add, reorder (`playlists`, `playlist_songs`). Smart-playlist flag stays off until Phase 2.
3. Recently played (`play_history`) and most-played (`play_count`).
4. Shuffle and repeat controls (`PlaybackConnection.setShuffle`, `setRepeat`).
5. Queue editing: play next, remove, move.
6. Playback speed control (`setSpeed`), with a note that pitch behaviour is to be confirmed on device.
7. Sleep timer entry point (service exists).
8. Parametric EQ and bass-boost screen (pipeline exists).
9. Lyrics view using the existing LRC parser and LRCLIB provider, with manual entry.
10. On-device recommendations shelf (existing `OnDeviceRecommender`).

## Phase 2: Library completeness

1. Album and artist screens from MediaStore data (tables exist for album and artist).
2. Local library search (`MusicSource.search` boundary).
3. Smart playlists: a rule design first, then the engine. The owner approves the rule types.
4. M3U import and export, as a clean-room parser with tests.
5. Local backup and restore of the Room database and settings, to a user-chosen file. Plan the Room schema version before the first migration.

## Phase 3: Playback quality

1. Gapless playback: confirm the current behaviour on device, then decide whether work is needed.
2. ReplayGain: read tags from local files and apply the gain in the processor chain.
3. Crossfade: re-implemented on Macha's pipeline, with transition tests on device.
4. Audio focus and becoming-noisy: verify on device (currently implemented but unverified).

## Phase 4: User-owned servers (official APIs)

1. Navidrome / Subsonic client (token and salt auth). Credentials in encrypted storage.
2. Jellyfin client, after its auth model is checked against the official docs.
3. Server sources appear as a browsable library with the same playlist and lyrics features.

## Phase 5: Platform surfaces

1. Android Auto media browse (`MediaLibraryService` tree, car manifest metadata). Test with the Desktop Head Unit.
2. Home-screen widget (`AppWidgetProvider`), read-only first.
3. Android Auto CarAppService templates: deferred until Phase 5.1 is stable.

## Phase 6: Metadata and optional services

1. YouTube Data API metadata with OAuth for the user's own playlists. Metadata only, no playback. Quota limits (search 100 calls/day) are part of the design.
2. Last.fm scrobbling, after its API terms are checked.
3. Google Drive backup, once the owner registers an OAuth client and accepts the policy obligations.

## Owner-gated (not planned here)

These are out of scope as the owner has set, or blocked by policy. They are listed so nobody re-proposes them by accident.

| Item | Status |
|---|---|
| FloatingNav | Owner scope lock |
| Full-screen Now Playing | Owner scope lock |
| Mini-player redesign | Owner scope lock |
| Original Macha artwork changes | Owner scope lock |
| InnerTube playback | Blocked by policy |
| JioSaavn stream decryption | Blocked by policy |
| Spotify session-cookie access | Blocked by policy |
| JamesDSP scripting, native FLAC, USB DAC | Blocked by C/C++ rule (v1) |
| Analytics and crash-reporting SDKs | Blocked by policy |
| Remote signed code packs | Blocked by policy (v1) |
| Remote AI analysis of listening data | Blocked until reviewed |

## Dependencies between phases

- Phase 1 items 1–3 need the Phase 0 base to be stable, because they change the UI that the device tests cover.
- Phase 2.3 (smart playlists) needs Phase 1.2 (playlists).
- Phase 4 needs the credential store, which has no phase yet. It must be added to Phase 4's entry criteria.
- Phase 5.1 needs Phase 2.1 (album and artist), because Android Auto browse trees depend on those groupings.
