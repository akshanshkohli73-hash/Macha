# Integration feasibility

Each row answers: can this be built in Macha as it is today, under the v1 rules in `docs/COMPLIANCE.md`? Verdicts: **Feasible**, **Feasible with adaptation**, **Blocked by policy**, **Blocked by platform or API**, **Out of scope for discovery**.

Constraints taken as given: minSdk 24, targetSdk 35, Media3 1.4.1, Kotlin 2.0.21, Room 2.6.1 at version 1, no C/C++ in v1, no analytics SDKs, clean-room reuse only.

## 1. Version gap

Reference projects are on newer toolchains than Macha: Kotlin 2.3.10, Media3 1.7.1, Room 2.8.x, Hilt 2.60.1, coil 3.3.0, haze 2.1.0 (Vivi) or 1.0.2 (Echo). Vivi and Echo target SDK 37 and 36; Mochy and Macha target 35. Mochy's minSdk is 24, Macha's is 24, and Vivi's and Echo's are 26.

Consequence: no reference file can be copied into Macha and compile unchanged. Any port means rewriting against Macha's APIs. Any upgrade of Media3 or Room is a separate change that needs its own test run, and must not be bundled with a feature.

## 2. Feature verdicts

| Feature | Source | Verdict | Reason and conditions |
|---|---|---|---|
| Crossfade | Vivi, Mochy (Crossmix) | Feasible with adaptation | Needs control of the audio pipeline. Macha already has `LunaRenderersFactory`. Re-implement with Media3's audio processing, not by copying Vivi's `MusicService`. Needs a device test for transitions |
| ReplayGain / loudness | Mochy `eq/audio/ReplayGain.kt` | Feasible with adaptation | Read ReplayGain tags from local files with Media3 metadata. Gain is applied in the processor chain. Verify on device |
| Sleep timer | Vivi, existing Macha service | Feasible now (UI only) | Macha's service and test already exist. Needs a Settings or Now Playing entry point, which is out of scope until the owner approves UI work |
| Parametric EQ and bass boost | Macha `dsp-core`, `audio-dsp` | Feasible now (UI only) | Already in the renderer. Needs a UI and persistence, and a device check that the chain is active |
| JamesDSP-style EEL/JSFX scripts | Mochy `LiveprogScript.kt`, `cpp/fx/` | Blocked by policy | Native code, and an unbounded user-code interpreter. Out of v1 |
| Native FLAC or other C decoders | Mochy `cpp/flac/` | Blocked by policy | COMPLIANCE §6. Use Media3's platform and software decoders |
| Bit-perfect USB DAC | Echo `usbaudio/` | Blocked by platform and policy | Requires USB host code and a bit-perfect output path. Echo's internals were not traced in this pass, so its exact dependencies are unverified. Out of v1 |
| Visualiser | Vivi, Echo, Mochy | Feasible with adaptation | Use Media3's audio processor output. Re-implement the rendering. Low priority |
| Casting | Vivi, Echo, Mochy | Blocked by platform (not evaluated) | Would need a Cast SDK dependency. Not evaluated for licence or SDK policy |
| Lyrics (LRC parse, LRCLIB, cache) | Macha, Echo providers | Feasible now (UI only) | Macha has the parser, provider and cache. Needs a screen and a Settings toggle |
| Additional lyric providers | Echo `paxsenixlyrics`, `kugou`, `betterlyrics`, `simpmusic`, `youlyplus`, `unison` | Requires review | Each provider's terms, licence and operator are unverified. Unison's operator is not identified. Each needs a documented licence and API entry before use |
| Manual lyric entry | Macha `LyricsRepository` | Feasible now (UI only) | Already in the data path |
| Dynamic colour (artwork palette) | Macha `ArtworkPalette` | Feasible now (done) | Already implemented. Visual use in the mini player is an open question because the C.1 defects are not closed |
| Liquid glass (Haze) | Macha, Vivi, Echo | Feasible now | Already in Macha at Haze 1.1.1. Upgrading to Haze 2.x is a separate change |
| Floating navigation | Vivi, Echo | Out of scope for discovery | Owner has locked FloatingNav out of this work |
| Full-screen Now Playing | Vivi, Echo, Mochy | Out of scope for discovery | Owner has locked this out |
| Android Auto media browse | Vivi, Echo, Mochy | Feasible with adaptation | Needs a `MediaLibraryService` browse tree, car metadata in the manifest, and Android Auto testing with the Desktop Head Unit. Playlists and history come first |
| Android Auto CarAppService | Mochy `car/` | Feasible with adaptation, later | Templates require the Car App Library and more design work. Defer until media browse works |
| Home-screen widgets | Vivi, Echo | Feasible with adaptation | Needs an `AppWidgetProvider` and a RemoteViews layout. Glance is not in Macha's catalogue |
| Playlists (local) | Macha `playlists` tables | Feasible now (UI only) | Tables and DAO exist. Needs screens, and the smart-playlist rule engine would be a separate feature |
| Smart playlists | Macha `isSmart` field | Feasible with adaptation | No rule engine exists. Requires a design of rule types and a test set |
| Playlist import and export (M3U) | Not found in Macha. Mochy `modules/pack/` is a different format | Feasible with adaptation | M3U is a plain text format. A small, clean-room parser would be enough. Macha has no M3U code. The references' M3U support was not traced in this pass |
| Local backup and restore | Macha `allowBackup=false` | Feasible with adaptation | Export of Room data and settings to a user-chosen file. Needs a schema version plan (Room `version = 1`, `exportSchema = false`) |
| Google Drive backup | Mochy | Feasible with adaptation | Drive v3 with `appdata` scope. Needs an OAuth client owned by the project. Policy review required |
| Navidrome / Subsonic | Mochy, Echo | Feasible with adaptation | Official API. Auth is token plus salt (Subsonic 1.16.1). Credentials must go in encrypted storage. Needs a test server in CI or a documented manual test |
| Jellyfin | Echo | Feasible with adaptation | Official API. Auth to be checked against Jellyfin's docs before use. Lower priority than Navidrome |
| Online search (YouTube Data API) | Official API | Feasible with adaptation | Quota-limited (search 100 calls/day). Metadata only, no playback |
| YouTube playlist read via OAuth | Official API | Feasible with adaptation | Read the user's own playlists. Watch History is not available |
| YouTube playback or stream URLs | Vivi, Echo | Deferred objective; no permitted route today | Official API returns no stream URLs; developer policies restrict background players and offline use |
| InnerTube client (playback and catalogue) | Vivi, Echo | Deferred objective; no permitted route today | Undocumented internal API with anti-bot measures. Usable only after express permission, a partner agreement, or a reviewed embedded-player route (`ONLINE_SOURCE_STRATEGY.md` §4.4) |
| JioSaavn | Vivi, Mochy | Deferred objective; requires JioSaavn's written authorisation | Vivi's decryption uses a hard-coded key. Mochy's claim of "no DRM" is unverified and does not change the access-control issue for Vivi's path |
| Spotify | Mochy (`sp_dc`), Vivi (WebView login) | Blocked by policy | Session-cookie capture and unofficial endpoints |
| Last.fm scrobbling | Vivi, Echo, Mochy | Feasible with adaptation, later | Last.fm has a documented API with API keys and session auth. Not evaluated in detail; API terms to be checked before any work |
| Discord Rich Presence | Vivi (`kizzy/`), Echo, Mochy | Requires review | Discord's terms for user tokens are restrictive. Only a documented SDK path could be considered. Not evaluated |
| Shazam-style recognition | Vivi, Echo, Mochy | Blocked by platform (not evaluated) | Requires a commercial recognition service with its own terms |
| Animated artwork and artist video | Vivi, Echo, Mochy | Requires review | Source is often a third-party video endpoint. Terms unverified |
| Analytics and crash reporting | Not in Macha | Blocked by policy | COMPLIANCE §8 |
| Remote signed packs (Mochy `modules/pack`) | Mochy | Blocked by policy for v1 | Remote code loading. Out of v1 |
| On-device recommendations | Macha `core/recommendations` | Feasible now (UI only) | Already implemented and unit-tested. Needs UI |
| Remote AI analysis (Echo `FlowNeuroengineApi`) | Echo | Blocked by policy until reviewed | Remote host and purpose unverified. Would send listening data off device |
| Album and artist pages | Vivi, Echo (online) | Feasible with adaptation | Local album and artist grouping from MediaStore is feasible. Online variant is blocked by §2 of `ONLINE_MUSIC_ARCHITECTURE.md` |

## 3. Blockers that apply across the board

1. **Clean-room discipline.** Reading reference code is permitted. Copying it is not. Each adapted feature needs a short design note that names the idea, not the file.
2. **Testing.** Only Macha's CI runs device tests. Any new feature needs at least one device test or a documented manual check, and the owner decides what counts as enough.
3. **Licences.** The reference projects' licences were recorded in `RESEARCH_EVIDENCE.md`. Each optional integration needs a licence and auth entry before work begins (COMPLIANCE §10).
4. **UI scope.** Most "Feasible now (UI only)" rows depend on a UI that the owner has not yet approved. Discovery does not add UI.
