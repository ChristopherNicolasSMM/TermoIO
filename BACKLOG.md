# Backlog TermoIO

| Marco | Estado | Gate |
|---|---|---|
| 0.1 / 0.2 | Validado pelo usuário | Preservar regressão e interface |
| 0.3 | Implementado parcialmente | Compilar, testar SQLite, sincronização e arquivos |
| 0.4 | Implementado | Build ESP32/Android e BLE físico |
| 0.5 / 0.5.1 | Bancada experimental | Testes C++, NVS, 24h offline, segurança BLE e watchdog |
| 0.6 | Implementado parcialmente | Serviço foreground, reconexão, histórico físico, separação sim/real |
| 0.7 | Implementado parcialmente | Device Owner/Lock Task, saída PIN, boot |
| 0.8 | Planejado | Brewfather HTTPS, intervalo mínimo e falhas |
| 0.9 | Planejado | Portal HTTP Android autenticado e opcional |
| 0.10 | Planejado | OLED SSD1309 e teclas opcionais |
| 1.0 | Planejado | Homologação física e release |

## Prioridade antes de carga real
- [ ] Builds atuais, relatórios e teste físico do sensor/LED.
- [ ] ACK com ID único/nonce, tratamento de fila cheia, revogação de vínculo e verificação de autenticação; avaliar notificações e PIN.
- [ ] Validar limites, calibração, tempo de compressor, watchdog, reboot e falha de sensor.
- [ ] Projetar driver de relé e estado seguro independente de software; dimensionar proteções e validar com profissional habilitado.
- [ ] Ensaiar 24 h sem telefone e recuperação da configuração.
- [ ] Histórico físico offline e reconciliação temporal.
- [ ] Room ou decisão documentada de manter SQLite; migração sem perda.
- [ ] Persistência física, backup/restore nativo, dashboard real.
- [ ] Capturas reais do frontend no README: gerar e publicar PNGs, depois atualizar em cada alteração visual.

- [ ] PIN de saída, recuperação de quiosque, launcher e boot.
- [ ] Testar serviço foreground Android 8–15, permissão notificações, reconexão e histórico.
- [ ] Rede IP permanece fase 0.8/0.9; não habilitar servidor sem autenticação.

- [ ] Homologar releitura pós-ACK e timeout de telemetria 0.7.1; nonce continua pendente.

- [ ] Homologar novo ACK de 32 bits e escrita 0005; fila cheia, colisão, revogação de vínculo e testes físicos pendentes.

## Congelamento de escopo — 16/12/2026
v0.8 Brewfather, v0.9 portal IP e v0.10 OLED/botões adiados por decisão do usuário. Não implementar nesta fase. Prioridade exclusiva: etapa 7, compilação e homologação da saída GPIO26 em baixa tensão, PIN, boot Device Owner, quatro layouts físicos e distribuição de binários. Multi Device mostra últimas leituras armazenadas, não conexões simultâneas. Segurança de rede elétrica fora da liberação.

- [ ] Homologar sessões simultâneas (2 e 4), isolamento de comandos e código de recuperação de uso único. Não liberar rede elétrica sem projeto e inspeção.

## Decisão vigente 0.7.5
Por solicitação do usuário, retirar PIN administrativo e código de recuperação do quiosque nesta fase. Saída exclusivamente por confirmação no aplicativo; proteção administrativa por senha adiada. Itens anteriores de PIN/recuperação ficam superados, não são gates atuais. Boot opcional Device Owner mantido.
