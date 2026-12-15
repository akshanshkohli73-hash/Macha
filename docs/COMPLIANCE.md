# Legal & Open-Source Compliance — Luna

> Mandatory (Phase 8). This document is the source of truth for licensing, attribution, and the
> hard limits we place on functionality to stay lawful and ethical.

## 1. License of the reference projects
All three research subjects are **GPL-3.0-or-later**:
- VIVI Music — `LICENSE` = GNU GPL v3.
- Echo Music — `LICENSE` = GNU GPL v3.
- Mochy Music — `LICENSE` = GNU GPL v3 (and is itself a lineage fork of VIVI/Metrolist).

## 2. Luna's license
Luna is published under **GNU GPL v3.0-or-later**. Rationale:
- We are an **independent implementation**: no source code from the references is copied or derived.
  Ideas, architecture patterns, and UX concepts are synthesized and re-implemented. This keeps Luna
  from being a GPL *derivative* of any single project in the code sense.
- We still choose GPL-3.0 to (a) stay consistent with the open-source music ecosystem we learned
  from, (b) guarantee the same freedoms to downstream users, and (c) align with our privacy-first,
  no-monetization stance.

## 3. Code adaptation rule (corrected in Stage C)
- Code may be adapted only from a GPL-3.0-compatible source, with its original header kept, an entry in `docs/SOURCE_MANIFEST.md`, and a credit in `NOTICE.md`. Each adapted file records its upstream commit. Re-implementing an idea from a description is preferred where it is enough. Most modules are written from scratch against public Android/AndroidX/Media3 APIs and our own research notes. Where a pattern is clearly superior (e.g., Echo's pure `dsp-core` + tested `AudioProcessor`s), we **re-implement the idea** in our own code and architecture, not copy files.
  research notes. Where a pattern is clearly superior (e.g., Echo's pure `dsp-core` + tested
  `AudioProcessor`s), we **re-implement the idea** in our own code and architecture, not copy files.
- We do **not** import `.git` history, proprietary assets, or prebuilt `jniLibs` from the references.

## 4. Third-party components & attribution
A generated `THIRD_PARTY_LICENSES` (and in-app *Open Source Licenses* screen) lists every dependency
and its license. Categories used:
- **Apache-2.0:** AndroidX (Compose, Media3, Room, DataStore, Lifecycle, Palette), Hilt/Dagger,
  Coil, vico, WorkManager, materialKolor (MIT), reorderable (MIT), compose-shimmer (MIT), haze (MIT).
- **MIT:** materialKolor, reorderable, compose-shimmer, haze.
- **GPL-3.0 (our own):** Luna.
We **avoid** GPL/LGPL native libraries in v1 (see §6) to keep the binary license-clean and the build
reproducible. If a GPL native lib is adopted later, we will comply (source offer, license inclusion).

## 5. Music sources & APIs — hard rules
1. **Never bypass authentication, DRM, subscription restrictions, or access controls.**
2. **Never redistribute copyrighted audio.** Luna plays only (a) the user's **local files** and
   (b) streams the user is **already entitled to** via a source they configure with their own
   credentials, using that source's **supported, permitted** API. No scraping and no token theft.
   **Authentication is limited to:** (i) official OAuth 2.0 with PKCE, through an external browser
   (Custom Tabs or the default browser), never a WebView (RFC 8252); (ii) documented, user-issued
   credentials such as API keys or server tokens. Macha stores the result encrypted (§5.5). **Macha
   never captures or reuses session cookies, WebView sessions, browser request headers or account
   tokens from a provider's own website or app.** (Amended in milestone E, D-C1; see
   `docs/ACCOUNT_AUTH_ARCHITECTURE.md`. The earlier wording allowed storing the session token
   returned after a provider login page; that is withdrawn.)
3. **No source is bundled with credentials.** Optional streaming is behind a config flag and a
   clean `MusicSource` interface; enabling it is the user's informed choice.
4. **We document, we do not disguise.** Any optional integration's API, licensing, and auth
   requirements are described in `docs/` and the README. Nothing is hidden.

5. **Credentials and tokens (§5.5).** Tokens and passwords are stored only in the Keystore-encrypted
   store, are excluded from backup, are never logged, and are removed on disconnect.

### 5.5 Credentials and tokens
- Stored with an AES-256-GCM key in the Android Keystore (non-exportable). No plaintext on disk, no
  `allowBackup` path, no logging of tokens, passwords or API keys.
- OAuth refresh tokens rotate and are revoked at the provider where revocation exists.
- Disconnect revokes where possible, deletes the local secret and the source's cached metadata, and
  reports any failed remote revocation.
- Where a provider's API needs a password on the device (for example Subsonic token-and-salt), the
  password is stored encrypted, the user is told so, and an API key is preferred where offered.

### 5.6 Account sync
- No Macha-hosted account or sync service exists in V1.
- Any future sync is off by default, uses only user-chosen targets, and encrypts data on the device
  before upload. The provider never holds plaintext.
- Consequence: no V1 feature requires a backend, so no V1 privacy policy change is needed for sync.

## 6. Native code & supply chain
- **v1 contains no C/C++.** FLAC/MP3/AAC decoding is provided by Media3's bundled codecs. This
  avoids the license/audit burden of `libflac` (LGPL/GPL), JamesDSP `EEL2`, and `libusb` found in
  the references.
- If native DSP is added later: each library's license is reviewed, included in
  `THIRD_PARTY_LICENSES`, and built from source where the license requires (LGPL).

## 7. Honest capability claims (anti-fabrication)
- The app reports **actual** audio format metadata from Media3 `Format` (codec, sample rate, bitrate).
- We **never** display "Lossless", "Hi-Res", or bitrate badges the active source does not provide.
- Features that are out of scope (cross-device handoff, Android Auto, music recognition) are either
  implemented behind real integrations or explicitly documented as **future/deferred** — never shown
  as fake buttons.

## 8. Privacy
- No analytics, no crash-reporting SDKs, no ad SDKs, no telemetry.
- All personal data (history, playlists, EQ profiles) stays in the app's private storage / Room DB.
- Optional cloud features (translation, streaming) require **user-provided** keys/accounts and are
  off by default.

## 9. Provenance & credit
- We credit the *influence* of VIVI, Echo, and Mochy in `README.md` (an "Inspired by" section) and
  this `docs/` set, as good open-source citizenship — without claiming to be a fork or derivative.
- We preserve all required upstream copyright notices for any dependency we use.

## 10. Contributor obligations
- `CONTRIBUTING.md` requires: sign-off (DCO) or clear license grant, no copied third-party code
  without attribution, and adherence to GPL-3.0. **Correction (milestone F):** no CI check of licence
  headers exists. Headers are reviewed by hand against `docs/SOURCE_MANIFEST.md`. A check is not yet built.
