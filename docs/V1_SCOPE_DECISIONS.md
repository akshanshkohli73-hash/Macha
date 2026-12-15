# V1 scope decisions

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

Status: decisions log for the V1 specification. Each row says who decided, what was decided, and what is still open. Nothing here authorises implementation. C.1 is NOT APPROVED.

## 1. Owner-approved decisions

| ID | Decision | Date and source | Notes |
|---|---|---|---|
| OD-1 | Macha is a **hybrid** Android music player: complete local experience, supported online sources, optional user-owned servers, one unified experience | Owner, milestone D brief | Not reduced to an offline player |
| OD-2 | V1 approved features: likes and favourites, playlist management, listening history, playback controls (shuffle, repeat, speed), lyrics experience, equalizer and audio settings | Owner, milestone D brief | Approval does not mean production-ready. Readiness is in `V1_IMPLEMENTATION_PLAN.md` §3 |
| OD-3 | **YouTube / InnerTube is deferred from V1 implementation, not removed from product vision.** It remains a separately documented future objective | Owner, correction to milestone D | The earlier wording "later" was a misreading and is withdrawn |
| OD-4 | **JioSaavn fallback remains an original product goal**, subject to a legitimate integration path | Owner, correction to milestone D | Not withdrawn |
| OD-5 | Minimum Android version target: **API 26** | Owner, milestone D brief | Not yet applied. `minSdk` is still 24 **Stage D:** D-M1 OWNER-APPROVED as API 26 (freeze §8). Not applied yet. |
| OD-6 | No YouTube OAuth and no YouTube playlist screens in V1 | Owner, milestone D brief | Consistent with OD-3 |
| OD-7 | Do not start FloatingNav, a redesigned Now Playing or a redesigned mini-player | Owner scope lock (earlier) | Requirements may be documented; builds stay gated |
| OD-8 | C.1 remains NOT APPROVED. Feature implementation respects the C.1 gate | Owner, milestone D brief | No approval is given or implied **Stage D.2: CLARIFIED by Q-13 Option B (owner-approved).** The C.1 gate applies to playback-touching work. Independent UI and design work may proceed. C.1 itself stays NOT APPROVED. |
| OD-9 | Metadata-only YouTube integration does **not** satisfy the InnerTube objective | Owner, correction | Recorded so it is not proposed as a substitute |

## 2. Decisions proposed for owner approval

These are recommendations. Each needs an explicit answer before its feature is built.

| ID | Topic | Recommendation | Why it needs a decision |
|---|---|---|---|
| D-H1 | Play-counting threshold | Record a play after 30 s audible or 50 % of duration, whichever is shorter | Changes what `play_count` and History mean **Stage D: OWNER-APPROVED** as 30 s or 50 % of duration, whichever comes first (the shorter of the two). Interpretations to confirm: freeze §6.3. |
| D-H2 | Repeat-one history | A new row only when the threshold is met again on the loop | Affects History length **Stage D: open** (freeze Q-2). |
| D-H3 | Clear history and play counts | Clear history rows only; `play_count` is kept unless the user opts in | Destructive action design **Stage D: open** (freeze Q-3). |
| D-P1 | Speed and pitch | Speed without pitch change by default (pitch 1.0). Pitch-shifting speed as an option is deferred | Changes perceived behaviour |
| D-P2 | Speed range | 0.5× to 2.0×, 0.25× steps | Product choice **Stage D: OWNER-APPROVED** with seven values: 0.50, 0.75, 1.00, 1.25, 1.50, 1.75, 2.00. Pitch 1.0 (freeze §5). |
| D-E1 | EQ persistence store | Use the existing `EqProfileDao` (Room) for profiles, and a small key-value store for the active state. Confirm whether DataStore is in the catalogue before choosing | Adds a persistence path |
| D-E2 | EQ and bit-perfect messaging | State "applies to all audio; not bit-perfect" on the screen | Honesty requirement |
| D-L1 | LRCLIB remote lookup default | **Off** by default, opt-in in Settings | Privacy default. Sends title and artist to a third party |
| D-L2 | Negative lyric cache duration | 7 days | Product choice |
| D-N1 | Now Playing build approval | Approve the requirements in `V1_UI_ARCHITECTURE.md` §5 before any build | Owner scope lock applies |
| D-N2 | Top-level navigation | Option A: tabs inside Library (Songs, Liked, Playlists, History). Option B: a standard Material bottom bar. Recommended: **A** for V1 (**superseded by owner direction, Stage C: Option B**; destination set open, see `MACHA_OWNER_DECISION_REGISTER.md` N-1) | A bottom bar is close to the FloatingNav the owner locked out, so the owner must choose **Stage D: OWNER-APPROVED** as five destinations: Library, Search, Playlists, History, Liked (freeze §3). Option A is superseded. |
| D-N3 | Queue sheet | Included in V1 as part of playback controls | Adds a surface |
| D-S1 | Sleep timer UI | Recommended in V1 Now Playing overflow menu | Not in the six approved features |
| D-S2 | Navidrome/Subsonic in V1 | Recommended as V1 Stage B after F1–F6 acceptance | The product identity includes servers, but the six features do not |
| D-S3 | Jellyfin in V1 | Stage B after Navidrome | Lower priority |
| D-M1 | `minSdk` change timing | Apply after C.1 closure, as a separate PR, before feature work | Owner approval needed; `minSdk` change is restricted in this milestone **Stage D: OWNER-APPROVED** minSdk 26 (freeze §8). Application gated per freeze Q-10. **Stage D.2:** Q-10 wording still open. Under Option B the change is not C.1-gated. |
| D-G8 | Product identity | Macha (public, app, docs, UI). Application ID migration documented, not executed | OWNER-APPROVED (Stage D). Freeze §2 |
| D-V1 / D-V2 | Visual theme | Artwork-derived and manual themes with precedence; Macha palette fallback; AMOLED dark option; no automatic Android dynamic colour | OWNER-APPROVED (Stage D). Freeze §4 |
| D-GF | Deleted files | Automatic removal only after a successful scan; no removal on failed, denied or partial scans | OWNER-APPROVED (Stage D). Freeze §7 |
| D-C1 | `COMPLIANCE.md` §5.2 wording | **Resolved (milestone E).** §5.2 amended: official OAuth 2.0 with PKCE in an external browser, or user-issued credentials only. No WebView login, no cookie or session-token capture or reuse. New §5.5 (credential storage) and §5.6 (sync). Full decision: `ACCOUNT_AUTH_ARCHITECTURE.md`. Two product trade-offs stay open for the owner: Q1 (account or sync in V1; recommendation no) and Q2 (store a Subsonic server password when no API key exists; recommendation yes, encrypted and visible) |

## 3. Policy conflict (resolved in milestone E; see status note)

`docs/COMPLIANCE.md` §5.2 currently says Macha opens "the provider's real login page" and stores "only the session token the provider returns, in private app storage, exactly as Mochy documents".

The owner's brief for this milestone forbids token theft and session-cookie reuse. The two statements can conflict in practice. The conflict matters for any future login-based source.

Recommendation:

1. Amend §5.2 so that Macha uses only **official OAuth flows** and **documented API keys or user-issued server tokens**.
2. Do not store cookies from any provider's web session.
3. Do not implement a WebView login for a music service unless the provider documents it as a supported third-party sign-in.

**Status (milestone E):** resolved independently in `docs/ACCOUNT_AUTH_ARCHITECTURE.md`. `COMPLIANCE.md` §5.2 is amended to match, because the old wording conflicted with the access-rule policy and left the conflict open. Only the product trade-offs Q1 and Q2 remain for the owner. The original recommendation is kept below for the record.

## 4. Deferred decisions (not needed for V1)

| Topic | Deferred until |
|---|---|
| Android Auto integration | Stage C, after album and artist browse exist |
| Home-screen widgets | Post-V1 |
| Casting | Post-V1, needs a platform and SDK review |
| Last.fm scrobbling | Post-V1, after the API terms are checked |
| Google Drive backup | Post-V1. Needs an owner-registered OAuth client and privacy review |
| Local backup and restore | Post-V1. Needs a schema-export and migration plan first |
| Upgrades: Kotlin, AGP, Media3, Room, Haze | Separate evaluations, each with its own evidence. Not bundled with features |
| Smart playlist rules | Post-V1. Needs a rule design |
| Recommendations shelf | Post-V1 |

## 5. Unresolved questions

1. Does the owner want InnerTube playback as a product feature even if the only permitted route is a formal agreement with YouTube, which the owner may not be able to obtain? If not, the objective should be recorded as "unsupported unless an agreement exists".
2. Does JioSaavn offer any partner programme that Macha could apply to? Not established in this milestone. The published API policy says access requires credentials issued by JioSaavn.
3. Which official music services beyond YouTube and JioSaavn should be evaluated for the online-source tier (see `ONLINE_SOURCE_STRATEGY.md` §5)?
4. Is API 26 CI coverage required before the minSdk change, or after? Recommended: before.

## 6. Explicit approval requirements

No work in the following list starts without a recorded owner approval:

- any change to `minSdk`, Gradle or dependency versions;
- any build of Now Playing, the mini-player, FloatingNav or top-level navigation;
- any new network source or any change to `COMPLIANCE.md`;
- any YouTube, InnerTube or JioSaavn code, including a stub;
- approval of C.1 (owner only).
