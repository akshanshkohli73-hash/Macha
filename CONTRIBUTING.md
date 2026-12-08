# Contributing to Macha

Thanks for helping. Macha is GPL-3.0-or-later. By contributing you agree your change is released
under the same licence.

## Ground rules

1. **Clean-room.** Do not copy code from Vivi Music, Echo Music, Mochy Music or any other project
   unless its licence is compatible and you credit it in `NOTICE.md`. Describe ideas, not code.
2. **No fake features.** Do not add buttons, menus or screens that do nothing. Ship a feature only
   when its behaviour works end to end.
3. **No DRM or auth bypass.** Never add code that circumvents authentication, subscriptions, DRM or
   access controls, and never add a path that redistributes copyrighted audio.
4. **Honest quality labels.** Only show quality badges (lossless, hi-res) that come from the decoded
   format.
5. **No secrets in the repo.** API keys and tokens come from local configuration, not source files.
6. **Keep main buildable.** Run the tests for the modules you touched before opening a PR.
7. **Document.** Update `CHANGELOG.md` under *Unreleased*, and the relevant file in `docs/`.

## Building and testing

See the Build section of `README.md`. For pure-JVM modules without Android SDK, see
`tools/jvm-verify/README.md`.

Tests should be deterministic. Pure logic gets JVM unit tests. Anything that needs a device
(Compose UI, Media3 playback, MediaStore) gets an instrumented test in `androidTest`.

## Commit and PR style

- Use Conventional Commit prefixes: `feat(scope):`, `fix(scope):`, `docs:`, `test:`, `chore:`.
- State in the PR description what you ran (command and result). Do not claim a test passed unless
  you ran it.

## Reporting issues

Include Android version, device model, Macha version, steps to reproduce, and (for playback
problems) the audio format shown in the app.
