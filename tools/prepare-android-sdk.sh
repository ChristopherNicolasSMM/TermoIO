#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

# A imagem macOS do Codemagic fornece o SDK, mas nem sempre inclui
# cmdline-tools no PATH. Preferimos reutilizar os pacotes instalados.
SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-/usr/local/share/android-sdk}}"
if [[ ! -d "$SDK_ROOT" ]]; then
  echo "SDK Android não encontrado em $SDK_ROOT" >&2
  exit 1
fi
export ANDROID_SDK_ROOT="$SDK_ROOT"
export ANDROID_HOME="$SDK_ROOT"
printf 'sdk.dir=%s\n' "$SDK_ROOT" > android/local.properties
echo "Android SDK: $SDK_ROOT"

# A versão de build-tools corresponde ao padrão do AGP 8.7.
missing=()
[[ -f "$SDK_ROOT/platforms/android-35/android.jar" ]] || missing+=("platforms;android-35")
[[ -x "$SDK_ROOT/build-tools/34.0.0/aapt2" ]] || missing+=("build-tools;34.0.0")
if [[ ${#missing[@]} -eq 0 ]]; then
  echo "SDK 35 e Build Tools 34.0.0 já instalados."
  exit 0
fi

# Caminho documentado pelo Codemagic; versões numeradas e PATH são alternativas.
manager=""
for candidate in "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" "$SDK_ROOT"/cmdline-tools/*/bin/sdkmanager "$SDK_ROOT/tools/bin/sdkmanager"; do
  if [[ -x "$candidate" ]]; then manager="$candidate"; break; fi
done
if [[ -z "$manager" ]]; then manager="$(command -v sdkmanager || true)"; fi
if [[ -z "$manager" ]]; then
  echo "sdkmanager ausente; pacotes faltantes: ${missing[*]}" >&2
  exit 1
fi
echo "SDK Manager: $manager"
"$manager" --sdk_root="$SDK_ROOT" --install "${missing[@]}"
# Verificar presença efetiva antes de consumir tempo com Gradle.
test -f "$SDK_ROOT/platforms/android-35/android.jar"
test -x "$SDK_ROOT/build-tools/34.0.0/aapt2"
echo "SDK validado."
