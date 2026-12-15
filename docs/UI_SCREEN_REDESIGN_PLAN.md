# Macha screen redesign plan (hybrid direction)

Status: plan only. No screen was changed. Evidence: `UI_SOURCE_AUDIT.md` (Macha at `4721e2c`; reference SHAs there), `UI_AUDIT.md` (status labels).
Status labels follow `UI_AUDIT.md`: COMPLETE, PARTIAL, NOT IMPLEMENTED, NOT VERIFIED. "Current" describes the code, not the docs, unless marked.

## 0. Rules for every screen

1. **Preserve playback.** No screen may change `PlaybackConnection` semantics, the service, MediaSession, Room schema, likes, playlists, history, play counts, queue state, audio focus, shuffle/repeat/speed persistence or DSP infrastructure.
2. **No fake controls.** A control appears only when it calls a real, existing API. If the backend is missing, the control is omitted or shown as "not available yet" with no action. Nothing is stubbed.
3. **No invented backend.** Search, online lyrics, sleep timer UI and equaliser UI only use what exists (see per-screen notes). Anything else is listed as a product decision.
4. **Reference patterns, not code.** Each reference is used for a pattern (layout, gesture, state). Code adaptation follows `UI_SOURCE_LICENCE_AUDIT.md` §6.
5. **Reduce motion and transparency** are honoured on every new animation (see the design system proposal §2.6–2.7).
6. **Test per screen.** Each change adds or updates a device test on API 29 (Mi A2 target) and 34, plus a screenshot review.

## 1. Screen-by-screen plan

Priority: P0 fix before physical-device build; P1 next phase; P2 later; D = needs owner decision.

### 1. Home / Library (Library tab)

- **Current:** `LibraryScreen` shows a `LunaSectionHeader("Library")`, and a device song list fed by `library.songs()` and a `MediaStoreScanner` scan. States: permission prompt (`LunaEmptyState` "Allow access to your music"), "No music found" with "Scan again", scan status text. Status: PARTIAL (`UI_AUDIT.md`: scan states PARTIAL).
- **Reference:** Echo `library/LibraryScreen.kt` (sub-tabs for songs, albums, artists, playlists); Mochy `PinnedBottomScaffold`.
- **Plan:**
  - P1: Keep the song list as the default. Add a segmented control for Songs / Albums / Artists only once those screens exist (see 6, 7).
  - P0: Confirm the scan-error state is visible (`PARTIAL`). Add a loading state using `LunaLoadingBlock`.
  - Keep `bottomInset = miniClearance` so the mini player does not cover the last row.
- **Preserve:** `LibraryRepository.songs()`, the scanner, permission flow.
- **Decision:** D-UI-3 (whether Library becomes a multi-section Home).

### 2. Search

- **Current:** NOT IMPLEMENTED. No search UI and no search route. `core/domain/.../source/MusicSource.kt` declares `search(query, limit)`, but **no class implements `MusicSource`** in the repository, so there is no search backend. `LibraryRepository` has no search function.
- **Reference:** Vivi `component/SearchBar.kt`, `LibrarySearchBar.kt`.
- **Plan:**
  - P1 (only if approved): a local-library search that filters the already-loaded song list by title, artist and album. This needs no new backend. It is a pure filter over `library.songs()`.
  - Do not build online search. No online service may be added, and `MusicSource.search` must not be wired up (it has no implementation and would be a new backend).
- **Preserve:** No change to the repository.
- **Decision:** D-UI-7 (confirm local search is in scope for v1). Recommended: yes, because it is a filter, not a new service.

### 3. Liked

- **Current:** `LikedScreen` in `CollectionsScreens.kt` (`LunaSectionHeader("Liked songs")`, `LunaEmptyState` "No liked songs yet"). Like toggle and song menu COMPLETE (`CollectionsDeviceTest.likeFromTheSongMenuAppearsOnTheLikedTab`).
- **Reference:** Echo library songs screen.
- **Plan:**
  - P1: Extract `SongRow` to `LunaSongRow` in the design system (design proposal §3). No behaviour change.
  - P1: Add a count line ("N songs") using the existing `countLabel` helper.
  - P0: Verify the like-timing race noted in the CI history (device test flake on API 29/30). Do not change the like path; only the test waits.
- **Preserve:** `LibraryRepository.setLiked`, `likedSongs`.

### 4. Playlists

- **Current:** `PlaylistsScreen` with "New playlist" action, `PlaylistNameDialog`, `ConfirmDialog` for delete (exists), `LunaEmptyState` "No playlists yet". Status: COMPLETE for create and list (per `UI_AUDIT.md` Playlists section; re-verify).
- **Reference:** Echo `LibraryPlaylistsScreen`; Mochy `PlaylistSheetKit` (idea only).
- **Plan:**
  - P1: Move `PlaylistNameDialog` and `ConfirmDialog` to `LunaDialog` in the design system.
  - P2: Playlist cover from first song artwork, if `LunaArtwork` can supply it without a new dependency.
- **Preserve:** Playlist repository functions, playlist song order.

### 5. Playlist details

- **Current:** `PlaylistDetailScreen` (`openPlaylistId` state with `BackHandler`). Shows songs, "Play" action for non-empty playlists, "This playlist is empty" state. Song menu (`SongActionsSheet`) COMPLETE for like and add.
- **Reference:** Echo `LocalPlaylistScreen` (header and action row), Mochy `SwipeActions` (swipe to remove, idea only).
- **Plan:**
  - P1: Header with artwork, title, count, Play and Shuffle. Shuffle uses the existing `setShuffle` and `play` calls.
  - P1: Remove-from-playlist through the existing song menu (not swipe at first). `LibraryRepository.removeFromPlaylist` exists and `CollectionsViewModel.removeFromPlaylist` already calls it, so this is wiring plus UI.
  - P2: Swipe to queue (`LunaSwipeRow`), only after the menu action is done.
  - P2: Drag reorder. `LibraryRepository.reorderPlaylist(playlistId, from, to)` exists, so the backend is available. Whether reorder is in v1 is decision D-UI-13.
- **Preserve:** Playlist song order, play counts.

### 6. Albums

- **Current:** NOT IMPLEMENTED (no screen). `LibraryRepository.albums()` exists (confirmed in `LibraryRepository.kt`).
- **Reference:** Echo `LibraryAlbumsScreen`.
- **Plan:**
  - P1: Grid of albums from `albums()`, tap opens a list of that album's songs. Reuse `LunaSongRow`.
  - Confirm on device that `albums()` returns data for the MediaStore scan before designing (verification task, not yet done).
- **Preserve:** Repository.

### 7. Artists

- **Current:** NOT IMPLEMENTED (no screen). `LibraryRepository.artists()` exists (confirmed).
- **Reference:** Echo `LibraryArtistsScreen`.
- **Plan:** As Albums. P2 after Albums (same pattern).

### 8. Mini player

- **Current:** `LunaMiniPlayer` (glass bar, height 64 dp). Tap opens Now Playing (COMPLETE, `miniPlayerTapOpensNowPlayingAndBackClosesIt`). Horizontal swipe skips with spring-back (COMPLETE, `MiniPlayerGestureFramesTest`; continuous motion not recorded). Previous, play/pause, next COMPLETE.
- **Known issue:** `docs/SOURCE_MANIFEST.md` says bar taps are not wired (stale). `UI_AUDIT.md` says tap is NOT IMPLEMENTED (stale).
- **Reference:** Vivi `AppleMiniPlayer` (already adapted), Echo `FloatingMiniPlayer.kt` (floating presentation), Mochy `PinnedBottomScaffold` (keep above nav).
- **Plan:**
  - P0: Correct the stale docs (no code).
  - P1: Add an accessible tap target for the play/pause icon, separate from the bar tap (currently the whole bar is `draggable` with no click target except via the adapter; verify in the device test which path opens Now Playing).
  - P2: Optional vertical swipe up to open Now Playing (decision D-UI-2).
  - Keep the Vivi-adapted header and manifest entry.
- **Preserve:** Skip logic, `MiniPlayerSwipe` thresholds, the adapter's "nothing without a song" rule.

### 9. Now Playing (D-N1, approved)

- **Current:** Full-screen overlay (`NowPlayingScreen`), root tagged `now-playing-root`. Two columns at ≥600 dp or landscape. Seek bar with drag-then-commit. Shuffle, repeat, speed (0.75x–2x) chips. Lyrics and Queue tabs. Like button. Device tests: 7, passing on API 29, 30, 34 (CI `49559690744`).
- **Open defects (from API 34 screenshots):**
  - **D1 (P0):** Speed chips clipped at their bottom edge in portrait.
  - **D2 (P0):** Landscape transport, shuffle, repeat and speed sit below the fold; the landscape test checks "enabled", not "visible".
- **Reference:** Vivi `Player.kt` and `Thumbnail.kt` (artwork carousel, pattern), Vivi `BlurBackdrop` (artwork backdrop, adapt), Mochy `ContainerTransform` (open motion, idea), Mochy `SeekBarStyles` (idea).
- **Plan:**
  - P0 D1: Give chips a fixed height from `LunaSize.chipHeight` and let content measure, so the bottom edge is not clipped. Add a device assertion that the chip bounds are inside the root.
  - P0 D2: In landscape, put the artwork and info in one column and transport in the second column, with the transport anchored to the bottom and scrolling disabled. Add a test that asserts the transport node's bounds are inside the screen (`boundsInRoot`), not only enabled.
  - P1: Artwork backdrop (Vivi-style blur and scrim) behind the column. Keep the palette tint (`rememberArtworkTint`) which already exists.
  - P1: Lyrics tab: plain and synced rendering. Needs lyric fixtures before it can be verified.
  - P1: Queue tab: add reorder (`moveInQueue`), remove (`removeFromQueue`), and play-next (`playNext`). These already exist in `PlaybackConnection`.
  - P2: Overflow menu for sleep timer (`setSleepTimer`) and equaliser (see 12).
- **Preserve:** D-N1 and D-N2 (do not reopen). `NowPlayingPolicy` rules and tests. Like behaviour. The `allowRemote = false` lyrics rule.
- **Do not:** Discard the current implementation. Replace it with a reference player.

### 10. Queue

- **Current:** Queue is a tab inside Now Playing (`QueuePanel`), showing the queue and "tap to seek" (`seekToQueueItem`) (COMPLETE per device test `queueTabShowsTheQueueAndTappingAnItemSeeksToIt`). Reorder, remove and play-next: NOT IMPLEMENTED (no UI).
- **Reference:** Vivi `player/Queue.kt` (reorder), Echo `ui/player/Queue.kt`.
- **Plan:** Covered in Now Playing item 9 (queue tab). No separate screen is needed for v1. A dedicated queue screen would be a product decision (D-UI-8).
- **Preserve:** `QueuePersistence`, queue restore (paused) behaviour.

### 11. Lyrics

- **Current:** Lyrics tab in Now Playing. `LyricsPanel` shows the "no lyrics" state for tones without lyrics (device test `lyricsTabShowsTheNoLyricsStateForTonesWithoutLyrics`). Remote lookup is off (`allowRemote = false`). Synced-line display NOT VERIFIED (no fixtures). Manual lyric editing: NOT IMPLEMENTED (`saveManualLyrics` exists).
- **Reference:** Vivi `component/Lyrics.kt` and `MetroLyrics.kt` (animated lines, pattern only; 3,364 and 901 lines, not portable), Echo `PlayerSyncedLyricsView.kt` (176 lines, the most portable synced-view reference), Mochy `LyricsV2.kt`.
- **Plan:**
  - P1: Build lyric fixtures (a plain LRC and a synced LRC in the androidTest assets). Then test that the current line is highlighted and scrolls.
  - P1: Rewrite a small synced-line view (about 150 lines) using Echo's `PlayerSyncedLyricsView` as a pattern. Do not copy Vivi's lyrics engine.
  - P2: Manual lyric entry through `saveManualLyrics`. Needs a text-entry sheet (product scope decision D-UI-9).
- **Preserve:** `LyricTrack`, `lineIndexAt`, `allowRemote = false`. No new online lyrics provider (per user constraint).

### 12. Equalizer

- **Current:** NOT IMPLEMENTED (no UI). `DspController` (`setBaseEq`, `setBassBoostDb`, `setEnabled`, state) is applied in `LunaRenderersFactory`. `EqPresets` exist. Named profiles table exists but is unused.
- **Known gap:** DSP state is restored only when the service starts (`docs/EQ_INTEGRATION_POINTS.md`).
- **Reference:** Echo `ui/screens/equalizer/EqScreen.kt` (386 lines; presets, profile list, "no equalisation" item), Echo `axion/CircularEqControl.kt` (idea only), Mochy `AudioLabStore` (DSP; not UI; do not port).
- **Plan:**
  - P1: A simple screen: enable toggle, bass boost slider, preset list from `EqPresets.all()`, and a "reset". Only calls existing `DspController` methods.
  - P2: Band-level editing (requires the parametric band model UI) only after P1 is verified on device.
  - P2: Profile save/load using the existing profile table, if the owner wants profiles.
  - Do not add AutoEq. Mochy's AutoEq is a large DSP feature, not a UI change.
- **Preserve:** `DspController`, `ParametricEQ`, `EqStateCodec`, renderer. **No DSP change.**
- **Decision:** D-UI-4 (scope: presets only, or bands).

### 13. Settings

- **Current:** NOT IMPLEMENTED. No settings screen. Only the `reduceTransparency` gap (`GlassTierPolicy` takes it, always false).
- **Reference:** Echo `Preference.kt`, Vivi `Material3SettingsGroup.kt`, Mochy `SettingsGroup.kt` and `SubSettingsScaffold.kt` (layout pattern).
- **Plan:**
  - P1: A settings route with a single group initially: "Reduce transparency" (maps to `GlassTier.OPAQUE`), "Reduce motion" follow-system note, and an app version line. Each row calls real code only.
  - P2: Other settings only when the backing feature exists (remote lyrics stays off with no toggle until a provider decision exists).
- **Preserve:** Use the existing DataStore pattern. `core/data/.../settings/DspSettingsStore.kt` already uses `preferencesDataStore` (`dsp_settings`), so a new settings store needs no new dependency; add a new DataStore name alongside it.

### 14. Playback settings

- **Current:** NOT IMPLEMENTED. Playback options (repeat, shuffle, speed) exist in Now Playing only. Speed persistence: COMPLETE (playback layer).
- **Reference:** Mochy `SubSettingsScaffold`, Echo `ui/screens/SettingDialoge.kt`.
- **Plan:** P2. Speed default and sleep-timer presets can go here. Sleep timer UI is covered in Now Playing overflow (9), so the settings entry only links to it.
- **Preserve:** `setSpeed`, `setRepeat`, `setShuffle` persistence.

### 15. Audio / output settings

- **Current:** NOT IMPLEMENTED. No output device UI. The DSP "enabled" flag lives in the EQ path.
- **Reference:** Echo `EqScreen` (output and EQ together); Mochy `AudioLabStore` (do not port).
- **Plan:** P2. Show the current output route only if a read-only API exists. Do not add output switching, which would need new platform code and a permission review. Decision D-UI-11 if output switching is wanted.
- **Preserve:** Audio focus behaviour in the service.

### 16. Onboarding / permissions

- **Current:** Runtime permission flow in `Permissions.kt` (`requiredRuntimePermissions(sdkInt)`, `notificationPermission()`). Library shows "Allow access to your music" with a Grant button. No onboarding screens. `POST_NOTIFICATIONS` is requested on API 33+ (and the API 24 path is still in code).
- **Reference:** Echo `WelcomeDialog.kt` (330 lines; first-run dialog), Macha's existing `Permissions.kt`.
- **Plan:**
  - P0: Verify the permission-denied state on API 29 (the Mi A2 target) and API 34. Record it. The permission flow is PARTIAL in `UI_AUDIT.md`.
  - P1: A single first-run card in Library, not a multi-page onboarding. It explains the storage permission and gives "Grant access". No marketing screens.
  - Do not add an account or sign-in step (no online services).
- **Preserve:** Permission request logic and the API-version branches (remove only as part of the minSdk 26 PR).

### 17. Dialogs, sheets, menus

- **Current:** `SongActionsSheet` (song menu), `PlaylistNameDialog`, `ConfirmDialog`, a playlist picker in the add flow. All in `CollectionsScreens.kt`. None are in the design system.
- **Reference:** Echo `BottomSheet.kt` and `Dialog.kt`; Mochy `PopupSheet.kt` and `SheetHandle.kt` (patterns); Vivi `EnumDialog.kt` (pattern).
- **Plan:**
  - P1: Move dialogs to `LunaDialog` and the song menu to `LunaSheet` (design system §3). No behaviour change.
  - P1: Standard menu items for the song menu (like, add to playlist, play next, add to queue). Play-next and add-to-queue call `playNext` and `addToQueue`, which exist.
  - P2: Overflow menu on Now Playing (sleep timer, equaliser) as a `LunaSheet`.
- **Preserve:** Confirm-before-delete for playlists. `SongActionsSheet` callbacks.

## 2. Cross-cutting items

| Item | Status | Plan |
|---|---|---|
| Speed chip clipping (D1) | Open | P0, item 9 |
| Landscape transport below fold (D2) | Open | P0, item 9 |
| Notification-shade flake on API 29 (`MiniPlayerDeviceTest` at `shade Pause`) | Open, root cause unknown | P0 investigation, separate from UI work. |
| Adaptive layout | Declared dependency, unused | Keep 600 dp rule for v1. Decide on size classes (D-UI-12). |
| minSdk 24 in code vs 26 approved | Discrepancy | Separate PR (M0.2). Do not mix with UI changes. |
| Font scale 200% | NOT VERIFIED | P1 test on API 29. |
| Dark and light theme | Dark scheme defined; light scheme defined | Verify both on device (not done). |

## 3. Decisions for the owner (product only)

| ID | Question | Recommendation |
|---|---|---|
| D-UI-2 | Vertical swipe up on mini player to open Now Playing? | Not needed for v1. Defer. |
| D-UI-3 | Library as multi-section Home, or keep the device song list? | Keep the list. Add sections only with Albums and Artists. |
| D-UI-4 | Equaliser scope: presets only, or band editing? | Presets first (P1). Bands later. |
| D-UI-7 | Is local-library search in scope for v1? | Yes, as a filter over loaded songs. No online search. |
| D-UI-8 | Dedicated queue screen, or keep the queue tab in Now Playing? | Keep the tab for v1. |
| D-UI-9 | Manual lyric entry in v1? | Defer. |
| D-UI-10 | Settings store | Resolved technically: reuse the existing DataStore pattern (`DspSettingsStore`). No decision needed. |
| D-UI-13 | Playlist drag-reorder in v1? (`reorderPlaylist` exists) | Defer to P2. |
| D-UI-11 | Audio output switching? | Defer. Needs a platform permission review. |
| D-UI-12 | Adopt window size classes? | Keep the 600 dp rule for v1. |

## 4. Technical decisions taken in this plan

- Use the existing `PlaybackConnection` and repository APIs only. No new backend.
- Fix D1 and D2 in Now Playing by layout changes, not by replacing the screen.
- Make the device assertions measure bounds (`boundsInRoot`), not only enabled state.
- Keep the minSdk change and UI work in separate PRs.
- Extract shared components (`LunaSongRow`, `LunaDialog`, `LunaSheet`, `LunaSeekBar`, `LunaChipRow`) before adding new screens, so new screens are built on them.
