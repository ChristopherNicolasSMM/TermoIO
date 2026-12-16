# Manual de montagem e ligação — bancada ESP32 clássico

**Sem rede elétrica 127/220 V. Não conectar compressor, resistência nem relé de potência.** A candidata 0.7.3 aciona GPIO26 somente para ensaio de baixa tensão. A rede de comunicação é Bluetooth; Wi-Fi do ESP32 permanece desligado.

| Item | Terminal | ESP32 DevKit | Observação |
|---|---|---|---|
| DS18B20 | VDD | 3V3 | Confirmar pinagem do fabricante |
| DS18B20 | GND | GND | Terra comum |
| DS18B20 | DATA/DQ | GPIO4 (IO4/D4) | Não confundir com posição física 4 |
| Resistor 4,7 kΩ | ponta 1 | 3V3 | Pull-up |
| Resistor 4,7 kΩ | ponta 2 | GPIO4 | Paralelo ao DATA |
| Alimentação | USB | USB da placa | Cabo de dados, fonte adequada |
| LED | integrado | GPIO2 | Indica demanda; pode não existir |
| Saída de bancada | sinal | GPIO26 | Ativo alto, pull-down externo 10 kΩ; interface compatível 3,3 V |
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

## Ensaio da saída GPIO26
Primeiro use LED com resistor 330 Ω em série entre GPIO26 e GND, com pull-down 10 kΩ de GPIO26 a GND. Para testar módulo de relé de baixa tensão, confirmar entrada ativa alta e compatibilidade 3,3 V, alimentação conforme ficha e estado desenergizado no reset; não ligar bobina diretamente ao GPIO. Não conectar contatos de potência. Medir estado no boot, reset, falha de sensor e STOP. Proteção independente exigida para qualquer carga real.
