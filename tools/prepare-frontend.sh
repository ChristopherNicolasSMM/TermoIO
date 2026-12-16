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

# Recursos reais separados da bancada virtual. Sem botão Backend flutuante.
cp frontend-native/* frontend/
python3 - <<'PY'
from pathlib import Path
import re
p=Path('frontend/index.html')
s=p.read_text(encoding='utf-8')
s=re.sub(r'<a id="native-diagnostics-link"[^>]*>.*?</a>','',s)
if 'id="native-mode-link"' not in s:
    s=s.replace('</body>','<div id="native-mode-link" style="padding:12px;text-align:center"><a href="ble.html" style="color:inherit">Sair da simulação · Dispositivos reais</a></div></body>')
p.write_text(s,encoding='utf-8')
PY
