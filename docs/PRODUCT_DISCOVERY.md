# Product discovery

Status: discovery output for owner review. Written at `arena/b20fd95b-macha` (base `5f3ff5b`). No code or UI changed by this document.

## 1. What Macha is today

Macha is an Android music player for audio on the device, built with Jetpack Compose and Media3. Verified by CI on API 29, 30 and 34 (see `docs/C1_REMEDIATION_REPORT.md`):

- scans the device's music library through MediaStore;
- plays local audio through a `MediaSessionService`, with notification and lock-screen controls, audio focus and background playback;
- shows a mini player with swipe-to-skip gestures (gesture defects still open under C.1);
- stores queue state across launches.

Much of the code for later features is present but not reachable from the UI: likes, local playlists, history, lyrics (LRC and LRCLIB), on-device recommendations, a sleep timer, parametric EQ and bass boost. `docs/FEATURE_INVENTORY.md` lists each one with its status.

## 2. Users and problem

The primary user is someone who keeps their own music on a phone and wants it to play well, with a modern interface, controls that work from the lock screen and a car head unit, and without accounts, tracking or ads.

Secondary users are people who run a self-hosted server (Navidrome or Jellyfin) and want one player for local and server music.

## 3. Goals

1. Make local playback reliable and visibly correct on every supported Android version (API 24 onward; CI today covers 29, 30 and 34).
2. Expose the features already built, so the player does more than play a queue.
3. Add user-owned server sources (Subsonic/Navidrome, Jellyfin) with official APIs.
4. Keep the app free of analytics, crash-reporting SDKs and bundled credentials.

## 4. Non-goals (v1)

- Spotify streaming by unofficial routes (cookie capture). Not an option.
- Any YouTube Music or JioSaavn playback **until a permitted route exists**. These are deferred retained objectives, not non-goals (`V1_PRODUCT_SPECIFICATION.md` §1). Undocumented endpoints, decryption, cookie capture and anti-bot bypass are excluded regardless (`COMPLIANCE.md` §5.1).
- Native code, including C/C++ decoders, USB audio and JamesDSP-style scripting (`COMPLIANCE.md` §6).
- Downloading or caching copyrighted audio from any online service.
- Showing Lossless, Hi-Res or bitrate badges unless the source provides the data.
- Owner-locked scope: FloatingNav, full-screen Now Playing, mini-player redesign, original Macha artwork changes.

## 5. Principles

- **Only real features.** A control appears only when its feature works end to end. No placeholder buttons (`COMPLIANCE.md` §7).
- **Truthful status.** A feature is "verified" only when a recorded test run covers it.
- **Clean-room.** Reference projects inform the design; their code is not copied.
- **Local first.** Local playback stays the core. Online sources are optional and user-enabled.

## 6. Success measures (proposed; owner to confirm)

- C.1 gate passed: all critical CI jobs green, repeat runs stable on API 29, 30 and 34.
- Each newly exposed feature has at least one device test or recorded manual check.
- Zero SystemUI fatals in repeat runs (D15 detection in place).
- No network endpoint in the app that is not on the approved list in `ONLINE_MUSIC_ARCHITECTURE.md`.

## 7. Competitive position

VIVI, Echo and Mochy are the reference projects. They are richer in features and in online integrations, and they use newer toolchains. Their weaknesses for Macha's purposes are the policy problems listed in `FEATURE_COMPARISON.md`: an InnerTube client, JioSaavn stream decryption, Spotify session-cookie capture, and native code. Macha's advantage is a smaller, verified, policy-clean base. The product case is "the local player that works and is honest about what it does", not "every source in one app".

## 8. Open questions for the owner

1. Is the target a local-first player with optional self-hosted servers (this document's assumption), or does the owner want a multi-source player with some policy-limited sources?
2. Which features should be exposed first? `MASTER_ROADMAP.md` proposes an order.
3. Does the owner accept metadata-only YouTube integration, given the policy?
4. Is a minimum Android version above API 24 acceptable if it simplifies the UI or the car integration?
