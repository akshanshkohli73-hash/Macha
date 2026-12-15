# Macha owner decision register

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

Status: living register (Stage C, 2026-12-08; updated Stage D, 2026-12-08). It records every decision that touches product, navigation, compliance, dependencies or scope, with its status and the evidence for that status.

**Rule.** A status of "Approved" is only given where the owner's approval is recorded in the repository or in the owner's brief for this session. Nothing here invents an approval. Where documents conflict, the conflict is recorded and the owner is asked to confirm.

Status vocabulary: **Approved** · **Owner direction** (stated by the owner in this session's brief, not yet signed in a document) · **Recorded** (in the repository as a decision or a scope statement) · **Proposed** (recommendation only) · **Open** (undecided) · **Gated** (blocked by another item) · **Policy** (set by a compliance document).

## 1. Decisions in force (approved or recorded)

| ID | Decision | Status | Evidence | Implication |
|---|---|---|---|---|
| OD-1 | Macha is a hybrid player: complete local experience, supported online sources, optional user-owned servers, one experience | Approved | `V1_SCOPE_DECISIONS.md` OD-1; `V1_PRODUCT_SPECIFICATION.md` §1 | Local first; online sources optional |
| OD-2 | V1 features: likes, playlists, history, playback controls (shuffle, repeat, speed), lyrics, equaliser and audio settings | Approved | `V1_SCOPE_DECISIONS.md` OD-2 | F1–F6 are the V1 core. Approval does not mean production-ready |
| OD-3 | YouTube / InnerTube is deferred from V1 implementation, not removed from the vision | Approved | `V1_SCOPE_DECISIONS.md` OD-3 | Keep as a retained objective; no code until a permitted route (G7) |
| OD-4 | JioSaavn fallback remains an original product goal, subject to a legitimate integration path | Approved | `V1_SCOPE_DECISIONS.md` OD-4 | Keep as a retained objective; no code until written authorisation |
| OD-5 | Minimum Android API 26 | Approved as target; **not applied** (`minSdk` 24 in six modules) | `V1_SCOPE_DECISIONS.md` OD-5; `app/build.gradle.kts` | Discrepancy recorded. Apply through D-M1 **Stage D:** D-M1 approves this target (freeze §8). Still not applied. |
| OD-6 | No YouTube OAuth and no YouTube playlist screens in V1 | Approved | `V1_SCOPE_DECISIONS.md` OD-6 | Excludes F-91 from V1 |
| OD-7 | Do not start FloatingNav, a redesigned Now Playing, or a redesigned mini-player | Approved (owner scope lock) | `V1_SCOPE_DECISIONS.md` OD-7 | Requirements may be documented; builds stay gated. Blocks F-31 |
| OD-8 | C.1 remains NOT APPROVED; feature implementation respects the C.1 gate | Approved (as a statement) | `V1_SCOPE_DECISIONS.md` OD-8 | C.1 is not approved by this register or by Stage C **Stage D.2: CLARIFIED by Q-13 Option B (owner-approved).** The C.1 gate applies to playback-touching work. Independent UI and design work may proceed (freeze §13). C.1 itself remains NOT APPROVED. |
| OD-9 | Metadata-only YouTube integration does not satisfy the InnerTube objective | Approved (correction) | `V1_SCOPE_DECISIONS.md` OD-9 | Do not propose it as a substitute |
| D-N1 | Dedicated full-screen Now Playing experience | Approved (owner direction; requirements in `V1_UI_ARCHITECTURE.md` §5; shipped in `NowPlayingScreen.kt`) | Owner brief (Stage C); `V1_SCOPE_DECISIONS.md` D-N1 (wording predates approval); commit `1e40222` | Changes beyond the approved requirements need new approval |
| D-N2 | Top-level navigation: **Option B, standard bottom navigation with separate destinations** | **Owner direction (Stage C brief).** Shipped as Option B (`LunaApp.kt`, `NavigationBar`) | Owner brief; `V1_SCOPE_DECISIONS.md` D-N2 (still lists A and B as open, recorded as a conflict); `UI_AUDIT.md`; `MILESTONE_G_REPORT.md` | Stage B's tab proposal is withdrawn. Which destinations (N-1) is still open **Stage D:** five destinations confirmed in this order (freeze §3). Option B is the shipped bar type; the destination set changes from three to five. |
| D-N3 | Queue sheet included in V1 as part of playback controls | Recorded (V1 scope) | `V1_SCOPE_DECISIONS.md` D-N3 | Queue UI is in the F4/F7 scope |
| D-C1 | Sign-in wording: OAuth 2.0 with PKCE in an external browser, or user-issued credentials only; no WebView login; no cookie or session-token capture or reuse | Resolved (milestone E) | `V1_SCOPE_DECISIONS.md` D-C1; `COMPLIANCE.md` §5.2 | Governs any future sign-in |
| D-L1 | LRCLIB remote lyric lookup **off by default**, opt-in in Settings | Recorded (decision). Not yet built (remote is hard-coded off in `NowPlayingViewModel`) | `V1_SCOPE_DECISIONS.md` D-L1 | Build the Settings toggle (M2) |
| D-L2 | Negative lyric cache duration 7 days | Recorded (product choice); not built | `V1_SCOPE_DECISIONS.md` D-L2 | Build with the remote lyrics work |
| D-E2 | EQ screen states "applies to all audio; not bit-perfect" | Recorded (honesty requirement) | `V1_SCOPE_DECISIONS.md` D-E2 | Required text on the equaliser screen |
| D-P1 | Speed without pitch change by default (pitch 1.0). Pitch-shifting speed as an option deferred | Recorded (decision). Shipped behaviour matches | `V1_SCOPE_DECISIONS.md` D-P1; `playbackParametersFor` | Pitch control is Later (F-06) |
| POLICY-1 | Analytics, telemetry and crash reporting excluded from V1 | Policy (`COMPLIANCE.md` §8) | `COMPLIANCE.md` §8 | Not to be added without owner revisiting the policy |
| POLICY-2 | Native C/C++ excluded from V1 | Policy (`COMPLIANCE.md` §6) | `COMPLIANCE.md` §6 | Excludes DSP native, FLAC, USB, vibrafp |
| POLICY-3 | Remote code, signed remote packs, and remote listening-analysis services not in V1 | Policy (`MASTER_ROADMAP.md` §4; `V1_PRODUCT_SPECIFICATION.md` §4) | Those documents | Excludes F-61, F-103 |

## 2. Open owner decisions (need an answer)

| ID | Decision | Options and recommendation | Evidence and conflict | Implication if left open |
|---|---|---|---|---|
| **G8** | **Product name.** The code is "Luna" (`app_name`, `com.luna`, `AppIdentityEvidenceTest`). Docs, the branch name and the brief say "Macha" | Options: (a) keep Macha in docs and rename the code to Macha; (b) keep Luna in code and rename the docs and branch; (c) choose a new name. **No recommendation until the owner decides.** The rename was committed on this branch as `d2bd972` (2026-12-08) | `d2bd972` renamed the identity; `NOTICE.md` and `AndroidManifest.xml` changed in the same commit | Attribution text, store listing, licence notices and release names are uncertain. Stage C made no rename **Stage D: SUPERSEDED. OWNER-APPROVED: Macha** is the product identity (D-G8). See `MACHA_OWNER_DECISION_FREEZE.md` §2. The application ID migration is documented and not executed. |
| **N-1** | **Which destinations the bottom navigation shows** (D-N2 is Option B; the set is not yet defined) | (a) Current three: Library, Liked, Playlists. (b) Five: Library (with Songs, Albums, Artists segments), Search, Playlists, History, Liked. **Recommended: (b),** within the usual bottom-bar limit of five (to verify against the M3 navigation bar page) | Shipped: three (`LunaApp.kt`). Stage B proposed tabs; withdrawn | Affects S01, S02, S15, S16 placement **Stage D: SUPERSEDED. OWNER-APPROVED: five destinations, Library, Search, Playlists, History, Liked** (D-N1/D-N2; freeze §3). |
| **V-1** | **Colour scheme default:** Macha palette, or Android dynamic colour on API 31+ | Recommended: Macha palette by default; dynamic colour as a user option (Settings → Appearance) | `MainActivity` uses defaults; dynamic colour is on by default on Android 12+ (I-1) | Brand palette is not visible on modern devices **Stage D: SUPERSEDED. OWNER-APPROVED (D-V1):** manual and artwork-derived themes with a precedence rule; Macha palette is the fallback; Android dynamic colour is not applied automatically (freeze §4). |
| **V-2** | **Black (AMOLED) dark theme option** | Recommended: add as an option; keep dark as default | Contrast checked in Stage B (16.28 : 1 on black for onSurface) | Visual only **Stage D: SUPERSEDED. OWNER-APPROVED (D-V2):** manual AMOLED-friendly dark option (freeze §4). |
| **V-3** | **Light theme offered to users** | Recommended: not offered until every top-level screen has been reviewed in light mode | Scheme exists; no review | Visual only |
| **P-1 / D-P2** | **Speed steps and range.** Shipped chips 0.75, 1, 1.25, 1.5, 2 (service 0.5–2.0). D-P2 recommends 0.5–2.0 in 0.25 steps | Recommended: six chips 0.5, 0.75, 1, 1.25, 1.5, 2 (Stage B visual §5.3) | `NowPlayingPolicy.SpeedSteps`; `V1_SCOPE_DECISIONS.md` D-P2 | Chips do not match D-P2; D1 defect is tied to this **Stage D: SUPERSEDED. OWNER-APPROVED (D-P2):** seven steps 0.50, 0.75, 1.00, 1.25, 1.50, 1.75, 2.00; pitch 1.0 (freeze §5). |
| **D-H1** | **Play-count rule.** Proposal: 30 s or 50% of duration, whichever is shorter. Shipped: transition-based rule | Keep the shipped rule until decided, or adopt D-H1. A change alters what `play_count` and History mean | `V1_SCOPE_DECISIONS.md` D-H1; `PlayCountRule.kt`; `PendingPlayCount` | Affects F3 history and stats (F-43) **Stage D: SUPERSEDED. OWNER-APPROVED:** a play counts after 30 s or 50 % of duration, whichever comes first (freeze §6). Interpretations to confirm: freeze §6.3. |
| **D-H2** | Repeat-one history: a new row only when the threshold is met again on the loop | Open | `V1_SCOPE_DECISIONS.md` D-H2 | Affects history length |
| **D-H3** | "Clear history" removes history rows only; `play_count` is kept unless the user opts in | Recommended: as written | `V1_SCOPE_DECISIONS.md` D-H3 | Needed before S16 clear action |
| **D-E1** | EQ persistence: `EqProfileDao` for profiles; key-value store for active state; confirm DataStore | Recommended: DataStore for active state (already in use, `eq_state_v1`); DAO for named profiles | `DspSettingsStore`; `V1_SCOPE_DECISIONS.md` D-E1 | Named profiles need a DAO query only |
| **E-1** | Equaliser scope: presets, bass boost, enable first; band editor later | Recommended as stated | Stage B visual and screen spec S26–S27 | Band editor timing |
| **D-S1** | Sleep timer UI in the Now Playing overflow (V1) | Recommended: yes | `V1_SCOPE_DECISIONS.md` D-S1; service and tests exist | Feature is built but unreachable |
| **D-S2** | Navidrome/Subsonic as Stage B after F1–F6 acceptance | Recommended: yes | `V1_SCOPE_DECISIONS.md` D-S2; `ONLINE_SOURCE_STRATEGY.md` §3.1 (class B) | Server support is not in V1 |
| **D-S3** | Jellyfin after Navidrome | Recommended: yes, lower priority | `V1_SCOPE_DECISIONS.md` D-S3; `ONLINE_SOURCE_STRATEGY.md` §3.2 | Same |
| **D-M1** | minSdk 26 applied after C.1 closure, as its own PR | Recommended: as stated | `V1_SCOPE_DECISIONS.md` D-M1; `MASTER_ROADMAP` G2 | Code is 24; approved target is 26 **Stage D: SUPERSEDED. OWNER-APPROVED (D-M1):** minSdk 26 (freeze §8). Not applied in Stage D. Gating wording to confirm (Q-10). **Stage D.2:** under Q-13 Option B the change is not playback-touching. Q-10 remains open as a wording confirmation. |
| **G1 / C.1** | C.1 closure | **Owner only. NOT APPROVED. Not changed in Stage C** | `V1_SCOPE_DECISIONS.md` OD-8; `C1_STATUS_MILESTONE_E.md` | Blocks feature implementation (roadmap M2 and later) **Stage D.2:** still NOT APPROVED. Scope narrowed by Q-13 Option B to playback-touching work (freeze §13). |
| **G-E** | Observer-only playback-state listener for errors and buffering (I-7) | Recommended: approve as observer only (no change to playback decisions, counting, queue, focus) | `MACHA_UI_IMPLEMENTATION_ROADMAP.md` (Stage B) gate G-E | Playback errors remain silent |
| **G-F** | Missing files: hide them in the library view, or delete rows (I-5) | Recommended: hide by existence check, keep rows so playlists are not damaged | `MediaStoreScanner` never deletes | Ghost songs remain **Stage D: SUPERSEDED. OWNER-APPROVED (D-GF):** automatic removal only after a successful scan (freeze §7). Needs a Room migration, not performed in Stage D. |
| **G-G / D-L1 build** | Remote lyrics Settings toggle wording and disclosure text | Recommended: as in Stage B screen spec S33 | D-L1 | Remote lyrics remain unreachable |
| **V1-REC-1** | Local search in V1 | Recommended: yes (F-45) | Upstream: every project has search; Macha has none. Not one of the six approved features | Search remains absent |
| **V1-REC-2** | Albums and artists in V1 | Recommended: yes (F-46, F-47) | Data and DAOs exist; not in the six features | Browsing is song-only |
| **V1-REC-3** | Format info sheet in V1 | Recommended: yes (F-21) | `audioFormat` exists | None |
| **V1-REC-4** | Gestures on Now Playing in V1 | Recommended: only if D2 and back behaviour pass tests (F-32) | Mini-player swipe exists; Mochy and Vivi have gestures | Optional |
| **V1-REC-5** | Onboarding card and first-run permission flow | Recommended: yes, small (F-82) | Prompts only today | Permission state can be confusing |
| **V1-REC-6** | About and licences screen | Recommended: yes (F-89) | `NOTICE.md` and `LICENSE` exist; no screen | GPL practice and attribution |
| **V1-REC-7** | Local playlist export (M3U, CSV) in V1.x | Recommended: later in V1.x (F-40) | Upstream: Vivi, Echo, Mochy all export; local-only is compliant | None |
| **DEP-1** | Declared but unused dependencies: `shimmer` (1.3.1), `reorderable` (2.1.1), `material3-adaptive-navigation-suite` | Owner decision: remove, or adopt for a named purpose | `gradle/libs.versions.toml`; no module references them (Stage A/B verified) | Dependency hygiene. No change made in Stage C |
| **DEP-2** | Encrypted credential storage for Stage B servers (may need a dependency) | Owner decision when M5 starts | `ONLINE_SOURCE_STRATEGY.md` §3.1 (storage requirement) | Blocks M5 |
| **DEP-3** | Upgrade to match references (Media3 1.7.1, Compose 1.10+, Material3 alpha, Kotlin 2.3+) | **Not allowed for the references.** Any upgrade needs its own evaluation | Task constraint; `UPSTREAM_REUSE_AND_LICENCE_REPORT.md` §8 | None unless the owner asks |
| **PB-1** | Android Auto needs a `MediaLibraryService` in place of `MediaSessionService` (playback-service change) | Owner approval for a service change, after C.1 | `LunaPlaybackService.kt` uses `MediaSessionService`; no car app | Blocks F-26 |
| **PB-2** | Crossfade, AutoMix, gapless, silence skip, normalisation | Not approved (V1 spec §4). JioSaavn clauses E.4 and E.9 apply to any JioSaavn audio | `V1_PRODUCT_SPECIFICATION.md` §4; JioSaavn API policy | Gated |
| **PB-3** | Pitch control | D-P1 decision | `V1_SCOPE_DECISIONS.md` D-P1 | Later |
| **SRC-1** | InnerTube permitted route (express permission, partner agreement, or reviewed embedded-player route) | Owner to decide whether to seek one | `MASTER_ROADMAP` G7; `ONLINE_SOURCE_STRATEGY.md` §4 | Blocks F-90, F-92 |
| **SRC-2** | JioSaavn written authorisation or partner agreement | Owner to decide whether to seek one | `ONLINE_SOURCE_STRATEGY.md` §5; JioSaavn API policy (checked 2026-12-08) | Blocks F-93 |
| **SRC-3** | Evaluate the official Spotify Web API with user OAuth | Owner to approve a research task | Not yet evaluated (all three upstreams use cookie routes) | Blocks F-57 |
| **SRC-4** | Evaluate Apple ShazamKit SDK terms | Owner to approve a research task | V and M have ShazamKit modules; not evaluated | Blocks F-100 (official route only) |
| **SRC-5** | Last.fm: project API key and privacy review for scrobbling | Owner | Documented API; not evaluated | Blocks F-94 |
| **SRC-6** | Discord: official OAuth route only | Owner | Upstream Vivi uses a user token (not permitted) | Blocks F-96 |
| **SRC-7** | Online AutoEQ database terms | Owner, after a terms check | Upstream E and M fetch it online; terms not verified | Local import only until then |
| **LIC-1** | Vivi's JioSaavn module extra attribution rule | Legal view before any reuse | `jiosaavn/jiosaavn.md` in Vivi | Rejected until then |
| **LIC-2** | Echo backdrop library provenance (`Kyant0` URL does not resolve) | Verify before any reuse | Echo `ui/component/backdrop/` header | Deferred |
| **LIC-3** | Macha's own DSP provenance vs Echo's `dsp-core` (filenames match; content differs) | Owner to accept the RBJ-cited origin, or request a review | `8b5c1ba` scaffold; Stage A G-6 | Open question on record |
| **LIC-4** | Bundled third-party licence compatibility (Mochy's GPL-2 JamesDSP component; libFLAC; libusb) | Not for V1 (native excluded). Keep rejected | Mochy `third_party/` | None in V1 |
| **FEAT-1** | Music download and offline playback of streamed audio | **Not permitted** for streamed sources; local files need no download | Class E; `ONLINE_SOURCE_STRATEGY.md` §1 | Not planned |
| **FEAT-2** | In-app APK updater | Owner decision: not suitable for V1 (policy and security); if wanted, a store-based update path | Vivi and Mochy have updaters; Vivi disables install permission in its F-Droid variant | Not planned |
| **FEAT-3** | Crash reporting or analytics | Excluded by `COMPLIANCE.md` §8 unless the owner revisits the policy | POLICY-1 | Not planned |
| **FEAT-4** | Light theme as a user option | See V-3 | — | — |
| **FEAT-5** | Localisation (multi-language) | Owner decision for V1.x | Macha has no locale folders; upstreams are multilingual | English only |

## 3. Technical decisions taken in Stage C (no owner approval needed; reversible)

| ID | Decision | Basis |
|---|---|---|
| T-1 | Stage B's tab-based navigation proposal is withdrawn in favour of Option B | Owner direction (D-N2). Documentation correction |
| T-2 | Use Material 3 stable components and guidance; do not adopt alpha APIs | Task constraint (no upgrades to match references) |
| T-3 | Do not reuse React Bits code; use motion concepts only, rebuilt in Compose | Commons Clause in its licence (`LICENSE.md`) |
| T-4 | Do not reuse Uiverse code; inspiration only | Per-element licences not verified |
| T-5 | Reject all three upstream JioSaavn modules | Class E; JioSaavn policy (checked 2026-12-08) |
| T-6 | Reject the Discord user-token gateway | Undocumented user-token use |
| T-7 | Reject the vibrafp recognition library | README states it implements Shazam's algorithm |
| T-8 | Reject the JamesDSP EEL2 component | Ships a GPL-2 licence; scripting security risk |
| T-9 | Adapt only GPL-3.0 components, with headers kept and manifest entries | `NOTICE.md`; `UPSTREAM_REUSE_AND_LICENCE_REPORT.md` §7 |
| T-10 | Keep the existing DSP biquad and parametric EQ (Macha-owned; public formulas cited) | Scaffold commit `8b5c1ba`; no upstream import recorded |
| T-11 | Keep Haze 1.1.1, Coil 3.0.4, Compose BOM 2024.12.01; no dependency change | Task constraint |
| T-12 | Correct conflicting documents as listed in `MACHA_MASTER_PRODUCT_ROADMAP.md` §14 | Verified contradictions |

## 4. Facts that changed or were corrected (for the owner's awareness)

| Item | Earlier statement | Verified now |
|---|---|---|
| D-N2 | Open (A recommended) in `V1_SCOPE_DECISIONS` and `V1_UI_ARCHITECTURE` §3 | Owner direction: Option B |
| Queue remove | Earlier memory said it had no UI | Wired (`NowPlayingScreen.kt`, close icon per row calls `removeFromQueue`) |
| EQ persistence | `V1_PRODUCT_SPECIFICATION` F6: in memory only | Persisted (`eq_state_v1`) |
| Product name | Stage A and B: "Macha" | Code: "Luna" (commit `d2bd972`) |
| minSdk | "Approved 26" in some documents | Approved target 26; code 24 |

## 5. Next actions for the owner

> Stage D: items 1, 2, 3 and 5 (G-F) are decided in section 6. Remaining actions are the Q-1 to Q-12 questions in `MACHA_OWNER_DECISION_FREEZE.md` §11, and the C.1 decision.

1. Answer **G8** (product name) first. Naming affects attribution, store text and notices.
2. Answer **N-1** (bottom destinations) and **V-1** (colour default).
3. Answer **P-1** (speed steps) and **D-H1** (play-count rule).
4. Approve or defer each **V1-REC** item.
5. Decide **G-E** and **G-F** (playback observer; deleted files).
6. Decide **DEP-1** (unused dependencies) and **DEP-2** (credential storage, before M5).
7. Confirm **C.1** status separately. Stage C did not change it.

## 6. Stage D decisions (OWNER-APPROVED, 2026-12-08)

Recorded in `MACHA_OWNER_DECISION_FREEZE.md`. These are not reopened here. Interpretations that need confirmation are listed in freeze §6.3 and §7.3–7.4.

| ID | Decision | Status | Section |
|---|---|---|---|
| D-G8 | Product identity is Macha (public name, app name, docs, UI). Application ID migration documented, not executed | OWNER-APPROVED | freeze §2 |
| D-N1 / D-N2 | Five bottom destinations in order Library, Search, Playlists, History, Liked (Option B). Full-screen Now Playing kept | OWNER-APPROVED | freeze §3 |
| D-V1 / D-V2 | Artwork-derived and manual themes with precedence; Macha palette fallback; no automatic Android dynamic colour; AMOLED dark option | OWNER-APPROVED | freeze §4 |
| D-P2 | Speed 0.50 to 2.00 in 0.25 steps (seven values); pitch 1.0 | OWNER-APPROVED | freeze §5 |
| D-H1 | Play counted after 30 s or 50 % of duration, whichever comes first | OWNER-APPROVED | freeze §6 |
| D-GF | Missing files removed automatically after a successful scan only | OWNER-APPROVED | freeze §7 |
| D-M1 | Minimum Android API 26 (not applied in Stage D) | OWNER-APPROVED | freeze §8 |
| C.1 | Closure | **NOT APPROVED** (unchanged) | freeze §13 |
| Q-13 | C.1 gate scope | **OWNER-APPROVED: Option B.** C.1 gates playback-touching work only. Independent UI and design work may proceed. C.1 approval itself unchanged | Owner (Stage D.2). Freeze §13 |

Still open after Stage D.2 (Q-13 is closed by owner Option B; R-1 was added by Stage D.1): D-H2 (repeat-one history), D-H3 (clear history keeps play counts), V-3 (light theme offered), Albums and Artists segments in Library, Phase 2 application ID timing, D-M1 gating wording, DEP-1, DEP-2, SRC-1 to SRC-7, LIC-1 to LIC-4. See freeze §11.
