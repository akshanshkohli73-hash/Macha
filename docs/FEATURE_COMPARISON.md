# Cross-project feature comparison matrix

Every cell names a status from `FEATURE_INVENTORY.md`, with the evidence ID in brackets. Status labels: **Implemented and verified**, **Implemented but unverified**, **Partially implemented**, **Source exists but not integrated**, **Requires adaptation**, **Not found**, **Not feasible or not currently supported**, **Not inspected**.

"Verified" applies only to Macha, and only where its CI runs the path. No reference project was run, so their cells are never "verified".

Reference commits: Vivi `66cae8d`, Echo `e58b8d6`, Mochy `87696b2`, Macha `474b5e7`.

## A. The nine required rows

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| **Playback** | Implemented but unverified: Media3 1.7.1 service with crossfade, ReplayGain and sleep timer [P-01, P-05, P-07] | Implemented but unverified: Media3 service with USB routing [P-01, P-16] | Implemented but unverified: Media3 service with Crossmix transitions and ReplayGain [P-01, P-05, P-07] | **Implemented and verified** (CI, API 29/30/34) for the basic path: play, pause, next, previous, background, notification, on API 29/30/34 [P-01, P-12]. Shuffle, repeat, speed and queue edits are engine-only [P-03, P-04, P-10] |
| **InnerTube** | Implemented but unverified: 107-file module, cookie login, PoToken and anti-bot code [O-01, O-03, O-04]. **Policy risk** [see ONLINE_MUSIC_ARCHITECTURE.md] | Implemented but unverified: module with NewPipe and PipePipe extractors [O-01, O-02] | **Not found** as a module (references only) [O-01] | **Not found** [O-01] |
| **JioSaavn** | Implemented but unverified and **integrated as the first source of a fallback chain**. DES-ECB decryption with a hard-coded key: **not permitted** by COMPLIANCE §5 [O-05] | Source exists, not traced [O-05] | Implemented but unverified. Module claims "no drm"; unofficial endpoint [O-05] | **Not found** [O-05] |
| **Lyrics** | Implemented but unverified: lyrics-provider module [T-06] | Implemented but unverified: 7 providers in separate modules [T-05, T-06] | Source exists, not traced [T-06] | Implemented as tested logic; **source exists but not integrated** (no UI). One provider (LRCLIB) behind a cache [T-01, T-04, T-05, T-07] |
| **Artwork extractor** | Implemented but unverified: `MiniPlayerColorExtractor` in `ui/player/MiniPlayer.kt` [M-01] | Source exists, not traced (104 files) [M-01] | Source exists, not traced (95 files) [M-01] | **Implemented and unit-tested, independent code**; not exposed in the mini player's visible path beyond the design-system component [M-01] |
| **DSP** | Source exists, not traced [P-13] | Implemented but unverified: `dsp-core` and `audio-dsp` modules [P-13] | **Implemented but unverified and most advanced**: JamesDSP-style EEL/JSFX scripts, native FX, reverb, audio-lab screen [P-13, P-14, U-14] | **Source exists but not integrated**: biquad EQ and bass boost, inserted into the renderer, unit-tested, no UI [P-13] |
| **Android Auto** | **Implemented but unverified** (media browse only, `MediaLibrarySessionCallback`) [A-01] | **Implemented but unverified** (media browse only) [A-01] | **Implemented but unverified** (CarAppService templates plus media browse) [A-01, A-02] | **Not found** [A-01, A-02] |
| **Playlists** | Implemented but unverified: InnerTube playlist read and write [O-17, O-18]; local playlists not inspected | Source exists, not traced | Not inspected | **Source exists but not integrated**: Room tables and DAO, unit-tested assembly; no UI [L-04]. Smart-playlist flag is **not implemented** [L-05] |
| **Authentication** | Implemented but unverified: cookie WebView login for YouTube, WebView login for Spotify [O-03, O-06] | Source exists, not traced | Implemented but unverified: Subsonic token auth and Drive OAuth token from host [O-08, O-19]; Spotify `sp_dc` cookie (unofficial) [O-06] | **Not found** (no credential store, no network source) [S-02] |

## B. Full matrix (all discovered features)

Each cell: status and evidence ID.

### Playback and audio

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| Media3 session and notification [P-01] | Impl. unverified | Impl. unverified | Impl. unverified | **Impl. and verified** |
| Audio focus, becoming-noisy [P-02] | Not inspected | Not inspected | Not inspected | Impl. unverified on device |
| Shuffle and repeat [P-03] | Not inspected | Not inspected | Not inspected | Source exists but not integrated (no UI) |
| Playback speed [P-04] | Not inspected | Not inspected | Not inspected | Source exists but not integrated (no UI) |
| Crossfade [P-05] | Impl. unverified | Source exists, not traced | Impl. unverified (Crossmix) | **Not found** |
| Gapless [P-06] | Source exists, not traced | Source exists, not traced | Source exists, not traced | Not verified |
| ReplayGain and loudness [P-07] | Source exists | Source exists | Impl. unverified | **Not found** |
| Sleep timer [P-08] | Impl. unverified | Source exists, not traced | Source exists, not traced | Source exists but not integrated (service and test, no UI) |
| Queue persistence [P-09] | Not inspected | Not inspected | Not inspected | **Impl. unverified** (local songs only) |
| Queue editing [P-10] | Not inspected | Not inspected | Not inspected | Source exists but not integrated |
| Play counting [P-11] | Not inspected | Not inspected | Not inspected | Impl. unverified |
| Background playback [P-12] | Impl. unverified | Impl. unverified | Impl. unverified | **Impl. and verified** |
| Parametric EQ and bass boost [P-13] | Source exists | Impl. unverified | Impl. unverified (plus scripts) | Source exists but not integrated |
| Native DSP scripts (EEL2, JSFX) [P-14] | Source exists | Source exists | Impl. unverified | **Not feasible or not currently supported** in v1 (COMPLIANCE §6) |
| Native FLAC decoder [P-15] | Not inspected | Not inspected | Impl. unverified | Not feasible in v1 (COMPLIANCE §6) |
| Bit-perfect USB DAC [P-16] | Not inspected | Impl. unverified | Not inspected | **Not found** |
| Cast to external devices [P-17] | Source exists | Source exists | Source exists | **Not found** |
| Audio visualiser [P-18] | Source exists | Source exists | Source exists | **Not found** |
| Audio session for other effects [P-19] | Not inspected | Not inspected | Not inspected | **Not found** |

### Android platform

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| Android Auto media browse [A-01] | Impl. unverified | Impl. unverified | Impl. unverified | **Not found** |
| Android Auto CarAppService [A-02] | Not found | Not found | Impl. unverified | **Not found** |
| Home-screen widgets [A-03] | Impl. unverified | Impl. unverified | Source exists | **Not found** |
| Notification controls [A-04] | Impl. unverified | Impl. unverified | Impl. unverified | **Impl. and verified** |
| Headphone and media buttons [A-05] | Not inspected | Not inspected | Not inspected | Impl. (platform default) |
| `mediaPlayback` foreground service [A-06] | Not inspected | Not inspected | Not inspected | Implemented (manifest) |
| Runtime permissions [A-07] | Not inspected | Not inspected | Not inspected | **Impl. and verified** (API 33+) |
| Splash screen [A-08] | Not inspected | Not inspected | Not inspected | Implemented |
| Shortcuts, deep links, share [A-09] | Not inspected | Not inspected | Not inspected | **Not found** |
| Discord Rich Presence [A-10] | Source exists | Source exists | Source exists | **Not found** |

### Library and data

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| MediaStore scan [L-01] | Not inspected | Not inspected | Not inspected | **Impl. and verified** (device tests) |
| Songs, albums, artists lists [L-02] | Not inspected | Not inspected | Not inspected | Songs list in UI; album and artist screens not built |
| Liked songs [L-03] | Not inspected | Not inspected | Not inspected | Source exists but not integrated |
| Local playlists [L-04] | Not inspected | Not inspected | Not inspected | Source exists but not integrated |
| Smart playlists [L-05] | Not inspected | Not inspected | Not inspected | **Not found** (flag only) |
| History [L-06] | Impl. unverified | Not inspected | Not inspected | Source exists but not integrated |
| Most played, statistics [L-07] | Not inspected | Not inspected | Not inspected | Partially implemented (counts only) |
| On-device recommendations [L-08] | Not inspected | Source exists | Not inspected | Source exists but not integrated |
| Remote AI analysis [L-09] | Not inspected | Source exists (remote host unverified) | Not inspected | **Not found** |
| Library search [L-10] | Not inspected | Not inspected | Not inspected | **Not found** |
| Duplicate detection, metadata editing, genres, folders [L-11 to L-13] | Not inspected | Not inspected | Not inspected | **Not found** |
| Backup and restore [L-14] | Source exists | Source exists | Impl. unverified (Drive) | **Not found** (`allowBackup=false`) |
| M3U import and export [L-15] | Not inspected | Not inspected | Not inspected | **Not found** |
| Database [L-16] | Room 2.8.4 | Room 2.8.5 | Room 2.8.4 | Room 2.6.1, version 1 |

### Lyrics

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| Synced LRC [T-01] | Impl. unverified | Impl. unverified | Impl. unverified | Implemented as tested logic (no UI) |
| Word-level lyrics [T-02] | Not inspected | Not inspected | Not inspected | Implemented as tested logic (no UI) |
| Plain lyrics [T-03] | Not inspected | Not inspected | Not inspected | Implemented as data path |
| Lyrics cache [T-04] | Not inspected | Not inspected | Not inspected | Impl. unverified |
| LRCLIB [T-05] | Not inspected | Source exists | Not inspected | Impl. unverified (opt-in, unit-tested) |
| Multiple providers [T-06] | Source exists | Source exists (7 modules) | Source exists | Partially implemented (one) |
| Manual entry [T-07] | Not inspected | Not inspected | Not inspected | Source exists but not integrated |
| Translation [T-08] | Not inspected | Not inspected | Not inspected | **Not found** |
| Lyrics screen [T-09] | Not inspected | Not inspected | Not inspected | **Not found** |
| Lyrics on car screen [T-10] | Not inspected | Not inspected | Impl. unverified | **Not found** |

### Online music

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| InnerTube client [O-01] | Impl. unverified (policy risk) | Impl. unverified (policy risk) | **Not found** | **Not found** |
| YouTube stream extraction [O-02] | Impl. unverified (policy risk) | Impl. unverified (policy risk) | Not found | **Not permitted today** (deferred objective; see ONLINE_SOURCE_STRATEGY §4) |
| YouTube cookie sign-in [O-03] | Impl. unverified (policy risk) | Source exists | Not found | **Not found** |
| Anti-bot PoToken [O-04] | Impl. unverified | Not inspected | Not found | **Not feasible** (bypass) |
| JioSaavn [O-05] | Impl. unverified; **not permitted** decryption | Source exists | Impl. unverified; unofficial | **Not found** |
| Spotify [O-06] | Source exists (WebView login) | Source exists | Impl. unverified; unofficial cookie | **Not feasible** (unofficial path) |
| Apple Music [O-07] | Not inspected | Source exists | Source exists | **Not found** |
| Navidrome / Subsonic [O-08] | Not inspected | Source exists | **Impl. unverified** (official Subsonic API) | **Not found**. Permitted (ONLINE §2) |
| Jellyfin [O-09] | Not inspected | Impl. unverified | Not inspected | **Not found**. Permitted (ONLINE §2) |
| Monochrome [O-10] | Not inspected | Not inspected | Source exists | Not found |
| Last.fm [O-11] | Source exists | Source exists | Source exists | Not found |
| Shazam-style recognition [O-12] | Source exists | Source exists | Source exists | Not found |
| Animated or canvas artwork [O-13] | Source exists | Source exists | Source exists | Not found |
| Source fallback chain [O-14] | Impl. unverified (one pair, JioSaavn to YouTube) | Not inspected | Not inspected | **Not found** (MusicSource boundary only) |
| Online search [O-15] | Source exists | Source exists | Source exists | Not found |
| Online album and artist pages [O-16] | Source exists | Source exists | Not inspected | Not found |
| Online playlist read [O-17] | Source exists | Source exists | Not inspected | Not found |
| Online playlist write [O-18] | Source exists | Not inspected | Not inspected | Not found |
| Google Drive backup, official [O-19] | Not inspected | Not inspected | Impl. unverified | Not found |
| Official YouTube Data API with OAuth [O-20] | Not found | Not found | Not found | Not found. Permitted for metadata only (ONLINE §3) |

### Metadata and artwork

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| Dynamic colour from artwork [M-01] | Impl. unverified | Source exists | Source exists | Impl. and unit-tested (independent) |
| Artwork loading [M-02] | Coil 3.3.0 | Coil 3.3.0 | Coil 3.3.0 | Coil 3.0.4 (implemented) |
| Online metadata [M-03, M-04] | Source exists | Source exists | Not inspected | Not found |

### User interface

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| Liquid glass [U-01] | Haze 2.1.0 (`hazeBlur`) | Source exists (75 files) | Source exists (26 files) | Implemented; `GlassSurfaceScreenshotTest` exists, but a passing CI run for it is not confirmed in this pass. Not a behavioural test |
| Floating navigation [U-02] | Impl. unverified | Impl. unverified | Not inspected | **Not found** (out of scope) |
| Mini player with swipe [U-03] | Impl. unverified | Not inspected | Not inspected | Implemented; device tests exist. **Not verified for C.1**: open defects D2, D5, D6, D9, D10 in `C1_REMEDIATION_REPORT.md` |
| Full-screen Now Playing [U-04] | Source exists | Source exists | Source exists | **Not found** (out of scope) |
| Light and dark theme [U-05] | Not inspected | Not inspected | Not inspected | Implemented |
| Dynamic theme engine (MaterialKolor) [U-06] | Not inspected | Not inspected | Not inspected | Dependency only |
| Custom accent colour [U-07] | Not inspected | Not inspected | Not inspected | **Not found** |
| Gesture customisation [U-08] | Not inspected | Not inspected | Not inspected | **Not found** |
| Reduce motion and transparency [U-09] | Not inspected | Not inspected | Not inspected | Impl. unverified |
| Tablet and landscape [U-10] | Partially (500 dp) | Not inspected | Not inspected | Partially implemented |
| Accessibility [U-11] | Not inspected | Not inspected | Not inspected | Partially implemented |
| Settings screens [U-13] | Source exists | Source exists | Source exists | **Not found** |
| Audio lab [U-14] | Not inspected | Not inspected | Impl. unverified | **Not found** |

### Privacy, supply chain and build

| Feature | Vivi | Echo | Mochy | Current Macha |
|---|---|---|---|---|
| No analytics SDKs [S-01] | Not inspected | Not inspected | Not inspected | Implemented (policy and dependency list) |
| Credential storage [S-02] | Not inspected | Not inspected | Impl. unverified (SecretGuard) | Not found |
| Signed remote packs [S-03] | Not found | Not found | Impl. unverified | **Not found** |
| Device tests in CI [S-04] | Not inspected | Not inspected | Not inspected | **Impl. and verified** (API 29, 30, 34) |
| Native code [S-05] | 19 files | 27 files | 226 files | **None** (v1 policy) |

## C. How to read this

- A "Not inspected" cell is not an absence. It is a feature the other projects might have that this pass did not trace.
- Vivi and Mochy have the most overlap with Macha's roadmap (playback, lyrics, online sources). Echo has the strongest lyrics and USB audio. Mochy has the strongest DSP, Android Auto and self-hosted server support.
- Macha leads only on verification and compliance: its basic playback path is tested on device, and it makes no unofficial-source claims.
