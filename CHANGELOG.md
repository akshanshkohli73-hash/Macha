# Changelog

All notable changes to Luna are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Luna uses semantic versioning once it
reaches 1.0.

## [Unreleased]

### Added
- EQ state (bands, preamp, bass boost, bypass) is saved in DataStore and restored when playback starts (`EqStateCodec`, `DspSettingsStore`).
- Milestone C: glass foundation (`GlassTier`, `LunaGlassSurface`, contrast checks) and the adapted
  mini player (`LunaMiniPlayer`, `MiniPlayerSwipe`), adapted from Vivi `AppleMiniPlayer`
  (GPL-3.0; see `docs/SOURCE_MANIFEST.md`). Haze 1.1.1 is used for blur on API 31+; API 24–30
  uses a tonal fallback.
- CI device matrix now includes API 29.

### Fixed
- Playlist flow no longer re-emits stale results when membership changes.
- Playback speed no longer changes pitch. `PlaybackParameters(speed)` had set pitch to the same value; pitch is now 1.0.
- Play history rows record the listened duration (were always 0) and a completed flag. One row per play, written when the play ends.
- Adding a song that is already in a playlist no longer moves it to the end.
- Room schema export is on; the v1 schema is committed as the migration baseline (`docs/DATABASE_MIGRATIONS.md`).
- Mini player on API 31+: the Haze blur path crashed without an opaque `backgroundColor`.

### Changed
- Product renamed from the working name *Macha* to **Luna**: packages (`com.luna.*`), classes,
  resources, the Room database file (`luna.db`), and the custom media-session commands. The GitHub
  repository, its URL and the branch name are unchanged.

### Verified
- Gradle build on GitHub Actions (JDK 17, SDK 35): debug APK assembled, unit tests executed, lint
  clean for all modules. See `docs/VERIFICATION.md` for the run and its limits.
- Instrumented tests on the API 30 emulator: 8 passed, 1 skipped by design (API 33+ only). On the
  API 34 emulator: 9 of 9 passed, including the fresh-install notification-permission test. Coverage
  includes local playback, decoded-format and position checks, the media notification and its
  Pause/Play actions, and background playback. Audibility on a physical device is **not** verified yet.
  Run `48147378672`; the emulator flake history is in `docs/VERIFICATION.md`.

### Fixed
- Gradle: `kotlin.jvm` declared at the root; Kotlin compiler runs in-process on CI runners.
- Media3: unsupported custom commands return `SessionError.ERROR_NOT_SUPPORTED`.
- Lint: `:app` exposes `media3-session` to the app classpath; Media3 `UnstableApi` opt-in declared.
- CI: device-test failures are no longer masked; `core:data` has no instrumented tests and is excluded.
- Notifications: the app now requests `POST_NOTIFICATIONS` on API 33+ (without it the media notification
  and lock-screen controls are hidden).
- Playback: a play is counted only when playback is actually requested (`playWhenReady`), not when the
  queue is restored.
- Audio: the float-output path no longer bypasses the parametric EQ; EQ output is little-endian.
- CI: results are reported without GitHub's 10-notice cap losing entries; skipped tests are shown as
  skipped; a rolling debug APK pre-release is published for each branch push.

### Added
- Repository foundation: GPL-3.0 licence, README, NOTICE, CONTRIBUTING, this changelog, `.gitignore`.
- Product and technical documentation in `docs/` (competitive analysis, feature matrix, technical
  research, architecture, tech stack, roadmap, design system, compliance, verification).
- Gradle version catalog, root build, module graph (11 modules), and CI workflow.
- `:core:common`, `:core:domain`, `:core:dsp-core`, `:core:lyrics-core`, `:core:recommendations`:
  pure JVM modules with unit tests.
- `:core:design-system`: "Luna Fluid" theme (Material 3 dynamic colour on Android 12+, violet
  fallback), spacing, radii, type ramp, motion constants, shared components.
- `:core:data`: Room schema (songs, albums, artists, playlists, play history, queue, lyrics, EQ
  profiles), DAOs, `LibraryRepositoryImpl`, MediaStore scanner.
- `:core:playback`: Media3 `MediaSessionService` with ExoPlayer, audio focus, queue persistence,
  play-count recording, sleep-timer service command, UI-side `PlaybackConnection`.
- `:core:audio-dsp`: Media3 `AudioProcessor` that applies the parametric EQ, bass boost composition.
- `:core:lyrics`: lyrics repository (cache first), opt-in LRCLIB provider.
- `:app`: application shell, library screen with permission handling and scan, mini player.
- `tools/jvm-verify`: Gradle-free runner for the pure-JVM modules.

### Fixed (found while compiling pure-Kotlin modules)
- `:core:recommendations`: missing `kotlin.math.pow` import.
- `:core:dsp-core`: RBJ shelf coefficient used the wrong slope; biquad output was clamped inside the
  filter recurrence, which prevented boosts above 0 dB from being represented.
- `:core:dsp-core`: parser dropped `LHS`/`HHS` shelf bands.

### Known limitations
- Not yet built with Gradle, Android SDK or run on a device. See `docs/VERIFICATION.md`.
- No user interface yet for the equaliser, lyrics, sleep timer or recommendations.
- Library scan does not yet remove songs whose files were deleted.
- Remote lyrics provider terms not yet confirmed for release.
