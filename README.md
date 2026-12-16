# TermoIO
Controlador térmico autônomo BLE com IHM Android (Kotlin + WebView).

**Estado:** v0.4.0-alpha em desenvolvimento. v0.2.0 validada pelo usuário; v0.3.0 e v0.4.0 aguardam evidências de compilação/homologação.

Frontend HTML/CSS/JS offline; ESP32 responsável futuramente por controle e segurança, Android por interface, histórico e Brewfather. Sem Wi-Fi obrigatório no ESP32. Tesseract fora do escopo.

## Compilação
Codemagic: conta pessoal, macOS M2, branch main, workflows manuais. Verifique franquia. Android gera APK debug; firmware gera binários experimentais somente leitura. Não conectar relés.

[Build](docs/BUILD.md) · [Instalação](docs/INSTALLATION.md) · [Validação](docs/VALIDATION.md) · [Protocolo BLE](docs/BLE_PROTOCOL.md) · [Firmware](docs/FIRMWARE.md)
