<p align="center">
  <img src="docs/assets/termoio-banner.svg" alt="TermoIO — controle térmico autônomo" width="900">
</p>
<p align="center"><strong>Controle no ESP32. Interface no celular. Autonomia sem internet.</strong></p>
<p align="center">
  <img alt="Versão 0.7.5 alpha" src="https://img.shields.io/badge/vers%C3%A3o-0.7.5--alpha-0D9488">
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8%2B-3DDC84">
  <img alt="ESP32" src="https://img.shields.io/badge/ESP32-DevKit-374151">
  <img alt="BLE" src="https://img.shields.io/badge/Bluetooth-BLE-2563EB">
  <img alt="Estado experimental" src="https://img.shields.io/badge/estado-bancada-F59E0B">
</p>
<p align="center">
  <a href="#início-rápido">Início rápido</a> ·
  <a href="#tour-da-interface">Interface</a> ·
  <a href="#arquitetura">Arquitetura</a> ·
  <a href="docs/README.md">Documentação</a> ·
  <a href="BACKLOG.md">Roadmap</a>
</p>

---

## O que é o TermoIO?

Um controlador térmico embarcado pensado para fermentadores, câmaras frias, freezers, estufas e processos que precisam manter uma temperatura sem depender da presença de um smartphone. O ESP32 executa a lógica de controle; o Android é a IHM (interface homem-máquina) e, futuramente, o gateway de integrações. Um celular antigo pode se transformar em painel dedicado, sem exigir uma rede Wi-Fi no controlador.

> **Estado da entrega:** v0.7.5-alpha, protótipo de bancada. A v0.2.0 foi compilada e validada pelo usuário. As versões posteriores têm código implementado, mas ainda aguardam evidências de compilação e homologação física. A saída GPIO26 ativa alta e LED indicam demanda de bancada. Não conectar cargas de potência.

## Por que usar

| Autonomia | Flexibilidade | Interface |
|---|---|---|
| Núcleo térmico local, configuração NVS e proteção de compressor. | Refrigeração, aquecimento, monitoramento, histerese e calibração. | HTML/CSS/JS offline, Kotlin, Bluetooth LE e possibilidade de reaproveitar Android antigo. |

## Tour da interface

O APK inicia em Dispositivos reais, sem dados fictícios. O simulador opcional original aprovado contém quatro layouts de painel (Gauge, Industrial Big, Process Trend e Multi Device), três temas, histórico, ajustes e bancada virtual. O monitor BLE e a configuração nativa são telas separadas, adicionadas nas versões posteriores.

**Galeria de capturas reais do frontend:** [docs/screenshots](docs/screenshots/README.md). O workflow de documentação gera PNGs diretamente no Chromium, sem desenhar telas artificialmente. Enquanto os arquivos não forem publicados, o catálogo informa a pendência. As capturas de navegador não são provas de instalação Android ou conexão física.

| Tela | O que demonstra |
|---|---|
| Painel Gauge / Industrial Big | Temperatura, alvo, conectividade e controle rápido |
| Process Trend / Histórico | Curva e leitura ao longo do tempo (dados simulados) |
| Multi Device | Visão de vários controladores virtuais |
| Controle térmico / Bancada virtual | Parâmetros, falhas e cenários de simulação |
| Monitor BLE / Configuração | Interface real de diagnóstico, sem dados físicos na captura offline |

## Início rápido

### Experimentar sem hardware

```bash
git clone https://github.com/ChristopherNicolasSMM/TermoIO.git
cd TermoIO
bash tools/prepare-frontend.sh
python3 -m http.server 8080 --bind 127.0.0.1 --directory frontend
```

Abra http://127.0.0.1:8080. No Windows, use Git Bash para o script e `py -3 -m http.server` se necessário. O navegador abre o simulador explicitamente; o APK abre a tela real de Dispositivos, sem dados fictícios.

### Compilar Android e ESP32 na nuvem

No [Codemagic](https://codemagic.io/apps), selecione o repositório, a branch `main` e o workflow desejado. Execute manualmente, verificando a franquia disponível.

| Workflow | Saída |
|---|---|
| `termoio-android` | APK debug, testes JavaScript/Kotlin, lint e SHA-256 |
| `termoio-firmware` | Binários ESP32, testes C++ e SHA-256 |
| `termoio-docs` | Capturas PNG do frontend, para publicação na documentação |

Leia [Compilação](docs/BUILD.md), [Instalação Android](docs/INSTALLATION.md) e [Firmware](docs/FIRMWARE.md). Não há APK v0.5.1 homologado nem autorização para cargas reais.

## Arquitetura

```mermaid
flowchart LR
    U[Operador] --> H[Android: IHM HTML/CSS/JS]
    H <--> K[Kotlin / WebView]
    K <--> D[(SQLite)]
    K <-->|BLE GATT| E[ESP32]
    S[DS18B20] --> E
    E <--> N[(NVS)]
    E --> L[LED de demanda - bancada]
    E -. futura saída homologada .-> R[Relé]
    K -. planejado .-> B[Brewfather / portal HTTP]
```

**O ESP32 controla; o celular configura e supervisiona.** A lógica térmica não consulta a conectividade para decidir a demanda. Se o telefone sair de alcance, a execução local continua enquanto o ESP32 estiver energizado e o sensor/configuração estiverem válidos. O histórico físico durante a ausência ainda não foi implementado.

### Calibração e proteções

A temperatura usada pelo controle é `temperatura_bruta + offset`. Ex.: 20 °C medidos, 21 °C de referência, offset +1 °C. O parâmetro fica armazenado na NVS e é aplicado no firmware. Limite de offset ±10 °C; diferenças grandes exigem investigação antes de compensar.

- Saída de bancada desligada no boot; defaults monitor/desabilitado.
- Controle por histerese; atraso de refrigeração configurável de 300 a 3600 s.
- Bloqueio por falha do sensor, leitura vencida ou limites térmicos.
- Retomada após falta de energia somente quando configurada e condições válidas.
- Configuração BLE experimental com PIN individual, permissões MITM e ACK; confirmação física pendente.

Detalhes: [Controle térmico](docs/THERMAL_CONTROL.md) · [Protocolo BLE](docs/BLE_PROTOCOL.md) · [Configuração BLE](docs/BLE_CONFIG.md).

## Estado das funcionalidades

| Funcionalidade | Estado |
|---|---|
| Interface simulada e primeiro APK v0.2.0 | Validado pelo usuário |
| SQLite e bridge nativa | Implementado; testes pendentes |
| Monitor BLE e firmware DS18B20 | Implementado; bancada pendente |
| Núcleo térmico, calibração, NVS | Implementado; LED somente |
| Configuração móvel protegida | Experimental; autenticação/ACK pendentes de homologação |
| Relés e segurança elétrica | Pendente |
| Serviço Android contínuo, histórico físico e reconexão | Implementado experimentalmente; homologação pendente |
| Quiosque | Fixação/Lock Task experimental; saída por confirmação e boot a validar |
| Brewfather, portal HTTP, OLED e botões | Planejado |

## Hardware e tecnologias

| Camada | Tecnologia |
|---|---|
| Firmware | ESP32 clássico, C++ / Arduino, PlatformIO |
| Sensor | DS18B20, OneWire GPIO4, pull-up 4,7 kΩ a 3,3 V |
| Bancada | LED GPIO2 e GPIO26 de baixa tensão; sem cargas de potência |
| Aplicativo | Kotlin, WebViewAssetLoader, Android 8+ |
| Frontend | HTML5, CSS3, Vanilla JS, offline |
| Dados | NVS no ESP32; SQLiteOpenHelper no Android |
| Comunicação | BLE GATT, telemetria v1/v2, configuração binária v1 |
| Compilação | Codemagic, Gradle 8.9, JDK 17, PlatformIO |

## Estrutura do projeto

```text
TermoIO/
├── android/                 # Aplicativo, bridge, SQLite, GATT e testes JVM
├── firmware/                # ESP32, núcleo térmico e testes C++
├── frontend-native/         # Diagnóstico, monitor BLE e configuração
├── TermoIO_frontend_v0.1.0.zip # Interface original aprovada
├── tests/                   # Regressão JavaScript
├── tools/                   # Preparação, build e capturas
├── docs/                    # Manual, arquitetura, protocolos e evidências
├── BACKLOG.md
├── CHANGELOG.md
├── AGENTS.md
└── codemagic.yaml
```

## Documentação e desenvolvimento

**[Manual de montagem e pinagem](docs/HARDWARE_WIRING.md) · [Roteiro de homologação](docs/USER_VALIDATION.md) · [Monitoramento contínuo](docs/CONTINUOUS_MONITOR.md) · [Quiosque](docs/KIOSK.md)**

| Manual do usuário | Engenharia |
|---|---|
| [Primeiros passos](docs/INSTALLATION.md) | [Arquitetura e fluxos](docs/ARCHITECTURE.md) |
| [Manual de bancada](docs/USER_GUIDE.md) | [Banco de dados](docs/DATABASE.md) |
| [Galeria de telas](docs/screenshots/README.md) | [Bridge Android](docs/BRIDGE.md) |
| [Compilação](docs/BUILD.md) | [BLE e firmware](docs/BLE_PROTOCOL.md) |
| [FAQ](docs/FAQ.md) | [Homologação](docs/VALIDATION.md) |

[Backlog](BACKLOG.md) · [Changelog](CHANGELOG.md) · [Diretrizes de engenharia](AGENTS.md)

A contribuição deve manter o controle local independente do telefone, distinguir dados simulados de físicos, preservar configurações e registrar evidências de testes. O repositório não possui licença explícita nesta revisão; não presumir licenciamento de outros projetos.

---

<p align="center">
  <strong>TermoIO</strong> · Desenvolvido por Christopher N. S. M. Mauricio<br>
  Controle térmico embarcado • Android • ESP32
</p>

[Pacote de bancada e sequência de testes](docs/RELEASE_BENCH.md)

**Escopo atual:** concluir etapa 7; Brewfather, portal HTTP e OLED adiados. Quatro layouts físicos iniciais, saída por confirmação e boot dedicado experimentais. Multi Device suporta até quatro sessões independentes, a homologar. [Pacote de bancada](docs/RELEASE_BENCH.md).

**Quiosque vigente:** sem PIN administrativo ou código de recuperação; saída por popup Sim/Não. O PIN BLE permanece inalterado.
