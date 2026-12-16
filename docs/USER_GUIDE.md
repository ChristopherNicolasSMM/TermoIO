# Manual do usuário — bancada

## Primeiro acesso
O painel padrão é simulado. Use Backend → Monitor Bluetooth real para ensaiar o ESP32. Monte somente sensor e LED de bancada conforme [firmware](FIRMWARE.md).

1. Grave o firmware correto. Na serial 115200, envie PAIR e anote o PIN individual sem compartilhá-lo.
2. No Android, autorize BLE, busque e selecione TermoIO-Monitor.
3. Solicite pareamento, informe o PIN no diálogo Android e leia os parâmetros.
4. Selecione modo, alvo, histerese, limites e tempo de proteção. Habilitar demanda afeta somente LED nesta versão.
5. Salve e aguarde confirmação. Releia os parâmetros para conferir. Não repetir automaticamente em caso de timeout.
6. Desconecte o telefone e observe serial/LED; teste reinicialização e recuperação da NVS.

## Calibração
Coloque sensor e termômetro de referência no mesmo meio, espere estabilizar e compare. Se bruto=20 °C e referência=21 °C, offset=+1 °C. Informe manualmente ou use Calcular offset. Verifique a leitura corrigida após salvar. Para erro de 5 °C, investigue sensor, instalação e referência; correção fixa não resolve todos os erros.

## Segurança
Não ligar cargas. O LED não comprova operação de relé. O controle local independe do celular, mas não da energia ou de sensor válido. Retomada automática deve ser explicitamente configurada. Histórico físico durante desconexão, modo quiosque e Brewfather não estão implementados.
