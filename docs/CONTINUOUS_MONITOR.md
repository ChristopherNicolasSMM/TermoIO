# Monitoramento contínuo v0.6.0 — integrado à candidata v0.7

O processo compartilha BleMonitor entre Activity e serviço foreground connectedDevice. O usuário inicia o serviço com Activity visível e permissões BLE. Notificação contínua, reconexão com backoff 2–30 s ao endereço selecionado, sem reenvio automático de comandos. Desconectar explicitamente cancela tentativas e limpa endereço lembrado. Um dispositivo por vez. A tela pode apagar, mas fabricantes Android podem interromper processos; START_NOT_STICKY não garante retomada após kill/boot.

SQLite registra temperatura física válida recebida, até uma amostra por minuto, em namespace ble_ e timestamp de recepção. A tela histórico retorna últimas 100 leituras físicas. Sem recuperação de lacunas offline, retenção, identidade criptográfica estável ou serviço multi-dispositivo. Wi-Fi/Internet/portal/Brewfather permanecem fora do escopo. A rede Bluetooth local funciona sem internet.
