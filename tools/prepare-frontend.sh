#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
# Preserva exatamente os assets aprovados; o checksum vincula a build ao ZIP validado.
if [[ ! -f frontend/index.html ]]; then
  ZIP=TermoIO_frontend_v0.1.0.zip
  test -f "$ZIP"
  printf '%s  %s\n' '23380473cf21b3ca42d17c7af33ac6f149926bc0c0c255e70b5c870345c8ce85' "$ZIP" | shasum -a 256 -c -
  unzip -tq "$ZIP"
  TMP="$(mktemp -d)"
  trap 'rm -rf "$TMP"' EXIT
  unzip -q "$ZIP" -d "$TMP"
  mkdir -p frontend
  cp -R "$TMP/TermoIO/." frontend/
fi
for f in index.html css/app.css js/core.js js/app.js; do
  test -s "frontend/$f"
done
