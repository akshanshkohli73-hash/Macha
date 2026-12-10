#!/usr/bin/env bash
# Publishes device-test screenshots and crash summary to a per-run orphan branch,
# ci-evidence/run-<run id>-api<level>, so reviewers can read the PNGs over plain git.
# Orphan branches keep binaries out of main and the feature branch.
# Failure here must not hide the test result, so it warns and exits 0.
set -uo pipefail

API="${1:?usage: publish-evidence.sh <api-level>}"
: "${GITHUB_REPOSITORY:?}" "${GITHUB_RUN_ID:?}" "${GH_TOKEN:?}"
BR="ci-evidence/run-${GITHUB_RUN_ID}-api${API}"
SRC="$(pwd)"
WORK="${RUNNER_TEMP:-/tmp}/evidence-push-${API}"

rm -rf "$WORK" && mkdir -p "$WORK/screens"
if [ -d "$SRC/evidence/screens" ]; then
  cp -r "$SRC/evidence/screens/." "$WORK/screens/" || true
fi
[ -f "$SRC/crash-summary.txt" ] && cp "$SRC/crash-summary.txt" "$WORK/"
[ -f "$SRC/evidence/evidence-listing.txt" ] && cp "$SRC/evidence/evidence-listing.txt" "$WORK/"

PNGS=$(find "$WORK" -name '*.png' | wc -l)
{
  echo "# Device-test evidence"
  echo
  echo "- Commit: $(git rev-parse HEAD)"
  echo "- Run: ${GITHUB_RUN_ID} (api ${API} emulator, google_apis x86_64, pixel_6)"
  echo "- Screenshots: ${PNGS} PNG file(s) from UiAutomator takeScreenshot (full device frame)"
  echo "- Files: screens/ holds the PNGs; crash-summary.txt holds FATAL and ANR lines from logcat"
} > "$WORK/README.md"

cd "$WORK" || exit 0
git init -q -b "$BR"
git add -A
if ! git -c user.name="luna-ci" -c user.email="luna-ci@users.noreply.github.com" \
     commit -q -m "ci evidence: run ${GITHUB_RUN_ID} api ${API} (${PNGS} screenshots)"; then
  echo "::warning::nothing to publish for api ${API}"; exit 0
fi
if git push -q -f "https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}.git" "HEAD:refs/heads/${BR}" 2>/dev/null; then
  echo "Published screenshots to branch ${BR} (${PNGS} PNG)"
else
  echo "::warning::could not push evidence branch ${BR}"
fi
exit 0
