# Master roadmap

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

Status: **revised to the owner-approved direction (milestone D and its correction).** Planning only. No phase after M0 starts without owner approval. **C.1 is NOT APPROVED**, and C.1 closure is the first gate. **Stage D.2:** the C.1 gate scope is OWNER-APPROVED Option B: C.1 gates playback-touching work only (freeze §13). The earlier "no feature implementation" wording is superseded for scope. C.1 approval is unchanged.

Detailed tasks, dependencies and effort: `V1_IMPLEMENTATION_PLAN.md`. Scope and decisions: `V1_SCOPE_DECISIONS.md`. Product: `V1_PRODUCT_SPECIFICATION.md`.

## 1. Direction

Macha is a hybrid music player: a complete local experience, supported online sources, optional user-owned servers, one unified experience. The owner has retained two product objectives that are deferred from V1 implementation (not removed):

- **YouTube / InnerTube integration** (catalogue, search and playback). No permitted route exists today. Metadata-only integration does not satisfy this objective.
- **JioSaavn catalogue and fallback.** No permitted route exists today. Requires written authorisation from JioSaavn.

Minimum Android version: **API 26** (target approved, not yet applied).

## 2. Gates

| Gate | Status | Blocks |
|---|---|---|
| **G1: C.1 approval** (owner) | **NOT APPROVED** | All feature implementation **Stage D: remains NOT APPROVED.** **Stage D.2:** scope narrowed by Q-13 Option B to playback-touching work. Approval still NOT given. |
| **G2: minSdk 26 decision** (owner) | Approved as target; not applied | Removal of API 24–25 code; API 26 CI **Stage D: OWNER-APPROVED** (D-M1, API 26). Not applied in Stage D (freeze §8). |
| **G3: Now Playing approval** (owner, D-N1) | Requirements documented; build gated | Lyrics tab, controls surface, like in Now Playing |
| **G4: Navigation decision** (owner, D-N2) | Option B: standard bottom navigation with separate destinations (owner direction, Stage C); destination set open (N-1) | Any new screen **Stage D:** five destinations in order (D-N2; freeze §3). |
| **G5: History and lyrics policy** (owner, D-H*, D-L*) | Recommended defaults documented | F3 and F5 behaviour **Stage D:** D-H1 OWNER-APPROVED. D-H2 and D-H3 remain open (freeze §11). |
| **G6: Compliance wording** (owner, D-C1) | Recommended amendment to `COMPLIANCE.md` §5.2 | Any login-based source |
| **G7: Legitimate route for InnerTube / JioSaavn** (owner) | None available | Any YouTube or JioSaavn playback code |

## 3. Phases

### Phase 0: C.1 closure (prerequisite) **Stage D.2:** prerequisite for playback-touching phases only (Option B).

Close D2, D5, D6, D7, D8, D9, D10 and D15 with evidence, and make API 34 repeat runs stable. Commit and push the remediation work. Owner approves C.1.

Exit: owner approval of C.1 (G1). Not an agent decision.

### Phase 1: Foundation (after G1) **Stage D.2:** UI and design foundation may proceed without C.1 (Option B). Playback-touching foundation waits for G1.

- minSdk 26 as a separate PR, with API 26 CI (M0.2–M0.3).
- Room schema export, DAO tests, playback state for shuffle, repeat and speed, pitch fix, speed persistence (M1).

Exit: DAO tests green; pitch check recorded; schema JSON committed.

### Phase 2: Likes and playlists (F1, F2)

Liked screen, like toggles, playlist create, rename, delete, add, remove, reorder, play. Duplicate-add no-op. (M2.)

Exit: acceptance A1.* and A2.* gates passed.

### Phase 3: Listening history (F3)

Threshold-based history with real duration and completion, repeat-one rule, clear history, History screen. (M3.)

Exit: A3.* gates passed. Owner has approved D-H1–D-H3.

### Phase 4: Playback controls (F4)

Shuffle and repeat controls, speed control without pitch change, queue sheet. (M4.)

Exit: A4.* gates passed, including the pitch and notification device checks.

### Phase 5: Now Playing (F7, gated by G3)

Now Playing screen with transport, state presentation, like, speed, queue entry and overflow. Built only after owner approval. (M5.)

Exit: owner approval of the built screen against `V1_UI_ARCHITECTURE.md` §5.

### Phase 6: Lyrics (F5)

Lyrics view with all states, remote lookup setting (default off), negative cache, manual lyrics. (M6.)

Exit: A5.* gates passed.

### Phase 7: Equalizer and audio settings (F6)

EQ persistence, profiles, AutoEQ import, EQ screen, audibility check on API 26 and 34. (M7.)

Exit: A6.* gates passed.

### Phase 8: V1 release readiness

Full acceptance mapping, README "Inspired by" section, documentation status tidy-up, release approval. (M8.)

Exit: owner release approval (M8.4).

### Stage B: User-owned servers (after V1 release approval)

Credential store, Navidrome (Subsonic API), Jellyfin (API key preferred), and the identity-matched fallback between local files and the user's own server copies. (`ONLINE_SOURCE_STRATEGY.md` §3 and §7.)

Exit: owner approval of each provider, with its auth, privacy and licence entry in `docs/`.

### Stage C: Deferred integrations (retained objectives and platform work)

Each item has a stated blocker. None starts without its blocker resolved.

| Item | Blocker | Note |
|---|---|---|
| **YouTube / InnerTube playback and catalogue** (retained objective) | G7: express permission (R1), partner agreement (R2), or a reviewed embedded-player route (R3). Otherwise unsupported (R4) | Metadata-only work is not this objective. The embedded-player route does not give Macha's EQ or lyric sync access to the audio |
| **JioSaavn catalogue and fallback** (retained objective) | G7: written authorisation under JioSaavn's API policy | No reverse-engineered endpoints or stream decryption |
| Spotify, Apple Music, Deezer, Tidal, Plex | Official terms checks (`ONLINE_SOURCE_STRATEGY.md` §6) | Not verified in this milestone |
| YouTube Data API metadata with OAuth (own playlists) | Owner decision | Metadata only; quota limited; does not satisfy the playback objective |
| Android Auto media browse | Album and artist browse; Car App Library check | Media3 browse tree, tested with the Desktop Head Unit |
| Home-screen widgets | Post-V1 | — |
| Crossfade, ReplayGain, gapless work | Owner decision (playback refactor exclusion) | — |
| Smart playlist rules | Rule design | `isSmart` has no behaviour today |
| Recommendations shelf | Owner decision | `OnDeviceRecommender` exists, unit-tested |
| Sleep timer UI | D-S1 | Service exists |
| Backup (local, Google Drive) | Schema plan; owner-registered OAuth client; privacy review | `allowBackup=false` today |
| Last.fm scrobbling | API terms review | — |
| Dependency upgrades (Media3, Room, Kotlin, Haze) | Separate evaluation with evidence | Not bundled with features |

## 4. Owner-gated (not planned unless approved)

| Item | Status |
|---|---|
| FloatingNav | Owner scope lock |
| Mini-player redesign | Owner scope lock |
| Full-screen Now Playing **redesign** (distinct from the V1 Now Playing requirements in Phase 5) | Owner scope lock |
| Original Macha artwork changes | Owner scope lock |
| Native code (EEL2/JSFX, native FLAC, USB DAC) | COMPLIANCE §6 (no C/C++ in V1) |
| Analytics and crash reporting | COMPLIANCE §8 |
| Remote code or signed remote packs | Not in V1 |
| Remote listening-analysis services | Not adopted (sends listening data off device) |

## 5. Dependency summary

```
G1 C.1 ──► Phase 1 ──► Phase 2 ──┬──► Phase 3 (history) (Stage D.2: this gate applies to playback-touching phases only)
                                 ├──► Phase 4 (controls) ──► Phase 5 (Now Playing, G3)
                                 │                                  │
                                 ├──► Phase 6 (lyrics) ◄────────────┘ (tab)
                                 └──► Phase 7 (EQ)
                       Phases 2–7 ──► Phase 8 ──► V1 release approval ──► Stage B
Stage C items: each waits on its own blocker (G7 for YouTube and JioSaavn).
```

Phases 2, 3, 4 and 7 can run in parallel after Phase 1, subject to G4 (navigation). Phase 5 is the shared integration point.

## 6. Realism notes

- V1 (Phases 1–8) is estimated at 56–90 engineer-days (`V1_IMPLEMENTATION_PLAN.md` §6). Estimates are not measurements.
- Stage B adds 20–35 days (estimate).
- The YouTube and JioSaavn objectives may never be deliverable. This roadmap does not promise them. It keeps them open and states the route that would unlock each one.
