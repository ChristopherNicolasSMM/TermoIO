# TermoIO
Controlador térmico autônomo BLE com IHM Android (Kotlin + WebView).
**Estado:** v0.5.0-alpha de bancada; v0.2.0 aprovada pelo usuário. Versões posteriores aguardam evidências de homologação.
ESP32 calcula demanda local com calibração persistente, sem Wi-Fi. Saída de bancada em LED; não conectar relés ou cargas. Configuração por USB; BLE somente leitura até autenticação.
Codemagic manual macOS M2: workflows termoio-android e termoio-firmware.
[Controle e calibração](docs/THERMAL_CONTROL.md) · [Validação](docs/VALIDATION.md) · [Build](docs/BUILD.md)
