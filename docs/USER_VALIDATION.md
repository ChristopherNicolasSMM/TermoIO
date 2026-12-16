 Ativar painel dedicado; testar Não e Sim | Não mantém painel; Sim encerra quiosque sem PIN | Pendente |

## Preparação
Obter APK e firmware da mesma revisão, conferir checksums e guardar logs. Montar conforme [pinagem](HARDWARE_WIRING.md). Não conectar carga. Android 8+, Bluetooth ativo, permissões concedidas. Serial 115200: PAIR fornece PIN individual.

## Casos de teste
| ID | Procedimento | Aceite | Resultado |
|---|---|---|---|
| U01 | Instalar e abrir APK em instalação limpa | Tela Dispositivos, nenhum registro fictício | Pendente |
| U02 | Autorizar e buscar | Só anúncios do serviço TermoIO | Pendente |
| U03 | Selecionar ESP32, parear com PIN | Vínculo, leitura protegida | Pendente |
| U04 | Tentar PIN incorreto e escrita sem vínculo | Rejeição | Pendente |
| U05 | Ler parâmetros, calibrar +1 °C e salvar | Releitura confirma valor | Pendente |
| U06 | Alterar setpoint/histerese; observar LED | Demanda coerente e atraso 300 s | Pendente |
| U07 | Retirar sensor | Falha; LED desligado | Pendente |
| U08 | Iniciar monitoramento contínuo, apagar tela 15 min | Notificação e histórico físico | Pendente |
| U09 | Afastar telefone e retornar | Reconexão sem reenviar configuração | Pendente |
| U10 | Desligar telefone por 24h | Controle local preservado no LED | Pendente |
| U11 | Reiniciar ESP32 | NVS, política de retomada e atraso | Pendente |
| U12 | Parar serviço/desconectar | Sem reconexão involuntária | Pendente |
| U13 | Abrir Histórico | Apenas leituras físicas; horário de recepção | Pendente |
| U14 | Ativar fixação de tela e sair | Android permite recuperação | Pendente |
| U15 | Testar Device Owner e boot opcional | Entrada e saída por confirmação; Sim desativa boot | Pendente |
| U16 | Conectar Android ao Wi-Fi e depois modo avião com BLE ativo | Controle local independente da rede | Pendente |

Registrar versão, commit, placa, Android/WebView, data, resultado, logs e fotos. Falha bloqueante impede aprovação. Sem teste em tensão de rede. Não confundir candidata alpha com release de produção.

## Política vigente 0.7.5
Não cadastrar PIN administrativo ou código de recuperação. Testar saída por confirmação Sim/Não. PIN BLE continua independente.
