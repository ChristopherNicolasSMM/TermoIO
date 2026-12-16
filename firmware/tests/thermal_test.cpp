#include "ThermalController.h"
#include <cassert>
#include <cstdio>
using namespace termoio;
int main(){
    Config c; assert(valid(c));
    c.mode=Mode::Cool;c.enabled=true;c.offset=1;
    Controller t(0);
    assert(t.step(c,19,true,299999).waiting);
    assert(t.step(c,19,true,300000).demand);
    assert(t.step(c,17.3f,true,300001).demand);
    assert(!t.step(c,17,true,300002).demand);
    assert(t.step(c,20,true,300003).waiting);
    assert(t.step(c,20,true,600002).demand);
    assert(!t.step(c,-127,true,600003).demand);
    assert(t.step(c,-127,true,600004).fault);
    assert(t.step(c,20,false,600005).fault);
    c.mode=Mode::Heat;c.offset=5;t.reset(0);
    assert(t.step(c,12,true,1).demand);
    assert(!t.step(c,13,true,2).demand);
    assert(t.step(c,20,true,3).corrected==25);
    c.offset=-11;assert(!valid(c));assert(t.step(c,20,true,4).fault);
    c.offset=0;c.mode=Mode::Cool;t.reset(0xfffffff0u);
    assert(t.step(c,20,true,0xfffffff0u+299999u).waiting);
    assert(t.step(c,20,true,0xfffffff0u+300000u).demand);
    c.mode=Mode::Monitor;assert(!t.step(c,20,true,0xfffffff0u+300001u).demand);
    std::puts("Thermal core assertions passed");
}
