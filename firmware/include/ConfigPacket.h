#pragma once
#include <stddef.h>
#include "ThermalController.h"
namespace termoio {
// Payload fixo de 16 bytes. Inteiros em centésimos, sem parsing textual no BLE.
inline uint16_t u16(const uint8_t* p){return uint16_t(p[0])|(uint16_t(p[1])<<8);}
inline float centi(const uint8_t* p){return static_cast<int16_t>(u16(p))/100.0f;}
inline bool decodeConfig(const uint8_t* p, size_t len, Config& out){
    if(len!=16||p[0]!=1||p[1]>2||p[2]>3||p[3]!=0)return false;
    Config c;
    c.mode=static_cast<Mode>(p[1]);c.enabled=p[2]&1;c.resume=p[2]&2;
    c.target=centi(p+4);c.hysteresis=centi(p+6);c.offset=centi(p+8);
    c.low=centi(p+10);c.high=centi(p+12);c.minOffMs=uint32_t(u16(p+14))*1000u;
    if(!valid(c))return false;
    out=c;return true;
}
}
