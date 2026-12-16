#pragma once
#include <stdint.h>
#include <cmath>

namespace termoio {
enum class Mode : uint8_t { Monitor=0, Cool=1, Heat=2 };
struct Config {
    Mode mode=Mode::Monitor;
    bool enabled=false;
    bool resume=false;
    float target=18.0f;
    float hysteresis=0.5f;
    float offset=0.0f;
    float low=-25.0f;
    float high=95.0f;
    uint32_t minOffMs=300000;
};
inline bool valid(const Config& c) {
    return static_cast<unsigned>(c.mode)<=2 &&
        std::isfinite(c.target) && std::isfinite(c.hysteresis) &&
        std::isfinite(c.offset) && std::isfinite(c.low) && std::isfinite(c.high) &&
        c.low>=-55 && c.high<=125 && c.low<c.high &&
        c.target>c.low && c.target<c.high &&
        c.hysteresis>=0.1f && c.hysteresis<=10 &&
        c.offset>=-10 && c.offset<=10 &&
        c.target-c.hysteresis>c.low && c.target+c.hysteresis<c.high &&
        c.minOffMs>=300000 && c.minOffMs<=3600000;
}
inline bool sensorValid(float raw) { return std::isfinite(raw) && raw>=-55 && raw<=125; }
struct Result {
    bool demand=false;
    bool fault=true;
    bool waiting=false;
    float corrected=0;
};
/** Núcleo determinístico: não conhece BLE, GPIO, NVS ou relógio real.
 * A subtração unsigned preserva intervalos durante rollover de millis().
 * Offset nunca transforma uma leitura bruta inválida em leitura válida.
 */
class Controller {
    bool on_=false;
    uint32_t offSince_;
public:
    explicit Controller(uint32_t now):offSince_(now){}
    void reset(uint32_t now) { on_=false; offSince_=now; }
    Result step(const Config& c, float raw, bool fresh, uint32_t now) {
        Result r;
        r.corrected=raw+c.offset;
        r.fault=!valid(c)||!fresh||!sensorValid(raw)||!sensorValid(r.corrected)||
            raw<=c.low||raw>=c.high||r.corrected<=c.low||r.corrected>=c.high;
        bool want=on_;
        if(r.fault||!c.enabled||c.mode==Mode::Monitor) want=false;
        else if(c.mode==Mode::Cool) {
            if(r.corrected>=c.target+c.hysteresis) want=true;
            else if(r.corrected<=c.target) want=false;
        } else {
            if(r.corrected<=c.target-c.hysteresis) want=true;
            else if(r.corrected>=c.target) want=false;
        }
        if(on_&&!want) offSince_=now;
        if(!on_&&want&&c.mode==Mode::Cool&&uint32_t(now-offSince_)<c.minOffMs) {
            want=false; r.waiting=true;
        }
        on_=want; r.demand=on_;
        return r;
    }
};
}
