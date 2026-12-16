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

# Acrescentar somente os recursos da camada nativa, preservando o ZIP original.
cp frontend-native/backend.js frontend-native/diagnostics.html frontend-native/diagnostics.js frontend/
# Link explícito para homologar o backend, sem reescrever a interface aprovada.
python3 - <<'PY'
from pathlib import Path
p=Path('frontend/index.html')
s=p.read_text(encoding='utf-8')
marker='id="native-diagnostics-link"'
if marker not in s:
    assert '</body>' in s
    s=s.replace('</body>', '<a id="native-diagnostics-link" href="diagnostics.html" style="position:fixed;right:8px;top:8px;z-index:9999;padding:6px;background:#17252e;color:#68dfc7;border-radius:5px;font:12px sans-serif">Backend</a></body>')
    p.write_text(s,encoding='utf-8')
PY

cp frontend-native/ble.html frontend-native/ble.js frontend/
