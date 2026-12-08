# NOTICE — Macha

Macha is licensed under the GNU General Public License v3.0 or later (see `LICENSE`).

## Reference projects (research only; no code copied)

Macha's comparative analysis studied the following GPL-3.0 projects. Their source was read to
understand architecture and trade-offs. Macha's implementation is independent and written from
scratch. Where an idea was adopted, it is credited in `docs/FEATURE_MATRIX.md`.

- **Vivi Music** — https://github.com/vivizzz007/vivi-music — GPL-3.0
- **Echo Music** — https://github.com/EchoMusicApp/Echo-Music — GPL-3.0
- **Mochy Music** — https://github.com/realidkroo/Mochy-Music — GPL-3.0 (its project rules ask forks
  to keep its credit; this notice keeps it)

## Runtime dependencies

Dependencies are declared in `gradle/libs.versions.toml` and resolved from Google Maven and Maven
Central. Their licences are those of their authors (for example Apache-2.0 for AndroidX, Media3,
Coil and Room; Apache-2.0 for Kotlin and kotlinx). A full licence inventory is produced at release
time and is not yet automated.

## External services

- **LRCLIB** (`https://lrclib.net`) — optional lyrics provider, off by default. Terms of use must be
  confirmed before a release (see `docs/COMPLIANCE.md`).
