# Macha V1 UI architecture

Status: **architecture plan. No UI is changed by this document.** Owner-gated items are marked **[gated]**: FloatingNav, the Now Playing build and the mini-player redesign may not start until the owner approves them.

## 1. Current UI (verified in source)

- `app/src/main/kotlin/com/luna/app/ui/LunaApp.kt`: the only root composable. It shows `LibraryScreen` and a `MiniPlayer` on top, with a Haze state (`hazeState`) and a bottom clearance measured from layout. The file's own comment says "Further destinations arrive" with later milestones. **There is no navigation graph** (`NavHost` is not used).
- `app/.../ui/LibraryScreen.kt` (176 lines): song list, scan button, runtime permission prompts (storage or media audio, plus notifications on API 33+).
- `app/.../ui/LibraryViewModel.kt` (58 lines): exposes `songs`, `playbackState`, `status`, `scanning`; commands `scanDevice`, `playFrom`, `togglePlayPause`, `next`, `previous`.
- `app/.../ui/MiniPlayer.kt` (38 lines) and the design-system glass components under `core/design-system` (`glass/LunaGlassSurface.kt`, `GlassTier.kt`, `Contrast.kt`, `components/ArtworkPalette.kt`).
- Screens that exist as source but are **not reachable**: none found. The playback controls reached from the UI are `playFrom`, `togglePlayPause`, `next`, `previous` only (inventory search, `FEATURE_INVENTORY.md`).

Consequence: V1 starts from a one-screen app. Every approved feature needs a new destination, which is the main UI decision (§3).

## 2. Principles

1. **One listening experience.** Liked, playlists, history, lyrics and EQ are reached from the same places as the library, not from separate settings silos.
2. **Playback state is owned by the service.** The UI reads `PlaybackUiState` and sends commands; it never holds shuffle, repeat or speed as its own truth (see `V1_TECHNICAL_ARCHITECTURE.md` §4).
3. **No placeholder controls.** A control is shown only when its feature works (COMPLIANCE §7).
4. **Glass is decoration, not content.** Lists are opaque or tonal. Blur is limited to the mini-player and top-level chrome, and is off below API 31.
5. **Owner gates are respected.** Anything marked **[gated]** is documented but not built.

## 3. Navigation

### 3.1 Top-level structure (decision D-N2)

Two options. The owner must choose; the recommendation is **Option A**.

| | Option A (recommended): Library tabs | Option B: standard bottom bar |
|---|---|---|
| Structure | One top-level destination, "Library", with tabs: **Songs · Liked · Playlists · History** | Four destinations in a Material `NavigationBar` |
| Risk | Low. No new chrome. Tabs are a standard Compose pattern | Adds bottom chrome that can be confused with FloatingNav (owner-locked) |
| Mini-player position | Above the nav area, as today | Must sit above the bar, which changes the layout measurements in `LunaApp` |
| Testing impact | Existing `NavigationInsetDeviceTest` is still meaningful | Needs new inset tests |

Recommended: **Option A**. It keeps the current layout and inset logic, and avoids a bottom bar until the owner has decided on FloatingNav.

### 3.2 Destinations

```
Library (top-level, tabs)
├── Songs          (existing list; adds like and add-to-playlist actions)
├── Liked          (F1)
├── Playlists      (F2)
│   └── Playlist detail (F2: order, rename, delete, play)
└── History        (F3)

Now Playing (sheet or full screen)  [gated for build]
├── Artwork, title, transport
├── Shuffle · Repeat · Speed        (F4)
├── Like                           (F1)
├── Lyrics tab                     (F5)
├── Queue sheet                    (F4)
└── Overflow: Equalizer · Sleep timer (D-S1)

Equalizer (from Now Playing overflow or Settings)   (F6)
Settings
├── Audio (EQ entry, speed default)            (F6)
├── Lyrics (remote lookup on/off, cache info)  (F5, D-L1)
├── Library (scan, permissions status)
└── About (licences, "Inspired by" credits)    (X.6)

Mini-player (persistent, existing)  [no redesign]
```

Routing is handled with Navigation Compose (to be confirmed against the dependency catalogue; not present in the current module list, so adding it is a dependency change and needs approval, see §7). A simpler alternative is a sealed `Destination` state hoisted in `LunaApp`. Either is acceptable. The choice is recorded in `V1_TECHNICAL_ARCHITECTURE.md` §3.

### 3.3 Primary user journeys

| Journey | Steps | Screens |
|---|---|---|
| J1 Like a song | Songs → overflow on row → Like (or Like button in Now Playing) | Songs, Now Playing |
| J2 Build a playlist | Songs → overflow → Add to playlist → New playlist → name → done | Songs, playlist picker, Playlists |
| J3 Reorder a playlist | Playlists → playlist → drag handle → drop | Playlist detail |
| J4 Read lyrics | Now Playing → Lyrics tab → synced or plain text, tap a line to seek | Now Playing |
| J5 Change speed | Now Playing → Speed chip → choose value | Now Playing |
| J6 Turn on EQ and pick a preset | Now Playing overflow → Equalizer → toggle, preset, bass | Equalizer |
| J7 Review history | Library → History → row → play | History |
| J8 Clear history | History → Clear → confirm | History |

## 4. Screen-to-feature mapping

| Screen | Features | Status |
|---|---|---|
| Library · Songs | F1, F2, F3 entry points | Exists (list). Actions to add |
| Library · Liked | F1 | New |
| Library · Playlists | F2 | New |
| Playlist detail | F2, F4 (play from row) | New |
| Add-to-playlist picker (sheet) | F2 | New |
| Library · History | F3 | New |
| Now Playing (sheet or screen) | F1, F4, F5, F6 entry, sleep timer (D-S1) | **[gated]**, requirements in §5 |
| Lyrics (tab in Now Playing) | F5 | New, inside gated surface |
| Queue sheet | F4 | New |
| Equalizer | F6 | New |
| Settings root, Audio, Lyrics, Library, About | F5 (toggle), F6 (entry), X.6 | New |
| Mini-player | Existing. Like and play/pause are existing surfaces. **No new controls added** until D-N1 and D8/D2/D5/D6/D9/D10 are closed | Existing |

## 5. Now Playing requirements **[gated]**

These are the requirements the owner must approve before the screen is built. They do not authorise a build.

### 5.1 Content
- Artwork (existing `ArtworkPalette` for colour), title, artist, album.
- Progress with seek; elapsed and total time.
- Transport: previous, play/pause, next. Shuffle, repeat (F4).
- Like toggle (F1). Speed control (F4). Queue entry (F4).
- Tabs or segments: **Now** (artwork and controls), **Lyrics** (F5), **Queue** (F4).
- Overflow: Equalizer (F6), sleep timer (D-S1), add to playlist (F2).

### 5.2 Playback-state presentation

| State | Presentation |
|---|---|
| Nothing loaded | Empty state with "Play from Library". No transport |
| Loading (first item) | Artwork placeholder, progress indeterminate, controls disabled |
| Buffering | Play button shows progress; controls stay enabled |
| Playing / paused | Standard icons. Shuffle and repeat show their state text to TalkBack |
| Error (stream or file) | Message with "Skip" and "Dismiss". No silent failure |
| Ended (queue finished, repeat off) | Play icon, "Queue finished" text, restart from first |
| Restoring saved queue | Queue shown, playback not started (existing `playWhenReady = false` behaviour) |
| Sleep timer running | Remaining time as text |

### 5.3 Accessibility
- Every icon has a content description. Toggles announce their state (on or off, "Repeat: all").
- Speed is a set of named steps, not a free slider, to keep TalkBack navigation short.
- Lyrics lines are focusable; the active line is announced only when the user has focus on the Lyrics tab (avoids constant announcements).
- Touch targets at least 48 dp. Works at 200 percent font scale.

### 5.4 Layout
- Phone: vertical stack; artwork fixed height; controls below. Lyrics and queue as tabs.
- Large screen (≥600 dp width): artwork and controls on the left, lyrics or queue on the right. The mini-player width cap (560 dp, existing) is unchanged.
- Landscape phone: two-column as for large screens, with artwork smaller.

## 6. States for every screen

| Screen | Loading | Empty | Error | Permission |
|---|---|---|---|---|
| Songs | Existing scan status | "No music found. Scan device." | Existing status message | Storage (API 26–32) or media audio (33+) prompt; denial shows the reason and a Settings link |
| Liked | Placeholder rows | "No liked songs yet. Tap the heart on a song." | Message and retry | None |
| Playlists | Placeholder | "Create your first playlist." | Message | None |
| Playlist detail | Placeholder | "This playlist is empty. Add songs from Library." | Message; delete failure keeps the list | None |
| History | Placeholder | "Nothing played yet." | Message | None |
| Lyrics | Spinner | "No lyrics. Add your own." | Network error with retry; not-found message | Remote lookup disabled message when the setting is off |
| Equalizer | Placeholder | Not applicable (factory presets always exist) | Import error explains what failed; state unchanged | None |
| Notifications (API 33+) | Existing | Existing | Existing | POST_NOTIFICATIONS: without it the media notification and lock-screen controls do not appear, so the app explains this |

## 7. Component responsibilities

| Component | Responsibility | Owns state? |
|---|---|---|
| `LunaApp` (root) | Destination state, mini-player placement, Haze source | Destination only |
| `LibraryScreen` tabs | Hosts Songs, Liked, Playlists, History | No |
| `SongRow` (shared, to create) | One row with artwork, title, artist, like indicator, overflow actions | No; receives state |
| `SongActionsSheet` (to create) | Like, add to playlist, play next, add to queue, remove from playlist (context-dependent) | No |
| `PlaylistPicker` (to create) | Choose or create a playlist | No |
| `PlaylistDetailScreen` (to create) | Reorder via drag, rename, delete | ViewModel |
| `HistoryScreen` (to create) | List, clear with confirmation | ViewModel |
| `NowPlayingScreen` **[gated]** | Composes transport, like, speed, tabs | ViewModel reading `PlaybackUiState` |
| `LyricsView` (to create) | Renders a `LyricTrack`, active-line highlight, tap to seek | Receives `LyricTrack` and playback position |
| `QueueSheet` (to create) | Shows queue, remove, reorder | Reads queue from service |
| `EqualizerScreen` (to create) | Toggle, presets, bass, import | ViewModel over `DspController` and profile store |
| `SettingsScreen` family (to create) | Toggles and information only; no business logic | ViewModels per section |
| `MiniPlayer` (existing) | Now playing summary, play/pause and existing controls | Reads state; **no change** in V1 |

Design-system additions (to create, minimal): a `Toggle` row, a `SegmentedSpeed` control (named steps), an empty-state component, and an error-state component. Each must use existing tokens in `core/design-system/theme`.

## 8. Liquid Glass and Android 8 strategy

- **Tiers (existing):** `BLUR` for API 31+ with Haze; `TONAL` for API 24–30 (after the minSdk change: 26–30); `OPAQUE` when reduce-transparency is on (`GlassTierPolicy.tierFor`).
- **API 26 target:** users on 26–30 get `TONAL`. This is the existing behaviour for those versions, so no visual regression is introduced by the minSdk change.
- **Where glass appears in V1:** the mini-player and top-level chrome only. Lists, lyrics text, EQ controls and settings are opaque or tonal. This keeps text contrast within `Contrast.kt` checks and avoids blur over scrolling text.
- **Reduce transparency:** forces `OPAQUE`. The Settings screen will expose the system setting's state and not add a second toggle.
- **Haze on API 26–30:** not used for blur. The existing `TONAL` path uses a scrim and tonal layering (`GLASS_RENDERING.md`).
- **Verification:** screenshot tests exist (`GlassSurfaceScreenshotTest`). They prove appearance, not behaviour. Visual claims need a recorded screenshot on each tier and a human check (COMPLIANCE §7).

## 9. Small and large screens

- Phone (under 600 dp): single column, tabs as the top bar of Library.
- Tablet and large screen (600 dp and above): Library list and detail in two panes where it helps (Playlists list and detail). Now Playing uses the two-column layout (§5.4).
- The mini-player keeps its existing 560 dp width cap.
- Tested sizes for V1: 360×800 phone, 412×915 phone, 600×960 (or the nearest emulator), and one landscape size.

## 10. Owner decisions needed for UI

1. D-N1: approve the Now Playing requirements (§5) before any build.
2. D-N2: choose Option A (tabs) or Option B (bottom bar). Recommended A.
3. D-N3: include the queue sheet in V1 (recommended).
4. Approve the new components and the navigation dependency (§3.2, §7).
