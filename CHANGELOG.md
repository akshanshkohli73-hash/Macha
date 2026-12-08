# Changelog

All notable changes to Luna are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Luna uses semantic versioning once it
reaches 1.0.

## [Unreleased]

### Changed
- Product renamed from the working name *Macha* to **Luna**: packages (`com.luna.*`), classes,
  resources, the Room database file (`luna.db`), and the custom media-session commands. The GitHub
  repository, its URL and the branch name are unchanged.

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
