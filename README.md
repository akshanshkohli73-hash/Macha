# Luna

**Every sound, one soul.**

Luna is an independently designed, offline-first Android music player. It is a clean-room
implementation informed by three GPL-3.0 open-source projects (Vivi Music, Echo Music, Mochy Music);
it does not copy their code or interfaces. See [`NOTICE.md`](./NOTICE.md) for attribution.

> **Naming.** The product is **Luna**. The GitHub repository, its URL and the working branch still use
> the earlier codename *Macha*; those identifiers are fixed for this repository and are not product names.
>
> **Status: early development (v0.1.0, pre-alpha).** The app shell runs the pieces listed under
> *What works today*. Most of the planned product is **not built yet**. Nothing here has been run on
> a device. See [`docs/VERIFICATION.md`](./docs/VERIFICATION.md) for exactly what has and has not
> been verified.

## What works today

- Scans audio files already on the device (MediaStore) into a local library: songs, albums, artists.
- Library list: tap a song to play it as a queue, with runtime permission handling.
- Mini player: play/pause and next, wired to the playback service.
- Background playback through a Media3 `MediaSessionService`, so notification and lock-screen controls
  come from the platform. Audio focus and "becoming noisy" (unplug) are handled by ExoPlayer.
- Queue, play count and last queue position are saved locally and restored on the next launch
  (local songs only).

Implemented as tested logic but **not yet exposed in the UI**: parametric EQ and bass boost
(`core:dsp-core`, `core:audio-dsp`), sleep timer service command, LRC/word-level lyric parsing and an
opt-in LRCLIB lyrics provider (`core:lyrics-core`, `core:lyrics`), on-device recommendations
(`core:recommendations`).

Planned, not yet built: full-screen player, search, home/discovery, lyrics view, audio lab screens,
playlists, downloads, theming settings. The roadmap is in
[`docs/IMPLEMENTATION_ROADMAP.md`](./docs/IMPLEMENTATION_ROADMAP.md).

## Architecture

| Module | Kind | Purpose |
|---|---|---|
| `:app` | Android app | Activity, Compose shell, library screen, mini player |
| `:core:common` | JVM | `LunaResult`, `LunaError`, dispatchers |
| `:core:domain` | JVM | Models (`Song`, `Album`, `Playlist`, `NowPlaying`), `MusicSource`, `LibraryRepository` |
| `:core:design-system` | Android | "Luna Fluid" theme tokens and shared components |
| `:core:data` | Android | Room database, DAOs, MediaStore scanner, Hilt bindings |
| `:core:playback` | Android | Media3 service, controller facade, queue persistence, sleep timer |
| `:core:dsp-core` | JVM | RBJ biquad filters, parametric EQ model, AutoEQ-style parser |
| `:core:audio-dsp` | Android | Media3 `AudioProcessor` applying the EQ; `DspController` |
| `:core:lyrics-core` | JVM | LRC and word-timed LRC parser, line/word lookup |
| `:core:lyrics` | Android | Lyrics repository (cache first), LRCLIB provider |
| `:core:recommendations` | JVM | On-device scoring of tracks from listening history |

Pure JVM modules have no Android dependency and are unit-tested without an emulator. Details:
[`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md), [`docs/TECH_STACK.md`](./docs/TECH_STACK.md).

## Build

Requirements:

- JDK 17
- Android SDK with platform 34 (`compileSdk = 34`) and build-tools
- Gradle 8.9 (the wrapper points to 8.9; the wrapper JAR is not committed yet, so use a local
  Gradle 8.9 install or `gradle wrapper --gradle-version 8.9` once)

```bash
gradle :core:common:test :core:domain:test :core:dsp-core:test \
       :core:lyrics-core:test :core:recommendations:test   # pure JVM unit tests
gradle :core:audio-dsp:testDebugUnitTest :core:playback:testDebugUnitTest \
       :core:lyrics:testDebugUnitTest :core:data:testDebugUnitTest   # Android-module unit tests
gradle :app:assembleDebug                                      # debug APK
```

Without an Android SDK you can still run the pure-JVM logic tests with
[`tools/jvm-verify/verify.sh`](./tools/jvm-verify/README.md).

CI (`.github/workflows/android.yml`) runs lint, unit tests, assembles the debug APK, and runs
instrumented tests on API 30 and 34 emulators. CI has **not been run on this branch yet**.

## Configuration and secrets

No API keys are bundled or required. The optional lyrics provider reads its base URL and
User-Agent from `core/lyrics/build.gradle.kts`. Remote lyrics are off unless the user enables them.

## Inspired by and acknowledgements

Luna was shaped by three open-source GPL-3.0 music players. It is not affiliated with or endorsed by any of them.

- **VIVI Music** (`vivizzz007/vivi-music`, GPL-3.0). Luna adapts one component: the mini-player layout
  (`core/design-system/.../components/LunaMiniPlayer.kt`), with the original header kept in the file. Its
  skip-or-not decision for a swipe is an idea that Luna re-implements (`MiniPlayerSwipe.kt`).
- **Echo Music** (`EchoMusicApp/Echo-Music`, GPL-3.0). Studied for architecture and for the on-device
  recommendation idea. No Echo code is in Luna.
- **Mochy Music** (`realidkroo/Mochy-Music`, GPL-3.0). Studied for the idea of pluggable music sources.
  Luna re-implements it cleanly (`core/domain/.../source/MusicSource.kt`). No Mochy code is in Luna.

The Haze blur library (Apache-2.0) is a runtime dependency. Every adapted file, its original path and
commit, and what Luna changed are listed in [`docs/SOURCE_MANIFEST.md`](./docs/SOURCE_MANIFEST.md).
Full attribution and dependency licences are in [`NOTICE.md`](./NOTICE.md). The ideas taken from each
project are credited in [`docs/FEATURE_MATRIX.md`](./docs/FEATURE_MATRIX.md).

## Legal

- Luna is licensed under **GPL-3.0-or-later** (see [`LICENSE`](./LICENSE)).
- Luna does not bypass authentication, DRM or subscription restrictions, and it does not
  redistribute copyrighted music. It plays files the user already has on the device.
- Audio quality is reported from the format ExoPlayer actually decodes. Luna does not label
  audio as lossless or hi-res unless the source reports it.
- Third-party components and attribution: [`NOTICE.md`](./NOTICE.md). Compliance notes:
  [`docs/COMPLIANCE.md`](./docs/COMPLIANCE.md).

## Contributing

See [`CONTRIBUTING.md`](./CONTRIBUTING.md). Changes are listed in [`CHANGELOG.md`](./CHANGELOG.md).
