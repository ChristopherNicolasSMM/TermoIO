# Perguntas frequentes

**Funciona longe do telefone?** O núcleo implementado calcula demanda sem BLE. Falta validar fisicamente por 24 h e após reinício. Não há relé ativo.

**Precisa de Wi-Fi?** Não para controle local. Integrações remotas futuras usarão Android como gateway.

**Posso corrigir a temperatura?** Sim, offset ±10 °C persistente na NVS. Diferenças grandes requerem investigação.

**O celular registra histórico quando está longe?** Não nesta versão. Buffer ESP32 e sincronização ainda são pendências.

**Posso ligar um freezer?** Não nesta entrega. O firmware opera LED de bancada; saída real, proteção elétrica independente e testes precisam ser concluídos.

**Por que o dashboard mostra valores diferentes do monitor BLE?** O simulador opcional usa dados virtuais, a tela Dispositivos usa leituras físicas. Os quatro dashboards simulados ainda não foram portados ao modo real.

**Posso usar celular antigo?** Android 8+ é o mínimo de compilação. Suporte efetivo à bridge depende da versão do WebView.

**Onde está o APK?** Nos artefatos Codemagic de uma build bem-sucedida. A última build confirmada é v0.2.0. Não há release v0.7.1 homologado.
