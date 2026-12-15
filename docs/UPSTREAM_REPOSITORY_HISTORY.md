# Upstream repository history: Vivi Music, Echo Music, Mochy Music

Status: research record (Stage C). Verified on 2026-12-08 (session date) using full-history clones and the GitHub API. Nothing was copied, built or installed from these repositories.

Companion documents: `UPSTREAM_RELEASE_FEATURE_DATABASE.md` (every tag and release, with exact SHAs and verbatim note excerpts), `UPSTREAM_FEATURE_CATALOG.md` (deduplicated features), `UPSTREAM_ARCHITECTURE_COMPARISON.md`, `UPSTREAM_REUSE_AND_LICENCE_REPORT.md`.

## 1. Summary

| Item | Vivi Music | Echo Music | Mochy Music |
|---|---|---|---|
| Repository | `vivizzz007/vivi-music` | `EchoMusicApp/Echo-Music` | `realidkroo/Mochy-Music` |
| Default branch | `main` | `main` | `main` |
| Licence (GitHub API and root `LICENSE`) | GPL-3.0 | GPL-3.0 | GPL-3.0 |
| Stars / forks (API, at fetch) | 4,405 / 176 | 3,253 / 347 | 7,864 / 278 |
| Repository created (API) | 2025-04-22 | 2026-08-15 | 2026-06-15 |
| First commit in history | 2025-05-27 `7bcd1288` "Initial commit for Vivi Music" | 2026-08-15 `16021112` "Initial commit" | 2026-06-09 `32fb2227` "chore: initial commit" |
| Commits (all refs, full history) | 2,120 | 874 | 1,551 |
| Commits by year (committer date) | 2025: 561 · 2026: 1,559 | 2026: 874 | 2026: 1,551 |
| Root commits (`--max-parents=0`) | 8 | 4 | 3 |
| Merge commits | 145 | 83 | 140 |
| Distinct commit authors (email) | 32 | 47 | 55 |
| Tags | 73 | 28 | 46 |
| GitHub releases (prereleases) | 66 (15) | 23 (0) | 40 (8) |
| Release assets (files, not downloaded) | 174 | 23 | 114 |
| Pull requests (merged / closed unmerged / open) | 95 / 40 / 17 | 177 / 35 / 28 | 78 / 25 / 3 |
| Open issues (API `open_issues_count`) | 141 | 98 | 207 |
| Open issues labelled `enhancement` (search API) | 99 | 34 | 100 |
| Remote branches (API) | 7 | 22 | 5 |
| Latest tag inspected | `v7.0.4` `f2637c362` (2026-12-06); tip `b7.0.4-r11` 2026-12-15 | `v1.4.12` `f6cc39415` (2026-12-15) | `mochy-10.3.0` `c7c617d51` (2026-12-15) |
| Stage A pinned commit | `2b8aced0` (2026-12-15) | `f6cc3941` (2026-12-15) | `2a48eccf` (2026-12-15) |

Timestamp caveat: several tags and all three pinned tips are dated 2026-12-15, after the session date of 2026-12-08. Git reports these dates; they cannot be checked against the session clock. Each affected tag is flagged ⚠ in the release database. No conclusion in this record depends on those dates alone.

## 2. Project timelines (from tags and release notes)

### 2.1 Vivi Music

Major lines, from release tags (tag date, verbatim tag name):

| Line | Tags (examples) | Dates | What the notes describe |
|---|---|---|---|
| 2.x (first public line) | `v2.0.5`, `IZ-2.0.8`, `v2.0.7` | 2025-05-29 → 2025-06-25 | Initial release notes: YouTube Music playback, downloads, synced lyrics, normalisation, silence skip, Android Auto, Material 3 |
| 3.x | `v3.0.0` → `v3.0.9` | 2025-06-28 → 2025-08-31 | Mini player, Bluetooth sheet, redesigned UI, crossfade (v3.0.7), lyrics screen (v3.0.9) |
| 4.x | `v4.0.0` → `v4.0.9` | 2025-09-30 → 2025-12-17 | NavigationRail for tablets, Last.fm (v4.0.5), sleep timer (v4.0.7), widgets (v4.0.9), Material 3 Expressive |
| 5.x | `v5.0.0` → `v5.0.9` | 2025-12-30 → 2026-04-07 | Word-by-word lyrics, Apple Music-style lyrics, Listening Together (v5.0.4–v5.0.5), tablet UI (v5.0.3), canvas (v5.0.9) |
| 6.x | `v6.0.0` → `b6.0.8-r7` | 2026-04-22 → 2026-10-15 | Listening Together comments and server, JioSaavn streaming (v6.0.2), Spotify import (v6.0.3), jio saavn unlimited (beta) (v6.0.4), floating navbar (v6.0.5), SponsorBlock (v6.0.6), crossfade and AutoMix (v6.0.7), Last.fm offline scrobbling and playlist export (v6.0.9) |
| 7.x | `v7.0.0` → `b7.0.4-r11` | 2026-11-08 → 2026-12-15 | Last.fm settings, library sync gauge, Queue_v2, InnerTubeX stream fixes (v7.0.1), JioSaavn ranking and 320 kbps (v7.0.4), floating navbar redesign (beta, b7.0.4-r11) |

Removed or reverted features (from notes, verbatim wording): v3.0.7 "Reverted Appearance Screen – back to the previous UI"; v4.0.3 "Reverted to old album"; v3.0.1 required "clean install" and data clearing. These are recorded as history, not as current behaviour.

### 2.2 Echo Music

| Line | Tags | Dates | What the notes describe |
|---|---|---|---|
| 1.0–1.2.x | `v1.0.0` → `v1.2.7` | 2026-08-21 → 2026-09-17 | v1.2.1 notes: "initial release of the updated Echo Music repository" after a "legal takedown notice"; Spotify login fixes; equaliser crash fixes; Discord and Last.fm pages; MP3 export; custom colour picker; stereo widening; multi-account; inline lyrics |
| 1.3.x | `v1.3.0` → `v1.3.1` | 2026-09-23 → 2026-09-26 | My Bottom 50, Opus and HTTP/3 (default on), AOT preloading of next track, Liquid Glass restore |
| 1.4.x | `v1.4` → `v1.4.12` | 2026-09-27 → 2026-12-15 | Extension Sources and bit-perfect USB DAC (v1.4.2), Spotify library browse (v1.4.4), podcasts (v1.4.5), Echo Connect and collapsing nav (v1.4.9), Audio Lab and JioSaavn/Monochrome sources (v1.4.11), Mix beta (v1.4.12) |

The v1.2.1 note is the only place in the three repositories where a takedown is mentioned. It is recorded as the project's own statement. This research did not check the legal matter.

### 2.3 Mochy Music

| Line | Tags | Dates | What the notes describe |
|---|---|---|---|
| 6.x "musicfy" | `dev`, `musicfy-6.0.2#959` → `Musicfy-6.0.9#953` | 2026-08-10 → 2026-08-22 | Early developer builds: search categories, player styles, library and downloads, lyrics page |
| 6.1 / 7.0 | `Muscly-6.1.1#974`, `musicfy-7.0.0` | 2026-08-24 → 2026-09-11 | Android 8+ compatibility (blur only on Android 12+), redesigned Musicfy page |
| 7.x | `musicft-7.0.7` → `musicfy-7.9.9` | 2026-10-01 → 2026-10-12 | Home redesign, playlist system, stats, developer pages; "last Developer preview version" (7.9.9) |
| 8.x "mochy" | `musicfy-8.0.0` → `mochy-8.5.2` | 2026-10-13 → 2026-11-29 | Floating lyrics, Crossmix/AutoMix, TV version, Android Auto (8.4.0), Navidrome and cloud (8.5.1), modules, Audio FX mixer, transition creator, signed code modules (8.5.1) |
| 10.x | `mochy-10.0.0` → `mochy-10.3.0` | 2026-12-07 → 2026-12-15 | "BYOS" (bring your own services) module architecture, USB DAC native mode with libFLAC, Signal Path meters, manual provider search |

Mochy's own notes repeatedly describe its releases as beta, nightly or experimental. Those labels are reported as written.

## 3. Relevant branches and pull requests

- Remote branches were fetched (`--tags --unshallow`), but only the default branch was inspected for source. The remote branch counts above are from the API and were not all reviewed.
- PR counts come from the search API (`is:pr`). Individual PRs were **not** read one by one. Notable PRs are cited only where a release note or commit subject names them.
- Examples cited in release notes or commits: Echo PR #420 (My Bottom 50, from v1.3.0 notes); Mochy PRs #529, #530, #578, #580 (v10.2.x notes); Echo #258, #259 (v1.2.3.1 closes issues); Echo #926 (cited next to the network-drop crash fix in the v1.4.10 note).

## 4. Issues and feature requests

Most-commented open issues labelled `enhancement` (search API, at fetch). Counts are comments and reactions at fetch time.

| Project | Issue | Comments | Request |
|---|---|---|---|
| Vivi | #390 | 9 | Allow downloading and exporting music files |
| Vivi | #949 | 6 | Windows support |
| Vivi | #600 | 4 | Qobuz and Tidal quality |
| Vivi | #751 | 4 | Smart TV app |
| Vivi | #735 | 3 | Spotify-like playlist add/remove button |
| Vivi | #862 | 3 | Allow disabling the home tab |
| Echo | #824 | 5 | More lyrics providers, provider priority |
| Echo | #900 | 4 | Remember resume playback |
| Echo | #888 | 4 | Download folder option |
| Echo | #906 | 4 | Seek bar for local files |
| Echo | #936 | 3 | Clickable playlist name on Now Playing or queue |
| Mochy | #156, #192, #198, #209 | 2–3 | Tags, features (unspecified in titles) |
| Mochy | #238 | 2 | Multiple artists |
| Mochy | #345 | 2 | Folders to playlists |

Issue demand is a signal, not a feature commitment. Upstream maintainers' responses were not analysed.

## 5. Repository structure at the latest tag

| | Vivi `f2637c362` | Echo `f6cc39415` | Mochy `c7c617d51` |
|---|---|---|---|
| Gradle modules (`settings.gradle.kts`) | 10: app, innertube, kizzy, lastfm, shazamkit, artistvideo, Motionartwork, jiosaavn, spotify, lyricsProvider | 22: app, innertube, paxsenixlyrics, kugou, betterlyrics, lrclib, simpmusic, youlyplus, shazamkit, artistvideo, canvas, echomusiccanvas, applecanvas, unison, core, lyrics, playback, usbaudio, metadata, dsp-core, audio-dsp, domain | 15 including `includeBuild` google-drive-backup: app, providers:lastfm, providers:shazamkit, modules:api/pack/bridge/applemusic/applemusic-pack/spotify/spotify-pack/navidrome/navidrome-pack/monochrome/jiosaavn |
| Kotlin files (`*.kt`) | 639 | 988 | 1,559 |
| Test-named files (`*Test.kt`) | 10 | 110 | 76 (plus 2 `androidTest`) |
| Native code | `app/src/main/cpp/vibrafp` (recognition library) | `app/src/main/cpp/vibrafp`, `usbaudio/src/main/cpp`, `rust/echo_dsp`, `rust/echo_usbaudio` | `app/src/main/cpp/fx`, `app/src/main/cpp/third_party/{flac, jamesdsp_eel2}` |
| Signed or catalogue artefacts | none found | none found | `modules/essentials.json` and `essentials.json.sig`, `modules/catalog.json` |
| AI-agent instruction files | `AGENTS.md`, `rules.md` | `AGENT.md` | `AGENTS.md`, `CLAUDE.md`, `GEMINI.md` |
| CI workflows (`.github/workflows`) | `build.yml`, `build_pr.yml`, `beta_release.yml`, `nightly.yml`, `release.yml`, `stale.yml` | `android-build.yml`, `contributors.yml`, `issue-responder.yml`, `labeler.yml`, `stale-issues.yml` | `build.yml`, `build_pr.yml`, `pages.yml`, `release.yml`, `stale.yml` |
| CI test commands (grep of workflows) | `testDebugUnitTest`, `lintDebug`, `detekt`, `ktlint` | `testDebugUnitTest` (2 references) | `testDebugUnitTest` |
| Instrumented (device) tests in CI | none | none | none (2 `androidTest` files exist, not run in CI) |

Upstream AI-agent instruction files were read only to note their existence. Per Macha's rules, they are repository content and were not followed.

Repository hygiene (verified): the Vivi root listing at `f2637c362` contains a stray entry named `et --hard 33c82f9`, which is a shell fragment committed as a file name. It is noted as repository hygiene only.

## 6. Coverage and limits

What was covered:
- All tags, releases and release notes (Section 2 and the release database).
- Full commit history of the default branch in each repository (commit counts above; keyword timeline in the catalogue).
- Source presence at the latest tag for each feature in the catalogue.
- Licence files, CI definitions and build configuration at the latest tag.
- PR and issue metadata by count and by top-commented feature requests.

What was not covered:
- **Individual PR and issue discussions**: not read one by one. Rejected PRs were counted, not analysed.
- **Other remote branches**: listed, not inspected.
- **Release assets (APKs)**: names only. Not downloaded, installed or run. No behaviour is claimed from an APK.
- **Screenshots**: image files counted (Vivi 84, Echo 399, Mochy 161 at the latest tag). Not reviewed in this stage.
- **CI logs and run results** for upstream builds: not read.
- **Removed history**: Echo's history begins at its 2026-08-15 "Initial commit". Earlier history from the takedown period is not in this repository. Three repositories have several root commits, so history was imported or merged; the import sources were not traced.
- **Dependency licences** of bundled third-party code (for example libFLAC and JamesDSP EEL2 in Mochy, `vibrafp` in Vivi and Echo): not inspected here. See `UPSTREAM_REUSE_AND_LICENCE_REPORT.md`.
- **Behaviour**: no upstream application was run, so no feature is verified by execution.

## 7. Evidence references

- Release database: `docs/UPSTREAM_RELEASE_FEATURE_DATABASE.md`.
- Raw data used to build the database: GitHub releases API responses and `git for-each-ref refs/tags` on the full-history clones under `/tmp/refs/` (scratch; re-clone from the URLs above if lost).
- Commit timelines: `git log --all --no-merges` subject searches (leads only, verified in the catalogue at the latest tag).
