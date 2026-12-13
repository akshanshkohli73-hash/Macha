# Research evidence index

Every claim in the discovery documents points to one of the sources below. Paths are relative to each repository root.

## Reference snapshots (inspected, not built or run)

| Project | Repository | Commit inspected | Commit date | Licence | Clone method |
|---|---|---|---|---|---|
| Macha / Luna | `akshanshkohli73-hash/Macha`, branch `arena/b20fd95b-macha` | `474b5e7` (working branch head at inspection) | 2026-12 | GPL-3.0-or-later (`LICENSE`, `NOTICE.md`) | local checkout `/home/user/Macha` |
| Vivi Music | `https://github.com/vivizzz007/vivi-music` | `66cae8d` | 2026-12-09 | GPL-3.0 (`LICENSE`) | `git clone --depth 1` |
| Echo Music | `https://github.com/EchoMusicApp/Echo-Music` | `e58b8d6` | 2026-12-13 | GPL-3.0 (`LICENSE`) | `git clone --depth 1` |
| Mochy Music | `https://github.com/realidkroo/Mochy-Music` | `87696b2` | 2026-12-13 | GPL-3.0 (`LICENSE`) | `git clone --depth 1` |

Clones were made in a sandbox scratch area outside the repository and are not committed. To reproduce, clone the URLs above at the listed commits. Repository size: Vivi 1,440 files / 646 Kotlin; Echo 2,211 files / 916 Kotlin; Mochy 3,096 files / 1,488 Kotlin / 226 native (`.cpp`, `.c`, `.h`); Macha 84 Kotlin.

Limits of this research: no reference app was compiled, launched, or run on a device. Every "implemented" statement below means "source present at this commit". No statement here is "verified on device".

## Macha (current code)

| Topic | Evidence |
|---|---|
| Modules | `settings.gradle.kts` (`:app`, `:core:common`, `:core:domain`, `:core:design-system`, `:core:data`, `:core:playback`, `:core:dsp-core`, `:core:audio-dsp`, `:core:lyrics-core`, `:core:lyrics`, `:core:recommendations`) |
| Versions | `gradle/libs.versions.toml`: Kotlin 2.0.21, Media3 1.4.1, Room 2.6.1, Hilt 2.51.1, Compose BOM 2024.12.01, Haze 1.1.1, Coil 3.0.4; `app/build.gradle.kts`: minSdk 24, targetSdk 35 |
| Playback service | `core/playback/src/main/kotlin/com/luna/core/playback/LunaPlaybackService.kt` (ExoPlayer + `MediaSession`, audio focus, becoming-noisy, play count, sleep-timer custom command, queue save) |
| Controller facade | `core/playback/.../PlaybackConnection.kt` (`setShuffle`, `setRepeat`, `setSpeed`, `addToQueue`, `playNext`, `removeFromQueue`, `moveInQueue`, `setSleepTimer`; UI only calls `connect`, `play`, `togglePlayPause`, `previous`, `next`) |
| Renderer / DSP insertion | `core/playback/.../LunaRenderersFactory.kt` (`DefaultAudioSink` with the EQ processor; float output disabled, with rationale in comment) |
| Queue persistence | `core/playback/.../QueuePersistence.kt`; `core/data/.../entity/PlaylistEntities.kt` |
| Sleep timer | `core/playback/.../SleepTimer.kt`, `core/playback/src/test/.../SleepTimerTest.kt` |
| Notification icon | `core/playback/.../GlyphSmallIconProvider.kt` (added in `ee464a5`) |
| EQ / bass boost | `core/dsp-core/.../BiquadFilter.kt`, `ParametricEQ.kt`, `ParametricEQParser.kt`; `core/audio-dsp/.../ParametricEqProcessor.kt`, `DspController.kt`, `EqComposer.kt`. Not referenced from `app/src/main` (UI) |
| Lyrics | `core/lyrics-core/.../parser/LrcParser.kt`, `model/LyricModels.kt`; `core/lyrics/.../LyricsRepository.kt` (cache first), `provider/LrcLibProvider.kt` (`https://lrclib.net`), `provider/LyricsProvider.kt`. Not referenced from UI |
| Recommendations | `core/recommendations/.../RecommendationEngine.kt` (`OnDeviceRecommender`: artist affinity, recency, discovery boost). Not referenced from UI |
| Library scan | `core/data/.../scan/MediaStoreScanner.kt` (reads MediaStore; bitrate and sample rate not stored) |
| Database | `core/data/.../local/MusicDatabase.kt` (Room, version 1, `exportSchema = false`; tables `songs`, `albums`, `artists`, `playlists`, `playlist_songs`, `play_history`, `playback_queue`, `lyrics`, `eq_profiles`); DAOs in `core/data/.../dao/MusicDaos.kt` (liked-song query, play-count update, recent-play query, playlist queries) |
| Source boundary | `core/domain/.../source/MusicSource.kt` (interface only; no implementation found by `grep ": MusicSource"`) |
| Repository | `core/domain/.../repository/LibraryRepository.kt`; `core/data/.../repository/LibraryRepositoryImpl.kt` |
| UI actually wired | `app/src/main/kotlin/com/luna/app/ui/LibraryScreen.kt`, `LibraryViewModel.kt` (`songs`, `scanDevice`, `playFrom`, `togglePlayPause`, `next`, `previous`), `MiniPlayer.kt`, `Permissions.kt`, `LunaApp.kt`, `MainActivity.kt` |
| Glass and artwork | `core/design-system/.../glass/LunaGlassSurface.kt`, `GlassTier.kt`; `core/design-system/.../components/ArtworkPalette.kt` (uses `androidx.palette`), `LunaMiniPlayer.kt`, `MiniPlayerSwipe.kt` |
| Manifest | `app/src/main/AndroidManifest.xml` (permissions: `READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE` ≤ 32, `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`; `allowBackup="false"`; no widget, no car, no deep-link) |
| Tests | 87 `@Test` annotations across unit and instrumented tests (grep). Pure-JVM: `core/dsp-core/src/test`, `core/lyrics-core/src/test`, `core/recommendations/src/test`. Android: `core/playback/src/test/.../SleepTimerTest.kt`, `core/data/src/test` (`ConvertersTest`, `PlaylistAssemblyTest`), `core/design-system/src/test` (`ArtworkTintPolicyTest`, `MiniPlayerSwipeTest`, `ContrastTest`, `GlassTierPolicyTest`), `core/audio-dsp/src/test/.../EqComposerTest.kt`, `core/lyrics/src/test/.../LrcLibProviderTest.kt`. Instrumented: `app/src/androidTest/kotlin/com/luna/app/*` (playback, notification, mini player, navigation, glass screenshots, app identity) |
| CI | `.github/workflows/android.yml` (lint, unit tests, APK, device tests API 29/30/34), `.github/workflows/playback-repeat.yml` (D15 repeat, API 29/30/34) |
| Policy | `docs/COMPLIANCE.md` §5 (music-source hard rules), §6 (no native code in v1), §7 (honest capability claims), §8 (privacy) |
| Self-description | `README.md` "What works today" and "Implemented as tested logic but not yet exposed in the UI" (matches the code above) |

## Vivi Music (`66cae8d`)

| Topic | Evidence |
|---|---|
| Modules | `settings.gradle.kts`: `:app`, `:innertube`, `:kizzy`, `:lastfm`, `:shazamkit`, `:artistvideo`, `:Motionartwork`, `:jiosaavn`, `:spotify`, `:lyricsProvider` |
| Versions | `gradle/libs.versions.toml`: Kotlin 2.3.10, Media3 1.7.1, Room 2.8.4, Hilt 2.60.1, Ktor 3.4.0, Coil 3.3.0, Haze 2.1.0, NewPipeExtractor v0.26.1, innertubex v0.11.6. `app/build.gradle.kts`: `applicationId com.vivi.vivimusic`, minSdk 26, targetSdk 37 |
| Playback service | `app/src/main/kotlin/com/music/vivi/playback/MusicService.kt` (crossfade, ReplayGain, gapless terms present), `PlayerConnection.kt`, `SleepTimer.kt`, `MediaLibrarySessionCallback.kt` (Android Auto browse) |
| Crossfade UI | `app/src/main/kotlin/com/music/vivi/ui/component/CrossfadeCurvePreview.kt` |
| Home-screen widgets | `app/src/main/kotlin/com/music/vivi/widget/MusicWidgetReceiver.kt`, `TurntableWidgetReceiver.kt` |
| InnerTube client | `innertube/src/main/kotlin/com/music/innertube/InnerTube.kt`, `YouTube.kt`, `models/YouTubeClient.kt` (client identities: WEB_REMIX, ANDROID_MUSIC, ANDROID_VR, IOS, TVHTML5, MWEB), `models/body/*` (Browse, Next, Player, Search, playlist edit bodies), 107 Kotlin files in the module |
| Stream extraction | `innertube` build file depends on `NewPipeExtractor v0.26.1` and `innertubex` |
| Login (cookie) | `app/src/main/kotlin/com/music/vivi/ui/screens/LoginScreen.kt`, `viewmodels/AccountSettingsViewModel.kt`, `ui/screens/settings/AccountSettingsScreen.kt`; `innertube/.../InnerTube.kt` (cookie and visitor-data handling; grep for `SAPISID`, `CookieManager`) |
| Anti-bot | `app/src/main/kotlin/com/music/vivi/utils/potoken/PoTokenGenerator.kt` (web-client PoToken), `utils/BotDetectionMitigator.kt` (rotates guest identities after failures) |
| JioSaavn | `jiosaavn/src/main/kotlin/com/music/jiosaavn/SaavnService.kt` (search, stream-URL selection, `getBestStreamUrl`), `crypto/SaavnCrypto.kt` (**DES-ECB decryption of the media URL with a hard-coded key**, `DES_KEY`), `matcher/SaavnMatcher.kt` (candidate scoring), `cache/SaavnCache.kt`, `network/SaavnClient.kt`. Used by `app/src/main/kotlin/com/music/vivi/utils/YTPlayerUtils.kt` (lines ~137–203: "JioSaavn intercept", falls through to YouTube on any failure) |
| Spotify | `spotify/` module; `app/src/main/kotlin/com/music/vivi/ui/screens/settings/SpotifyLoginScreen.kt` (login page in WebView) |
| Last.fm | `lastfm/` module; `app/src/main/kotlin/com/music/vivi/...` references (grep `lastfm`) |
| Discord rich presence | `kizzy/` module |
| Shazam-style recognition | `shazamkit/` module (grep `ShazamKit`) |
| Animated/artist video | `artistvideo/`, `Motionartwork/` modules |
| Lyrics providers | `lyricsProvider/` module |
| Palette and colour | grep `palette`/`ColorExtractor` (44 files in app), `app/src/main/kotlin/com/music/vivi/ui/player/AppleMiniPlayer.kt` (per `docs/SOURCE_MANIFEST.md`) |
| Haze | grep `haze` (6 files, Haze 2.x) |
| Licence | `LICENSE` (GPL-3.0). File headers: `vivimusic Project (C) 2026`, "Licensed under GPL-3.0" |

## Echo Music (`e58b8d6`)

| Topic | Evidence |
|---|---|
| Modules | `settings.gradle.kts`: `:app`, `:innertube`, `:paxsenixlyrics`, `:kugou`, `:betterlyrics`, `:lrclib`, `:simpmusic`, `:youlyplus`, `:shazamkit`, `:artistvideo`, `:canvas`, `:echomusiccanvas`, `:applecanvas`, `:unison`, `:core`, `:lyrics`, `:playback`, `:usbaudio`, `:metadata`, `:dsp-core`, `:audio-dsp`, `:domain` |
| Versions | Kotlin 2.3.10, Media3 1.7.1, Room 2.8.5, Hilt 2.60.1, Ktor 3.6.1, Coil 3.3.0, Haze 1.0.2, NewPipeExtractor v0.26.1, PipePipe extractor; minSdk 26, targetSdk 36 |
| Playback service | `app/src/main/kotlin/com/music/echo/playback/MusicService.kt` (routes to USB sink), `MediaLibrarySessionCallback.kt` |
| USB DAC (bit-perfect path) | `usbaudio/src/main/kotlin/echo/music/usbaudio/`: `UsbDacAudioSink.kt`, `UsbAudioDriver.kt`, `UsbDacManager.kt`, `UsbDeviceDetector.kt`, `BitPerfectPcm.kt`, `VolumeController.kt`, `model/DacCapabilities.kt`, `model/DacFormat.kt`, `model/VolumeMode.kt`; test `usbaudio/src/test/.../BitPerfectPcmTest.kt`; app test `app/src/test/kotlin/echo/music/iad1tya/playback/UsbAudioServiceRoutingTest.kt`; UI reference `app/src/main/kotlin/com/music/echo/ui/player/Player.kt` |
| InnerTube | `innertube/` module, Ktor client, Brotli; NewPipeExtractor dependency |
| Lyrics providers | `paxsenixlyrics/` (2 Kotlin files), `kugou/` (5), `betterlyrics/` (3), `lrclib/` (3), `simpmusic/` (2), `youlyplus/` (2), plus `lyrics/` aggregator |
| Unison (third-party lyrics lookup) | `unison/src/main/kotlin/com/music/echo/unison/Unison.kt`: `API_BASE_URL = "https://unison.boidu.dev/"`; `fetchByVideoId`, `fetchByMetadata`, `getLyrics`, `getAllLyrics` (operator not identified in source) |
| Cloud sources | `app/src/main/kotlin/com/music/echo/cloud/JellyfinRepository.kt`, `JellyfinApiService.kt`, `NavidromeRepository.kt`, `NavidromeApiService.kt`, `CloudModels.kt` |
| AI / remote analysis | `app/src/main/kotlin/com/music/echo/api/FlowNeuroengineApi.kt` (`analyzeEvent` POST), `app/src/main/kotlin/com/music/echo/ai/AiRecommendationHelper.kt`, `ai/weather/WeatherCoverOverlay.kt`. Remote host not verified |
| Canvas / artist background | `canvas/` (`TidalCanvasProvider.kt`, `AppleMusicTokenProvider.kt`, `AppleMusicArtistBackgroundProvider.kt`, `CanvasArtwork.kt`), `applecanvas/`, `echomusiccanvas/`, `artistvideo/` |
| Last.fm / Discord | grep `lastfm` (117 files), grep `discord` (129 files) |
| Liquid glass | grep `liquid` (75 files); `app/src/main/kotlin/com/music/echo/...` |
| Licence | `LICENSE` (GPL-3.0) |

## Mochy Music (`87696b2`)

| Topic | Evidence |
|---|---|
| Modules | `settings.gradle.kts`: `:app`, `:providers:lastfm`, `:providers:shazamkit`, `:modules:api`, `:modules:pack`, `:modules:bridge`, `:modules:applemusic`, `:modules:applemusic-pack`, `:modules:spotify`, `:modules:spotify-pack`, `:modules:navidrome`, `:modules:navidrome-pack`, `:modules:monochrome`, `:modules:jiosaavn`; included build `modules/google-drive-backup` |
| Versions | Kotlin 2.3.10, Media3 1.7.1, Room 2.8.4, Hilt 2.60.1, Ktor 3.6.0, Coil 3.3.0; `applicationId com.mochy.mochymusic`; minSdk 24 |
| Native | `app/src/main/cpp/CMakeLists.txt`, `cpp/fx/` (reverb, plugins), `cpp/stage/`, `cpp/flac/`, `tools/fx/`, `tools/flac/`; 226 native files in repo |
| Audio FX / ReplayGain | `app/src/main/kotlin/com/mochyy/mochymusic/eq/AudioFxService.kt`, `eq/AudioLabStore.kt`, `eq/audio/ReplayGain.kt`, `eq/mixer/LiveprogScript.kt` (JamesDSP and JSFX knob declarations), `eq/mixer/MixerLabels.kt`; UI `ui/screens/audiolab/AudioFxScreen.kt`; settings `ui/screens/settings/SettingsCatalog.kt` |
| Crossmix (track-to-track transitions) | `app/src/main/kotlin/com/mochyy/mochymusic/crossmix/CrossmixAnalysis.kt` (`TrackAnalysis`), `playback/audio/CrossmixClockSink.kt` (wraps `AudioSink`, carries ReplayGain and "even out songs" level per player) |
| Playback service | `app/src/main/kotlin/com/mochyy/mochymusic/playback/MusicService.kt`, `playback/MediaLibrarySessionCallback.kt` |
| Android Auto | `app/src/main/AndroidManifest.xml` (`androidx.car.app.MEDIA_TEMPLATES`, car metadata); `app/src/main/kotlin/com/mochyy/mochymusic/car/` (`MochyCarAppService.kt`, `CarApp.kt`, `CarSession.kt`, `CarImages.kt`, `CarLyrics.kt`, `screens/CarHomeTab.kt`, `CarLibraryTab.kt`, `CarRecentTab.kt`, `CarCollectionsScreen.kt`, `CarNowPlayingScreen.kt`, `CarLyricsScreen.kt`); dependencies `libs.car.app`, `libs.car.app.projected` in `app/build.gradle.kts` |
| Navidrome / Subsonic | `modules/navidrome/src/main/kotlin/com/mochyy/mochymusic/module/navidrome/NavidromeModule.kt` (Subsonic REST API v1.16.1; token = MD5 + salt, legacy hex-password option; `ping.view` verification; server URL and LAN/Tailscale notes) |
| Spotify (unofficial) | `modules/spotify/src/main/kotlin/com/mochyy/mochymusic/module/spotify/SpotifyModule.kt` (`sp_dc` cookie, `open.spotify.com/get_access_token`, Bearer token from web session) |
| Apple Music | `modules/applemusic/` (not inspected line by line) |
| JioSaavn | `modules/jiosaavn/src/main/kotlin/com/mochyy/mochymusic/module/jiosaavn/JioSaavnModule.kt` (module header: "plain aac files up to 320 kbps, no account and no drm") and test `JioSaavnModuleTest.kt` |
| Monochrome | `modules/monochrome/` (not inspected line by line) |
| Pack system | `modules/pack/src/main/kotlin/com/mochyy/mochymusic/pack/` (`MochyPackFormat.kt`, `MochyPackReader.kt`, `MochyPackCodec.kt`, `BundledModuleRules.kt` (blocked extensions include `apk`, `aab`, `aar`), `PackCli.kt` (`--signed`)); `modules/bridge/`, `modules/api/` |
| Google Drive backup | `modules/google-drive-backup/src/main/kotlin/com/mochyy/mochymusic/backup/drive/GoogleDriveBackup.kt` (`https://www.googleapis.com/`, host-supplied access token, `files.list`, upload, delete); test `GoogleDriveBackupTest.kt` |
| Lyrics / metadata | grep `lyrics` (159 files); `providers/lastfm/`, `providers/shazamkit/` |
| Licence | `LICENSE` (GPL-3.0). `docs/COMPLIANCE.md` in Macha records that Mochy is "a lineage fork of VIVI/Metrolist" (secondary claim, not verified here) |

## Official external documentation (fetched through web search, 2026-12)

| Claim | Source |
|---|---|
| YouTube API Services Developer Policies: no downloading, caching or offline storage of YouTube audiovisual content; no separating audio/video components; no background players; no scraping | https://developers.google.com/youtube/terms/developer-policies |
| OAuth 2.0 required for private user data (`channels.list` with `mine=true`) and writes; API keys for public data only | https://developers.google.com/youtube/data/guides/authentication |
| Scopes: `youtube.readonly`, `youtube`, `youtube.force-ssl`, `youtube.upload`; TV/limited-input flow supports only some scopes | same page as above |
| Default quota 10,000 units/day for most methods; `search.list` 100 calls/day; `playlistItems.list` 1 unit; `captions.list` 50 units; quota cannot be bought, requires audit to extend | https://developers.google.com/youtube/data/determine_quota_cost (quota calculator) and the quota summary in https://hyperresearch.ai/guides/youtube-api (secondary) |
| `playlistItems.list` returns `watchHistoryNotAccessible` and `watchLaterNotAccessible` (403) for watch history and Watch Later | https://developers.google.com/youtube/v3/docs/playlistItems/list |
| Liked videos (`LL`) and private playlists require account OAuth; `videos.list` with `myRating=like` needs OAuth | Secondary: https://gogcli.sh/youtube.html (third-party CLI doc describing the same API) |
| Official YouTube Data API does not return audio stream URLs | Secondary: project issue https://github.com/urfavxbf/kanade/issues/12 (repeats the policy point) |
| Testing-mode OAuth apps have refresh tokens that expire after seven days | Secondary: https://github.com/craft-agent/google-tools/issues/93 (reported, not verified against Google's docs) |
| No official YouTube Music API was found in the sources above | Absence of evidence; to be confirmed against Google's current API catalogue before any feature is planned |

## Re-running the core searches

```bash
# from the repo root of each clone
grep -rlE "innertube|InnerTube" --include=*.kt .
grep -rlE "saavn|JioSaavn" --include=*.kt .
grep -rlE "CarAppService|androidx.car.app" --include=*.kt --include=*.xml .
grep -rlE "AppWidgetProvider|GlanceAppWidget" --include=*.kt .
grep -rlE "ReplayGain|LoudnessEnhancer" --include=*.kt .
grep -rlE "UsbDac|usbaudio" --include=*.kt .
```
