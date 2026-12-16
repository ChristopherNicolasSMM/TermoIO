# Firmware ESP32 — v0.5.1-alpha

> Somente bancada de baixa tensão. GPIO26 permanece sem acionamento; não conectar relé, compressor, resistência ou tensão de rede.

| Item | Definição |
|---|---|
| Placa | ESP32 clássico, ambiente esp32dev |
| Plataforma | espressif32 6.10.0 / Arduino |
| Sensor | DS18B20, 3,3 V, GPIO4 |
| Pull-up | 4,7 kΩ entre DATA e 3,3 V |
| Indicação | GPIO2 (LED, se presente na placa) |
| Serial | 115200 baud |
| Persistência | Preferences / NVS |
| Rede | BLE; Wi-Fi não inicializado |

```mermaid
flowchart LR
    V[3V3] --> S[VDD DS18B20]
    G[GND] --> T[GND DS18B20]
    D[GPIO4] --> A[DATA DS18B20]
    V --> R[4.7 kΩ] --> D
```

## Compilar e gravar
```bash
pio run -d firmware
pio run -d firmware -t upload
pio device monitor -b 115200
```
Alternativamente, use o workflow remoto `termoio-firmware`. Primeira gravação exige bootloader, tabela de partições e aplicativo nos offsets da configuração efetivamente compilada. Não adivinhar offsets e não gravar somente firmware.bin em placa vazia. Confirmar modelo de placa e usar USB local.

## Organização
- `include/ThermalController.h`: histerese, calibração, segurança e temporização.
- `include/ConfigPacket.h`: decodificação de configuração.
- `src/main.cpp`: sensor, LED, NVS, serial, GATT, watchdog.
- `tests/`: testes C++ independentes de hardware.

## Operação e testes
[Manual de bancada](USER_GUIDE.md), [controle térmico](THERMAL_CONTROL.md), [protocolo](BLE_PROTOCOL.md) e [validação](VALIDATION.md). PIN consultado fisicamente por serial; não publicar PIN. Ensaio de retomada, sensor ausente, LED, compressor simulado, perda de BLE e watchdog ainda pendente.
