# Account, authentication and sync architecture (D-C1 resolution)

Status: **decision record. Resolves D-C1 in `V1_SCOPE_DECISIONS.md`.** Owner-approved product direction is respected: Macha is a hybrid player, InnerTube/YouTube and JioSaavn remain deferred objectives, and Navidrome/Jellyfin are evaluated as documented integrations.

Sources consulted in this milestone (fetched or searched, 2026):

- RFC 8252, *OAuth 2.0 for Native Apps*, and RFC 7636 (PKCE). Native apps must use an external user-agent (the browser or a browser tab), not an embedded WebView. Public clients must use PKCE. Redirects must be claimed or app-specific.
- AndroidX Security `security-crypto`: all APIs (`EncryptedSharedPreferences`, `EncryptedFile`, `MasterKey`) deprecated in 1.1.0 (July 2025). Current guidance is platform Keystore APIs, or DataStore with a Tink AEAD whose key is in the Keystore.
- Android backup guidance: secrets must not be in a backup, and `allowBackup` or backup rules must be explicit.
- Official provider documentation and policies summarised in `ONLINE_SOURCE_STRATEGY.md` (YouTube Data API v3 auth and quotas; developer policies on credential sharing; JioSaavn API policy, updated 11 August 2026).
- Jellyfin API authorisation, as summarised in `ONLINE_SOURCE_STRATEGY.md` §3.2.

## 1. Decision summary

| Question | Decision |
|---|---|
| Does Macha have its own user account in V1? | **No.** Macha is local-first and has no backend. No Macha sign-in in V1 |
| Are there provider accounts in V1? | **No provider sign-in in V1 implementation.** Provider sign-in is a Stage B and later concern (Navidrome, Jellyfin, then the deferred objectives) |
| Cross-device Macha sync? | **Not in V1. Recommended for a later stage, through a user-chosen target** (the user's own server, or the user's own Drive `appDataFolder`), encrypted on the device before upload. No Macha-hosted sync service |
| Token and secret storage | Android Keystore AES-256-GCM. Ciphertext in app-private storage. Excluded from backup. No `security-crypto` for new code |
| Authentication for user-owned servers | Jellyfin: API key preferred. Navidrome/Subsonic: token and salt, which requires the server password on the device (a real trade-off, §4.2) |
| OAuth for official APIs | Authorization Code with PKCE (S256), external browser custom tab, claimed HTTPS redirect where supported |
| InnerTube sign-in (cookies, WebView, browser headers) | **Not permitted.** No session-cookie or header capture of any kind. The deferred objective stays deferred (§6) |
| JioSaavn sign-in | **Not permitted** without JioSaavn-issued credentials under a written agreement (§7) |
| Disconnect and revocation | Required for every provider: revoke at the provider where it offers revocation, then delete local secrets and source-scoped cache (§8) |

## 2. Why no Macha account in V1

- A Macha account needs a backend, a privacy policy and data-handling obligations. Macha currently has none of these, and `COMPLIANCE.md` §8 forbids analytics and crash SDKs. A backend would be a new and large privacy surface.
- Local playback, likes, playlists, history, lyrics and EQ all work without any account. No V1 acceptance criterion depends on sign-in.
- A Macha account would be a product trade-off: it would create a second place where listening data lives. This is recorded as a product question for the owner (§10, Q1), with a recommendation not to do it in V1. It does not block the V1 engineering work.

## 3. Cross-device synchronisation (future, recommended design)

Only if the owner chooses to add sync later:

1. **Target is user-chosen:** (a) the user's own Subsonic/Jellyfin server, if it offers a suitable store (it generally does not for playlist state, so this may be unsuitable), or (b) the user's Google Drive `appDataFolder` through OAuth with the `drive.appdata` scope, which is app-private to the user's Drive. Google Drive backup is already in the roadmap (Mochy's implementation is the reference, not to be copied).
2. **Encrypted before upload:** the sync document is encrypted on the device with a key from the Keystore. The Drive or server side holds only ciphertext. This means a lost passphrase or device means data loss, which must be stated to users. (A passphrase-derived key is an alternative; the trade-off is noted in §10, Q3.)
3. **Conflict rule:** last-writer-wins per record with a timestamp, and tombstones for deletions. Playlists are records of ordered song IDs; history is append-only with de-duplication by a stable row ID.
4. **Scope:** likes, playlists, history (if the user opts in), EQ profiles and settings. Not audio, not lyrics cache, not artwork.
5. **Off by default.** Sync is a visible, opt-in Settings section with what is synced listed.

This design is recorded now so that the V1 data model does not block it. V1 requirement: every synced entity (playlist, playlist membership, liked flag, history row, EQ profile) has a stable ID and an `updated_at` column. Current state: playlists and history have IDs; `updated_at` is not present on all of them. Adding it is part of the V1 schema work, and it is cheap now and migration-heavy later. (Recorded as a V1 foundation requirement in `V1_TECHNICAL_ARCHITECTURE.md` §5.)

## 4. Provider authentication

### 4.1 OAuth 2.0 (official APIs)

Applies to YouTube Data API (own playlists, deferred), Google Drive backup (future), and any future OAuth provider such as Spotify's Web API (to verify before use).

- **Flow:** Authorization Code with PKCE (S256). Macha generates a random `code_verifier`, derives the S256 `code_challenge`, and a `state` value.
- **Browser:** the authorization URL opens in an external user-agent: an Android Custom Tab, or the default browser. **No WebView sign-in.** A WebView is an embedded user-agent and can capture credentials (RFC 8252 §8.12).
- **Redirect:** a claimed HTTPS redirect where the provider supports it; otherwise an app-specific redirect with PKCE. The `state` value is verified on return.
- **Implementation:** the AppAuth for Android library is the standard implementation of this flow (to verify its current version and minimum SDK before adoption; it is a new dependency and needs approval under D-M1 family rules).
- **Scopes:** request the minimum (for example `drive.appdata` for Drive; never full Drive access for backup).
- **Tokens:** access tokens are short-lived. Refresh tokens are stored encrypted (§5). Refresh happens on demand before a call, and on a 401 once.

### 4.2 Subsonic / Navidrome (token and salt)

- The Subsonic API authenticates each request with `md5(password + salt)` and the salt. The client therefore needs the server password on the device. **This is a genuine limitation:** Macha cannot avoid storing the server password if it uses this scheme.
- Mitigation: store the password only in the Keystore-encrypted store, never in logs, never in backups, never in exports. Offer a server-side API key where the server supports one (Navidrome and OpenSubsonic support for API keys is to be verified before implementation). Prefer the API-key route when available.
- Plain-password transmission (the legacy `p=` parameter) is not used. HTTPS is required by default. Cleartext HTTP is allowed only with an explicit, per-server user acknowledgement.
- Disconnect: delete the stored password and any derived values. There is no provider-side revocation for a shared password. The user is told to rotate the password if they are concerned.

### 4.3 Jellyfin

- **Preferred:** a user-created API key, sent in the `Authorization: MediaBrowser Token="..."` header. The user can revoke it in the server dashboard, and Macha's disconnect asks the server to revoke it (`DELETE /Auth/Keys/{key}`, per the Jellyfin API documentation as summarised in research; verify before implementation).
- **Password login (optional):** `AuthenticateByName` returns an access token. Macha stores **only the token**, never the password. The token is revoked on disconnect.
- Legacy query-string and `X-Emby-Token` headers are not used (unsupported on the current Jellyfin major version, per research).

## 5. Secure storage, refresh, expiry and revocation

### 5.1 Storage design

- **Key:** AES-256 key generated in the Android Keystore with `KeyGenParameterSpec` (`AES/GCM/NoPadding`). Non-exportable. Hardware-backed where available.
- **Encryption:** a fresh 12-byte IV per encryption, stored with the ciphertext. Associated data binds the record to its provider ID and purpose, so a blob cannot be moved between providers.
- **Storage location:** an app-private file or a Room table holding ciphertext only. DataStore with a Tink AEAD is the alternative recommended by current guidance; the choice (D-S4 below) is made in favour of a small Room table to avoid adding DataStore and Tink as new dependencies during the V1 foundation work. Both are compliant.
- **Backup:** `android:allowBackup="false"` (already set in the manifest) plus explicit backup rules excluding the secrets file, so the posture does not depend on the manifest flag alone.
- **Logging:** tokens, passwords and API keys are never logged. A lint or unit check should fail if a logging call takes a credential type (to add in M1; recorded in the plan).
- **Devices without a Keystore:** not expected on API 26+, because the Keystore is part of the platform. If key creation fails, the feature is disabled with a message. The app does not fall back to plaintext.

### 5.2 Expiry and refresh

- Access tokens: refresh before use when expired, and once on a 401 response. A second 401 marks the account as needing sign-in again.
- Refresh tokens: stored encrypted. If the provider rotates them, the new one replaces the old in the same transaction.
- Failed refresh: the source is marked "sign-in required". Its content stays visible from cache where that is permitted, and playback from that source is disabled with a clear message.

### 5.3 Revocation

- Revoke at the provider where a revocation endpoint exists (for example Google's OAuth revocation endpoint, to verify), then delete local secrets regardless of the provider response. A failed remote revocation is shown to the user, and the local deletion still happens.

## 6. InnerTube (YouTube) authentication — limitations

- The official YouTube Data API uses OAuth 2.0 and API keys. It provides the user's own playlists (with OAuth), not Watch History or Watch Later (403 per the official documentation).
- InnerTube is undocumented. Its signed-in behaviour is driven by browser session cookies and request headers. Reusing those is **session-cookie reuse**, which is excluded. Macha will not capture a cookie, a WebView session, browser headers, or an account token from any YouTube session.
- The reference projects' WebView login (Vivi) and header-based clients are therefore not an available pattern, regardless of how they work.
- Technical feasibility is not the test here. A working InnerTube client would still be undocumented and unsupported, and it would still rely on session material Macha is not permitted to hold.
- The only account path for YouTube within policy: official OAuth to the Data API (metadata and the user's own playlists, deferred), plus a route for playback (R1–R3 in `ONLINE_SOURCE_STRATEGY.md` §4.4).

## 7. JioSaavn authentication — limitations

- JioSaavn's published API policy (updated 11 August 2026) states that access is restricted to JioSaavn and licensed affiliates, that developers have no right of access, and that access without JioSaavn-issued credentials is unauthorised use.
- Therefore there is no account or OAuth route for a third-party app today. If JioSaavn issues credentials under a written agreement, Macha would store only those credentials, encrypted (§5), and only for the endpoints the agreement names.
- Community API projects and reference implementations are not evidence of permission and are not used.

## 8. Disconnect and privacy controls

For every provider, Settings → Accounts shows:

- what is connected (provider, server or account label, scopes or key type);
- what data is synced or cached for it;
- a **Disconnect** action with confirmation, which:
  1. revokes the token at the provider where possible;
  2. deletes the encrypted secret locally;
  3. deletes that source's cached metadata and artwork;
  4. keeps the user's local library, likes, playlists and history (these are local, not provider-owned), unless the user chooses to delete them;
  5. shows what happened, including a failed remote revocation.
- a list of what leaves the device for each source (for example, "title and artist sent to lrclib.net when remote lyrics are on").

No analytics. No third-party advertising identifiers. No provider data is sold, shared or transferred to a third party (JioSaavn's policy restricts this for its content; Macha applies the same standard to all providers).

## 9. Compliance changes (`COMPLIANCE.md`)

The file is amended in this milestone (see the diff and the explanation in the commit message and §9.1):

- **§5.2 rewritten.** The current text allowed opening "the provider's real login page" and storing "the session token the provider returns … exactly as Mochy documents". That allowed storage of session material, which conflicts with the owner's rule against session-token reuse and with RFC 8252's external-browser requirement. The new text permits only official OAuth (external browser, PKCE) or documented user-issued credentials (API keys, server tokens), stored encrypted, and forbids cookie, WebView-session and browser-header capture.
- **§5.5 added: Credentials and tokens.** Storage, backup, logging and disconnect rules as in §5 and §8 above.
- **§5.6 added: Account sync.** Sync is off by default, end-to-end encrypted before leaving the device, and uses only user-chosen targets.

### 9.1 Consequences of the amendment

- Any provider that only offers a WebView or cookie login is not integrable under Macha's rules. This already excludes Vivi's WebView login and Mochy's Spotify `sp_dc` route. It also excludes any future provider that only supports cookies.
- Navidrome integration stores a server password (for the token-and-salt scheme) unless an API key is available. This is a documented, user-facing trade-off, not a silent one.
- Macha has no sync until a later stage, so no V1 feature requires a backend.
- The rule set is stricter than the previous text, and some references in earlier discovery documents to a login-page route are now superseded. Those documents carry a banner (see `ONLINE_SOURCE_STRATEGY.md` §10).

## 10. Remaining questions (with recommendations)

| ID | Question | Recommendation | Owner needed? |
|---|---|---|---|
| Q1 | Should Macha offer its own account and sync in V1? | No. Stage C at the earliest, through user-chosen targets (§3) | **Yes**: a product trade-off about a new privacy surface. Not blocking V1 |
| Q2 | Accept storing a Subsonic server password (for token-and-salt auth) when no API key is available? | Yes, encrypted, with a visible notice and API-key preference | Owner may confirm. Default if not answered: store encrypted, prefer API key |
| Q3 | Sync encryption key: Keystore-only, or passphrase-derived? | Keystore-only for simplicity; passphrase option later, since a Keystore key is lost with the device | Deferred to sync stage |
| D-S4 | Token storage primitive | Keystore AES-GCM with a Room table (chosen), not `security-crypto` | Engineering decision, made here |

## 11. Implementation implications (not yet implemented)

- No code in V1 needs a sign-in screen. The V1 work does need: the `updated_at` columns (§3), the credential-store interface (for Stage B), backup rules (§5.1), and the lint/unit check for credential logging (§5.1).
- Stage B adds the credential store and the Navidrome/Jellyfin connection flows.
- OAuth providers (Stage C) add AppAuth after an approved dependency review.
