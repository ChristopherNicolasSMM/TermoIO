# Compilação e artefatos

## Codemagic
Conta pessoal, macOS M2, branch main, execução manual. Verificar franquia e cobrança adicional. Sem Android Studio.
| Workflow | Etapas / artefatos |
|---|---|
| termoio-android | Preparação ZIP, regressão JS, SDK, JUnit, lint, assembleDebug, APK e SHA256SUMS.txt |
| termoio-firmware | Testes C++ de controle/pacote, PlatformIO, binários e firmware-SHA256SUMS.txt |
| termoio-docs | Preparação frontend, Playwright/Chromium, PNGs e relatório de capturas |

Android: AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21, JDK 17, compileSdk 35, minSdk 26, targetSdk 34. Gradle baixado com checksum oficial. SDK Manager localizado por caminho absoluto, reaproveitando pacotes. Frontend aprovado ZIP com checksum; script inclui recursos nativos.

## Local
```bash
bash tools/prepare-frontend.sh
bash tools/prepare-android-sdk.sh
bash tools/build-android.sh
pio run -d firmware
```
Requer ferramentas correspondentes instaladas. Para capturas, ver [galeria](screenshots/README.md). APK debug não é release produtiva.
