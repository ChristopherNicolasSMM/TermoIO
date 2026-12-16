# Arquitetura TermoIO v0.7.1-alpha

## Princípio
ESP32 é a autoridade sobre o controle térmico. Android não executa o controle físico. Wi-Fi não é inicializado no ESP32; internet, Brewfather e portal são futuras funções Android. O simulador permanece independente do monitor físico.

## C4 — contexto
```mermaid
flowchart LR
    User[Operador] --> Phone[Android]
    Phone <-->|BLE| Controller[ESP32]
    Sensor[DS18B20] --> Controller
    Controller --> LED[LED de bancada]
    Phone -. futuro .-> Cloud[Brewfather]
```

## C4 — contêineres
```mermaid
flowchart TB
    subgraph Android
      UI[Frontend HTML/CSS/JS]
      Bridge[NativeBridge]
      Gatt[BleMonitor]
      DB[(SQLite)]
      UI <--> Bridge
      Bridge <--> Gatt
      Bridge <--> DB
    end
    subgraph ESP32
      Server[Servidor GATT]
      Queue[Fila de configuração]
      Store[(Preferences / NVS)]
      Core[ThermalController]
      DS[DS18B20]
      LED[GPIO2 LED]
      Server --> Queue --> Core
      Core <--> Store
      DS --> Core --> LED
      Core --> Server
    end
    Gatt <--> Server
```
O diagrama é lógico: main.cpp integra driver, NVS e BLE; nem todos os componentes estão separados em arquivos. Processamento de NVS ocorre no loop e o GATT enfileira alterações.

## Fluxo de inicialização e operação offline
```mermaid
flowchart TD
    P[Energizar ESP32] --> O[LED desligado]
    O --> N[Carregar NVS]
    N --> V{Configuração válida?}
    V -->|Não| M[Monitor desabilitado]
    V -->|Sim| R[Aplicar política de retomada]
    M --> S[Medir e validar sensor]
    R --> S
    S --> C[Calibrar e calcular demanda]
    C --> L[LED / proteções]
    L --> B[Publicar telemetria se possível]
    B --> S
```
Sem telefone, o loop continua. O código atual ainda precisa de ensaio de estabilidade, watchdog, perda de energia e latência BLE; a arquitetura não equivale a certificação de segurança.

## Sequência de configuração
```mermaid
sequenceDiagram
    actor U as Operador
    participant A as Android
    participant E as ESP32 GATT
    participant N as NVS
    U->>A: Ler parâmetros e editar
    A->>E: Escrita protegida por MITM
    E->>E: Enfileirar e validar
    E->>N: Persistir configuração
    N-->>E: Resultado
    A->>E: Consultar ACK
    E-->>A: Resultado + payload
    A-->>U: Salvo / rejeitado / desconhecido
```
O ACK atual ecoa o payload, sem nonce único; existe risco de ACK anterior coincidente. Correlação robusta e testes de autenticação são gates pendentes (ver BACKLOG).

## Modelo relacional Android
```mermaid
erDiagram
    DEVICES ||--|| DEVICE_CONFIGS : configura
    DEVICES ||--o{ TELEMETRY : registra
    DEVICES {
      text id PK
      text name
      text source
    }
    DEVICE_CONFIGS {
      text device_id PK,FK
      real setpoint
      real hysteresis
      text mode
    }
    TELEMETRY {
      integer id PK
      text device_id FK
      integer timestamp_ms
      real temperature
    }
    APP_SETTINGS {
      text key PK
      text value
    }
```
O serviço Android registra leituras físicas válidas em devices/telemetry, separadas por source. A consulta física não exige registro device_configs; cadastro físico completo permanece pendente. O dashboard original usa localStorage; Room está no backlog.

## Casos de uso e manutenção
| Caso | Estado / referência |
|---|---|
| UC01 — experimentar interface offline | Simulador aprovado |
| UC02 — descobrir sensor ESP32 | Monitor BLE experimental |
| UC03 — calibrar e persistir | [Controle](THERMAL_CONTROL.md), [BLE](BLE_CONFIG.md) |
| UC04 — operar sem celular | Núcleo implementado; ensaio 24 h pendente |
| UC05 — recuperar após falta de energia | NVS e retomada; teste físico pendente |
| UC06 — serviço contínuo e reconexão | Implementado experimentalmente |
| UC07 — controlar carga real | Bloqueado até gate de segurança |

Nenhum componente depende de Tesseract. A integração futura é uma decisão separada.

## Serviço contínuo e painel dedicado
Ver [CONTINUOUS_MONITOR.md](CONTINUOUS_MONITOR.md) e [KIOSK.md](KIOSK.md). Activity e foreground service compartilham conexão no processo. Releitura após ACK legado confirma correspondência de estado, não identidade de transação.
