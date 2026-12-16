# Changelog
## 0.7.5-alpha
- Quiosque sem senha: saída por confirmação Sim/Não, retirada do PIN administrativo e código de recuperação.
- Migração das preferências antigas, boot opcional preservado. PIN BLE inalterado.

## 0.7.4-alpha
- Busca e cadastro BLE simultâneo de até quatro sessões, seleção explícita, recuperação administrativa por código único.
- Homologação pendente; escopo 0.8–0.10 congelado.

## 0.7.3-alpha
- Saída GPIO26 para baixa tensão, PIN e boot dedicado experimentais, layouts físicos.
- Escopo congelado em etapa 7; versões 0.8–0.10 adiadas. Builds pendentes.

## 0.7.2-alpha
- Configuração BLE com identificador de transação e característica de escrita separada.
- Manual de distribuição e homologação de bancada. Builds pendentes.

## 0.7.1-alpha
- Revisão de reconexão, timeout GATT, monitoramento e releitura de parâmetros.
- Manuais harmonizados com entrada real e serviço contínuo. Build pendente.

## 0.7.0-alpha (candidata de bancada)
- Interface real inicial, navegação unificada, histórico físico e diagnóstico sem seeds.
- v0.6: serviço foreground, reconexão e amostragem SQLite.
- v0.7: fixação de tela / Lock Task experimental; sem boot automático ou PIN próprio.
- Manuais de montagem e homologação; builds pendentes, sem cargas reais.

## Correção Android — 16/12/2026
- Corrigido CoarseFineLocation do Lint: declaração e solicitação de localização aproximada e precisa somente no Android 8–11. Sem alteração de versão ou firmware; nova build pendente.

## Documentação — 16/12/2026
- README visual, identidade SVG, central de documentação, diagramas C4/ER, manual, FAQ e backlog.
- Workflow de capturas reais do frontend; execução e publicação pendentes.
- Sem alteração de código operacional ou versão do APK/firmware.

## 0.5.1-alpha (bancada)
- Configuração móvel BLE experimental com PIN individual, permissões MITM, ACK de persistência e calibração por referência.
- Testes de pacote e documentação. Relé real bloqueado; homologação pendente.

## 0.5.0-alpha (bancada)
- Núcleo térmico autônomo, NVS, offset de calibração, proteção compressor e watchdog.
- Demanda indicada por LED, sem relé; configuração USB e BLE somente leitura v2.
- Testes C++ e Kotlin adicionados; compilação/homologação pendentes.

## 0.4.0-alpha (em desenvolvimento)
- Monitor BLE somente leitura e firmware ESP32/DS18B20 sem Wi-Fi.
- Tela de diagnóstico BLE separada; permissão, descoberta, conexão e expiração de leitura.
- Protocolo binário documentado e testes de decodificação.
- Sem controle de relé, autenticação ou integração com dashboard; builds e homologação pendentes.

## 0.3.0-alpha (em desenvolvimento)
- Aprovação da v0.2.0 registrada conforme declaração do usuário.
- Bridge assíncrona com origem restrita, SQLite relacional e diagnóstico nativo.
- Testes JVM de validação de parâmetros. Build e homologação pendentes.
- Room e sincronização automática do dashboard ainda não implementados.

## 0.2.0-alpha (em desenvolvimento)
- Estrutura Android Kotlin/WebView e recursos visuais nativos.
- Política de navegação local, testes JUnit, pipeline manual Codemagic.
- ZIP aprovado recebido, conferido por hash e integridade.
- Sete testes de regressão do simulador executados localmente, incluídos na pipeline.
- APK ainda não compilado; BLE, Room, Brewfather e quiosque pendentes.

- Corrigida preparação do SDK no Codemagic após falha 127 da build #1; revalidação remota pendente.

- 15/12/2026: primeira compilação Android concluída no Codemagic (build #2, commit ffdb7db); APK debug de 1,21 MB disponível na plataforma. Validação física pendente.
