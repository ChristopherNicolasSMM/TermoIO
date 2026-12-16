#include <cstddef>
#include "ConfigPacket.h"
#include <cassert>
#include <cstdio>
using namespace termoio;
int main(){
    uint8_t p[16]={1,1,3,0,8,7,50,0,100,0,244,1,172,13,44,1};
    Config c;assert(decodeConfig(p,16,c));assert(c.offset==1&&c.target==18&&c.enabled&&c.resume);
    p[8]=12;p[9]=254;assert(decodeConfig(p,16,c));assert(c.offset==-5);
    p[8]=0;p[9]=127;assert(!decodeConfig(p,16,c));
    assert(!decodeConfig(p,15,c));p[0]=2;assert(!decodeConfig(p,16,c));
    std::puts("Config packet tests passed");
}
