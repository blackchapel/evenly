#!/usr/bin/env bash
# Copies one version's section of CHANGELOG.md into a file.
#   release-notes.sh <version> <output-file> [changelog]
# The section starts at "## <version>" (optionally followed by a date) and ends at
# the next "## ". Fails if it is missing or empty, so no release has blank notes.
set -euo pipefail
version="${1:?usage: release-notes.sh <version> <output-file> [changelog]}"
out="${2:?usage: release-notes.sh <version> <output-file> [changelog]}"
changelog="${3:-CHANGELOG.md}"

awk -v v="$version" '
  /^## / { if (found) exit; if ($2 == v) found = 1; next }
  found { print }
' "$changelog" > "$out"

if ! grep -q '[^[:space:]]' "$out"; then
  echo "::error::CHANGELOG.md has no notes under \"## ${version}\". Rename \"## Unreleased\" to \"## ${version} ($(date -u +%Y-%m-%d))\" and add a new empty \"## Unreleased\" above it." >&2
  exit 1
fi
