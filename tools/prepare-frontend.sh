#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
# Aceita código-fonte versionado ou o ZIP aprovado, sem depender de hospedagem.
if [[ ! -f frontend/index.html ]]; then
  test -f TermoIO_frontend_v0.1.0.zip || { echo "Importe o frontend aprovado antes do build."; exit 1; }
  TMP="$(mktemp -d)"
  trap 'rm -rf "$TMP"' EXIT
  unzip -q TermoIO_frontend_v0.1.0.zip -d "$TMP"
  mkdir -p frontend
  cp -R "$TMP/TermoIO/." frontend/
fi
for f in index.html css/app.css js/core.js js/app.js; do
  test -s "frontend/$f"
done
