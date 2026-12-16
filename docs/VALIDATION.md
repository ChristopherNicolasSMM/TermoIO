# Evidências v0.2.0-alpha
15/12/2026: ZIP enviado na main (commit f5d75cc), 15968 bytes. O hash Git do arquivo local coincide com o blob remoto: 245e457f7e24a140cf2738a5431aaa50a609ab6b.
SHA256: 23380473cf21b3ca42d17c7af33ac6f149926bc0c0c255e70b5c870345c8ce85.

| Item | Estado |
|---|---|
| Repositório e configuração | Confirmados |
| Integridade ZIP e arquivos obrigatórios | Aprovados (unzip -t e listagem) |
| Sintaxe core.js e app.js | Aprovada (Node 22) |
| Refrigeração inicial, desligamento no alvo, atraso compressor | Aprovados em simulação |
| Falha sensor, aquecimento, monitoramento, comando offline | Aprovados em simulação |
| Testes JUnit de origem local | Implementados, execução pendente |
| Android Lint e assembleDebug | Pendente no Codemagic |
| Instalação, WebView, temas, rotação e arquivos | Pendente em aparelho físico |
| BLE, Brewfather, Room e quiosque | Fora desta versão |

Sete cenários do núcleo JS foram executados localmente sem falhas; script de regressão incluído na pipeline. O ZIP permanece intacto. Os testes não certificam o hardware. A WebView antiga pode não suportar todos os recursos HTML (por exemplo dialog); validar no celular. Exportação CSV e importação JSON ainda não foram adaptadas à camada Android. Sem APK compilado, não há aprovação de release.

## Build #1 (Codemagic)
Frontend chegou ao fim da etapa de regressão segundo o fluxo informado. Preparar SDK falhou com código 127 (`sdkmanager: command not found`). Correção: detectar pacotes previamente instalados e localizar sdkmanager por caminho absoluto. Reexecução no Codemagic pendente; nenhuma aprovação de APK.

## Build #2 — 15/12/2026
Evidência: capturas de tela do Codemagic fornecidas pelo usuário. Build ID `6b21942250f74aa395779597`, commit `ffdb7db9c5d41ff49c3d3b38536da6fb4aacb736`, main, macOS M2, status finished com indicador verde, duração 2m20s. Preparação frontend/regressão 2s; SDK 14s; testes Kotlin/lint/APK 1m27s; checksum 1s; publicação 4s. Artefatos exibidos: app-debug.apk (1,21 MB), TermoIO_2_artifacts.zip (27,15 KB). Pipeline concluído com sucesso; relatórios brutos, checksum efetivo e binário não inspecionados independentemente. Instalação, execução offline, compatibilidade WebView, persistência, importação/exportação e testes físicos pendentes. Não é release estável.

## Homologação v0.2.0 — 16/12/2026
Usuário declarou a versão validada e autorizou avanço. Não foram fornecidos resultados individuais de cada cenário nem os relatórios brutos; aprovação registrada como declaração do usuário.

## v0.3.0-alpha
Implementados contrato nativo, SQLite, painel separado de diagnóstico e quatro métodos de teste JVM. Compilação, lint, execução dos testes e persistência no aparelho pendentes. Não confundir cadastro de teste com sincronização real do dashboard. BLE e Room ainda pendentes.

## v0.4.0-alpha — 16/12/2026
Usuário autorizou prosseguir; não declarou resultados individuais da v0.3.0 nem forneceu build. Implementados monitor BLE, firmware de leitura, decodificador e testes JVM. Compilação Android e ESP32, testes JVM, lint e testes físicos pendentes. Não há autorização de operação de relés.

## v0.5.0-alpha
Implementados núcleo térmico independente, calibração persistente por USB, LED de bancada, protocolo v2 read-only e testes C++/JUnit. Build e execução dos testes pendentes; nenhuma homologação física de v0.3–v0.5 comprovada. Relé e escrita BLE deliberadamente bloqueados até autenticação e testes de segurança. Testar offsets positivo/negativo, falha, reboot, 24h offline e atraso. Não operar cargas.

## v0.5.1-alpha
Implementação experimental de configuração BLE protegida por MITM, provisionamento PIN pela USB, pacote binário e ACK, formulário de calibração móvel e testes C++ de decodificação. Compilação, autenticação efetiva, persistência e testes físicos pendentes. GPIO de relé segue bloqueado. Não declarar etapa 5 homologada.

## Revisão de documentação — 16/12/2026
README e manuais revisados contra a árvore v0.5.1. Referências de apresentação: CardForge_v2, DeviceMQTT e Tesseract-Device-Bridge (READMEs consultados). Captura local do frontend bloqueada pelo navegador (ERR_BLOCKED_BY_ADMINISTRATOR), sem PNGs produzidos; workflow termoio-docs e script adicionados, execução pendente. Não altera o estado de validação do firmware/APK. Nenhum resultado de testes físicos adicional recebido.

## Build Android v0.5.1 — log recebido em 16/12/2026
Gradle 8.9 verificado, compileDebugKotlin, testDebugUnitTest e assembleDebug concluídos. lintDebug falhou: CoarseFineLocation em AndroidManifest.xml (1 erro, 4 avisos). Aviso de SDK XML e tentativa inicial do daemon Kotlin não impediram as etapas seguintes. Build geral falhou; publicação APK não confirmada. Correção: declarar ACCESS_COARSE_LOCATION com maxSdkVersion 30 e solicitar ambas as permissões legadas; Android 12+ permanece com BLUETOOTH_SCAN/CONNECT. Lint continua abortOnError=true. Recompilação pendente; quatro avisos não detalhados no log. Identificador/commit da build não constam no arquivo recebido.

## Candidata integrada v0.7.0-alpha
Implementados painel real inicial sem dados semeados, estilo compartilhado, diagnóstico sem inserção virtual, serviço foreground, reconexão, histórico físico e Lock Task/fixação de tela experimentais. Sem compilação ou homologação desta revisão. Gates: [manual](USER_VALIDATION.md). Sem relé, PIN de saída próprio, boot automático ou rede IP. O simulador permanece acessível explicitamente. Versões anteriores não são reclassificadas como aprovadas.

## 0.7.1-alpha — revisão de bancada
Revisão estática: timeout de telemetria, token de timeout por operação GATT, releitura de configuração após ACK legado, indicador de serviço, solicitação de notificações, correção de manuais. Não há execução de build ou teste físico desta revisão. Nonce, fila cheia, PIN quiosque, boot e relé permanecem bloqueadores. A releitura confirma somente estado correspondente.

## 0.7.2-alpha
Revisão estática: característica de escrita separada, ACK com identificador aleatório de 32 bits e releitura. Firmware anterior permanece legível. Build e ensaio físico pendentes. Fila cheia ainda resulta em timeout. Não há autorização de carga.

## 0.7.3-alpha
Código de saída ativa alta GPIO26, PIN nativo, boot opt-in Device Owner e quatro layouts físicos adicionados. Revisão estática; compilação, comportamento de reset, recuperação de PIN, telas e ensaios físicos pendentes. Nenhum binário publicado. Multi Device apresenta histórico, não sessões simultâneas. v0.8–0.10 adiadas.

## 0.7.4-alpha
Sessões BLE independentes (até quatro), fluxo novo dispositivo, código de recuperação nativo e Multi Device ao vivo implementados. Builds e testes físicos pendentes. Saída GPIO26 segue apenas homologação de baixa tensão. Lâmpada 110 V exige montagem de rede por profissional habilitado; não constitui ensaio de baixa tensão.

## 0.7.5-alpha
Quiosque simplificado por decisão do usuário: PIN e recuperação removidos; saída Sim/Não. Migração limpa credenciais legadas do quiosque e desativa auto-start anterior uma vez. Sem alteração de firmware, BLE ou histórico. Build e teste físico pendentes.
