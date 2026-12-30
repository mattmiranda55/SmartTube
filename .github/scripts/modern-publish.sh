#!/usr/bin/env bash
# Creates a release with the signed APKs, then points the update feed of the app to it.
set -euo pipefail

NAME=$(cat apks/version.txt)
TAG="modern-$CODE"
BASE_URL="https://github.com/$GITHUB_REPOSITORY/releases/download"

curl -fsSL "$BASE_URL/$FEED_TAG/$FEED_FILE" -o old.json || echo '{}' > old.json
curl -fsSL "https://github.com/$UPSTREAM/releases/download/latest/smarttube_stable2.json" -o upstream.json || echo '{}' > upstream.json

export NAME TAG BASE_URL
python3 .github/scripts/modern-feed.py

# No --target: GitHub refuses it when workflows have been changed since the start of the build
gh release create "$TAG" apks/*.apk --repo "$GITHUB_REPOSITORY" \
  --title "SmartTube Modern $NAME" --notes-file notes.md

# The feed goes last. The app never sees a version that isn't uploaded yet.
gh release view "$FEED_TAG" --repo "$GITHUB_REPOSITORY" > /dev/null 2>&1 ||
  gh release create "$FEED_TAG" --repo "$GITHUB_REPOSITORY" --prerelease \
    --title "Update feed" --notes "The app reads this file to find updates. Download the app from the latest release instead."
gh release upload "$FEED_TAG" "$FEED_FILE" --repo "$GITHUB_REPOSITORY" --clobber
