#!/usr/bin/env bash
set -euo pipefail
# Gradle fixado e verificado pelo SHA-256 publicado pelo distribuidor.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
VERSION=8.9
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
BASE="https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
curl --fail --location --retry 2 "$BASE" -o "$TMP/gradle.zip"
curl --fail --location --retry 2 "$BASE.sha256" -o "$TMP/gradle.sha256"
EXPECTED="$(tr -d '[:space:]' < "$TMP/gradle.sha256")"
[[ "$EXPECTED" =~ ^[a-fA-F0-9]{64}$ ]]
printf '%s  %s\n' "$EXPECTED" "$TMP/gradle.zip" | shasum -a 256 -c -
unzip -q "$TMP/gradle.zip" -d "$TMP"
cd "$ROOT/android"
"$TMP/gradle-$VERSION/bin/gradle" --no-daemon testDebugUnitTest lintDebug assembleDebug
