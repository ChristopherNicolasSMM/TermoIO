# Protocolo BLE — telemetria

UUID base do projeto: dca100xx-4e70-4a22-9000-7465726d6f69.

| UUID prefixo | Papel |
|---|---|
| dca10001 | Serviço |
| dca10002 | Telemetria read/notify |
| dca10003 | Configuração protegida |
| dca10004 | Resultado protegido |

## Telemetria v1 (legado)
6 bytes: versão 1, validade 0/1, sequência uint16 LE, temperatura int16 LE em centésimos.

## Telemetria v2 (atual)
| Offset | Campo |
|---:|---|
| 0 | Versão = 2 |
| 1 | Flags: bit0 sensor válido; bit1 demanda LED; bit2 falha; bit3 atraso |
| 2–3 | Sequência uint16 LE |
| 4–5 | Bruta int16 LE × 0,01 °C |
| 6–7 | Corrigida int16 LE × 0,01 °C |
| 8–9 | Offset int16 LE × 0,01 °C |
| 10–11 | Setpoint int16 LE × 0,01 °C |

Leitura inválida não deve ser exibida como zero. Sequência pode sofrer rollover. Android aceita v1/v2. Scan 10 s, conexão 15 s, frescor máximo 5 s, confirmação CCCD. Um dispositivo por vez. Telemetria não autenticada; configuração tem permissões protegidas experimentais. Sem histórico físico, reconexão automática ou garantia de segurança produtiva. Ver [BLE_CONFIG.md](BLE_CONFIG.md).
