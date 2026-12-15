# Compilação remota
Codemagic: conta pessoal, macOS M2, main, workflow termoio-android, execução manual. Verificar franquia e manter cobrança adicional desabilitada.
O projeto fixa AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21, JDK 17, compileSdk 35, minSdk 26 e targetSdk 34 (protótipo fora da Play Store). Gradle é baixado e verificado com checksum oficial. Sem Android Studio.
Pré-requisito: frontend/ com os quatro arquivos ou TermoIO_frontend_v0.1.0.zip na raiz. O script prepara os assets automaticamente.
Pipeline: preparar assets e SDK, testes JUnit, Lint, assembleDebug, SHA-256. APK debug não é release produtiva.

## SDK no macOS M2
O script tools/prepare-android-sdk.sh reutiliza SDK 35 e Build Tools 34.0.0 quando disponíveis. Caso faltem, localiza sdkmanager em cmdline-tools/latest/bin, versões numeradas ou PATH. Erros são explícitos e interrompem o build. Referência: https://docs.codemagic.io/specs-macos/xcode-26-6/
