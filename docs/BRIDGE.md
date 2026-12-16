# Native Bridge v1

Origem local https://appassets.androidplatform.net, frame principal, WebViewCompat WEB_MESSAGE_LISTENER. Sem fallback addJavascriptInterface. Mensagens JSON até 16.384 caracteres, requestId alfanumérico/_/- até 64. Resposta {requestId,ok,result} ou {requestId,ok:false,error}. SQLite serial fora da UI; BLE na thread principal. Timeout JS 5 s; operações BLE são iniciadas assincronamente e consultadas por status.

| Método | Finalidade |
|---|---|
| diagnostics | Versão e schema |
| devices.list / devices.save | Cadastro virtual SQLite |
| telemetry.record / telemetry.history | Histórico virtual |
| ble.permissions / ble.scan / ble.devices | Permissão e descoberta |
| ble.connect / ble.disconnect / ble.status | Monitor físico |
| ble.pair | Solicitar vínculo |
| ble.config.read / ble.config.save | Configuração experimental |

O retorno requested=true não significa gravação confirmada. A interface consulta configResult e deve reler em caso de dúvida. Não há execução de relé ou rede. WebViews incompatíveis preservam o simulador; bridge indisponível. Ver [BLE_CONFIG](BLE_CONFIG.md) e [BACKLOG](../BACKLOG.md).
