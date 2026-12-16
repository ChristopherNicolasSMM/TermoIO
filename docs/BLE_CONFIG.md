# Configuração BLE experimental
Serviço existente; configuração dca10003-4e70-4a22-9000-7465726d6f69 (read/write com MITM), resultado dca10004-4e70-4a22-9000-7465726d6f69 (read protegido; notify opcional). Payload 16 bytes: v1, modo 0/1/2, flags enabled/resume, reservado zero, target/hy/offset/low/high int16 LE em centésimos, delay uint16 LE em segundos. ACK 17 bytes: 0 rejeitado/1 salvo + payload ecoado. Uma operação por vez; fila firmware de uma entrada. Não reenviar automaticamente se timeout. ACK e comportamento de pareamento precisam de testes físicos; não usar em produção. A confirmação de vínculo Android não equivale a verificação criptográfica de identidade pelo aplicativo.
## Homologação
1. Sem relé/carga, gravar firmware e consultar PAIR na serial.
2. Conectar via monitor BLE, parear usando PIN do próprio ESP32, ler parâmetros.
3. Informar referência e calcular offset; salvar e aguardar saved.
4. Ler novamente, desconectar celular, verificar leitura corrigida e LED; reiniciar ESP32 e verificar NVS.
5. Tentar escrita sem pareamento, PIN errado, limites inválidos, perda de conexão no meio da gravação.
6. Testar retorno após timeout sem repetir alteração automaticamente.
