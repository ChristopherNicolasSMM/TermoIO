# TermoIO
Controlador térmico autônomo BLE com IHM Android (Kotlin + WebView).

****Estado:** v0.3.0-alpha em desenvolvimento; v0.2.0 aprovada pelo usuário em 16/12/2026. Backend SQLite e bridge de diagnóstico aguardam compilação.ncluída (build #2, commit ffdb7db); APK debug disponível na plataforma; validação física pendente.

Frontend HTML/CSS/JS offline; ESP32 responsável por controle e segurança, Android por interface, histórico e Brewfather. Sem Wi-Fi obrigatório no ESP32. Tesseract fora do escopo.

## Compilação
Codemagic: conta pessoal, macOS M2, workflow manual termoio-android, branch main. Verifique franquia e mantenha cobrança adicional desativada. O ZIP aprovado já está versionado; a pipeline verifica integridade, testa JavaScript e Kotlin, executa lint, gera APK debug e checksum.

[Build](docs/BUILD.md) · [Instalação](docs/INSTALLATION.md) · [Validação](docs/VALIDATION.md) · [Arquitetura](docs/ARCHITECTURE.md)
