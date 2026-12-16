# Manual de montagem e ligação — bancada ESP32 clássico

**Sem rede elétrica 127/220 V. Não conectar compressor, resistência nem relé de potência.** Esta candidata não aciona GPIO26. A rede de comunicação é Bluetooth; Wi-Fi do ESP32 permanece desligado.

| Item | Terminal | ESP32 DevKit | Observação |
|---|---|---|---|
| DS18B20 | VDD | 3V3 | Confirmar pinagem do fabricante |
| DS18B20 | GND | GND | Terra comum |
| DS18B20 | DATA/DQ | GPIO4 (IO4/D4) | Não confundir com posição física 4 |
| Resistor 4,7 kΩ | ponta 1 | 3V3 | Pull-up |
| Resistor 4,7 kΩ | ponta 2 | GPIO4 | Paralelo ao DATA |
| Alimentação | USB | USB da placa | Cabo de dados, fonte adequada |
| LED | integrado | GPIO2 | Indica demanda; pode não existir |
| Relé futuro | sinal | GPIO26 reservado | Não conectar nesta versão |
| Relé 2 futuro | sinal | GPIO25 reservado | Não implementado |
| OLED futuro | SDA/SCL | GPIO21/22 reservados | Não implementado |
| Teclas futuras | entradas | GPIO32/33/27/14 reservados | Não implementado |

Fios vermelho/preto/amarelo são comuns para VDD/GND/DATA, mas não são padrão garantido. Identifique por ficha do sensor, não por cor. Não alimentar DATA com 5 V. Desenergizar antes de ligar. Se a placa não for ESP32 clássico, confirmar pinout e ambiente de compilação.

```text
3V3 --------+---------------- VDD
            |
          [4k7]
            |
GPIO4 ------+---------------- DATA
GND ------------------------- GND
```

## Preparação para teste de carga
Projeto elétrico separado: driver compatível com 3,3 V, polaridade e estado seguro durante boot/reset, fonte isolada e proteção independente, dimensionamento de contatos para corrente de partida e dispositivo de proteção adequado. Montagem e ensaio de rede elétrica por profissional habilitado. Até aprovação, usar somente LED de bancada.
