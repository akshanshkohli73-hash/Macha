# Implementation Roadmap — Macha

Ten milestones, each independently buildable and testable. The `main` branch stays green.

> ⚠️ **Environment note.** This repository was authored in a sandbox **without** the Android SDK /
> JDK, so the project cannot be *compiled or executed here*. All source is written to be correct
> against the pinned stack (see [`TECH_STACK.md`](./TECH_STACK.md)); build/run must be performed in
> Android Studio or CI (which has the SDK). CI (`android.yml`) builds and unit-tests the pure
> modules. Claims of "tests passed" are only made after a real build+test run — see each milestone's
> *Tests performed* section, which records what was and was not verifiable in-sandbox.

---

## M1 — Repository research & comparative analysis ✅
- Comparative analysis, feature matrix, technical research (this `docs/` set).
- **Tests performed:** N/A (documentation). Repos cloned & source-inspected.

## M2 — Product identity & architecture ✅
- `ARCHITECTURE.md`, `TECH_STACK.md`, `DESIGN_SYSTEM.md`, `COMPLIANCE.md`, decisions log.
- **Tests performed:** N/A.

## M3 — Project initialization & design system
- Gradle wrapper, root + module `build.gradle.kts`, version catalog, `.gitignore`, CI skeleton.
- `:core:design-system` theme tokens (color, type, spacing, shape, motion) + sample surfaces.
- **Tests performed:** `./gradlew :core:design-system:lint` (when SDK present).

## M4 — Core playback engine
- `:core:domain` models; `:core:data` Room schema + DAOs; `:core:playback` `MediaLibraryService`
  + `ExoPlayer` graph (cache, audio focus, loudness, speed/pitch, notification).
- `PlayerController` reactive state.
- **Tests performed:** JVM unit tests for queue/repeat/shuffle logic (pure); instrumented playback
  tests deferred to M10.

## M5 — Navigation, home, search & discovery
- `:app` navigation graph, Home (recently played, recommended, moods/genres), Search (suggestions,
  history, debounce), Library shell.
- `:core:recommendations` on-device engine (+ tests).
- **Tests performed:** `recommendations` unit tests (pure JVM).

## M6 — Full-screen & mini player
- Mini-player (persistent) + full-screen player with shared-element transition, queue sheet,
  lyrics entry, sleep timer, playback speed.
- **Tests performed:** Compose UI previews; instrumented tests in M10.

## M7 — Lyrics & audio laboratory
- `:core:lyrics-core` LRC/word parser (+ tests); `:core:lyrics` repository + providers; karaoke
  renderer; manual offset.
- `:core:dsp-core` (BiquadFilter, ParametricEQ, parsers) **+ tests**; `:core:audio-dsp`
  (processors + `DspController`) **+ tests**; EQ screen, presets, bass/stereo/reverb.
- **Tests performed:** `dsp-core` + `audio-dsp` + `lyrics-core` JUnit suites.

## M8 — Library, playlists & offline
- Library browse (songs/albums/artists/playlists); CRUD playlists; import/export; MediaStore scan;
  download manager (WorkManager) with progress, quality settings, storage mgmt.
- **Tests performed:** DAO tests (Room in-memory JVM); download-state machine tests.

## M9 — Customization & advanced integrations
- Theming UI (accent, dark/light, density), animations toggle; investigate (do **not** fake) Android
  Auto, cross-device protocol doc, widgets/QS, optional translation config, music recognition config.
- **Tests performed:** settings-migration tests.

## M10 — Testing, optimization & release
- Instrumented (Espresso/Macrobenchmark) critical paths; baseline profiles; CI full pipeline;
  README/CHANGELOG finalization; release checklist.
- **Tests performed:** `testDebugUnitTest` + `connectedAndroidTest` in CI.

---

## Milestone → reference influence map

| Milestone | Inspired by |
|-----------|-------------|
| M4 playback | VIVI's `MediaLibraryService`+cache+audio-focus; Echo's transport/DSP separation |
| M5 discovery | VIVI home + Echo Music Flow + Echo Brain (on-device) |
| M6 player | Echo Liquid Glass + VIVI animated artwork (Macha Fluid reinterpretation) |
| M7 lyrics | VIVI multi-provider + Echo karaoke rendering + Mochy embedded/floating |
| M7 DSP | **Echo `dsp-core`/`audio-dsp`** (adopted + extended) |
| M8 offline | Mochy download/storage + VIVI cache |
| M9 theming | Echo translucent layering + Mochy density/blur customization |
