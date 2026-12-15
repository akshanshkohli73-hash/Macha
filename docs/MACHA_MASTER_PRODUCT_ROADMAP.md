# Macha master product roadmap (Stage C consolidation)

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

Status: plan. Consolidates `UPSTREAM_FEATURE_CATALOG.md`, `MACHA_COMPLETE_FEATURE_GAP_ANALYSIS.md`, `MACHA_FEATURE_PRIORITY_MATRIX.md`, `UPSTREAM_REUSE_AND_LICENCE_REPORT.md`, and the Stage B specifications. Nothing here is approved for build by itself. Each milestone names its gate. **C.1 is NOT APPROVED.** Implementation starts only after the gates in §2 are met.

This roadmap is intended to be the single plan for implementation. Features are not to be rediscovered, and the architecture is not to be redesigned halfway through. Where an item needs a decision, it is in `MACHA_OWNER_DECISION_REGISTER.md` and is not assumed.

---

## 1. Product direction (preserved)

- **Hybrid direction.** Vivi supplies expressive visuals, artwork presentation and animation ideas. Echo supplies Compose architecture patterns and adaptive layouts. Mochy supplies gesture and customisation ideas. Macha keeps its own identity and design system. This is not a clone or merge (Stage A, `V1_PRODUCT_SPECIFICATION.md` §1).
- **Local first.** Local playback is the core and the only fully verified part today. Online sources are optional, separately enabled, and never required for V1 (`ONLINE_SOURCE_STRATEGY.md` §1).
- **Approved V1 features:** F1 likes, F2 playlists, F3 history and play counts, F4 shuffle, repeat and speed, F5 lyrics, F6 equaliser and audio settings (OD-2). F7 Now Playing (D-N1, approved). F8 navigation (D-N2, Option B, see §2).
- **Retained objectives (not V1, not withdrawn):** InnerTube and YouTube Music integration (OD-3, OD-9); JioSaavn catalogue and fallback (OD-4). Neither is implemented, and neither is claimed as implemented. They remain gated on a permitted route (G7).
- **Owner-approved product targets:** minimum Android API 26 (OD-5, approved target; not yet applied, `minSdk` is 24).
- **Hardware target for evidence:** Mi A2 (API 29), plus the CI emulators (API 30 and 34).

## 2. Gates and decision status used by this roadmap

| Gate | Status | Effect on this roadmap |
|---|---|---|
| G1 / C.1 closure | **NOT APPROVED** | No feature implementation until closed (`MASTER_ROADMAP` G1). M2 and later are blocked **Stage D.2: SUPERSEDED for scope.** Q-13 Option B: C.1 gates playback-touching work only. Independent UI and design work proceeds. M2 is no longer blocked as a whole. C.1 approval is unchanged. |
| G2 / D-M1 minSdk 26 | Approved as target; not applied | Separate PR after C.1 closure, before feature work (M1) **Stage D.2:** under Q-13 Option B not C.1-gated. Q-10 wording still open. |
| G3 / D-N1 Now Playing | Approved (owner direction; the shipped screen follows it) | Now Playing changes beyond the approved requirements need new approval |
| G4 / D-N2 navigation | **Option B: standard bottom navigation with separate destinations** (owner direction, Stage C). Option A is not the decision | The number and identity of bottom destinations is an owner decision (N-1 in the register). Stage B's tab proposal is withdrawn **Stage D:** five destinations in order Library, Search, Playlists, History, Liked (D-N2; freeze §3). |
| G5 / D-H1, D-H2, D-H3 history | D-H1 is a proposal (not approved); the shipped rule is transition-based | No change to counting until decided **Stage D: SUPERSEDED for D-H1.** D-H1 is OWNER-APPROVED (30 s or 50 %; freeze §6). D-H2 and D-H3 remain open. |
| G6 / D-C1 sign-in wording | Resolved (milestone E): OAuth 2.0 with PKCE in an external browser, or user-issued credentials only | Any sign-in must follow it |
| G7 / InnerTube and JioSaavn routes | No permitted route | Blocks F-90, F-92, F-93 |
| G8 / Product name | **Open.** Code says "Luna"; docs and brief say "Macha" | Must be decided before any user-facing naming, store listing, or licence-notice change **Stage D: SUPERSEDED.** Decided: Macha (D-G8; freeze §2). |
| OD-7 scope lock | FloatingNav, redesigned Now Playing or mini-player redesign are locked (requirements may be documented) | Blocks F-31 |
| D-S1, D-S2, D-S3 | Recommended, not approved (sleep timer UI; Navidrome; Jellyfin) | V1-rec and Stage B items wait for approval |

## 3. Current state (verified at `8fbb5c7`)

- **Working and CI-tested:** playback and media session; transport; shuffle, repeat, speed (with pitch held at 1.0); queue restore paused; likes; playlists (create, rename, delete, move, remove); play counts and history rows (backend); Now Playing (7 device tests passing on API 29, 30, 34 at `4721e2c`); mini player tap and swipe; library scan of MediaStore; DSP backend (EQ, bass boost, persisted state).
- **Defects in shipped screens:** D1 speed chips clipped (portrait); D2 landscape controls below the fold; I-7 no playback-error handling; I-4 album and artist counts 0; I-5 deleted files stay; I-1 dynamic colour overrides the palette on Android 12+.
- **Built but not reachable:** EQ, sleep timer, history, albums, artists, recommendations engine, format info, AutoEQ parser.
- **Not built:** search (declared only), settings, onboarding, licences screen, playlist export, backup, widgets, Android Auto, casting, online sources.

## 4. Screen inventory

Screen IDs follow `MACHA_SCREEN_BY_SCREEN_SPEC.md`. Navigation is Option B (bottom bar). The bottom destinations are an owner decision (N-1, §12); the table shows where each screen lives under the recommended set. **Stage D: SUPERSEDED.** Decided: five destinations (D-N2; freeze §3).

| ID | Screen | Status now | Milestone | Navigation placement |
|---|---|---|---|---|
| S01 | App shell (bottom bar, top bars, mini player, insets) | Partial (3 destinations) | M2 | Bottom bar (Option B) |
| S02 | Home (shelves) | Not implemented | M3 (optional) or V1.x | Library default or a destination (N-1) |
| S03 | Songs (with segments) | Partial (list, scan) | M2 (defects), M3 (segments) | Library |
| S04 | Albums grid | Not implemented (data exists) | M3 | Library segment |
| S05 | Album detail | Not implemented | M3 | From S04 |
| S06 | Artists list | Not implemented (data exists) | M3 | Library segment |
| S07 | Artist detail | Not implemented | M3 | From S06 |
| S08 | Liked | Complete | M2 (visual alignment only) | Bottom bar |
| S09 | Playlists list | Complete | M2 | Bottom bar |
| S10 | Playlist detail | Complete (move, remove) | M2 | From S09 |
| S11 | Create and rename playlist dialog | Complete | M2 | Dialog |
| S12 | Edit playlist sheet | Partial | V1.x | From S10 |
| S13 | Add to playlist sheet | Partial (in song menu) | M2 | Sheet |
| S14 | Song actions sheet (play next, add to queue, like, membership) | Partial (like, membership) | M2 | Sheet |
| S15 | Search | Not implemented | M3 | Top bar action or destination (N-1) |
| S16 | History | Not implemented (backend tested) | M2 | Bottom destination or Library segment (N-1) |
| S17 | Recently added | Not implemented (column exists) | M3 | Library segment |
| S18 | Scan status and refresh | Partial | M1/M2 | Library |
| S19 | Mini player | Complete (progress edge and error line to add) | M2 | Above bottom bar |
| S20 | Now Playing, Now tab | Partial (D1, D2) | M2 | Full-screen overlay (D-N1) |
| S21 | Now Playing, Lyrics tab | Partial (synced unverified) | M2 | Now Playing tab |
| S22 | Now Playing, Queue tab | Partial (remove, seek; move and play next missing) | M2 | Now Playing tab |
| S23 | Now Playing overflow sheet | Not implemented | M2 | Now Playing |
| S24 | Sleep timer sheet | Not implemented (service tested) | M2 | From S23 |
| S25 | Playback states (error, buffering, ended) | Not implemented | M2 | Now Playing and mini player |
| S26 | Equaliser | Not implemented (backend integrated) | M2 | From S23 and Settings |
| S27 | AutoEQ and parametric EQ import, band editor | Not implemented (parser exists) | M2 (import), later (band editor) | From S26 |
| S28 | Audio info (format) | Not implemented (format data exists) | M3 | From S23 |
| S29 | Settings root | Not implemented | M3 | Top bar action |
| S30 | Appearance (theme, dynamic colour, density) | Not implemented | M3 | From S29 |
| S31 | Playback settings | Not implemented | V1.x | From S29 |
| S32 | Library settings | Not implemented | V1.x | From S29 |
| S33 | Sources and lyrics (remote lyrics toggle, LRCLIB disclosure) | Not implemented | M2 (lyrics toggle), M5 (servers) | From S29 |
| S34 | About and licences | Not implemented | M3 | From S29 |
| S35 | Onboarding and permissions | Partial | M3 | First run and when permission is missing |
| S36 | Dialogs and confirmations | Partial | M2 | Shared |
| S37 | Notification and lock-screen controls | Implemented (CI); Mi A2 appearance to verify | M1 (verify) | System |
| S38 | Audio focus and interruptions | Configured; not device-tested | M1 (verify) | System |
| S39 | Headphone and Bluetooth behaviour | Configured; not verified | M1 (verify) | System |
| S40 | System navigation and insets | Partial | M2 | Shared |
| S41 | Unavailable-feature notice (honest state instead of a dead control) | Not implemented | M2 | Shared |

Rule for every screen: a control appears only when it calls a working function (AC-G-01 in `MACHA_UI_ACCEPTANCE_CRITERIA.md`).

## 5. Feature inventory (by priority)

The full list with upstream evidence, status and compliance is in `UPSTREAM_FEATURE_CATALOG.md` (106 rows). The priority groups are:

- **V1-core (21 rows, including the F-33 baseline):** F-01, F-02, F-03, F-04, F-05, F-07, F-08, F-09, F-15, F-30, F-33, F-34, F-35, F-37, F-38, F-41, F-42, F-63, F-65 (LRCLIB only), F-71, F-72.
- **V1-rec (13 rows; owner decision):** F-16, F-21, F-22, F-32, F-40, F-45, F-46, F-47, F-73, F-77, F-79, F-82, F-89.
- **Stage B (2 rows):** F-55 Navidrome, F-56 Jellyfin.
- **Later (45 rows):** see `MACHA_FEATURE_PRIORITY_MATRIX.md` §6.
- **Gated (8 rows):** F-10, F-11, F-31, F-54, F-57, F-90, F-93, F-97.
- **Not suitable (17 rows):** see `MACHA_FEATURE_PRIORITY_MATRIX.md` §5.

## 6. Backend requirements

Principles: the schema is frozen (version 1, `exportSchema = true`); changes are DAO queries, repository functions, and settings stores only. Any table change is a separate, owner-approved migration.

| Need | Feature(s) | Backend work | Schema change? | Gate |
|---|---|---|---|---|
| Playback error and buffering signals | F-01, S25 | Observer-only `Player.Listener` in `PlaybackConnection` that writes state. No change to playback decisions, play counting, queue, or focus | No | G1 (C.1) and approval |
| Speed steps | F-05, S20 | UI policy change (chip set); service already accepts 0.5–2.0 | No | D-P2 decision |
| Pitch control | F-06 | New playback parameter path | No | D-P1 decision and G1 |
| Album and artist counts | F-46, F-47 | Compute during scan (or in query); fix I-4 | No (existing columns) | G-F for scan changes |
| Songs by album, by artist | S05, S07 | New DAO queries on `album_id`, `artist_id`, ordered by `track_number` | No | None |
| Deleted-file removal from view | F-35, I-5 | Filter by existence or delete rows (decision G-F). Must not drop playlist membership unintentionally | No (if filter) / No (if delete rows) | G-F owner decision **Stage D:** D-GF decided: soft removal only after a successful scan, references kept (freeze §7). |
| History list with timestamps and day grouping | F-41, S16 | New repository function over `play_history` | No | D-H3 for clear |
| Clear history | S16 | DAO delete on `play_history` only; keep `play_count` (D-H3) | No | D-H3 |
| Recently added | S17 | DAO query ordered by `date_added` | No | None |
| Search (local) | F-45, S15 | DAO `LIKE` queries (title, artist, album, names); normalisation. `MusicSource.search` stays unimplemented | No | Owner decision (V1-rec) |
| Recent searches | S15 | Small DataStore list | No | None |
| Queue source name ("Playing from") | F-07, S22 | Runtime field in `PlaybackConnection` state, not persisted | No | None |
| EQ profiles (named) | F-15 | DAO `Flow` query on `eq_profiles` | No | D-E1 (confirmed DataStore for active state) |
| Remote lyrics toggle | F-65, S33 | Settings store value read by `NowPlayingViewModel` instead of constant `false` | No | D-L1 (default off, approved) |
| App preferences (theme, density, reduce transparency, last tab, remote lyrics) | S30, S33, S01 | New DataStore file (same pattern as `PlaybackSettingsStore`) | No | None (no dependency) |
| Theme persistence in `MainActivity` | I-1, F-77, F-79 | Read stored `LunaThemeConfig` | No | V-1 decision **Stage D:** V-1 decided (D-V1; freeze §4). Theme persistence is still absent in code (verified). |
| Playlist export (local) | F-40 | Serialiser for CSV and M3U of local playlist data | No | Owner (V1-rec) |
| Local-file EQ import | F-16 | `ParametricEQParser.parse` on a picked file (Storage Access Framework; no new permission) | No | None (V1-rec) |
| Stats and recap | F-43, F-44 | Queries over `play_history`; sharing through OS share sheet | No | D-H1 |
| Stage B servers | F-55, F-56 | New source adapters behind `MusicSource`; credential store (encrypted; needs a dependency decision); token-and-salt auth | No schema change expected; credential storage decision needed | Owner approval per provider (ONLINE §3) |
| Android Auto | F-26 | `MediaLibraryService` in place of `MediaSessionService`, browse tree | No, but a service change | G1 and playback-service approval |
| Listen Together (LAN variant) | F-98 | Local network service and protocol | No | Privacy design and owner |

## 7. UI requirements and design-system dependencies

- Shared components to extract before feature screens (Stage B visual system §6): song row, album card, artist row, playlist row, dialog, sheet, sheet action, segmented control, chip row, seek bar, transport row, status line, progress line, unavailable notice.
- Motion tokens in `LunaMotion` must be used (currently unused, I-3).
- Density, reduce-transparency and theme config must be read from storage (I-1, I-2, I-6).
- No new dependency for any UI item. Existing declared dependencies (`shimmer`, `reorderable`, `material3-adaptive-navigation-suite`) remain unused unless the owner decides otherwise.

## 8. Architecture dependencies

```mermaid
flowchart TD
  MS[Media3 MediaSessionService\nLunaPlaybackService] --> PC[PlaybackConnection\nstate and commands]
  PC --> VM[ViewModels]
  DAO[Room DAOs\nschema v1 frozen] --> REPO[LibraryRepository]
  REPO --> VM
  DS[DataStore\nplayback, dsp, app prefs] --> PC
  DS --> VM
  DSP[DspController\nEqComposer, EqPresets] --> MS
  DSP --> VM
  LYR[LyricsRepository\ncache first, LRCLIB opt-in] --> VM
  SRC[MusicSource interface\nno online impl. in V1] -. Stage B adapters .-> REPO
  VM --> UI[Compose screens\ndesign-system components]
  UI --> PC
  classDef gate fill:#2a2a33,stroke:#c9beff,color:#fff;
  class MS gate;
```

Rules:
1. Screens never touch `ExoPlayer` or the `MediaSession` directly; they use `PlaybackConnection`.
2. Repositories own data; ViewModels combine flows; screens take state and callbacks.
3. Online sources enter only through `MusicSource`-style adapters, behind an owner-approved provider entry.
4. The playback service is changed only through a reviewed observer or an approved feature (C.1 gate).

## 9. Source reuse opportunities (summary of `UPSTREAM_REUSE_AND_LICENCE_REPORT.md`)

- **Adapt later, after the licence steps:** Vivi artwork blur engine and player backdrop (GPL-3.0), for the Now Playing backdrop.
- **Reimplement from behaviour:** local playlist export; AutoEQ local import; ListenBrainz client (documented API); LAN handoff (after design); widgets; car service (after approval); turntable and visualiser (optional).
- **Keep Macha's own:** the DSP biquad and parametric EQ (public RBJ formulas; provenance note in the report).
- **Reject:** JioSaavn modules, Discord user-token gateway, vibrafp recognition, JamesDSP EEL2 (GPL-2 component and scripting), Automix and spatial DSP for V1, React Bits code, Echo Music Flow.
- **Use as dependencies (already present):** Compose Material 3 (stable), Coil 3, Haze 1.1.1.

## 10. Licensing risks

| Risk | Where | Mitigation | Status |
|---|---|---|---|
| Upstream code copied without headers or manifest | Any reuse | §7 steps of the reuse report | Open (no reuse yet) |
| Extra terms beyond GPL-3.0 | Vivi JioSaavn module attribution rule | Legal review; reject until then | Open |
| GPL-2 component in GPL-3 app | Mochy JamesDSP EEL2 | Reject | Decided (reject) |
| Commons Clause code | React Bits | Do not reuse code | Decided |
| Unknown provenance | Echo backdrop (dead upstream URL) | Verify before any reuse | Open |
| Macha's own provenance | `core/dsp-core`, `audio-dsp` | Public formula source; record; keep | Open (G-6) |
| Attribution text | Name change "Luna"/"Macha" in notices | Owner decision G8 | Open **Stage D:** G8 decided as Macha (D-G8). |
| Compliance class E routes in upstreams | JioSaavn, InnerTube, Spotify cookies, Discord token, vibrafp, canvases, Monochrome host | Not adopted | Decided |
| Policy wording in COMPLIANCE §3 vs NOTICE | Stage A F2 | Corrected in this stage (decision register) | Corrected |

## 11. Performance risks

| Risk | Where | Mitigation | Measure |
|---|---|---|---|
| Large libraries (10,000+ songs) | `mostPlayed` loads all songs and filters in memory (I-9); `recentlyPlayed` reads full history flow (I-10); album and artist queries | Query-side limits and indexes (no schema change: query only); paging for lists | Scan and list timings on the Mi A2 with a generated 10k fixture library |
| Blur and glass on API 26–30 | Backdrop, glass sheets | Tonal fallback (`GlassTierPolicy`); no blur below API 31 | Frame times on API 29 with the fallback |
| Lyrics rendering | Synced list with per-frame position | Update on line change, not per frame; reduce motion | Frame times and battery on Mi A2 |
| Playback position ticker | `PlaybackConnection` polling | Keep the current cadence; do not add a faster ticker | CPU check during playback |
| Artwork decoding | Large MediaStore art | Coil size caps; cached thumbnails | Memory during list scroll |
| Equaliser processing cost | DSP in renderer chain | Keep bands bounded; no new processors in V1 | Playback glitch check (manual) |
| Native code (future) | USB, FLAC, vibrafp | Excluded from V1 | Not applicable |
| Upstream-scale features | Online sources, cache | Not in V1 | Not applicable |

## 12. Testing requirements

| Layer | Requirement | Gate for each milestone |
|---|---|---|
| Unit (JVM) | Policies (speed, time, seek, repeat), mappings (errors, formats), shelf builders, grouping, search normalisation, sleep timer, parser (AutoEQ), recommendation engine | Every PR |
| Device (instrumented, CI API 29, 30, 34) | Each screen's core flow; bounds checks for controls (portrait 360×640, landscape 640×360); back behaviour; empty and error states; DAO tests | Every PR that touches the screen |
| Screenshot evidence | Phone portrait, landscape, tablet, 100% and 200% font scale | Every visual PR, reviewed by a person |
| Manual checklist (Mi A2, API 29) | Notification and lock-screen controls; headphones unplug; Bluetooth; audio focus with a second audio app; cutout | M1 and M4 |
| Regression | `UI_REGRESSION_RISK_MATRIX.md` (43 rows) | Each milestone |
| Compliance check | Grep for unconnected controls; no network call when remote lyrics off; no online source in V1 | M2 and M4 |
| Licence check | Licence entries exist for each reused file; `NOTICE.md` lists each upstream; `SOURCE_MANIFEST.md` updated | Any reuse |

Existing guards that stay green: `PlayCountRuleTest`, `PendingPlayCountTest`, `PlayHistoryTrackerTest`, `SpeedRestoreRuleTest`, `RepeatModeMappingTest`, `SleepTimerTest`, `DspSettingsDeviceTest`, `DspControllerRestoreTest`, `PlaybackStateDeviceTest`, `PlaybackDeviceTest`, `LibraryDaoDeviceTest`, `CollectionsDeviceTest`, `NowPlayingDeviceTest`, `NavigationInsetDeviceTest`, `NotificationPermissionTest`, `AppStartupTest`, `AppIdentityEvidenceTest`.

## 13. Milestones

Each milestone has an exit criterion. A milestone does not start until its gate is met. No milestone is a single large rewrite commit; each is split into pull requests, with docs and code kept separate.

| Milestone | Scope | Gate | Exit criterion |
|---|---|---|---|
| **M0 Governance** (docs only) | Correct documentation contradictions (§14); record decisions; set the product name question; confirm N-1 and V-1 | None | Decision register complete; owner has answered G8, N-1, V-1 **Stage D:** G8, N-1, V-1, V-2, P-1, D-H1, G-F and D-M1 decided (freeze). Items still open are freeze §11. |
| **M1 Foundation** | minSdk 26 (D-M1, separate PR); device verification of notifications, focus, headphones, Bluetooth (manual checklist); CI remains green | G1 (C.1 closure) for minSdk; verification is allowed now | minSdk 26 applied; manual checklist recorded with results and screenshots |
| **M2 V1 core** | F1–F6 UI (history, EQ, sleep timer, queue move and play next, lyrics verification with fixtures, remote lyrics toggle); Now Playing defects D1, D2; playback error and buffering (I-7); counts (I-4); theme persistence (I-1); shell on Option B; shared components | G1 closed; D-N2 Option B confirmed; N-1 destination set approved | All F1–F6 acceptance criteria met on device (API 29 and 34); no unconnected controls; screenshots reviewed |
| **M3 V1 recommended set** | Local search (F-45); albums and artists (F-46, F-47); format info (F-21); AutoEQ local import (F-16 part of F6); gestures (F-32, if approved); Black theme (F-79); onboarding card (F-82); About and licences (F-89); appearance settings | Owner approval for each item (V1-rec) | Each approved item meets its acceptance criteria; licences screen lists every upstream and bundled notice |
| **M4 V1 release readiness** | Full device evidence on the Mi A2 and API 34; acceptance criteria; privacy statement (no analytics; no remote lyrics unless enabled); licence entries; store-safe build; physical-device testing build is labelled as such | M2 and M3 complete | Checklist in `MACHA_UI_ACCEPTANCE_CRITERIA.md` passed; no claim of a complete redesign beyond the evidence |
| **M5 Stage B: user-owned servers** | Navidrome (F-55), then Jellyfin (F-56), with credential store and token-and-salt auth | V1 release approved; per-provider owner approval and written auth, privacy and licence entry | Each provider passes compatibility tests against a server instance; no plain-password auth |
| **M6 Later** | By feature group, each with its own approval: local statistics and recap (F-43, F-44); local playlist export (F-40); lyric translation and romanisation (F-67); lyric share (F-68); on-device recommendations (F-102); widgets (F-27); quick settings tile (F-28); cast (F-25); Android Auto (F-26, needs playback-service approval); Listen Together LAN variant (F-98); Echo-style LAN handoff (F-99); localisation (F-84); notification customisation (F-85); custom accent (F-78); appearance customisation (F-80); settings search (F-83); changelog (F-88) | Per-item owner approval | Per-item acceptance |
| **M7 Gated research tracks** (no build) | Evaluate official routes only: InnerTube permitted route (G7); JioSaavn written authorisation (G7); official Spotify Web API with user OAuth (F-57); ShazamKit SDK terms (F-100); Discord official OAuth (F-96); Last.fm API key and terms (F-94); AutoEQ data terms (F-16 online); Musixmatch and other lyric provider terms (F-65) | Owner decision to start each evaluation | A written evaluation per route; no code until approved |
| **Not planned** | The 17 Not suitable rows | — | — |

Release naming: the milestone labels above are internal. The release names depend on G8 (product name).

## 14. Corrections to existing documents (applied in this stage)

| Document | Correction | Evidence |
|---|---|---|
| `V1_SCOPE_DECISIONS.md` (D-N2) | Option B recorded as the owner direction for this stage (see register) | Owner brief, Stage C |
| `MASTER_ROADMAP.md` (G4) | "Recommended: tabs inside Library" replaced by the owner's Option B direction | Owner brief; `V1_UI_ARCHITECTURE.md` §3 options |
| `V1_PRODUCT_SPECIFICATION.md` (F6) | "EQ state is in memory only" corrected (state persists via DataStore, `eq_state_v1`) | `DspSettingsStore.kt`, `LunaPlaybackService.kt` |
| `COMPLIANCE.md` §3 | "No code copying, clean-room approach" conflicted with `SOURCE_MANIFEST.md` and `NOTICE.md` | Corrected to the adaptation rule (headers kept, manifest entry) |
| `SOURCE_MANIFEST.md` and `UI_AUDIT.md` | Stale statement that the mini-player tap is not wired | Device test `miniPlayerTapOpensNowPlayingAndBackClosesIt` |
| Stage B documents (`MACHA_COMPLETE_UI_ARCHITECTURE.md`, `MACHA_SCREEN_BY_SCREEN_SPEC.md`, `MACHA_VISUAL_DESIGN_SYSTEM.md`, `MACHA_UI_*`) | Tab-based navigation proposal (N-1) withdrawn in favour of Option B; the destination set is an owner decision | Owner brief (D-N2 Option B) **Stage D:** the tab-based recommendation is superseded by Option B (Stage C) and the five-destination set (Stage D). |
| Name in docs | Product name conflict recorded (G8); no rename performed | `d2bd972`, `AppIdentityEvidenceTest` |

## 15. Stage D decisions and sequencing

Stage D froze seven owner decisions (`MACHA_OWNER_DECISION_FREEZE.md`) and wrote the implementation contract (`MACHA_IMPLEMENTATION_CONTRACT.md`). The sequence below is the owner's Stage D §7 order, with dependencies:

| Step | Work | Gate |
|---|---|---|
| 0a | Owner answers Q-9 (application ID timing) and Q-10 (minSdk wording). Q-13 approved (Option B) | Owner |
| 0b | minSdk 26 PR (build and tests only) and identity Phase 1 (strings and UI only) | Not C.1-gated (Option B). Q-10 wording open |
| 1 | Design and theme foundation (D-V1/D-V2) | Not gated (Option B). Independent of 0b. Q-7 and Q-8 resolved by D-V1 |
| 2 | Now Playing layout defects | Layout: not gated. Transport, queue and speed wiring: **[C.1]** |
| 3 | Five navigation destinations (D-N1/D-N2) | Not gated (navigation presentation) |
| 4 | Search and History over existing data | UI and read-only queries: not gated. Write paths: **[C.1]**. Q-1 for segments |
| 5 | Equaliser and sleep-timer UI | Screen shell: not gated. Wiring to DSP or sleep timer: **[C.1]**. D-E1 and D-S1 open |
| 6 | Library reconciliation and metadata defects (D-GF) | **[C.1]**: scanner and database reconciliation are blocked (Option B). Room migration plan; Q-5, Q-6 |
| 7 | Playback speed (D-P2) and play-count rule (D-H1) | **[C.1]** |
| 8 | Verification across API 26 devices and Mi A2 | Device evidence |

**C.1 remains NOT APPROVED.** Stage D.2 records Q-13 as OWNER-APPROVED Option B (freeze §13). No roadmap row is marked done by Stage D. No test in Stage D has passed.
