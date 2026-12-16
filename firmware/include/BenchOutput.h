#pragma once
#include <Arduino.h>
// Saída ativa alta, exclusivamente ensaio de baixa tensão. Pull-down externo obrigatório.
// Não liga bobina diretamente ao GPIO; não autoriza rede elétrica.
namespace bench {
constexpr int PIN=26;
inline void begin(){digitalWrite(PIN,LOW);pinMode(PIN,OUTPUT);digitalWrite(PIN,LOW);}
inline void write(bool demand){digitalWrite(PIN,demand?HIGH:LOW);}
}
