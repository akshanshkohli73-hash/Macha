# Online music architecture (discovery draft)

> **Superseded in part.** The owner has retained InnerTube/YouTube and JioSaavn as product objectives, deferred until a legitimate route exists (not removed). The current strategy is in `ONLINE_SOURCE_STRATEGY.md`. Where this document says "excluded" for those two services, read it as "deferred; no permitted route today".

Status: proposal for owner review. No code is written. Nothing here is approved for implementation.

## 1. Decision

Macha's online features use only official, documented APIs, or user-owned servers. Macha will not:

- call YouTube's internal InnerTube API, copy its client identities, or generate PoTokens;
- decrypt, scrape or resolve stream URLs for any service that the service does not offer for third-party playback;
- capture or store passwords, session cookies or WebView cookies from any account (this rules out Vivi's WebView login, Mochy's Spotify `sp_dc` path and the JioSaavn decryption path);
- bundle any source credentials (`COMPLIANCE.md` §5.3).

These rules come from `docs/COMPLIANCE.md` at `474b5e7`. The reference projects are used to classify features, not as code to copy.

## 2. Source tiers

| Tier | Source | Allowed | Auth | Notes |
|---|---|---|---|---|
| T0 | On-device MediaStore | Yes (shipped) | Runtime media permission | The only source that plays audio today |
| T1 | User-owned Subsonic / OpenSubsonic server (Navidrome) | Yes | User supplies URL and credentials; token + salt auth (Subsonic REST 1.16.1) | Mochy and Echo both use this. Macha would store only what the user enters, in encrypted storage |
| T1 | Jellyfin server (user-owned) | Yes | User-supplied API key or user login through Jellyfin's documented API | Echo has an implementation. Auth needs review before use |
| T2 | YouTube Data API v3, metadata and user playlists | Yes, with limits | API key for public reads; OAuth 2.0 for the user's own playlists | Official path. See §3 |
| T3 | Google Drive backup | Yes | OAuth 2.0, `drive.appdata` scope | Mochy uses Drive v3. Scope to be confirmed |
| — | InnerTube (YouTube Music internal API) | **No** | — | Undocumented and anti-bot protected. See §4 |
| — | JioSaavn decrypted streams | **No** | — | Hard-coded key decrypts stream URLs (Vivi `crypto/SaavnCrypto.kt`). Access-control circumvention |
| — | Spotify (unofficial) | **No** | — | `sp_dc` cookie and unofficial token endpoint (Mochy). Session-cookie capture |
| — | Apple Music / TIDAL canvas tokens | **No (for now)** | — | Developer token and third-party endpoints need an official-auth check (Echo `canvas/`). Not evaluated further |

## 3. YouTube Data API v3 (T2)

Facts from the sources (fetched 2026-12):

- No official YouTube Music API exists. YouTube Music playlists are YouTube playlists, reached through the Data API ([developers.google.com/youtube/terms/developer-policies](https://developers.google.com/youtube/terms/developer-policies); [developers.google.com/youtube/data/guides/authentication](https://developers.google.com/youtube/data/guides/authentication)).
- Default quota: 10,000 units per project per day. `search.list` is capped at 100 calls per day, and `captions.list` costs 50 units ([developers.google.com/youtube/data/determine_quota_cost](https://developers.google.com/youtube/data/determine_quota_cost)).
- Watch History and Watch Later can't be read through the API (403) ([developers.google.com/youtube/v3/docs/playlistItems/list](https://developers.google.com/youtube/v3/docs/playlistItems/list)).
- The official API does not return audio stream URLs.
- Developer policies prohibit downloading, caching or offline storage of audiovisual content, separating audio from video, background players, and scraping.

**What this allows in Macha:** search and metadata for YouTube video or playlist items, and the user's own playlists after OAuth. Items would be shown as metadata with an "Open in YouTube" link.

**What this does not allow:** playing YouTube audio inside Macha, background playback of YouTube content, offline cache, or reading Watch History. Macha's playback engine stays limited to local files and T1 servers.

**Third-party brokers** (for example, a hosted service that holds YouTube Music credentials on behalf of listeners): rejected. The policy forbids sharing API credentials with third parties and forbids storing or collecting users' YouTube login data. A vendor that holds those credentials is not a route the policy permits.

## 4. Why InnerTube is deferred (no permitted route today)

Vivi and Echo implement YouTube Music's internal API (`innertube/`). It is undocumented, uses client identities that Google may change, and Vivi's code includes PoToken generation and bot-detection mitigation (`utils/potoken/PoTokenGenerator.kt`, `utils/BotDetectionMitigator.kt`). Using these would circumvent access controls, which the compliance rules forbid. The decision does not depend on whether the code works today.

## 5. Components (for a future phase)

Each component is a boundary only. Nothing is built yet.

- **`MusicSource`** (already exists in `core/domain`): the boundary for search, album, artist, playlist and stream. Extend it with `capabilities()` so the UI shows only what the source supports. Adding a source must not change the UI.
- **Source registry**: registers T0 (local), T1 (Navidrome/Jellyfin), T2 (YouTube metadata). The first two are playable, T2 is metadata only.
- **Credential store**: encrypted storage for the user's own server credentials and OAuth tokens. Tokens are revocable from Settings. Passwords are never stored; OAuth is preferred over passwords.
- **Network stack**: Ktor (or OkHttp/Retrofit, already in Macha's catalogue) with a single HTTP policy: TLS, no third-party analytics, a user-agent naming the app, and retries limited to idempotent requests.
- **Cache**: metadata and artwork only. Audio is never cached from T2 sources.

## 6. Fallback order

Within one source family, the user picks a primary and an optional fallback. Fallback only happens between sources the user has enabled. Macha does not fall back from a playable source to a non-playable one (for example, from a Subsonic file to a YouTube metadata item), because that would look like playback where none exists.

## 7. Open questions for the owner

1. Is metadata-only YouTube integration worth building, given the playback restriction and quota limits?
2. Which self-hosted servers come first: Navidrome (Subsonic), Jellyfin, or both?
3. Is Google Drive backup in scope? It needs an OAuth client that the owner registers, and the owner would carry the policy obligations for it.
