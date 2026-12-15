# Macha feature priority matrix

Status: research record (Stage C), 2026-12-08. Priorities for the features in `UPSTREAM_FEATURE_CATALOG.md`. The labels are recommendations. Only items marked as approved in `MACHA_OWNER_DECISION_REGISTER.md` are approved, and this document does not approve any feature.

## 1. Priority labels

| Label | Meaning | Who decides |
|---|---|---|
| **V1-core** | In the approved V1 scope (F1–F6), required by Now Playing (D-N1), or a defect fix in shipped screens | Already approved (OD-2, D-N1); defects need no approval |
| **V1-rec** | Recommended for V1 but outside the six approved features. Needs owner approval before work starts | Owner (listed in the decision register) |
| **Stage B** | User-owned servers (Navidrome, then Jellyfin), after the V1 release is approved (D-S2, D-S3) | Owner, after V1 release |
| **Later** | Compliant or local, valuable, but not for V1. Revisit after V1 | Owner, at a later milestone |
| **Gated** | Permitted in principle, but blocked by an owner decision, a compliance route, or a gate (C.1, G7, OD-7, D-P1) | Owner, when the gate is met |
| **Not suitable** | Excluded by policy, compliance, licence, security, or product scope. Not planned | Owner, only if the policy changes |

## 2. Counts

Computed from the Priority column of `UPSTREAM_FEATURE_CATALOG.md` (106 rows):

| Label | Rows | Notes |
|---|---|---|
| V1-core | 21 | Includes F-33 (back handling), an engineering baseline item |
| V1-rec | 13 | Owner decision needed for each |
| Stage B | 2 | Navidrome, Jellyfin |
| Later | 45 | Includes the local-only and platform items |
| Gated | 8 | Blocked by a gate or route |
| Not suitable | 17 | Excluded |
| **Total** | **106** | |

## 3. Scoring for V1-rec and Stage B candidates

Each candidate is scored for the decision the owner needs to make. Scale: H (high), M (medium), L (low). "Backend ready" means the data or logic exists in source; "Compliance" is the risk class (see `UPSTREAM_REUSE_AND_LICENCE_REPORT.md` §3).

| ID | Feature | User value | Backend ready | Effort (UI-led) | Compliance | Dependencies | Recommendation |
|---|---|---|---|---|---|---|---|
| F-45 | Local search (songs, albums, artists, playlists) | H | No (declared only) | M | Local | Albums, artists, DAO `LIKE` queries | **Recommend V1** (owner decision needed; not one of the six approved features) |
| F-46 | Albums grid and detail | H | Partly (`albums()`; counts 0) | M | Local | I-4 counts | **Recommend V1** |
| F-47 | Artists list and detail | H | Partly (`artists()`; counts 0) | M | Local | I-4 counts | **Recommend V1** |
| F-22 | Sleep timer UI (sheet and countdown) | M | Yes (service, tests) | S | Local | Now Playing overflow | **Recommend V1** (D-S1) |
| F-21 | Audio format info sheet | M | Yes (`audioFormat`) | S | Local (reports what the source provides) | none | **Recommend V1** |
| F-16 | AutoEQ local file import | M | Yes (parser) | S | Local; online database not in scope | F6 EQ UI | **Recommend V1** as part of F6 |
| F-40 | Local playlist export (M3U, CSV) | M | No | S | Local | none | Recommend V1.x |
| F-32 | Now Playing and mini-player gestures | M | Yes (mini swipe) | S | Local; must not clash with system back | Now Playing | Recommend V1 only if it passes D2 and back tests |
| F-77 | Dynamic colour versus Macha palette | H | Yes (Android API) | S | Local | Theme config (I-1) | **Owner decision V-1** (default palette, dynamic as option) |
| F-79 | Black (AMOLED) and light theme options | M | Partly (light scheme exists) | S | Local | Theme persistence | Recommend V1 (Black); light only after review |
| F-82 | First-run permission card and onboarding | M | Partly | S | Local | Permissions | Recommend V1 (small) |
| F-89 | About, licences and attribution screen | M | Partly (NOTICE, LICENSE) | S | Local | Bundled licence assets | Recommend V1 (GPL practice) |
| F-55 | Navidrome (Subsonic API) | H | No | L | Class B (permitted) | Credential store, server client | **Stage B** (D-S2) |
| F-56 | Jellyfin | M | No | L | Class B (permitted) | Credential store | **Stage B** (D-S3) |
| F-102 | On-device recommendations shelf | M | Yes (engine, unit tests) | M | Local (from local history) | F-41 history UI | Later (V1.x) |

## 4. Recommended V1 scope

V1 is a **complete local player with the approved online-free foundations**, not a collection of screens. The scope below is the recommendation. Owner approval is needed for every V1-rec item.

**V1-core (approved):**
- F1 likes (F-37), F2 playlists (F-38), F3 history and play counts (F-41, F-42), F4 shuffle, repeat and speed (F-04, F-05), F5 lyrics with LRCLIB opt-in (F-63, F-65 partly), F6 equaliser and audio settings (F-15, F-16 import).
- Now Playing (F-72) with the queue (F-07), and navigation (F-33).
- Playback foundation (F-01, F-02, F-03, F-08): verify on the Mi A2 before claiming completion.
- Defect fixes: D1, D2, I-7 (playback errors), I-4 (counts), I-5 (deleted files, needs G-F approval), I-1 (theme persistence).

**V1-rec (after owner approval):**
- Local search (F-45), albums (F-46), artists (F-47), sleep timer UI (F-22), format info (F-21), gestures (F-32), appearance options (F-77, F-79), onboarding (F-82), About and licences (F-89).

**Stage B (after V1 release):** Navidrome (F-55), then Jellyfin (F-56), with the fallback rules in `ONLINE_SOURCE_STRATEGY.md` §7.

**Later:** the 45 Later rows, of which the most useful are local playlist export (F-40), on-device recommendations (F-102), statistics (F-43), manual lyrics UI (F-66), and lyric translation and romanisation (F-67).

**Gated:** the 8 gated rows. None of them starts without its gate.

**Not suitable:** the 17 rows listed in §5 below. Do not reopen these without a policy change.

## 5. Not suitable (and why)

| ID | Feature | Reason |
|---|---|---|
| F-29 | Android TV app | No roadmap item; out of V1 scope |
| F-52 | Offline downloads of streamed audio | Not permitted for streamed sources (class E); local files need no download |
| F-58 | Spotify streaming | Cookie-session route (class E) |
| F-59 | Apple Music integration | Unofficial endpoints (class E) unless MusicKit evaluated |
| F-60 | Monochrome, Tidal, Qobuz providers | Unofficial hosts (class E) |
| F-61 | Third-party extension, module and remote-pack system | Remote code or packs excluded (MASTER_ROADMAP §4); security |
| F-62 | User scripting of DSP (EEL2 or JSFX) | Native and script execution excluded (COMPLIANCE §6) |
| F-74 | Motion or canvas artwork from streaming services | Class E |
| F-81 | Material 3 Expressive alpha dependencies to match references | Dependency upgrades to match references are not allowed |
| F-86 | Analytics and crash reporting | COMPLIANCE §8 |
| F-87 | In-app APK updater | Installing APKs outside a store is a policy and security decision |
| F-92 | SponsorBlock | Applies to YouTube streams (class E) |
| F-96 | Discord presence through the user-token route | Undocumented token use |
| F-100 | Shazam-format music recognition (vibrafp) | Undocumented signature route (class E) |
| F-101 | AI features sending listening data to third parties | COMPLIANCE §8 |
| F-103 | Remote listening analysis | Sends listening data off device (V1 spec §4) |
| F-105 | Quality selection on streamed itag routes | Class E |

Note on F-96 and F-100: an *official* route (Discord OAuth or bot; ShazamKit SDK) may be evaluated later. Those evaluations are in the roadmap as research items, not as features.

## 6. Full list by priority


**V1-core** (21)

- F-01 Background playback service and media session
- F-02 Notification and lock-screen controls
- F-03 Audio focus and pause on headphone unplug
- F-04 Shuffle and repeat
- F-05 Playback speed (0.5–2×, persisted)
- F-07 Queue: view, play next, add, remove, reorder
- F-08 Queue restored after restart (paused)
- F-09 Resume playback position after restart
- F-15 Parametric equaliser: bands, presets, bass boost, persisted
- F-30 Tablet, foldable and landscape layouts
- F-33 Predictive or system back handling
- F-34 Seek bar with progress and buffered state
- F-35 Local device library scan (MediaStore)
- F-37 Liked songs
- F-38 Local playlists: create, rename, delete, add, remove, reorder
- F-41 Listening history (per-play rows)
- F-42 Play counts and most/least played
- F-63 Synced (LRC) lyrics with line highlight and auto-scroll
- F-65 Multiple lyrics providers with priority and concurrent fetch
- F-71 Lyrics in landscape and full screen
- F-72 Full-screen Now Playing

**V1-rec** (13)

- F-16 AutoEQ import (headphone correction profiles)
- F-21 Stream or audio-format info (codec, rate, bitrate)
- F-22 Sleep timer
- F-32 Gesture controls on the player (swipe, double-tap)
- F-40 Playlist export (CSV, M3U, MP3)
- F-45 Search: local library (songs, albums, artists, playlists)
- F-46 Albums: grid and detail
- F-47 Artists: list and detail
- F-73 Artwork-derived backdrop and blur
- F-77 Dynamic (wallpaper) colour
- F-79 Dark, black (AMOLED) and light themes
- F-82 First-run onboarding and welcome
- F-89 About, licences and attribution

**Stage B** (2)

- F-55 Self-hosted server: Navidrome (Subsonic API)
- F-56 Self-hosted server: Jellyfin

**Later** (45)

- F-06 Independent pitch control (speed without pitch, or pitch alone)
- F-12 Gapless playback and next-track preloading
- F-13 Silence skipping
- F-14 Loudness normalisation (ReplayGain-like)
- F-17 Spatial, 8D, reverb, stereo widening
- F-18 Native FLAC decoding and lossless path
- F-19 USB DAC output, bit-perfect (native mode)
- F-20 Signal path and live audio analysis meters
- F-23 Haptic feedback
- F-24 Bluetooth device sheet, output switching, auto-pause on disconnect
- F-25 Chromecast or cast receiver
- F-26 Android Auto: media browse, search, voice
- F-27 Home-screen widgets
- F-28 Quick Settings tile (recognition or playback)
- F-36 Local folder or file import (system picker)
- F-39 Smart playlists (Top 50, Bottom 50, Quick Picks, Forgotten Favourites)
- F-43 Listening statistics dashboard
- F-44 Yearly recap (Wrapped) with sharing
- F-48 Genre and mood browse
- F-49 Hide artists or songs (block list)
- F-50 Multi-select and bulk actions
- F-51 Song metadata editor
- F-53 Backup and restore (local file)
- F-64 Word-by-word (karaoke) lyric animation
- F-66 Manual lyrics entry or edit
- F-67 Lyrics translation, romanisation and pronunciation
- F-68 Lyrics share as image or video card
- F-69 Automatic lyrics offset calibration
- F-70 Floating or mini lyrics overlay
- F-75 Rotating or turntable artwork
- F-76 Visualiser on artwork
- F-78 Custom accent colour picker
- F-80 Appearance customisation (corner radius, blur on or off, nav bar, animation)
- F-83 Settings search
- F-84 Localisation (multiple languages)
- F-85 Notification controls and control centre
- F-88 Changelog viewer
- F-91 YouTube Data API metadata with OAuth (own playlists)
- F-94 Last.fm scrobbling and loved tracks
- F-95 ListenBrainz scrobbling
- F-98 Listen Together (shared listening session)
- F-99 Echo Connect (LAN playback handoff and control)
- F-102 Recommendations and suggestions (Quick Picks, Keep Listening, Taste Mix)
- F-104 Podcasts (shows and episodes)
- F-106 Share and social (listening share, Instagram story image)

**Gated** (8)

- F-10 Crossfade between tracks
- F-11 AutoMix / DJ-style transitions (Crossmix, Mix beta)
- F-31 Floating or collapsing bottom navigation
- F-54 Cloud backup (Google Drive)
- F-57 Spotify playlist or library import
- F-90 YouTube Music catalogue, search and playback (InnerTube)
- F-93 JioSaavn catalogue and streaming
- F-97 Account sign-in (Google, Spotify, Discord, Last.fm, multiple accounts)

**Not suitable** (17)

- F-29 Android TV app
- F-52 Offline downloads and cache
- F-58 Spotify streaming (library playback)
- F-59 Apple Music integration (lyrics, canvas, artist video, library import)
- F-60 Lossless or hi-res providers (Monochrome, Tidal, Qobuz)
- F-61 Third-party extension or module system (sources, lyrics, packs)
- F-62 User scripting of DSP (EEL2, JSFX, liveprog)
- F-74 Motion or animated artwork (canvas, video loops)
- F-81 Material 3 Expressive components
- F-86 Crash reporting (in-app or remote)
- F-87 In-app updater (download and install APK)
- F-92 SponsorBlock (skip non-music segments in video)
- F-96 Discord Rich Presence
- F-100 Music recognition (Shazam-style)
- F-101 AI features (AI provider, AI DJ, AI lyrics or chat)
- F-103 Remote listening analysis (cloud recommendations)
- F-105 Source quality settings (Wi-Fi and cellular limits, data estimates)