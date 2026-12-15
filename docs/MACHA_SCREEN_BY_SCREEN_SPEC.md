# Macha screen-by-screen specification

> **Stage D correction (2026-12-08).** Seven owner decisions are frozen in `MACHA_OWNER_DECISION_FREEZE.md` (D-G8, D-N1/D-N2, D-V1/D-V2, D-P2, D-H1, D-GF, D-M1), with the implementation contract in `MACHA_IMPLEMENTATION_CONTRACT.md`. Where this document differs, the freeze governs. Superseded statements are marked inline and not deleted. **C.1 remains NOT APPROVED.**

> **Stage C correction (2026-12-08).** Navigation is **Option B** (standard bottom navigation with separate destinations), as the owner directed. Where this document recommends replacing the bottom bar with tabs, that recommendation is withdrawn. The destination set is open (owner decision N-1 in `MACHA_OWNER_DECISION_REGISTER.md`). Other corrections: `MACHA_MASTER_PRODUCT_ROADMAP.md` §14.


Status: specification (Stage B). Nothing here is built. Each screen is gated as described in `MACHA_COMPLETE_UI_ARCHITECTURE.md` §3.

Read with: `MACHA_COMPLETE_UI_ARCHITECTURE.md` (current code, navigation, decisions N-1 and others), `MACHA_VISUAL_DESIGN_SYSTEM.md` (tokens and components), `MACHA_UI_FEATURE_GAP_ANALYSIS.md` (feature status), `MACHA_UI_IMPLEMENTATION_ROADMAP.md` (stage each screen belongs to).

## Conventions

- **Backend (existing)** lists functions verified in source. **Backend (missing)** lists what must be added. Adding a DAO query or repository function is allowed. Changing a table, column or migration is not (schema freeze).
- Status labels follow `UI_AUDIT.md`: COMPLETE, PARTIAL, NOT IMPLEMENTED, NOT VERIFIED. "Current" describes the shipped code.
- Every screen lists the 13 required fields in the same order:
  1 Purpose · 2 Layout · 3 Components · 4 Entry and exit · 5 Interactions · 6 Loading · 7 Empty · 8 Error · 9 Accessibility · 10 Small and landscape · 11 Backend (existing) · 12 Backend (missing) · 13 Tests.
- Phone is ≤ 599 dp wide, tablet 600–839 dp, large 840 dp and above (see visual system §9).

## Index and priority

Priority: **P0** fix before the physical-device verification build; **P1** Stage 4–7 of the roadmap; **P2** later; **P3** vision, gated.

| ID | Screen or surface | Current status | Priority | Stage |
|---|---|---|---|---|
| S01 | App shell and navigation | PARTIAL (bottom bar, 3 tabs) | P1 | 4 (after N-1) **Stage D:** five destinations decided (freeze §3). The status column still describes the shipped three-destination bar. |
| S02 | Home | NOT IMPLEMENTED | P1 | 4 |
| S03 | Songs (Library tab, with segments) | PARTIAL | P0 for defects; P1 for segments | 1, 4 |
| S04 | Albums grid | NOT IMPLEMENTED | P1 | 4 |
| S05 | Album detail | NOT IMPLEMENTED | P1 | 4 |
| S06 | Artists list | NOT IMPLEMENTED | P1 | 4 |
| S07 | Artist detail | NOT IMPLEMENTED | P1 | 4 |
| S08 | Liked | COMPLETE (list, unlike) | P2 (visual only) | 2 |
| S09 | Playlists list | COMPLETE | P2 | 2 |
| S10 | Playlist detail | COMPLETE (play, move, remove) | P2 | 2 |
| S11 | Create and rename playlist | COMPLETE | P2 | 2 |
| S12 | Edit playlist (sheet) | PARTIAL (buttons on detail, no sheet) | P2 | 2 |
| S13 | Add to playlist (sheet) | PARTIAL (inside song menu) | P1 | 4 |
| S14 | Song actions sheet | PARTIAL (like, membership) | P1 | 4 |
| S15 | Search, results, filters, sort | NOT IMPLEMENTED | P1 | 5 |
| S16 | History (recently played) | NOT IMPLEMENTED | P1 | 4 |
| S17 | Recently added | NOT IMPLEMENTED | P1 | 4 |
| S18 | Library scanning and refresh states | PARTIAL | P0 (scanner defects) | 3 |
| S19 | Mini player | COMPLETE | P0 (doc corrections only) | 1 |
| S20 | Now Playing, Now tab | PARTIAL (defects D1, D2) | P0 | 1, 6 |
| S21 | Now Playing, Lyrics tab | PARTIAL (synced unverified) | P1 | 8 |
| S22 | Now Playing, Queue tab | PARTIAL (view, seek, remove) | P1 | 7 |
| S23 | Now Playing overflow sheet | NOT IMPLEMENTED | P1 | 9 |
| S24 | Sleep timer sheet | NOT IMPLEMENTED (service exists) | P1 | 9 |
| S25 | Playback states: error, buffering, ended | NOT IMPLEMENTED | P0 | 6 |
| S26 | Equaliser | NOT IMPLEMENTED (DSP exists) | P1 | 10 |
| S27 | Parametric EQ import and band editor | NOT IMPLEMENTED | P2 | 10 |
| S28 | Audio info and output | NOT IMPLEMENTED | P2 | 10 |
| S29 | Settings root | NOT IMPLEMENTED | P1 | 11 |
| S30 | Appearance | NOT IMPLEMENTED (config exists, not wired) | P1 | 11 |
| S31 | Playback settings | NOT IMPLEMENTED | P2 | 11 |
| S32 | Library settings | NOT IMPLEMENTED | P2 | 11 |
| S33 | Sources and lyrics | NOT IMPLEMENTED | P1 (lyrics toggle) | 11 |
| S34 | About and licences | NOT IMPLEMENTED | P1 | 11 |
| S35 | Onboarding and permissions | PARTIAL (prompts only) | P1 | 12 |
| S36 | Dialogs and confirmations | PARTIAL | P1 | 3 |
| S37 | Notification and lock-screen controls | NOT VERIFIED on Macha (media notification exists) | P0 (verify) | 13 |
| S38 | Audio focus and interruptions | NOT VERIFIED on device | P0 (verify) | 13 |
| S39 | Headphone and Bluetooth | NOT VERIFIED | P1 (verify) | 13 |
| S40 | System navigation and insets | PARTIAL (`NavigationInsetDeviceTest`) | P1 | 14 |
| S41 | Unsupported and unavailable states | NOT IMPLEMENTED | P1 | 11 |

---

## Application shell

### S01 Application shell and navigation

1. **Purpose.** Host every top-level destination and overlay, and keep the mini player and system bars correct.
2. **Layout.** Top app bar with the section title, a search icon and a settings icon (Library destinations). Bottom navigation bar with separate destinations (Option B). The candidate destination set is owner decision N-1 (recommended: Library, Search, Playlists, History, Liked). The mini player sits above the bottom bar and the system inset. **Stage D:** five destinations in order (D-N2; freeze §3).
3. **Components.** `LunaAppScaffold` (new, wraps `Scaffold`), `LunaTopBar` (new), `LunaNavigationBar` (existing `NavigationBar`, extended), `LunaMiniPlayer` (exists), `NowPlayingOverlay` (exists as `NowPlayingRoute`, gains transition).
4. **Entry and exit.** Launch opens the default destination (or the last one, saved). Exit with back from the default destination.
5. **Interactions.** Tap a destination to switch. Horizontal swipe between destinations is not part of v1.
6. **Loading.** The shell renders immediately. Each destination shows its own loading state (`LunaLoadingBlock`).
7. **Empty.** Not applicable to the shell.
8. **Error.** A failed destination shows its own error state. The shell never blanks.
9. **Accessibility.** Destinations use the navigation bar semantics with a selected state. The top bar actions have labels ("Search", "Settings"). Focus order: top bar, content, mini player, bottom bar.
10. **Small and landscape.** Tabs scroll horizontally on phones. Tablets show the same tabs with a wider row. Landscape keeps the tab row and moves the mini player to the bottom inset.
11. **Backend (existing).** `LunaTab` enum, `openPlaylistId` state, `nowPlayingOpen` state, `miniClearance` calculation.
12. **Backend (missing).** Remember last tab and scroll position (a small DataStore key, a new key in an existing store pattern; no schema change).
13. **Tests.** Extend `NavigationInsetDeviceTest` to tab order and back behaviour. New: back from each detail returns to the same tab and scroll position. Screenshot at 360×800, 412×915 and landscape.

### S02 Home

1. **Purpose.** Start page. Show what to play now, from the user's own library. It is a dashboard of shelves, not a feed.
2. **Layout.** Vertical list of shelves. Each shelf: section header with "See all", then a horizontal row of cards (album or song). Shelves, in order: Continue (last played, one large card), Recently played (S16), Recently added (S17), Most played, Liked (first 10), Playlists (first 6), Albums (first 10).
3. **Components.** `LunaSectionHeader` (exists, extend with action), `LunaShelf` (new), `LunaAlbumCard` (new), `LunaSongCard` (new), `LunaMiniPlayer` clearance.
4. **Entry and exit.** A candidate destination (N-1), or a Library segment.
5. **Interactions.** Tap a song card plays from the shelf (with that shelf as the queue). Tap an album card opens S05. Long-press a card opens S14. "See all" opens the matching destination.
6. **Loading.** Shelf-level skeletons (`LunaLoadingBlock`) with the same heights as the cards, so content does not jump.
7. **Empty.** A new user (no plays, no likes) sees a single empty state: "Your library is ready. Play a song to start" with a Play button that plays the first song in Songs. A shelf with no content is hidden, never shown empty.
8. **Error.** A failed shelf shows an inline line with "Try again". Other shelves still render.
9. **Accessibility.** Each card is one focusable element with a description: title, artist, and "Play" or "Open". Shelf headers are headings.
10. **Small and landscape.** Cards 140 dp on phone, 160 dp on tablet. Landscape shows up to 6 cards per shelf.
11. **Backend (existing).** `LibraryRepository.recentlyPlayed(limit)`, `mostPlayed(limit)`, `likedSongs()`, `playlists()`, `albums()`. `PlaybackConnection.play(songs, startIndex)`.
12. **Backend (missing).** "Recently added" needs a query on `songs.date_added` (S17). Album and artist counts on cards need I-4 fixed. The "Continue" card needs the last queue position (exists in `playback_queue`, read through the queue DAO or a repository function).
13. **Tests.** Unit: shelf builder (hides empty shelves, orders shelves). Device: empty library shows the single empty state; a played song appears in Recently played; "See all" navigates. Screenshots: empty, populated, landscape.

### S03 Songs (Library tab with segments)

1. **Purpose.** The complete local library. Default list for finding and playing a song.
2. **Layout.** Segmented control at the top: Songs · Albums · Artists (Albums and Artists are S04 and S06). Below: sort and filter row (Sort: Title, Artist, Album, Recently added, Most played; Filter: Liked only). Then the list.
3. **Components.** `LunaSegmentedControl` (new), `LunaSortFilterRow` (new), `LunaSongRow` (extract from `SongRow`), `LunaSectionHeader` (letter index headers when sorted by title).
4. **Entry and exit.** From the Library destination (Songs segment).
5. **Interactions.** Tap a row to play. Tap the trailing more button to open S14. Long-press opens S14. Swipe a row (later, S01 gesture rule) to add to queue. Pull to rescan (S18).
6. **Loading.** First scan: a list of `LunaLoadingBlock` rows with a "Reading your music…" line. Subsequent: the existing list stays, with a thin progress line.
7. **Empty.** No permission: S35 prompt. Permission granted and no files: "No music found on this device" with "Scan again" and a hint about where audio files must be.
8. **Error.** Scan failure: `LunaEmptyState` with the message from `LunaResult` and "Try again". Permission revoked: back to S35.
9. **Accessibility.** Rows read as: title, artist, duration, liked state. Segment control announces selected segment. Sort changes are announced.
10. **Small and landscape.** Single-column list on all sizes. On tablet 600 dp and above, the list stays one column with a wider row. Mini player clearance keeps the last row visible.
11. **Backend (existing).** `LibraryRepository.songs()` (sorted by title in DAO), `albums()`, `artists()`, `setLiked`, `PlaybackConnection.play(songs, startIndex)`, `LibraryViewModel.scanDevice()`, `playbackState`.
12. **Backend (missing).** Sort by artist, album, date added, play count (repository function sorts the list; no schema change). I-5: the scanner must delete rows for removed files, or songs stay visible. I-4: album and artist counts. **Stage D:** D-GF decided: soft removal only after a successful scan, with playlist and like references kept (freeze §7).
13. **Tests.** Unit: sort comparators (stable, case-insensitive). Device: sort changes order; liked filter; scan with a removed file no longer shows it (after I-5); row play starts the expected track. Screenshots: populated, scanning, empty, permission denied.

### S04 Albums grid

1. **Purpose.** Browse by album, with artwork as the main cue.
2. **Layout.** Two-column grid on phone, three or four on tablet, adaptive minimum width 160 dp. Each cell: square artwork (radius 16 dp), title, artist, song count.
3. **Components.** `LunaAlbumCard`, `LunaArtwork` (exists), `LunaSortFilterRow`.
4. **Entry and exit.** Segment on S03. Tap opens S05. Exit to S03 or Now Playing.
5. **Interactions.** Tap opens detail. Long-press opens an album actions sheet (play, shuffle, add to queue, add to playlist) (S14 variant).
6. **Loading.** Grid of square skeletons.
7. **Empty.** "No albums yet. Albums come from your music files' album tags." with "Scan again".
8. **Error.** Inline "Could not load albums. Try again."
9. **Accessibility.** Cell description: "Album title by artist, N songs". Grid items have role button.
10. **Small and landscape.** Adaptive columns. Landscape uses the extra width for more columns, not larger art.
11. **Backend (existing).** `LibraryRepository.albums()`, `AlbumEntity` (`artwork_uri`).
12. **Backend (missing).** Real `song_count` (I-4). Songs for an album (no repository function; a `songs` filter by `album_id` is needed, a new DAO query).
13. **Tests.** Unit: count is correct after scan. Device: grid shows album covers and counts; tapping opens S05. Screenshots: phone portrait, tablet, empty.

### S05 Album detail

1. **Purpose.** One album: play it, see its songs.
2. **Layout.** Header: artwork (square, up to 240 dp), album title, artist (tappable to S07), year if known, song count and total duration. Actions row: Play, Shuffle. Then the track list with track numbers (`track_number`).
3. **Components.** `LunaDetailHeader` (new), `LunaActionRow` (new, Play, Shuffle), `LunaSongRow` (extracted).
4. **Entry and exit.** From S04, S07, or a Home card. Back returns to the origin.
5. **Interactions.** Play starts at track 1. Shuffle uses `setShuffle(true)` before play. Tap a row plays from there. More opens S14.
6. **Loading.** Header skeleton plus track rows.
7. **Empty.** Not reachable (albums exist only with songs). If the album has no songs after a rescan, show "This album has no songs on this device" with back.
8. **Error.** Inline error with "Try again".
9. **Accessibility.** Play and Shuffle have labels. The header is a heading. Track rows include the track number.
10. **Small and landscape.** Landscape places artwork left and the list right on tablets; on phones, the header scrolls away.
11. **Backend (existing).** `albums()`, `songs()`, `PlaybackConnection.play`, `setShuffle`.
12. **Backend (missing).** Songs by album id (new DAO query on `songs.album_id`, ordered by `track_number`). Total duration (sum of `duration_ms`, computed in the repository).
13. **Tests.** Unit: track order. Device: Play starts track 1; Shuffle sets shuffle on; back returns to S04. Screenshots: header with and without year.

### S06 Artists list

1. **Purpose.** Browse by artist.
2. **Layout.** List (or grid of circular artwork) of artist name, album count and song count. Artist artwork is taken from the first album.
3. **Components.** `LunaArtistRow` (new), `LunaArtwork` (circle variant).
4. **Entry and exit.** Segment on S03. Tap opens S07.
5. **Interactions.** Tap opens detail. Long-press opens an artist actions sheet (play, shuffle).
6. **Loading.** Row skeletons.
7. **Empty.** "No artists yet." with "Scan again".
8. **Error.** Inline retry.
9. **Accessibility.** "Artist name, N albums, M songs".
10. **Small and landscape.** Single column on phone; two columns from 600 dp.
11. **Backend (existing).** `artists()`, `ArtistEntity.artwork_uri`.
12. **Backend (missing).** Real `album_count` and song count (I-4). Artist artwork: the scanner writes `null`; derive from first album (repository function).
13. **Tests.** Unit: counts. Device: list populated; tap opens S07.

### S07 Artist detail

1. **Purpose.** One artist: their albums and songs.
2. **Layout.** Header: artist name, album and song counts, Play and Shuffle. Then a section "Albums" (horizontal row of S04 cards), then "Songs" (rows).
3. **Components.** `LunaDetailHeader`, `LunaActionRow`, `LunaShelf`, `LunaSongRow`.
4. **Entry and exit.** From S06, S05 artist link, or S14. Back returns to origin.
5. **Interactions.** Album card opens S05. Play plays all songs by the artist, in album order.
6. **Loading.** Skeleton header and rows.
7. **Empty.** Not reachable without songs. Post-rescan empty: back with a message.
8. **Error.** Inline retry.
9. **Accessibility.** Headings for sections. Counts announced.
10. **Small and landscape.** As S05.
11. **Backend (existing).** `artists()`, `albums()`, `songs()` (filter in memory by `artistId` for now).
12. **Backend (missing).** Songs by artist id (new DAO query). Note: artist matching uses `artist_id`, which MediaStore may leave null for some files, so tests must cover missing ids.
13. **Tests.** Device: album row opens album; Play plays all songs. Unit: artist with null id falls back to the name.

---

## Library personal collections

### S08 Liked

1. **Purpose.** The user's favourites, in one place.
2. **Layout.** Header with count ("12 songs") and Play, Shuffle. Then the list of liked songs.
3. **Components.** `LunaSectionHeader` (exists), `LunaActionRow`, `LunaSongRow`.
4. **Entry and exit.** Bottom destination or Library segment (N-1), or a Home shelf.
5. **Interactions.** Tap plays from that position. Like button on the row unlikes, with the row removed on confirm-free animation (matches existing behaviour). Play, Shuffle use the liked list.
6. **Loading.** Row skeletons.
7. **Empty.** Exists: "No liked songs yet" with the hint to like a song from the Now Playing screen or a song's menu.
8. **Error.** Exists in `CollectionsScreens` (`ErrorLine`).
9. **Accessibility.** Like toggles announce on/off ("Remove from liked"). Existing labels kept.
10. **Small and landscape.** Single column.
11. **Backend (existing).** `likedSongs()`, `setLiked`, `PlaybackConnection.play`.
12. **Backend (missing).** Sort options (S03 sort rule). Shuffle play is a UI call, not new backend.
13. **Tests.** Existing: `CollectionsDeviceTest.likeFromTheSongMenuAppearsOnTheLikedTab`. New: Play and Shuffle buttons; count matches.

### S09 Playlists list

1. **Purpose.** All playlists, with create.
2. **Layout.** List of playlist rows: cover (first song's artwork, or a placeholder), name, song count. A "New playlist" action at the top.
3. **Components.** `LunaPlaylistRow` (new), `LunaArtwork`, `LunaButton` (primary, for New playlist).
4. **Entry and exit.** Playlists destination. Tap opens S10.
5. **Interactions.** Tap opens detail. Long-press opens playlist actions (play, rename, delete).
6. **Loading.** Row skeletons.
7. **Empty.** Exists: "No playlists yet" with "New playlist".
8. **Error.** Exists in list screens (inline).
9. **Accessibility.** "Playlist name, N songs".
10. **Small and landscape.** Single column; two columns from 600 dp.
11. **Backend (existing).** `playlists()` (combined with memberships), `createPlaylist`, `deletePlaylist`.
12. **Backend (missing).** Cover from first song is UI logic over existing data (the playlist entity has `artwork_uri` that is never set). `is_smart` is unused and stays unused in v1.
13. **Tests.** Existing playlist tests. New: cover fallback when a playlist is empty.

### S10 Playlist detail

1. **Purpose.** One playlist: play, order, and remove songs.
2. **Layout.** Header: name, count, total duration, Play, Shuffle, overflow (rename, delete). List of songs with position numbers and per-row move up, move down, remove.
3. **Components.** `LunaDetailHeader`, `LunaActionRow`, `LunaSongRow` with trailing controls, `LunaOverflowMenu` (new).
4. **Entry and exit.** From S09. Back returns to S09 with scroll kept.
5. **Interactions.** Play starts at the top. Move up and down reorder via the existing repository function (`reorderPlaylist`). Remove calls `removeFromPlaylist`. Overflow: rename (S11), delete (S36 confirm).
6. **Loading.** Skeleton.
7. **Empty.** Exists: "This playlist is empty" with the hint to use the song menu.
8. **Error.** Exists: "Playlist not found. It may have been deleted." with back.
9. **Accessibility.** Move buttons announce "Move <title> up" and "Move <title> down" (exists). Add a list-level description for reorder. Remove announces "Remove <title> from playlist".
10. **Small and landscape.** Same as S05.
11. **Backend (existing).** `playlist(id)`, `playlistSongs(id)`, `renamePlaylist`, `deletePlaylist`, `removeFromPlaylist`, `reorderPlaylist`, `PlaybackConnection.play`, `setShuffle`.
12. **Backend (missing).** Drag reorder (UI only, later, D-4). Duration sum (repository computed).
13. **Tests.** Existing playlist device tests. New: reorder then play starts in the new order; remove updates count and membership; delete confirm cancels correctly.

### S11 Create and rename playlist

1. **Purpose.** Name a playlist.
2. **Layout.** Dialog with one text field, label "Name", and Cancel and Save.
3. **Components.** `LunaDialog` (extracted from `PlaylistNameDialog`), `LunaTextField`.
4. **Entry and exit.** From S09 (create) or S10 overflow (rename). Closes on save or cancel.
5. **Interactions.** Save is disabled until the name has text. Trimmed name is saved. Duplicate names are allowed (no rule exists; keep current behaviour).
6. **Loading.** Save shows a spinner only if the write takes over 300 ms (not expected).
7. **Empty.** Blank field: Save disabled.
8. **Error.** Write error shows an inline line.
9. **Accessibility.** Field focuses on open. Keyboard action "Done" saves.
10. **Small and landscape.** Dialog width 560 dp max.
11. **Backend (existing).** `createPlaylist(name)`, `renamePlaylist`.
12. **Backend (missing).** None.
13. **Tests.** Existing name dialog tests. New: blank name keeps Save disabled; rename keeps order.

### S12 Edit playlist (sheet)

1. **Purpose.** A focused place to reorder and remove songs, for longer playlists.
2. **Layout.** Modal bottom sheet, 90% height, with the song list and Done.
3. **Components.** `LunaSheet` (new), `LunaSongRow` in edit mode.
4. **Entry and exit.** From S10 "Edit". Done closes.
5. **Interactions.** Same operations as S10 move and remove, and drag later.
6. **Loading.** Not applicable (uses S10 data).
7. **Empty.** Removing the last song shows the S10 empty state after Done.
8. **Error.** As S10.
9. **Accessibility.** Sheet title "Edit playlist". Focus returns to Edit on close.
10. **Small and landscape.** Full height in landscape.
11. **Backend (existing).** As S10.
12. **Backend (missing).** None.
13. **Tests.** Device: edit, Done, detail reflects changes.

### S13 Add to playlist (sheet)

1. **Purpose.** Add a song to one or more playlists.
2. **Layout.** Sheet titled "Add to playlist", list of playlists with a check mark where the song is a member, and "New playlist".
3. **Components.** `LunaSheet`, `LunaCheckRow` (new).
4. **Entry and exit.** From S14 or the Now Playing overflow. Close on tap outside or Done.
5. **Interactions.** Tap a row toggles membership immediately (`addToPlaylist` or `removeFromPlaylist`). "New playlist" opens S11, then adds the song.
6. **Loading.** Membership is read from the flow, no spinner.
7. **Empty.** No playlists: only "New playlist".
8. **Error.** Inline "Could not update playlist" on that row.
9. **Accessibility.** Each row is a checkbox with state. Changes are announced.
10. **Small and landscape.** As S14.
11. **Backend (existing).** `playlists()` (membership included), `addToPlaylist`, `removeFromPlaylist`, `createPlaylist`.
12. **Backend (missing).** None.
13. **Tests.** Device: toggling membership updates the playlist; "New playlist" adds the song to the new list.

### S14 Song actions sheet

1. **Purpose.** Every action on one song, in one place.
2. **Layout.** Sheet header with artwork, title, artist. Action list: Play next, Add to queue, Like or Unlike, Add to playlist (opens S13), Go to album (S05), Go to artist (S07), Song info (S28 sheet), Remove from this playlist (only inside a playlist).
3. **Components.** `LunaSheet`, `LunaSheetAction` (new, a list item with icon and label).
4. **Entry and exit.** From any song row. Close after an action that completes; stay open for toggles only if there is a visible result.
5. **Interactions.** Play next calls `playNext(song)`. Add to queue calls `addToQueue(song)`. Like calls `setLiked`. Each action shows a brief snackbar ("Playing next", "Added to queue").
6. **Loading.** None (actions are local).
7. **Empty.** Not applicable.
8. **Error.** Failed write shows in the sheet's status line.
9. **Accessibility.** Each action is a button with its label. The sheet title is the song title.
10. **Small and landscape.** Sheet max width 560 dp.
11. **Backend (existing).** `PlaybackConnection.playNext`, `addToQueue`, `LibraryRepository.setLiked`, `addToPlaylist`, `removeFromPlaylist`, `getSong`.
12. **Backend (missing).** None for these actions. Play next and add to queue are not yet called from the UI anywhere (verified).
13. **Tests.** Device: Play next and Add to queue change the queue order; Like updates; Go to album opens S05. Unit: action list depends on context (inside playlist or not).

---

## Search

### S15 Search, results, filters and sort

1. **Purpose.** Find a song, album or artist in the local library quickly.
2. **Layout.** Full-screen search. Top: search field with back arrow, focused on open. Below: filter chips (Songs, Albums, Artists, Liked, Playlists). Results grouped by type, then sort control (Relevance, Title, Artist, Most played).
3. **Components.** `LunaSearchField` (new), `LunaChipRow` (new, shared with speed), `LunaSectionHeader`, `LunaSongRow`, `LunaAlbumCard` (row variant), `LunaArtistRow`.
4. **Entry and exit.** From the top bar search icon (S01). Back closes search and restores the previous tab.
5. **Interactions.** Typing filters after 150 ms. Tap a result: song plays from results, album opens S05, artist opens S07. Recent searches shown when the field is empty (stored in a DataStore key; see missing backend).
6. **Loading.** Local search is fast. Show results immediately; no spinner unless a query takes over 300 ms.
7. **Empty.** Empty field: recent searches and a hint. No results: "No matches for '<query>'" with "Clear". Never suggest online results.
8. **Error.** A failed query shows "Search failed. Try again."
9. **Accessibility.** The field has a label "Search your library". Result counts are announced ("5 songs match").
10. **Small and landscape.** Results in one column; tablet shows songs and albums side by side.
11. **Backend (existing).** `songs()`, `albums()`, `artists()`, `playlists()` (in memory). No search function exists.
12. **Backend (missing).** Search query over `songs.title`, `artist`, `album`, and `albums.title`, `artists.name`. Preferably a DAO `LIKE` query (no schema change). `MusicSource.search` must **not** be wired (no implementation, and it is a new online boundary). Recent searches: a small DataStore list.
13. **Tests.** Unit: normalisation (case, diacritics, whitespace); ranking. Device: type a title, result plays. No-match state. Clear restores recents.

---

## History and recency

### S16 History (recently played)

1. **Purpose.** A list of what the user played, with times.
2. **Layout.** Grouped by day ("Today", "Yesterday", date). Each row: artwork, title, artist, time, and a "completed" marker if the play finished. Header action: Clear history.
3. **Components.** `LunaSectionHeader` (date groups), `LunaSongRow` with a trailing time label, `LunaConfirmDialog` (S36).
4. **Entry and exit.** From the History destination (N-1)
5. **Interactions.** Tap plays the song. Clear history asks for confirmation. Clear removes history rows only; play counts stay (D-H3 recommendation; owner must confirm).
6. **Loading.** Row skeletons.
7. **Empty.** "Nothing played yet. Songs you play will appear here."
8. **Error.** Inline retry.
9. **Accessibility.** Group headers are headings. Each row reads time and completion.
10. **Small and landscape.** Single column.
11. **Backend (existing).** `play_history` via `PlayHistoryTracker` (records listened ms and completed); `historyDao.allFlow()`; `recentlyPlayed(limit)` (distinct songs only).
12. **Backend (missing).** A repository function returning history entries with timestamps, grouped by day (new query over the existing table). A DAO delete for history rows (new query; no schema change). Decision D-H3 (owner confirmation of what Clear removes). Decision P-2 (play-count rule) also affects what the list means.
13. **Tests.** Unit: grouping by day across midnight and time zones. Device: a played song appears; Clear removes rows and keeps `play_count`.

### S17 Recently added

1. **Purpose.** Songs added to the device recently.
2. **Layout.** A list sorted by `date_added` descending, with the added date in the row subtitle.
3. **Components.** `LunaSongRow`.
4. **Entry and exit.** From the Home shelf or S03 sort. Back to origin.
5. **Interactions.** As S03.
6. **Loading.** Row skeletons.
7. **Empty.** "No recently added songs."
8. **Error.** Inline retry.
9. **Accessibility.** Row reads title, artist, and "Added <date>".
10. **Small and landscape.** Single column.
11. **Backend (existing).** `songs.date_added` is stored by the scanner.
12. **Backend (missing).** A DAO query ordered by `date_added` (new query; no schema change). Depends on I-5 so removed files do not appear.
13. **Tests.** Unit: order. Device: a newly scanned file appears at the top.

---

## Library state

### S18 Library scanning and refresh states

1. **Purpose.** Show what the library is doing, and let the user refresh it.
2. **Layout.** A thin progress line under the segmented control while scanning. A status line ("Last scanned 2 minutes ago", "Scanning…", "142 songs"). Pull-to-refresh on the Songs list triggers a scan.
3. **Components.** `LunaProgressLine` (new), `LunaStatusLine` (new), pull-to-refresh container.
4. **Entry and exit.** Automatic on app start. Manual through pull or "Scan again".
5. **Interactions.** A second scan while one runs is ignored (existing behaviour in `scanDevice`).
6. **Loading.** Scanning: progress line and the existing list. First scan: skeleton list.
7. **Empty.** No files: S03 empty state.
8. **Error.** Permission revoked: S35 prompt. Other failures: status line shows the message and "Try again".
9. **Accessibility.** The progress line announces "Scanning your library". Completion is announced once.
10. **Small and landscape.** Same placement on all sizes.
11. **Backend (existing).** `LibraryViewModel.scanning`, `status`, `scanDevice()`, `MediaStoreScanner.scan()` (returns `LunaResult<Int>`).
12. **Backend (missing).** Scanner removal of missing files (I-5). A last-scan timestamp (DataStore key). Album and artist counts (I-4) are written during scan.
13. **Tests.** Unit: scan result to status text. Device: scan with a removed file (I-5). Permission revoked during a session returns to S35.

---

## Playback

### S19 Mini player

1. **Purpose.** Keep playback visible and controllable from every top-level screen.
2. **Layout.** Floating glass bar above the bottom inset, 64 dp tall, 16 dp radius (as `LunaMiniPlayer`). Artwork (48 dp), title and artist (marquee when long), previous, play or pause, next. A thin progress indicator along the bottom edge.
3. **Components.** `LunaMiniPlayer` (exists). Add the progress edge (new).
4. **Entry and exit.** Shown when a song is loaded. Tap the bar opens S20 (exists). Swipe horizontally skips (exists). Hidden while S20 is open.
5. **Interactions.** Tap on the artwork or text opens Now Playing (exists). Tap play or pause, previous, next act without opening. Swipe up to open Now Playing (proposed, D-UI-2 recommendation: defer).
6. **Loading.** When the first item is loading, the bar shows the artwork placeholder and disabled transport (see S25).
7. **Empty.** No song: the bar is not shown (existing rule).
8. **Error.** Playback error: the bar shows the S25 error line with Skip and Dismiss.
9. **Accessibility.** The bar's tap target is the whole text area, not the whole bar, so that the controls are not hidden behind it. Each control has a label (exists). Custom actions for skip (exists).
10. **Small and landscape.** Width capped at 560 dp on tablets (exists). Landscape keeps the same height.
11. **Backend (existing).** `PlaybackConnection.state`, `togglePlayPause`, `next`, `previous`, `MiniPlayerSwipe` threshold logic.
12. **Backend (missing).** Progress value on the bar: the position is already in `NowPlaying.positionMs`. Playback error and buffering states (S25).
13. **Tests.** Existing: `MiniPlayerDeviceTest`, `MiniPlayerGestureFramesTest`, `miniPlayerTapOpensNowPlayingAndBackClosesIt`. New: the progress edge matches the position within 1 s. Known open issue: the API 29 notification-shade flake (`MiniPlayerDeviceTest` at "shade Pause") must be root-caused before this screen changes.

### S20 Now Playing, Now tab

1. **Purpose.** The main playback screen. Most important surface in the app.
2. **Layout.** Phone portrait: top bar (close, title "Now playing", overflow); artwork (square, up to 360 dp, radius 24 dp, centred); title and artist (and album, as subtitle); like button beside the title; seek bar with elapsed and total time; transport row (previous, play or pause 64 dp, next); secondary row (shuffle, repeat, speed); tabs at the bottom: Now · Lyrics · Queue. The artwork-derived backdrop sits behind everything (visual spec §3.4).
   Landscape and tablet 600 dp and above: artwork and title on the left, tabs and controls on the right (two columns). The transport row must stay inside the screen without scrolling (fix for D2).
3. **Components.** `LunaArtworkHero` (new), `LunaArtworkBackdrop` (adapt, visual spec §3.4), `LunaSeekBar` (extracted), `LunaTransportRow` (new), `LunaChipRow` (speed), `LunaSegmentedControl` for tabs, `LunaIconButton`.
4. **Entry and exit.** From the mini player (shared-element transition, 320 ms). Back, close button, or swipe down closes to the mini player.
5. **Interactions.**
   - Play or pause toggles; previous restarts the track if past 3 s (proposed, matches common behaviour; confirm; current behaviour is `seekToPreviousMediaItem`).
   - Seek: drag then commit on release (existing). Display stays at the dragged value until commit.
   - Shuffle and repeat cycle as today (`nextRepeat`), with state announced.
   - Speed chips: the six steps in visual spec §5.3 (P-1), selecting one calls `setSpeed`. **Stage D: SUPERSEDED.** Seven steps, 0.50 to 2.00 (D-P2; freeze §5).
   - Like toggles `setLiked` with an optimistic update already in the ViewModel.
   - Long-press the artwork toggles nothing (no hidden gestures).
   - Overflow opens S23.
6. **Loading.** First item loading: artwork placeholder with `LunaLoadingBlock`, progress indeterminate on the play button, transport disabled (matches §5.2 of `V1_UI_ARCHITECTURE`).
7. **Empty.** Nothing loaded: "Nothing playing" with "Play a song from your library" and a button to go to Songs (exists in part).
8. **Error.** S25.
9. **Accessibility.** Every icon has a description. Shuffle and repeat announce their state ("Repeat: all"). Speed chips are a radio group with the selected speed announced. Seek bar has a semantic value ("1 minute 20 of 3 minutes 40"). Touch targets 48 dp minimum. Works at 200% font scale without clipping (D1 root cause). Reduce motion: no backdrop crossfade, no marquee.
10. **Small and landscape.** Portrait phone: artwork shrinks to fit so that transport and tabs are always visible without scrolling on a 360×640 dp screen. Landscape phone: two columns (D2 fix). Tablet: two columns.
11. **Backend (existing).** `PlaybackConnection`: `togglePlayPause`, `next`, `previous`, `seekTo`, `setShuffle`, `setRepeat`, `setSpeed`; `NowPlayingViewModel.setLiked`, `LyricsRepository` (lyrics tab); `NowPlayingPolicy` (repeat cycle, speed labels, time format, seek fraction, two-column threshold).
12. **Backend (missing).** Speed step values (P-1): UI policy change only, the service already accepts 0.5–2.0. Previous-restart rule: a `NowPlayingPolicy` function (no backend).
13. **Tests.** Existing seven device tests (open, transport, seek, shuffle, repeat, speed, like, queue, lyrics empty, landscape). Strengthen: bounds checks (`boundsInRoot`) for every control in portrait 360×640 and landscape. Font scale 2.0 without clipping. Speed row shows six chips, all inside the root. Unit: speed policy, previous rule, time formatting. Screenshots: portrait phone, landscape phone, tablet, and at 200% font scale.

### S21 Now Playing, Lyrics tab

1. **Purpose.** Read and follow lyrics.
2. **Layout.** Full-height scrolling list. Current line large and centred, previous and next lines dimmed. Synced lines scroll smoothly. Plain text lyrics are shown as a scrollable text block.
3. **Components.** `LunaLyricsView` (new, pattern from the Echo reference; rewrite), `LunaEmptyState`.
4. **Entry and exit.** Tab on S20.
5. **Interactions.** Tap a synced line seeks to its time (new, uses `seekTo`). Tap a plain line does nothing. Lyrics offset control is out of scope for v1. Remote lookup: only when the Settings toggle (S33, D-L1) is on; a "Find lyrics online" button appears only then.
6. **Loading.** Lyric lookup shows a centred `LunaLoadingBlock` line.
7. **Empty.** Existing: "No lyrics are stored on this device for this song." With the S33 toggle state shown when off ("Lyrics online are off. Turn them on in Settings.").
8. **Error.** Existing: "Try again" (the ViewModel's `retryLyrics`). Failed remote lookup: the same message, no detail.
9. **Accessibility.** Lines are focusable. The active line is announced only when the user has focus on the Lyrics tab (rule from `V1_UI_ARCHITECTURE` §5.3). Tap-to-seek has a custom action.
10. **Small and landscape.** Landscape uses the right column (tablet layout) and keeps the current line centred.
11. **Backend (existing).** `LyricsRepository.lyricsFor(song, allowRemote)`, `LyricTrack.lineIndexAt`, `LyricTrack.isSynced`, `LyricTrack.lines`, `PlaybackConnection.seekTo`.
12. **Backend (missing).** Manual lyric entry (`saveManualLyrics` exists; UI needed, D-UI-9 deferred). Remote toggle persisted (S33). Word-level sync (`wordIndexAt` exists; not planned for v1).
13. **Tests.** Unit: `lineIndexAt` at boundaries; offset. Device with fixtures (plain LRC, synced LRC, empty): current line highlighted at a known time; tap seeks; "Find lyrics online" hidden when the toggle is off. Note: no fixtures exist today (NOT VERIFIED).

### S22 Now Playing, Queue tab

1. **Purpose.** See and manage what plays next.
2. **Layout.** Header line: "Playing from <source>" (the playlist or album that started the queue, when known; otherwise "Queue"). Then the list: current item highlighted, then upcoming items. Each row: artwork, title, artist, duration, drag handle, remove.
3. **Components.** `LunaQueueRow` (new), `LunaReorderableList` (new, uses a reorder approach approved in the licence audit; must not copy reference code), `LunaEmptyState`.
4. **Entry and exit.** Tab on S20.
5. **Interactions.** Tap an item seeks to it (`seekToQueueItem`, exists). Remove calls `removeFromQueue` (exists in UI). Drag reorders with `moveInQueue` (backend exists, UI missing). Add-to-queue and play-next come from S14, not from here. The current item cannot be removed; it is removed by skipping.
6. **Loading.** Not applicable (queue is in memory after restore).
7. **Empty.** Existing: "Queue is empty" with "Play a song from your library to fill the queue."
8. **Error.** Failed move: the list snaps back and shows a line "Could not move this song."
9. **Accessibility.** Reorder has an accessible alternative: custom actions "Move up" and "Move down" (no drag required). Removal announces "Removed <title>". Current item announced as "Now playing".
10. **Small and landscape.** Tablet two-column layout shows the queue on the right.
11. **Backend (existing).** `PlaybackConnection.moveInQueue`, `removeFromQueue`, `seekToQueueItem`, `state.nowPlaying.queue`, `queueIndex`, restore through `QueuePersistence`.
12. **Backend (missing).** The "Playing from" source name: the queue has no source field. Add a runtime-only field in `PlaybackConnection` state (not persisted), set when a list starts playback. This is not a schema change. Decide whether it persists across restart (owner, low priority).
13. **Tests.** Device: reorder changes the order that playback follows; remove keeps the current song; tap seeks. Playback test: restored queue remains paused after the UI change (R-9 in regression matrix).

### S23 Now Playing overflow sheet

1. **Purpose.** Secondary actions for the current song.
2. **Layout.** Sheet list: Add to playlist (S13), Sleep timer (S24), Equaliser (S26), Audio info (S28), Go to album (S05), Go to artist (S07), Share (not in v1; omitted), Lyrics settings (not in v1; omitted).
3. **Components.** `LunaSheet`, `LunaSheetAction`.
4. **Entry and exit.** Overflow icon on S20. Closes on action or outside tap.
5. **Interactions.** Each row opens its destination or sheet. Nothing is a placeholder: omitted items are not shown.
6. **Loading.** None.
7. **Empty.** Not applicable (no song means no S20).
8. **Error.** Not applicable.
9. **Accessibility.** Each row is a button with its label.
10. **Small and landscape.** Sheet max width 560 dp.
11. **Backend (existing).** As the destinations.
12. **Backend (missing).** None.
13. **Tests.** Device: each entry opens its destination; no entry is present without a working target.

### S24 Sleep timer sheet

1. **Purpose.** Stop playback after a set time.
2. **Layout.** Sheet with preset rows: 5, 15, 30, 45, 60 minutes, and "End of current song" (proposed; not in backend, see missing), then "Off" when a timer runs. While running, the sheet shows the remaining time, and S20 shows it as text under the title.
3. **Components.** `LunaSheet`, `LunaSheetAction`, `LunaCountdownText` (new).
4. **Entry and exit.** From S23. Closes on selection.
5. **Interactions.** Selecting a preset calls `setSleepTimer(minutes)`. "Off" calls `setSleepTimer(0)` (exists: `minutes <= 0` cancels).
6. **Loading.** None.
7. **Empty.** Not applicable.
8. **Error.** None expected.
9. **Accessibility.** Remaining time announced once a minute, not every second.
10. **Small and landscape.** As S23.
11. **Backend (existing).** `PlaybackConnection.setSleepTimer(minutes)`, `state.sleepTimerRemainingMs`, `SleepTimer`, `LunaPlaybackService` expiry (pauses at the end, matches the timer).
12. **Backend (missing).** "End of current song" is not supported (no backend hook). Omit it from v1, or add a service rule with an owner decision. Confirm the expiry action is pause (current behaviour), not stop.
13. **Tests.** Unit: `SleepTimerTest` exists in `core/playback` (two cases; extend it to cover cancel with 0 and the remaining-time value). Expiry behaviour is partly covered; confirm before relying on it. Device: set 5 minutes shows countdown; Off clears; expiry pauses (use a short test duration hook only if one exists; otherwise test with unit tests).

### S25 Playback states: error, buffering, ended

1. **Purpose.** Tell the user, clearly, when playback cannot continue or is waiting.
2. **Layout.**
   - Buffering: the play button shows a small progress ring over its icon; controls stay enabled.
   - Error: a banner above the transport: "Couldn't play <title>." with "Skip" and "Dismiss". It also appears on the mini player as a single line.
   - Ended (queue finished, repeat off): play icon, "Queue finished" text under the title, and tapping play restarts from the first item.
3. **Components.** `LunaPlaybackBanner` (new, replaces `ErrorBanner`), `LunaPlayButton` (new, buffering variant).
4. **Entry and exit.** Appears on state change. Dismissed by the user or by a successful play.
5. **Interactions.** Skip calls `next()`. Dismiss clears the error. Restart calls `play(queue, 0)` or `seekToQueueItem(0)`.
6. **Loading.** Buffering is the loading state for playback.
7. **Empty.** Not applicable.
8. **Error.** The error text names the track, never a file path or URL. A technical reason is logged, not shown.
9. **Accessibility.** The banner is announced once (live region, polite). Buttons have labels. Buffering is announced as "Buffering".
10. **Small and landscape.** Banner full width in the content column.
11. **Backend (existing).** `ExoPlayer` exposes `playbackState` and `PlaybackException`. `PlaybackConnection.state` does not expose them.
12. **Backend (missing).** A listener in `PlaybackConnection` (observer only: `onPlaybackStateChanged`, `onPlayerError`) that writes `buffering`, `error`, and `ended` into `PlaybackUiState`. This is a playback-layer change that does not alter playback behaviour, but the owner must approve it (build gate, OD-7 context, and the "no playback architecture change" constraint). Recommend approval as an observer-only addition. The `ended` flag needs the same listener.
13. **Tests.** Unit: state mapping from `PlaybackException` and `Player.STATE_*` (pure function). Device: a deliberately broken file (test fixture) shows the banner and Skip plays the next item. Buffering: test with a slow source fixture if one is available (NOT VERIFIED).

---

## Audio

### S26 Equaliser

1. **Purpose.** Shape the sound. The DSP already runs in the playback path.
2. **Layout.** Top: enable switch with a short line: "Applies to all audio. Not bit-perfect." (D-E2, required). Then: preset list (from `EqPresets.all()`), bass boost slider (0 to 9 dB, 100 Hz), and a "Reset" action. Band editor is S27 (later). A small response curve preview drawn from the current bands (later, optional).
3. **Components.** `LunaSwitchRow` (new), `LunaPresetList` (new), `LunaSlider` (new, from `LunaSeekBar` style), `LunaCurvePreview` (later).
4. **Entry and exit.** From Settings (S29, Audio) and S23. Back to origin.
5. **Interactions.** Switch calls `setEnabled`. Preset selects `setBaseEq(...)`. Bass slider calls `setBassBoostDb`. Reset sets flat EQ and 0 dB bass. Changes apply immediately and persist (existing DataStore write through `onChange`).
6. **Loading.** The DSP state comes from the service restore. Until restore completes, show the flat state with no animation, and do not claim the saved state is loaded.
7. **Empty.** Not applicable.
8. **Error.** A failed DataStore write shows "Could not save the equaliser setting" (the write runs in the service; surface failures through the existing `onChange` path if they are reported; otherwise log only, and say so in the plan).
9. **Accessibility.** Slider has a value in dB. Presets are a radio group. The disclaimer is read first.
10. **Small and landscape.** Single column; landscape places presets and bass side by side on tablets.
11. **Backend (existing).** `DspController` (`state`, `setEnabled`, `setBaseEq`, `setBassBoostDb`, `restore`), `EqPresets.all()`, `EqComposer` (bass limits), `DspSettingsStore`, `EqStateCodec`.
12. **Backend (missing).** Access from the UI: inject `DspController` into a ViewModel (the object is a singleton; check the service and app share one process before shipping, a point to verify). Preset names and the `eq_profiles` table are unused (D-E1 recommendation: use the existing DAO for named profiles; this needs a `Flow` query, which is a DAO addition). Confirm DataStore is the active-state store (it is, per D-E1's "confirm"): `dsp_settings` is in use.
13. **Tests.** Existing: `DspSettingsDeviceTest`, `DspControllerRestoreTest`. New: switch off disables processing (test the effective EQ); preset survives service restart; bass boost is clamped; screen shows the honesty line.

### S27 Parametric EQ import and band editor

1. **Purpose.** Advanced users: edit bands, or import a parametric EQ text file.
2. **Layout.** A list of bands: type, frequency, gain, Q, with a preamp row. Import button opens the system file picker and reads the text (format in `ParametricEQParser`).
3. **Components.** `LunaBandRow` (new), `LunaFilePickerAction`.
4. **Entry and exit.** From S26 "Edit bands".
5. **Interactions.** Edit a band calls `setBaseEq` with a new `ParametricEQ`. Import parses, validates, and shows the result before applying.
6. **Loading.** Parsing a large file shows a progress line.
7. **Empty.** No bands: "Flat. Add a band or import a file."
8. **Error.** Invalid file: "This file is not a supported equaliser file." with the line number if the parser gives one.
9. **Accessibility.** Each numeric field has a label with units.
10. **Small and landscape.** Table layout on tablets.
11. **Backend (existing).** `ParametricEQParser`, `ParametricEQ`, `EqBand`, `FilterType`, `setBaseEq`.
12. **Backend (missing).** None for editing. File picking needs the Storage Access Framework (no new permission). Confirm no extra dependency is needed.
13. **Tests.** Existing `ParametricEQParserTest`. New: import a sample file, band edit persists.

### S28 Audio info and output

1. **Purpose.** Show what is actually playing: codec, sample rate, bitrate, channels, and where the sound goes.
2. **Layout.** Sheet: "Now playing format" with type, sample rate, bitrate (when known), channels; "Output": a read-only line for the current route if it can be read, otherwise omitted.
3. **Components.** `LunaSheet`, `LunaInfoRow` (new), `LunaFormatBadge` (new, small, optional on S20).
4. **Entry and exit.** From S23 "Audio info" and Settings S29 "Audio".
5. **Interactions.** Read-only. No output switching in v1 (D-UI-11 deferred).
6. **Loading.** Format arrives from the first decoded track (`audioFormat` may be null until then): show "Unknown until playback starts".
7. **Empty.** Unknown fields shown as "Unknown", not hidden. Missing values for a song come from `SongEntity` (bitrate and sample rate may be null).
8. **Error.** Not applicable.
9. **Accessibility.** Rows read as label and value.
10. **Small and landscape.** Sheet.
11. **Backend (existing).** `PlaybackUiState.audioFormat` (`ActualAudioFormat`: mime, sample rate, bitrate, channels) is produced by `selectedAudioFormat()`. `Song.bitrateKbps`, `sampleRateHz`, `mimeType`.
12. **Backend (missing).** Output route (current device, Bluetooth or wired) needs `AudioManager` or `AudioDeviceCallback` in the UI layer. Not inspected in this stage. Mark as NOT VERIFIED and omit until verified.
13. **Tests.** Unit: format formatting ("44.1 kHz", "320 kbps", "Stereo"). Device: the sheet shows a format after playback starts.

---

## Settings

### S29 Settings root

1. **Purpose.** Entry to every setting, and app information.
2. **Layout.** Grouped list: Appearance (S30), Playback (S31), Library (S32), Audio and equaliser (S26, S28), Lyrics and sources (S33), Permissions (S35), About (S34). Each row has an icon, label and short summary (the current value).
3. **Components.** `LunaSettingsGroup` (new), `LunaSettingsRow` (new, with value and chevron).
4. **Entry and exit.** From the top-bar settings icon (S01). Back to origin.
5. **Interactions.** Tap opens the sub-screen. A row never toggles directly, to avoid accidental changes.
6. **Loading.** None (values read from stores at open; show a placeholder value for a moment).
7. **Empty.** Not applicable.
8. **Error.** If a store read fails, show the default value and a line "Some settings could not be read".
9. **Accessibility.** Rows read label and current value. Groups are headings.
10. **Small and landscape.** Single column; tablet two columns (list and detail) from 840 dp.
11. **Backend (existing).** `PlaybackSettingsStore`, `DspSettingsStore`, `LunaThemeConfig`.
12. **Backend (missing).** A settings store for app preferences (theme, reduce transparency, density, remote lyrics, last tab). Use a DataStore file, the same pattern as `PlaybackSettingsStore`. This adds no dependency, since DataStore is already used.
13. **Tests.** Device: each row opens its sub-screen. Unit: default values.

### S30 Appearance

1. **Purpose.** Theme, colour and density.
2. **Layout.** Radio group "Theme": System, Light, Dark, Black (AMOLED). Switch "Use device colours (Android 12 and later)" (default off, per V-1 recommendation). Density: Comfortable, Compact, Spacious. Switch "Reduce transparency". Switch "Reduce motion" (follows the system; shows the system value and a note, not a second switch). **Stage D:** consistent with D-V1/D-V2. The Artwork mode and the precedence rule are in freeze §4; Light and the dynamic-colour switch are not offered in V1 (D-V1; Q-7 and Q-8 resolved in the Stage D.1 audit).
3. **Components.** `LunaRadioGroup` (new), `LunaSwitchRow`, `LunaThemePreview` (new, shows a mini player and a row in the chosen theme).
4. **Entry and exit.** From S29.
5. **Interactions.** Changing theme applies at once (no restart). Preview updates live.
6. **Loading.** None.
7. **Empty.** Not applicable.
8. **Error.** Store write failure: revert and show a line.
9. **Accessibility.** Each option is a radio button. Preview is decorative (hidden from TalkBack).
10. **Small and landscape.** Preview beside options on tablets.
11. **Backend (existing).** `LunaThemeConfig(darkTheme, useDynamicColor, density)`, `GlassTier` and `GlassTierPolicy.tierFor(sdk, reduceTransparency)`, `LocalReduceMotion`.
12. **Backend (missing).** Persist and read the config in `MainActivity` (currently defaults only; I-1, I-2, I-6). Add `Black` as a dark variant (V-2). Density applies through `LocalLunaSpacing` (exists).
13. **Tests.** Unit: `GlassTierPolicy` with reduce transparency returns OPAQUE. Device: Black theme surface is `#000000`; reduce transparency removes blur on API 31+. Screenshots of each theme.

### S31 Playback settings

1. **Purpose.** Playback defaults the user can change.
2. **Layout.** Rows: Default speed (1×, applies when a new session starts, not while playing), Repeat default (Off, All, One), Shuffle default (Off, On), Sleep timer default (Off), Resume last queue (On, Off, paused on start always per existing behaviour).
3. **Components.** `LunaSettingsRow`, `LunaRadioGroup`.
4. **Entry and exit.** From S29.
5. **Interactions.** Each change writes a value. Speed default is applied through `PlaybackConnection.setSpeed` only when the user has not chosen a speed in this session (existing `SpeedRestoreRule`).
6. **Loading.** None.
7. **Empty.** Not applicable.
8. **Error.** Store failure: revert, show a line.
9. **Accessibility.** Radio groups; values announced.
10. **Small and landscape.** As S29.
11. **Backend (existing).** `PlaybackSettingsStore` (speed), `SpeedRestoreRule`, queue persistence (shuffle and repeat saved with the queue).
12. **Backend (missing).** Default repeat and shuffle preferences (settings store and an apply rule at queue start). Resume-last-queue on or off (a service rule; playback-layer change, needs approval). Keep these out of v1 if not approved.
13. **Tests.** Unit: default application rules. Device: speed default applies on a new session only.

### S32 Library settings

1. **Purpose.** How the library is read and shown.
2. **Layout.** Rows: Scan now (with last scan time), Sort default (Title, Artist, Album, Recently added), Show liked first (switch), Missing files: "Remove songs whose files are gone" (this is the expected behaviour, shown as information, not a toggle).
3. **Components.** `LunaSettingsRow`, `LunaRadioGroup`, `LunaSwitchRow`.
4. **Entry and exit.** From S29.
5. **Interactions.** Scan now calls `scanDevice()`.
6. **Loading.** Scan shows the S18 progress line.
7. **Empty.** Not applicable.
8. **Error.** Scan errors shown on the row.
9. **Accessibility.** As S29.
10. **Small and landscape.** As S29.
11. **Backend (existing).** `LibraryViewModel.scanDevice()`, `scanning`, `status`.
12. **Backend (missing).** Default sort and "liked first" (settings store and repository sort). Do not add a minimum track length or folder filter in v1; those are new features requiring their own decision.
13. **Tests.** Device: scan now updates the last-scan line. Unit: default sort applies.

### S33 Sources and lyrics

1. **Purpose.** Show where music and lyrics come from, and the one online choice the user can make.
2. **Layout.** Section "Music sources": one row, "On this device" (on, cannot be turned off). Below it, a clearly marked line: "Other sources are not available in this version." No rows for YouTube, JioSaavn, or Navidrome in v1 (they are not implemented and must not look like controls). Section "Lyrics": switch "Find lyrics online (LRCLIB)", default off, with the disclosure text: "Sends the song title and artist to lrclib.net when a song has no stored lyrics."
3. **Components.** `LunaSettingsRow`, `LunaSwitchRow`, `LunaDisclosureText` (new).
4. **Entry and exit.** From S29.
5. **Interactions.** The lyrics switch writes the setting. Turning it on shows the disclosure once more in a dialog (confirm). The setting is read by `LyricsRepository` through `allowRemote`. The rest of the app stays unchanged.
6. **Loading.** None.
7. **Empty.** Not applicable.
8. **Error.** Store failure: revert.
9. **Accessibility.** Switch states announced. Disclosure is readable text.
10. **Small and landscape.** As S29.
11. **Backend (existing).** `LyricsRepository.lyricsFor(song, allowRemote)`, `LrcLibProvider` (`isRemote = true`), the lyrics cache, `INTERNET` permission in the manifest.
12. **Backend (missing).** The `allowRemote` value must come from the settings store instead of the constant `false` in `NowPlayingViewModel`. The UI must not show online sources as options, because none is implemented.
13. **Tests.** Unit: `NowPlayingViewModel` passes `allowRemote = false` when the setting is off (also a regression guard, R-14). Device: the switch is off on a fresh install; no network call is made when off (instrumented check or a fake provider). Screenshot of the disclosure.

### S34 About and licences

1. **Purpose.** Version, licences, and attribution.
2. **Layout.** Rows: Version (`versionName` 0.1.0, `versionCode` 1), Licences (GPL-3.0-or-later, with full text), Third-party notices (from `NOTICE.md`, the list of reference projects and Haze), Privacy (what leaves the device: nothing unless remote lyrics are on), Feedback (none in v1 unless a channel is approved).
3. **Components.** `LunaSettingsRow`, `LunaTextScreen` (new, for long text).
4. **Entry and exit.** From S29.
5. **Interactions.** Licence rows open full text in-app (bundled, no network).
6. **Loading.** None (text is bundled).
7. **Empty.** Not applicable.
8. **Error.** Not applicable.
9. **Accessibility.** Headings and scrollable text.
10. **Small and landscape.** As S29.
11. **Backend (existing).** `BuildConfig` values (version), bundled `LICENSE`, `NOTICE.md` content (must be bundled as an asset; not yet done).
12. **Backend (missing).** Bundle `LICENSE` and `NOTICE` as app assets. Add the full licence inventory at release (not automated, per `NOTICE.md`).
13. **Tests.** Device: licences open offline. Lint or unit check that `NOTICE` and `LICENSE` assets exist.

---

## Onboarding and permissions

### S35 Onboarding and permissions

1. **Purpose.** Ask for only what Macha needs, when it is needed, and explain why.
2. **Layout.** No multi-page onboarding. A single card at the top of Songs when the library is unavailable: "Macha needs access to your music files to build your library. Nothing is uploaded." with "Allow access" and "Not now". A notifications line: "Notifications show playback controls on the lock screen" with "Allow" (API 33 and later).
3. **Components.** `LunaPermissionCard` (new), `LunaEmptyState`.
4. **Entry and exit.** First launch with no permission, and whenever permission is missing. Permission denied permanently: the card links to system settings.
5. **Interactions.** Allow requests `READ_MEDIA_AUDIO` (or `READ_EXTERNAL_STORAGE` below API 33), and `POST_NOTIFICATIONS` separately. Not now keeps the card, with a reminder on the next launch.
6. **Loading.** While the request is open, no card.
7. **Empty.** Not applicable.
8. **Error.** Denied: "Without access, Macha cannot show your music." with "Open settings".
9. **Accessibility.** Card title is a heading. Buttons labelled.
10. **Small and landscape.** Card full width.
11. **Backend (existing).** `requiredRuntimePermissions(sdkInt)`, `notificationPermission()`, `LunaApp` permission gating, `MediaStoreScanner` (`SecurityException` to `AuthRequired`).
12. **Backend (missing).** "Denied permanently" detection (Activity result API, no new dependency).
13. **Tests.** Existing: `NotificationPermissionTest`, `AppStartupTest`. New: permission denied state on API 29 and 34; "Open settings" path.

---

## Dialogs and shared surfaces

### S36 Dialogs and confirmations

1. **Purpose.** Confirm destructive actions and show short messages.
2. **Layout.** Material 3 alert dialog: title, one line of text, two buttons (cancel left, confirm right, destructive colour for delete).
3. **Components.** `LunaDialog`, `LunaConfirmDialog` (extracted from `ConfirmDialog`).
4. **Entry and exit.** From the action. Closes on either button or outside tap (cancel).
5. **Interactions.** Destructive confirms: delete playlist, clear history, remove a song from a playlist (only if the owner wants a confirm; default no confirm for single song removal, as now).
6. **Loading.** Not applicable (a write runs after confirm).
7. **Empty.** Not applicable.
8. **Error.** Write error: inline in the parent screen.
9. **Accessibility.** Focus goes to the safe action (cancel) on open for destructive dialogs.
10. **Small and landscape.** Width 560 dp max.
11. **Backend (existing).** `deletePlaylist`, `removeFromPlaylist`.
12. **Backend (missing).** History clear (S16).
13. **Tests.** Device: cancel keeps the playlist; confirm deletes; focus starts on cancel.

### S37 Notification and lock-screen controls

1. **Purpose.** Control playback from the notification and the lock screen.
2. **Layout.** Media notification from `DefaultMediaNotificationProvider`: artwork, title, artist, previous, play or pause, next. Lock screen uses the same MediaSession.
3. **Components.** Platform-provided. Macha supplies session metadata and commands only.
4. **Entry and exit.** Shown while playback is active (foreground service, `mediaPlayback`).
5. **Interactions.** Each control calls the session. Previous, next, and play or pause act as in the app.
6. **Loading.** The notification shows the title as soon as the item is known.
7. **Empty.** Notification removed when playback stops (platform behaviour).
8. **Error.** No notification without notification permission (documented in `Permissions.kt`). Explain in S35.
9. **Accessibility.** Platform-defined.
10. **Small and landscape.** Platform-defined.
11. **Backend (existing).** `LunaPlaybackService` (MediaSession, `DefaultMediaNotificationProvider`, custom commands for speed and sleep timer), `GlyphSmallIconProvider`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`.
12. **Backend (missing).** Album artwork on the lock screen for every song depends on MediaStore art (I-8). Verify on device.
13. **Tests.** Device: `MediaSession` reports the current title; notification controls play or pause. Lock-screen behaviour: NOT VERIFIED on device (add a manual checklist for the Mi A2).

### S38 Audio focus and interruptions

1. **Purpose.** Respect other apps and calls.
2. **Layout.** No UI. Behaviour: a call or another app taking focus pauses playback; a transient duck lowers volume; regaining focus resumes only if playback was paused by focus loss (ExoPlayer rule).
3. **Components.** None.
4. **Entry and exit.** Not applicable.
5. **Interactions.** Handled by ExoPlayer with `handleAudioFocus = true`.
6. **Loading.** Not applicable.
7. **Empty.** Not applicable.
8. **Error.** If focus is refused, playback stays paused and the S25 banner does not appear (refusal is not an error).
9. **Accessibility.** Not applicable.
10. **Small and landscape.** Not applicable.
11. **Backend (existing).** `LunaPlaybackService` builds the player with audio attributes and `handleAudioFocus = true`.
12. **Backend (missing).** None. Do not change this in the redesign.
13. **Tests.** Unit or device: focus loss pauses (NOT FOUND in test suite; add a device test with a second audio app, or a manual checklist). Regression matrix R-11.

### S39 Headphone and Bluetooth

1. **Purpose.** Pause when headphones are unplugged; keep controls on Bluetooth devices.
2. **Layout.** No UI. Behaviour as S38, plus: unplug (becoming noisy) pauses. Bluetooth media buttons send play, pause, next, previous to the session.
3. **Components.** None.
4. **Entry and exit.** Not applicable.
5. **Interactions.** Headset button press maps to session commands (platform).
6. **Loading.** Not applicable.
7. **Empty.** Not applicable.
8. **Error.** Not applicable.
9. **Accessibility.** Not applicable.
10. **Small and landscape.** Not applicable.
11. **Backend (existing).** `setHandleAudioBecomingNoisy(true)`, MediaSession.
12. **Backend (missing).** Bluetooth route name (for S28) needs the output API (NOT VERIFIED).
13. **Tests.** Manual checklist on the Mi A2: unplug pauses; headset button toggles; Bluetooth connect and disconnect (NOT VERIFIED).

### S40 System navigation and insets

1. **Purpose.** Keep content clear of the status bar, the gesture bar and the cutout.
2. **Layout.** Edge-to-edge (enabled). Status bar padding on the content. Navigation bar inset handled by the mini player and lists (`miniClearance`). Cutout padding on landscape.
3. **Components.** `LunaInsetPadding` (new, one place for inset rules).
4. **Entry and exit.** Not applicable.
5. **Interactions.** Gesture navigation back works from every screen and returns as in S01.
6. **Loading.** Not applicable.
7. **Empty.** Not applicable.
8. **Error.** Not applicable.
9. **Accessibility.** Content never sits under a system bar.
10. **Small and landscape.** Landscape cutout on the left or right: no control under it.
11. **Backend (existing).** `enableEdgeToEdge()`, `statusBarsPadding()`, `NavigationInsetDeviceTest`.
12. **Backend (missing).** None.
13. **Tests.** Existing `NavigationInsetDeviceTest` on API 29, 30, 34. New: landscape with cutout (device with cutout, or emulator setting; NOT VERIFIED on Mi A2 as of this stage).

---

## Unsupported and unavailable states

### S41 Unsupported and unavailable states

1. **Purpose.** Tell the user honestly when a feature cannot be used, instead of showing a broken control.
2. **Layout.** Inline line in the relevant screen with a short reason and, where possible, the next step. Example: "Output switching is not available in this version." Never a greyed control with no explanation.
3. **Components.** `LunaUnavailableNotice` (new).
4. **Entry and exit.** Where the feature would appear.
5. **Interactions.** Tapping the notice does nothing unless it has a real next step.
6. **Loading.** Not applicable.
7. **Empty.** Not applicable.
8. **Error.** Not applicable (the notice is the state).
9. **Accessibility.** Read as text, not as a disabled control.
10. **Small and landscape.** Full width.
11. **Backend (existing).** Not applicable.
12. **Backend (missing).** Feature flags are not needed; use the absence of a control.
13. **Tests.** Device: no control that calls a missing function is reachable (a grep-based check in review, plus a test per screen).

---

## Additional screens and components the redesign needs

These are not in the requested inventory, but they follow from the verified code and the approved requirements:

| Item | Why | Stage |
|---|---|---|
| Album and artist actions sheet (S14 variant) | Long-press on albums and artists | 4 |
| Track info sheet (S28) | Format data already exists (`audioFormat`, `Song` fields) | 10 |
| Recently added (S17) | Column exists, no query | 4 |
| Continue card on Home | Queue position exists | 4 |
| Scan status line (S18) | Makes scanning visible; fixes an invisible state | 3 |
| Empty-library onboarding card (S35) | Replaces the current bare prompt | 12 |
| Licences screen (S34) | Required by GPL and `NOTICE.md` | 11 |
| Unavailable notice (S41) | Honest alternative to dead controls | 11 |

Not added, deliberately: any online source screen, an account screen, a social or sharing feature, an advertisement surface, and a Navidrome or JioSaavn screen. Those are vision items (roadmap stage 16) and must not appear as controls in v1.

---

## Screens reviewed and excluded

- **Home with a feed of recommendations.** `RecommendationEngine` exists (`core:recommendations`) but has no UI, and its quality is not verified. Excluded until verified (Stage 4 can add a single shelf if verified).
- **Smart playlists.** `is_smart` column exists; no rules. Excluded.
- **Podcast or episode views.** Not in scope.
- **Car mode.** Not in scope.
