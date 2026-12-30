#!/usr/bin/env bash
# Run once, on your own computer. Creates the permanent signing key of SmartTube Modern
# and gives GitHub a copy, so it can sign the updates. Safe to run again: it never replaces an existing key.
set -euo pipefail

REPO=mattmiranda55/SmartTube
BRANCH=home-redesign
DIR="$HOME/Documents/SmartTube Modern signing key"
KEY="$DIR/smarttube-modern.p12"
PASS_FILE="$DIR/password.txt"

command -v gh > /dev/null || { echo "GitHub's command line tool (gh) isn't installed."; exit 1; }
gh auth status > /dev/null 2>&1 || { echo "Please sign in first: gh auth login"; exit 1; }

umask 077

if [ -s "$KEY" ] && [ -s "$PASS_FILE" ]; then
  echo "Using the key you already have."
elif [ -e "$KEY" ] || [ -e "$PASS_FILE" ]; then
  echo "Found only a part of the key in: $DIR"
  echo "Nothing was changed. Restore the missing file from your backup."
  exit 1
elif gh secret list --repo "$REPO" | grep -q '^MODERN_KEY[[:space:]]'; then
  echo "GitHub already has a key, but it isn't on this computer."
  echo "Nothing was changed. Restore it from your backup to: $DIR"
  exit 1
else
  echo "Creating the key..."
  mkdir -p "$DIR"
  TMP=$(mktemp -d)
  trap 'rm -rf "$TMP"' EXIT
  export KEY_PASS
  KEY_PASS=$(openssl rand -hex 24)
  openssl req -x509 -newkey rsa:4096 -sha256 -days 36500 -nodes -subj "/CN=SmartTube Modern" \
    -keyout "$TMP/key.pem" -out "$TMP/cert.pem" 2> /dev/null
  openssl pkcs12 -export -name modern -inkey "$TMP/key.pem" -in "$TMP/cert.pem" \
    -keypbe PBE-SHA1-3DES -certpbe PBE-SHA1-3DES -passout env:KEY_PASS -out "$TMP/key.p12"
  openssl pkcs12 -in "$TMP/key.p12" -passin env:KEY_PASS -nokeys > /dev/null 2>&1 # check that it opens
  printf %s "$KEY_PASS" > "$PASS_FILE"
  mv "$TMP/key.p12" "$KEY"
fi

echo "Giving GitHub a copy (stored as encrypted secrets)..."
base64 < "$KEY" | tr -d '\n' | gh secret set MODERN_KEY --repo "$REPO"
gh secret set MODERN_KEY_PASSWORD --repo "$REPO" < "$PASS_FILE"

echo "Making $BRANCH the main branch of your copy on GitHub..."
gh repo edit "$REPO" --default-branch "$BRANCH"

echo
echo "Done. Now back up this folder, for example to your password manager:"
echo "  $DIR"
echo "It has the key and its password. Don't share them. Without them, the app can't be updated anymore."
if command -v open > /dev/null; then open "$DIR" || true; fi
