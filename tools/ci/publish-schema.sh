#!/usr/bin/env bash
# Publishes the Room schema JSON that the build generated (core/data/schemas) to an orphan branch,
# ci-schema/run-<run id>, so it can be reviewed and committed under core/data/schemas over plain git.
# A schema is only ever copied from a build, never written by hand. Failure here must not fail the build.
set -uo pipefail

: "${GITHUB_REPOSITORY:?}" "${GITHUB_RUN_ID:?}" "${GH_TOKEN:?}"
SRC="$(pwd)/core/data/schemas"
BR="ci-schema/run-${GITHUB_RUN_ID}"
WORK="${RUNNER_TEMP:-/tmp}/schema-push"

if [ ! -d "$SRC" ] || [ -z "$(find "$SRC" -name '*.json' 2>/dev/null)" ]; then
  echo "::warning::no Room schema JSON was generated under core/data/schemas"
  exit 0
fi

rm -rf "$WORK" && mkdir -p "$WORK" && cp -r "$SRC/." "$WORK/"
cd "$WORK" || exit 0
git init -q -b "$BR"
git add -A
if ! git -c user.name="luna-ci" -c user.email="luna-ci@users.noreply.github.com" \
     commit -q -m "ci room schema: run ${GITHUB_RUN_ID}"; then
  echo "::warning::nothing to publish"; exit 0
fi
if git push -q -f "https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}.git" "HEAD:refs/heads/${BR}" 2>/dev/null; then
  echo "Published Room schema to ${BR}"
else
  echo "::warning::could not push ${BR}"
fi
exit 0
