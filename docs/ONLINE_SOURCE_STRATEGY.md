# Online source strategy

Status: **planning document. No provider is implemented.** Supersedes the strategy sections of `ONLINE_MUSIC_ARCHITECTURE.md`. Written after the owner's correction: InnerTube and JioSaavn remain product objectives, deferred until a legitimate path exists. Nothing here designs a workaround.

> **Update (milestone E, D-C1):** the login wording in `COMPLIANCE.md` §5.2 is amended. Macha uses official OAuth with PKCE in an external browser, or user-issued credentials. It does not store provider login-page session tokens. The sign-in model is in `ACCOUNT_AUTH_ARCHITECTURE.md`. Any earlier mention in this document of a login-page route is superseded.

## 1. Principles

1. **Local playback is the core.** Online sources are optional, separately enabled, and never required for V1.
2. **Only documented, permitted access.** An integration uses an official API, a documented user-owned server API, or a licensed service's documented third-party route. Undocumented endpoints, scraping, anti-bot handling, token or cookie reuse, stream decryption, and access-control circumvention are excluded (COMPLIANCE §5.1–5.2).
3. **Honest availability.** If a source cannot play, Macha does not show a play control for it. A source that offers only metadata is labelled as metadata-only and is not described as satisfying a playback objective.
4. **Provider isolation.** Playback never depends on a provider's internals. Providers resolve playable items; the playback service plays them.
5. **Documented integrations.** Each integration records its API, licence, authentication and privacy implications before work begins (COMPLIANCE §4, §5.4).

## 2. Classification

| Class | Meaning | Examples | Allowed in Macha |
|---|---|---|---|
| **A. Official API, playback permitted** | Documented, with a stated right to play or stream in third-party apps | Subsonic/OpenSubsonic and Jellyfin on a server the user runs (see class B) | Yes |
| **B. User-owned server** | The user runs the server and holds the content; Macha talks to a documented API with the user's credentials | Navidrome (Subsonic API), Jellyfin | Yes (V1 Stage B) |
| **C. Official API, metadata or user data only** | Documented API that does not permit playback in Macha | YouTube Data API v3 (search, public metadata, the user's own playlists with OAuth) | Yes for metadata only. **Does not satisfy a playback objective** |
| **D. Licensed service, documented third-party route** | The service documents a route for third-party playback, under its own agreement | To be evaluated per service (§5) | Only after a written agreement or documented SDK terms |
| **E. Undocumented, restricted or circumvention** | Undocumented endpoints, scraping, anti-bot handling, cookie or token reuse, decryption | InnerTube clients (for playback), JioSaavn stream decryption, Spotify `sp_dc` cookie route | **No** unless the owner obtains express permission or a formal agreement (§4, §5) |

## 3. Supported integrations (recommended for V1 Stage B)

### 3.1 Navidrome and Subsonic / OpenSubsonic (class B)

- **API:** Subsonic REST API (version 1.16.1 is the reference used by Mochy; verify the current version and OpenSubsonic extensions against the official documentation before implementation).
- **Authentication:** The Subsonic API supports a token-and-salt scheme (a salted hash of the password per request), which avoids sending the plain password. Plain-password authentication exists in the same API and must **not** be used. The user supplies the server URL and credentials.
- **Storage:** Credentials in an encrypted store. Never in logs, exports, screenshots or the repository.
- **Transport:** HTTPS by default. Cleartext HTTP is allowed only with an explicit user acknowledgement that the connection is not private.
- **Playback:** the server's streaming endpoint, with the user's own content. Transcoding settings are the server's; Macha reports the actual format it receives (COMPLIANCE §7).
- **Privacy:** requests go only to the user's server. No third-party analytics.
- **Maintenance:** stable, widely deployed API. Compatibility tests need a server instance (a Navidrome container in CI, or a documented manual test).

### 3.2 Jellyfin (class B)

- **API:** Jellyfin's documented REST API (verify endpoints against the official API reference before implementation).
- **Authentication:** Two documented routes, both using the `Authorization: MediaBrowser ...` header. (a) An **API key** created by the user in the server dashboard, sent as `MediaBrowser Token="..."`. (b) **Username and password** via the `AuthenticateByName` endpoint, which returns an access token. Per the recent API notes found during research, legacy query-parameter and `X-Emby-Token` forms are not supported in Jellyfin 12.0 and must not be used.
- **Recommendation:** prefer an API key the user creates for Macha, so the account password is not stored. If password login is offered, store only the returned token, never the password.
- **Storage and privacy:** as for Navidrome.
- **Maintenance:** documented and versioned. Verify the server version range supported before release.

Both B-class integrations are **the only online playback sources the strategy recommends for V1 Stage B**. Both are user-owned, so Macha does not distribute or proxy copyrighted audio.

## 4. YouTube and YouTube Music

### 4.1 Objective (retained)

YouTube / YouTube Music integration, including catalogue, search and playback, **is a retained product objective**. It is deferred from V1 implementation only.

### 4.2 What the official route allows (class C)

Verified from the official policy and API documentation, fetched in this series of research:

- The YouTube Data API v3 provides video and playlist metadata, search, and the user's own playlists with OAuth 2.0. API keys cover public reads. Quota is 10,000 units per project per day by default; `search.list` is capped at 100 calls per day (`developers.google.com/youtube/data/determine_quota_cost`).
- There is no official YouTube Music API. YouTube Music playlists are YouTube playlists.
- Watch History and Watch Later cannot be read through the API.
- The official API does not return audio stream URLs.
- The developer policies prohibit downloading, caching or offline storage of audiovisual content, separating audio and video components, background players, and scraping. They also prohibit undocumented APIs without express permission and reverse engineering of the services (`developers.google.com/youtube/terms/developer-policies`).

**Conclusion:** the official route gives metadata and the user's own playlists. It does not give playback in Macha. Metadata-only integration therefore does **not** satisfy the owner's objective and is not presented as doing so.

### 4.3 What InnerTube is (research, not a recommendation)

- InnerTube is YouTube's internal, undocumented API. Third-party clients that use it are not supported or endorsed by Google (for example, the `ytmusicapi` project documents this itself).
- **Unofficial technical capability:** it can return catalogue and stream-related data that the official API does not. Reference projects in this research use it (Vivi and Echo, `innertube/` modules). Their code is not evidence of permission.
- **Officially permitted functionality:** none for playback. The policy requires express permission for undocumented APIs.
- **Technical limitations:** the client identities and request requirements change without notice, responses are tied to request context, and playback URLs expire. The reference projects also include anti-bot handling, which Macha must not reproduce (COMPLIANCE §5.1).
- **Maintenance risk:** high. Breakage is likely at any time, independent of any work Macha does.
- **Authentication implications:** InnerTube-based signed-in features reuse a browser session. That is session-cookie reuse and is excluded. Signed-in data via the official API uses OAuth 2.0.

### 4.4 Legitimate routes that could unlock the objective

Each route needs an owner decision. None is available today.

| Route | What it could give | Status |
|---|---|---|
| **R1. Express written permission from YouTube** for specific undocumented or restricted use | Possibly playback in Macha | Unknown. The policy provides a request form for items that need prior written approval. Not requested in this milestone |
| **R2. Formal partner or licensing agreement** with YouTube or YouTube Music | Playback and catalogue, under agreed terms | Unknown. Requires a business process the owner would run |
| **R3. Official embedded player** (documented playback surface) | Playback inside a web view, under YouTube's embed terms | Needs review. Two limits are likely: background and audio-only playback restrictions in the developer policies, and no access to the audio pipeline. Because the player runs in its own surface, **Macha's EQ and lyric sync cannot process that audio.** Not evaluated in detail |
| **R4. Stay unsupported** | None | The fallback if R1–R3 do not succeed. The objective is then recorded as unmet, not dropped |

### 4.5 What can be delivered for YouTube now

- Metadata-only search and the user's own playlists (class C), clearly labelled.
- Nothing that plays YouTube audio.

### 4.6 Excluded routes

- Any InnerTube client for playback, including client identities, PoToken generation and bot-detection mitigation (reference: Vivi `utils/potoken/`, `utils/BotDetectionMitigator.kt`).
- Any third-party broker that holds YouTube credentials on the user's behalf. The developer policies forbid sharing API credentials with third parties and restrict access by other means. (Discovered in the earlier research: a hosted service that offers "YouTube Music without a developer account" by holding credentials. Rejected.)
- Cookie or header copying from a browser session.

## 5. JioSaavn

### 5.1 Objective (retained)

JioSaavn catalogue and fallback playback **remains an original product goal**. It is deferred until a legitimate path exists.

### 5.2 What the published policy says

JioSaavn's API policy (`jiosaavn.com/corporate/api-policy`, updated 11 August 2026) states that its API is private and restricted to JioSaavn and its licensed affiliates. It states that no right of access is granted to developers, and that access without credentials JioSaavn issued is "Unauthorised Use" and "circumvention of technological protection measures". Its definition of API includes streaming URLs and undocumented endpoints.

**Conclusion:** there is no public developer route to JioSaavn audio. The only route the policy describes is a written authorisation or affiliate agreement with JioSaavn.

### 5.3 Reference implementations (classification only)

- Vivi's JioSaavn module decrypts stream URLs with a hard-coded key. Class E. Excluded.
- Mochy describes its module as plain AAC without DRM. That is its own claim. It does not change the access-control position under JioSaavn's policy. Class E. Excluded.
- Third-party, self-hosted "unofficial API" projects that wrap internal endpoints and media decryption (for example, `jiosaavn-api` on public listings) are class E. Excluded. Their existence is not evidence of permission.

### 5.4 Route

1. Ask whether JioSaavn offers a licensed affiliate or partner arrangement for a product like Macha. Owner action. Not attempted in this milestone.
2. If yes: implement only the endpoints named in the agreement, behind the provider interface, with the agreement's terms in `docs/`.
3. If no: the objective is recorded as unmet.

### 5.5 Fallback experience

A JioSaavn fallback cannot be delivered in V1 or Stage B without §5.4 step 2. This is stated plainly; the strategy does not offer an unofficial substitute.

## 6. Other services (to evaluate, not verified in this milestone)

These services were named in research or by the owner's product goals. None has been verified against current official documentation in this milestone. Each needs a documented check before any roadmap commitment.

| Service | Possible class | What to check |
|---|---|---|
| Spotify | C (Web API metadata) and D or E for playback | Official Web API terms; whether third-party native apps may stream; SDK terms. Mochy's `sp_dc` route is class E and excluded |
| Apple Music (MusicKit) | D | Developer token and user token requirements; whether Android playback is supported for third parties |
| Plex | B-like (user-owned server) | Official API and token policy for third-party clients |
| Deezer | D or E | Official API terms; reference projects use unofficial routes, which are excluded |
| Tidal | D or E | Official API status; reference projects use third-party endpoints, which are excluded |
| Google Drive | Backup only, not playback | OAuth scope, privacy and owner-registered client |
| Last.fm | Scrobbling only | Official API key and session auth, terms review |

## 7. Fallback strategy (what can be legitimately delivered)

| Fallback | Legitimate? | Usefulness | Notes |
|---|---|---|---|
| **Local file → user's own server copy** of the same track | Yes (both copies belong to the user) | High for users with a server | Match by ISRC or MusicBrainz ID where present, otherwise by normalised title, artist, album and duration. A mismatch is not played |
| **Server A → Server B** (two user servers) | Yes | Medium | Same matching rules |
| **Online source → local file** | Yes, if the user owns the file | Medium | Only when the user has a local copy |
| **Official-metadata fallback** (for display only) | Yes | Low | Labels as metadata. Does not count as playback |
| **YouTube or JioSaavn fallback** | **Not in V1 and not in Stage B** | — | Waits for §4.4 or §5.4 |

Rules for every fallback:

- Only between sources the user has enabled and authorised.
- Never silently switch between a playable source and a metadata-only source.
- The UI shows which source is playing (a source label on Now Playing, once Now Playing is approved).
- No audio is cached from a streaming source in V1 (offline download is deferred).

## 8. Provider interface (planning sketch)

Conceptual only; no code is written in this milestone.

- **Capabilities:** each provider declares `search`, `browseAlbums`, `browsePlaylists`, `playback` (yes or no), `metadataOnly` (yes or no), and `requiresAuth`.
- **Resolution:** a provider returns a `ResolvedMedia` value: a playable URL or a stream handle, its format as reported by the source, an expiry time, and the source identifier. The playback service receives `ResolvedMedia` only. It does not import provider types.
- **Expiry:** resolution happens immediately before play. Expired items are re-resolved through the provider, not cached long-term.
- **Credentials:** each provider reads credentials from the encrypted store through an interface. Providers never write credentials to logs or to Room.
- **Errors:** a typed error (`Auth`, `Network`, `NotFound`, `Unsupported`, `RateLimited`), so the UI can show a precise message.
- **Rate limits:** per-provider limiter (for example, the YouTube Data API quota). Quota exhaustion is shown to the user, not retried silently.
- **Caching:** metadata and artwork may be cached (with a source label). Audio is not cached from online sources in V1.
- **Registration:** providers are compiled in and enabled by the user. No remote loading of provider code (COMPLIANCE §6 and roadmap R-7 in `UNREQUESTED_FEATURE_DISCOVERIES.md`).

## 9. Authentication, privacy and permissions summary

| Source | Auth | Stored | Network | Permission and disclosure |
|---|---|---|---|---|
| Local | None | Room (metadata), media store | None | Media read permission |
| Navidrome / Subsonic | Token and salt (user credentials) | Encrypted store | User's server only | Internet permission; server address shown to the user |
| Jellyfin | API key (preferred) or token from password login | Encrypted store, token only | User's server only | As above |
| YouTube Data API (metadata) | API key (public) or OAuth 2.0 (user's playlists) | OAuth token in encrypted store | Google APIs | Consent screen; no playback |
| LRCLIB (lyrics, opt-in) | None | Lyrics cache | lrclib.net, title and artist only | Setting, default off (D-L1) |
| InnerTube, JioSaavn, Spotify (cookie route) | **Excluded** | — | — | — |

## 10. Compliance check (per integration)

Before any integration starts, its entry in `docs/` must record: the API and version, the licence or terms, the authentication method, what data leaves the device, and the maintenance owner. Template in `INTEGRATION_FEASIBILITY.md` §3.

Open policy point: `COMPLIANCE.md` §5.2 currently describes storing a session token after a provider's login page. That conflicts with the rule against session-token reuse for these integrations. The recommended wording change is in `V1_SCOPE_DECISIONS.md` §3 (D-C1). It must be decided before any login-based source is planned.

## 11. Deferred integrations

| Integration | Class | Deferred because |
|---|---|---|
| YouTube / InnerTube playback | E today (objective retained) | §4.4 route not available |
| JioSaavn | E today (objective retained) | §5.4 route not available |
| Spotify playback | D or E | Terms check pending (§6) |
| Apple Music | D | Terms check pending |
| Plex | B-like | Not in product scope yet |
| Deezer, Tidal | D or E | Terms check pending |
| Last.fm scrobbling | C-like | Post-V1 |
| Google Drive backup | Backup | Post-V1, OAuth client owned by the project |
