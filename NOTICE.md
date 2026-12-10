# NOTICE — Luna

Luna is licensed under the GNU General Public License v3.0 or later (see `LICENSE`).

## Reference projects

Luna's comparative analysis studied the following GPL-3.0 projects. Their source was read to
understand architecture and trade-offs. Where an idea was adopted, it is credited in
`docs/FEATURE_MATRIX.md`.

**Adapted source code.** Some Luna files are adapted from the source of these projects, not written
from scratch. Each adapted file is listed in `docs/SOURCE_MANIFEST.md` with its original repository,
path, commit, original header, and the modifications Luna made. Adapted files keep their original
copyright and licence headers. Luna is distributed under GPL-3.0-or-later, which is compatible with
the GPL-3.0 licence of the adapted code. Files not listed in the manifest are Luna's own code.

- **Vivi Music** — https://github.com/vivizzz007/vivi-music — GPL-3.0
- **Echo Music** — https://github.com/EchoMusicApp/Echo-Music — GPL-3.0
- **Mochy Music** — https://github.com/realidkroo/Mochy-Music — GPL-3.0 (its project rules ask forks
  to keep its credit; this notice keeps it)

The Haze blur library (https://github.com/chrisbanes/haze, Apache-2.0) is a runtime dependency. Its
licence does not change the licence of any Luna file that uses it.

## Runtime dependencies

Dependencies are declared in `gradle/libs.versions.toml` and resolved from Google Maven and Maven
Central. Their licences are those of their authors (for example Apache-2.0 for AndroidX, Media3,
Coil and Room; Apache-2.0 for Kotlin and kotlinx). A full licence inventory is produced at release
time and is not yet automated.

## External services

- **LRCLIB** (`https://lrclib.net`) — optional lyrics provider, off by default. Terms of use must be
  confirmed before a release (see `docs/COMPLIANCE.md`).
