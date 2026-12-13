# Feature inventory (all four codebases)

Scope: every user-facing or platform feature found in Macha, Vivi Music, Echo Music and Mochy Music, plus capabilities discovered in dependencies. Each row has an ID that `FEATURE_COMPARISON.md` and `MASTER_ROADMAP.md` use. Evidence paths are in `RESEARCH_EVIDENCE.md`.

Status vocabulary (used in every document):
- **Implemented and verified**: source present and exercised by a test run that is recorded in this repo's CI. Only Macha can qualify, and only for what its CI covers.
- **Implemented but unverified**: source present, not run or not verified on device.
- **Partially implemented**: some of the feature is in source; part is missing or stubbed.
- **Source exists but not integrated**: code is in the repo but no app path calls it (or the UI never reaches it).
- **Requires adaptation**: code could be reused only after changes.
- **Not found**: no evidence in the inspected commit.
- **Not feasible or not currently supported**: blocked by policy, licence, platform or API terms.
- **Not inspected**: a reference project has a hit, but I did not trace it this pass. This is not a claim that the feature is absent.

"Macha UI" means reachable from `app/src/main/kotlin` or from the Compose screens in `core/design-system`.

## 1. Playback engine

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| P-01 | Media3 `MediaSessionService` with notification and lock-screen controls | **Implemented, Macha UI reaches it.** `core/playback/.../LunaPlaybackService.kt`. Notification icon is a bitmap glyph since `ee464a5` (`GlyphSmallIconProvider.kt`). Device-verified on API 29/30/34 in CI | Implemented (`playback/MusicService.kt`) | Implemented (`playback/MusicService.kt`) | Implemented (`playback/MusicService.kt`) |
| P-02 | Audio focus and becoming-noisy pause | **Implemented but unverified on device.** `handleAudioFocus = true`, `setHandleAudioBecomingNoisy(true)` in `LunaPlaybackService.kt` | Not inspected | Not inspected | Not inspected |
| P-03 | Shuffle and repeat modes | **Engine only.** `PlaybackConnection.setShuffle`, `setRepeat`; no UI call site | Not inspected (grep counts only) | Not inspected | Not inspected |
| P-04 | Playback speed | **Engine only.** `PlaybackConnection.setSpeed`; no UI call site | Not inspected | Not inspected | Not inspected |
| P-05 | Crossfade between tracks | **Not found** (the word appears only in a comment in `LunaMiniPlayer.kt`) | **Implemented in source.** `playback/MusicService.kt`, `playback/PlayerConnection.kt`, `ui/component/CrossfadeCurvePreview.kt` (settings preview) | Source present (51 files matched; not traced) | **Implemented in source, more advanced.** "Crossmix": `crossmix/CrossmixAnalysis.kt`, `playback/audio/CrossmixClockSink.kt` |
| P-06 | Gapless playback | **Not verified.** `LunaRenderersFactory` configures `DefaultAudioSink`; no explicit gapless code | Term appears in 23 files; not traced | Term appears in 24 files; not traced | Term appears in 36 files; not traced |
| P-07 | ReplayGain / loudness normalisation | **Not found** | **Source exists.** `playback/MusicService.kt` references ReplayGain/loudness (1 file) | **Source exists.** `playback/MusicService.kt` (1 file) | **Implemented in source.** `eq/audio/ReplayGain.kt`, "even out songs" level in `CrossmixClockSink.kt`, `ui/screens/settings/SettingsCatalog.kt` |
| P-08 | Sleep timer | **Service and test present, not exposed.** `core/playback/.../SleepTimer.kt`, `LunaPlaybackService.kt` (custom command `luna.SET_SLEEP_TIMER`), `core/playback/src/test/.../SleepTimerTest.kt`. UI does not call `setSleepTimer` | **Implemented in source.** `playback/SleepTimer.kt` | Implemented (69 files matched) | Implemented (95 files matched) |
| P-09 | Queue persistence across launches | **Implemented.** `core/playback/.../QueuePersistence.kt`, Room table `playback_queue`, saved on transitions and every 10 s while playing (`SAVE_INTERVAL_MS`). Local songs only (per README) | Not inspected | Not inspected | Not inspected |
| P-10 | Queue editing (add, play next, remove, move) | **Engine only.** `PlaybackConnection.addToQueue`, `playNext`, `removeFromQueue`, `moveInQueue`; no UI | Not inspected | Not inspected | Not inspected |
| P-11 | Play counting | **Implemented.** `LunaPlaybackService.onMediaItemTransition` → `library.incrementPlayCount`; excludes restores and repeat | Not inspected | Not inspected | Not inspected |
| P-12 | Playback over lock screen and background | **Implemented, device-verified on API 29/30/34** (`PlaybackDeviceTest`, `playbackContinuesWhenAppIsSentToBackground`) | Implemented | Implemented | Implemented |
| P-13 | Parametric EQ and bass boost | **Source present, not exposed.** `core/dsp-core` (biquad filters, parser), `core/audio-dsp` (`ParametricEqProcessor`, `DspController`). Unit-tested (`BiquadFilterTest`, `ParametricEQParserTest`, `EqComposerTest`). Inserted into the renderer by `LunaRenderersFactory`. No UI | **Source exists.** Equalizer present (89 files) | **Source exists.** `dsp-core/`, `audio-dsp/` modules | **Implemented in source.** Equalizer (169 files), JamesDSP-style EEL and JSFX scripts (`eq/mixer/LiveprogScript.kt`), native FX (`cpp/fx/`) |
| P-14 | Native DSP plugin scripts (EEL2 / JSFX) | **Not found; forbidden in v1** by `docs/COMPLIANCE.md` §6 | Source exists (JamesDSP grep, 16 files) | Source exists (JamesDSP grep, 23 files) | **Implemented in source.** `eq/mixer/LiveprogScript.kt`, `cpp/fx/plugins/` |
| P-15 | Native FLAC decoder | **Not found; forbidden in v1** (§6) | Not inspected | Not inspected | **Implemented in source.** `cpp/flac/`, `tools/flac/` |
| P-16 | Bit-perfect USB DAC output | **Not found** | Not inspected | **Implemented in source.** `usbaudio/src/main/kotlin/echo/music/usbaudio/` (`UsbDacAudioSink.kt`, `UsbAudioDriver.kt`, `UsbDacManager.kt`, `BitPerfectPcm.kt`, `VolumeController.kt`), routing wired in `playback/MusicService.kt`, test `UsbAudioServiceRoutingTest.kt` | Not inspected |
| P-17 | Casting to external devices | **Not found** | Source exists (64 files matched "Cast"; not traced) | Source exists (153 files; not traced) | Source exists (132 files; not traced) |
| P-18 | Audio visualiser | **Not found** | Source exists (7 files matched `Visualizer`) | Source exists (7 files) | Source exists (24 files) |
| P-19 | Audio session integration for other effects | **Not found** (no `audioSessionId` export) | Not inspected | Not inspected | Not inspected |

## 2. Android platform surfaces

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| A-01 | Android Auto media browse (MediaLibrarySession tree) | **Not found.** Manifest has no car metadata; `MediaSession` uses the default callback | **Implemented in source.** `playback/MediaLibrarySessionCallback.kt` (manifest car metadata matched) | **Implemented in source.** `playback/MediaLibrarySessionCallback.kt` | **Implemented in source.** `playback/MediaLibrarySessionCallback.kt` |
| A-02 | Android Auto custom UI via CarAppService (templates) | **Not found** | Not found (0 `androidx.car.app` files) | Not found (0 files) | **Implemented in source.** `app/src/main/kotlin/com/mochyy/mochymusic/car/` (`MochyCarAppService.kt`, `CarApp.kt`, screens for Home, Library, Recent, Collections, Now Playing, Lyrics); manifest `androidx.car.app.MEDIA_TEMPLATES`; `libs.car.app` and `libs.car.app.projected` in `app/build.gradle.kts` |
| A-03 | Home-screen widgets | **Not found** (no `AppWidgetProvider`) | **Implemented in source.** `widget/MusicWidgetReceiver.kt`, `widget/TurntableWidgetReceiver.kt` | **Implemented in source.** `widget/MusicWidgetReceiver.kt` (29 files matched `AppWidgetProvider`/Glance in total) | Source exists (15 files; not traced) |
| A-04 | Notification media controls | **Implemented, device-verified** (see P-01) | Implemented | Implemented | Implemented |
| A-05 | Headphone and media-button handling | **Implemented in platform default** (Media3 `MediaSession`) | Not inspected | Not inspected | Not inspected |
| A-06 | Foreground-service type `mediaPlayback` | **Implemented.** Manifest `android:foregroundServiceType="mediaPlayback"` | Not inspected | Not inspected | Not inspected |
| A-07 | Runtime permission flow for media and notifications | **Implemented, device-verified.** `app/src/main/kotlin/com/luna/app/ui/Permissions.kt`, `NotificationPermissionTest` (API 33+ only) | Not inspected | Not inspected | Not inspected |
| A-08 | Splash screen | **Implemented.** `core-splashscreen` 1.0.1 (`MainActivity.kt`, `themes.xml`) | Not inspected | Not inspected | Not inspected |
| A-09 | App shortcuts, deep links, share targets | **Not found** | Not inspected | Not inspected | Not inspected |
| A-10 | Discord Rich Presence | **Not found** | **Source exists.** `kizzy/` module | **Source exists.** 129 files matched (not traced) | Source exists (172 files matched; not traced) |

## 3. Library and data

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| L-01 | Local library scan from MediaStore | **Implemented, device-verified** (`MediaStoreScanner.kt`, `LibraryViewModel.scanDevice`, `DeviceTestSupport`). No file-system scan, no WorkManager job | Not inspected | Not inspected | Not inspected |
| L-02 | Songs, albums, artists lists | **Songs list in UI.** Album and artist tables and DAOs exist; no album or artist screen | Not inspected | Not inspected | Not inspected |
| L-03 | Liked songs | **Source present, not exposed.** `songs.liked` column, `SongDao` query for liked songs, `setLiked`. No UI | Not inspected | Not inspected | Not inspected |
| L-04 | Playlists (local) | **Source present, not exposed.** Tables `playlists`, `playlist_songs`; `PlaylistDao`; `PlaylistAssemblyTest`. No UI | Not inspected | Not inspected | Not inspected |
| L-05 | Smart playlists | **Not found (field only).** `isSmart` flag exists in `PlaylistEntities.kt` and `MediaModels.kt`, defaulting to false; no rule engine | Not inspected | Not inspected | Not inspected |
| L-06 | Recently played / history | **Source present, not exposed.** `play_history` table, `PlayHistoryDao` query for recent. No UI | **Implemented in source.** `ui/screens/HistoryScreen.kt`, `viewmodels/HistoryViewModel.kt` | Not inspected | Not inspected |
| L-07 | Most played / listening statistics | **Partial.** `play_count` and `last_played_ms` written; no "most played" query or screen | Not inspected | Not inspected | Not inspected |
| L-08 | On-device recommendations | **Source present, not exposed.** `core/recommendations/.../RecommendationEngine.kt` (`OnDeviceRecommender`), unit-tested (`OnDeviceRecommenderTest.kt`). No UI | Not inspected | **Source exists.** `ai/AiRecommendationHelper.kt` (not traced) | Not inspected |
| L-09 | Remote AI / neuro-engine analysis | **Not found** | Not inspected | **Source exists.** `api/FlowNeuroengineApi.kt` (`analyzeEvent` POST); remote host not verified | Not inspected |
| L-10 | Search over local library | **Not found** (`MusicSource.search` is an interface only) | Not inspected | Not inspected | Not inspected |
| L-11 | Duplicate detection | **Not found** | Not inspected | Not inspected | Not inspected |
| L-12 | Metadata editing | **Not found** | Not inspected | Not inspected | Not inspected |
| L-13 | Genres, folders | **Not found** (no genre or folder queries) | Not inspected | Not inspected | Not inspected |
| L-14 | Backup and restore of settings or library | **Not found.** `allowBackup="false"` in manifest | **Source exists** (71 files matched backup/export; not traced) | **Source exists** (117 files; not traced) | **Implemented in source.** Google Drive backup (`modules/google-drive-backup/.../GoogleDriveBackup.kt`), transfer archive (`importer/transfer/TransferArchive.kt`) |
| L-15 | Playlist import or export (M3U and others) | **Not found** (grep `m3u`: no hits) | Not inspected (grep `m3u|pack` matches are mostly unrelated) | Not inspected | Not inspected |
| L-16 | Database | **Room 2.6.1**, version 1, `exportSchema = false`, `TypeConverters` | Room 2.8.4 (89 files) | Room 2.8.5 (98 files) | Room 2.8.4 (315 files) |

## 4. Lyrics

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| T-01 | Synchronised lyrics (LRC) parsing | **Implemented as tested logic.** `core/lyrics-core/.../LrcParser.kt`, `LrcParserTest.kt`. No UI | Implemented (lyrics providers) | Implemented | Implemented |
| T-02 | Word-level timed lyrics | **Implemented as tested logic.** `LrcParser` (word-timed); no UI | Not inspected | Not inspected | Not inspected |
| T-03 | Plain lyrics | **Implemented as data path.** `LyricsRepository` stores `syncedLrc` or `plainText` | Not inspected | Not inspected | Not inspected |
| T-04 | Lyrics cache (offline after first fetch) | **Implemented.** `LyricsRepository` checks `LyricsDao` first | Not inspected | Not inspected | Not inspected |
| T-05 | LRCLIB provider | **Implemented, opt-in, unit-tested.** `core/lyrics/.../provider/LrcLibProvider.kt` (`https://lrclib.net`), `LrcLibProviderTest.kt` | Not inspected | **Source exists.** `lrclib/` module (3 files) | Not inspected |
| T-06 | Multiple lyric providers | **Partial.** One remote provider (LRCLIB) behind a `Set<LyricsProvider>` | **Source exists.** `lyricsProvider/` module | **Source exists.** `paxsenixlyrics/`, `kugou/`, `betterlyrics/`, `lrclib/`, `simpmusic/`, `youlyplus/`, `unison/` (Unison calls `https://unison.boidu.dev/`, operator not identified) | Source exists (`lyrics` grep, 159 files; not traced) |
| T-07 | Manual lyric entry and correction | **Source present, not exposed.** `LyricsRepository.saveManualLyrics` (provider `"user"`). No UI | Not inspected | Not inspected | Not inspected |
| T-08 | Lyrics translation | **Not found** | Not inspected | Not inspected | Not inspected |
| T-09 | Lyrics view screen | **Not found** (planned) | Not inspected | Not inspected | Not inspected |
| T-10 | Lyrics on car screen | **Not found** | Not inspected | Not inspected | **Implemented in source.** `car/CarLyrics.kt`, `car/screens/CarLyricsScreen.kt` |

## 5. Online music

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| O-01 | InnerTube client (YouTube Music internal API) | **Not found.** No network client for music catalogues | **Implemented in source.** `innertube/` module (107 Kotlin files: browse, next, player, search, playlist edit bodies, client identities WEB_REMIX, ANDROID_MUSIC, ANDROID_VR, IOS, TVHTML5, MWEB) | **Implemented in source.** `innertube/` module (261 files matched), Ktor client | **Not found as a module.** No `innertube` project in `settings.gradle.kts`; 29 grep hits are references |
| O-02 | Stream URL extraction for YouTube content | **Not found** | **Implemented in source** via NewPipeExtractor v0.26.1 and `innertubex` v0.11.6 (`YTPlayerUtils.kt`) | **Implemented in source** via NewPipeExtractor v0.26.1 and PipePipe extractor (`innertube/`) | Not found |
| O-03 | YouTube account sign-in (cookie WebView) | **Not found** | **Implemented in source.** `ui/screens/LoginScreen.kt`, `viewmodels/AccountSettingsViewModel.kt`, `ui/screens/settings/AccountSettingsScreen.kt`, cookie and visitor-data handling in `innertube/InnerTube.kt` | Source exists (grep `CookieManager`/login terms; not traced) | Not found for YouTube |
| O-04 | Anti-bot mitigation: PoToken generation and guest-identity rotation | **Not found** | **Implemented in source.** `utils/potoken/PoTokenGenerator.kt`, `utils/BotDetectionMitigator.kt` | Not inspected | Not found |
| O-05 | JioSaavn catalogue search and stream resolution | **Not found** (`MusicSource` boundary only) | **Implemented in source and integrated as a fallback.** `jiosaavn/` module (`SaavnService`, `SaavnMatcher`, `SaavnCache`, `SaavnClient`); called from `utils/YTPlayerUtils.kt` (Saavn first when enabled, falls through to YouTube on any failure). **Stream URLs are decrypted with a hard-coded DES-ECB key** (`crypto/SaavnCrypto.kt`) | Source exists: 5 files matched; not traced | **Implemented in source.** `modules/jiosaavn/`; module note: "plain aac files up to 320 kbps, no account and no drm" (the project's own claim, not verified here) |
| O-06 | Spotify | **Not found** | **Source exists.** `spotify/` module; WebView login in `ui/screens/settings/SpotifyLoginScreen.kt` | Source exists (127 files matched; not traced) | **Source exists, unofficial path.** `modules/spotify/.../SpotifyModule.kt` uses an `sp_dc` session cookie and `open.spotify.com/get_access_token` |
| O-07 | Apple Music | **Not found** | Not inspected | **Source exists.** `canvas/AppleMusicTokenProvider.kt`, `AppleMusicArtistBackgroundProvider.kt`, `applecanvas/` | **Source exists.** `modules/applemusic/`, `modules/applemusic-pack/` (not traced line by line) |
| O-08 | Navidrome / OpenSubsonic self-hosted server | **Not found** | Not inspected | **Source exists.** `app/.../cloud/NavidromeRepository.kt`, `NavidromeApiService.kt` | **Implemented in source.** `modules/navidrome/.../NavidromeModule.kt`: Subsonic REST v1.16.1, token (MD5 + salt) or legacy auth, `ping.view` verification, lossless streaming, playlists and starred items |
| O-09 | Jellyfin self-hosted server | **Not found** | Not inspected | **Implemented in source.** `app/.../cloud/JellyfinRepository.kt`, `JellyfinApiService.kt` | Not inspected |
| O-10 | Monochrome (Tidal-family) source | **Not found** | Not inspected | Not inspected | **Source exists.** `modules/monochrome/` (not traced) |
| O-11 | Last.fm scrobbling | **Not found** | **Source exists.** `lastfm/` module | **Source exists** (117 files matched; not traced) | **Source exists.** `providers/lastfm/` |
| O-12 | Shazam-style track recognition | **Not found** | **Source exists.** `shazamkit/` module | **Source exists.** `shazamkit/` module | **Source exists.** `providers/shazamkit/` |
| O-13 | Animated or canvas artwork and artist background video | **Not found** | **Source exists.** `artistvideo/`, `Motionartwork/` modules | **Source exists.** `canvas/` (TIDAL canvas, Apple background providers), `echomusiccanvas/`, `applecanvas/`, `artistvideo/` | Source exists (`Motionartwork`-type naming not verified) |
| O-14 | Source fallback order (preferred, then backup) | **Not found** (no sources exist yet) | **Implemented in source for one pair** (JioSaavn then YouTube). See O-05 | Not inspected | Not inspected |
| O-15 | Online search | **Not found** | Source exists (InnerTube search) | Source exists | Source exists |
| O-16 | Online album and artist pages | **Not found** | Source exists (`pages/AlbumPage.kt`, `ArtistItemsPage.kt` in `innertube/`) | Source exists | Not inspected |
| O-17 | Online playlist read | **Not found** | Source exists (`PlaylistPanelRenderer`, `BrowseBody` in `innertube/`) | Source exists | Not inspected |
| O-18 | Online playlist write (create, edit, delete) | **Not found** | Source exists (`CreatePlaylistBody.kt`, `EditPlaylistBody.kt`, `PlaylistDeleteBody.kt`, `AddItemYouTubePlaylistResponse.kt`) | Not inspected | Not inspected |
| O-19 | Google Drive backup via official Google API | **Not found** | Not inspected | Not inspected | **Implemented in source.** `modules/google-drive-backup/` (host-supplied OAuth token, `googleapis.com`) |
| O-20 | Official YouTube Data API v3 (search, playlists, liked videos with OAuth) | **Not found** | Not found (no `youtube/v3` or `googleapis` YouTube call in the repo) | Not found | Not found |

## 6. Lyrics and metadata artwork

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| M-01 | Dynamic colour extraction from artwork | **Implemented, unit-tested, independent.** `core/design-system/.../components/ArtworkPalette.kt` (`androidx.palette` 1.0.0; 16 colours; LRU cache; 150 ms debounce; 450 ms colour animation; reset on URI change). Tint policy tests (`ArtworkTintPolicyTest`) | **Implemented in source.** `MiniPlayerColorExtractor` (per `docs/SOURCE_MANIFEST.md`) | Source exists (`Palette`/`ColorExtractor`, 104 files) | Source exists (95 files) |
| M-02 | Artwork loading | **Implemented.** Coil 3.0.4 (`coil-compose`) | Coil 3.3.0 | Coil 3.3.0 | Coil 3.3.0 + `coil-svg` |
| M-03 | Metadata from online catalogues | **Not found** | Source exists (InnerTube metadata) | Source exists (`metadata/` module) | Not inspected |
| M-04 | Artist and album info | **Not found** | Source exists | Source exists | Not inspected |

## 7. User interface

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| U-01 | Liquid-glass surfaces | **Implemented in source. A screenshot test exists; a passing CI run for it is not confirmed.** `core/design-system/.../glass/LunaGlassSurface.kt`, `GlassTier.kt`, `Contrast.kt`; Haze 1.1.1 (`GlassSurfaceScreenshotTest`) | Haze 2.1.0 (`hazeBlur`, 6 files) | "Liquid" term in 75 files; Haze 1.0.2 (1 file) | Haze (2 files); "liquid" in 26 files |
| U-02 | Floating bottom navigation | **Not found** (planned as FloatingNav, out of scope) | **Implemented in source.** `ui/component/FloatingNav.kt` (per `docs/SOURCE_MANIFEST.md`, "not adapted yet") | **Implemented in source.** `ui/component/FloatingNavBar.kt`, `ui/component/FloatingNavigationToolbar.kt` | Not inspected |
| U-03 | Mini player with swipe-to-skip | **Implemented; device tests exist but the C.1 gate is not passed.** (`MiniPlayerGestureFramesTest`, `MiniPlayerDeviceTest`). Gesture: 25 % width threshold, 600 dp/s fling. Known open issues D2, D5, D6, D9, D10 in `docs/C1_REMEDIATION_REPORT.md` | Implemented (`ui/player/AppleMiniPlayer.kt`) | Not inspected | Not inspected |
| U-04 | Full-screen Now Playing | **Not found** (planned; out of scope) | Source exists (`ui/player/`) | Source exists (`ui/player/Player.kt`) | Source exists (`ui/player/`, `ui/player/info/analysis/`) |
| U-05 | Light and dark theme | **Implemented.** `core/design-system/.../theme/Theme.kt`, `Color.kt`, `Tokens.kt` | Not inspected | Not inspected | Not inspected |
| U-06 | Dynamic themes from wallpaper or artwork (Material You / MaterialKolor) | **Dependency only.** `materialKolor` 4.1.1 in catalogue; no use found in source | Not inspected | Not inspected | Not inspected |
| U-07 | Custom accent colour | **Not found** | Not inspected | Not inspected | Not inspected |
| U-08 | Gesture customisation | **Not found** | Not inspected | Not inspected | Not inspected |
| U-09 | Reduce motion and reduce transparency handling | **Implemented.** `GlassTierPolicy` (`reduceTransparency`); reduce-motion in `LunaMiniPlayer` | Not inspected | Not inspected | Not inspected |
| U-10 | Tablet and landscape layouts | **Partial.** Mini player width limit (560 dp); `NavigationInsetDeviceTest` | Partial (500 dp landscape limit) | Not inspected | Not inspected |
| U-11 | Accessibility (TalkBack custom actions) | **Partial.** Mini player custom actions and test tag; no full audit | Not inspected | Not inspected | Not inspected |
| U-12 | Animated artwork / visualiser UI | **Not found** | See O-13 | See O-13 | See P-18 |
| U-13 | Settings screens | **Not found** | Source exists (`ui/screens/settings/`) | Source exists | Source exists (`ui/screens/settings/SettingsCatalog.kt`) |
| U-14 | Audio lab screen | **Not found** | Not inspected | Not inspected | **Implemented in source.** `ui/screens/audiolab/AudioFxScreen.kt` |

## 8. Privacy, supply chain and build

| ID | Feature | Macha | Vivi | Echo | Mochy |
|---|---|---|---|---|---|
| S-01 | No analytics or crash SDKs | **Implemented as policy and by dependency list** (`docs/COMPLIANCE.md` §8; no analytics artefact in `libs.versions.toml`) | Not inspected | Not inspected | Not inspected |
| S-02 | Secret storage for credentials | **Not found** (no credential store) | Not inspected | Not inspected | **Implemented in source.** `modules/security/SecretGuard.kt`, "SecretVault" (per Navidrome module comment) |
| S-03 | Remote pluggable modules (signed packs) | **Not found** | Not found | Not found | **Implemented in source.** `modules/pack/` (`MochyPackReader`, signed `--signed`, blocked extensions), `modules/bridge/` |
| S-04 | Instrumented device tests in CI | **Implemented.** `android.yml` (API 29, 30, 34), `playback-repeat.yml` (D15) | Not inspected | Not inspected | Not inspected |
| S-05 | Native code | **None in v1** (`COMPLIANCE.md` §6) | `native` 19 files | 27 files | 226 files |
