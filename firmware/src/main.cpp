#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLE2902.h>
#include <OneWire.h>
#include <DallasTemperature.h>
#include <Preferences.h>
#include <esp_task_wdt.h>
#include <cstring>
#include <cstdlib>
#include "ThermalController.h"
#include "BenchOutput.h"
#include "ConfigPacket.h"
#include <BLESecurity.h>
#include <esp_gap_ble_api.h>
#include <esp_system.h>
#include <freertos/queue.h>

using namespace termoio;
constexpr int SENSOR_PIN=4;
// LED e saída GPIO26 ativa alta, somente bancada de baixa tensão.
// Não habilitar carga antes de homologar hardware, watchdog e proteção independente.
constexpr int BENCH_LED=2;
constexpr char SERVICE[]="dca10001-4e70-4a22-9000-7465726d6f69";
constexpr char TELEMETRY[]="dca10002-4e70-4a22-9000-7465726d6f69";
constexpr char CONFIG_UUID[]="dca10003-4e70-4a22-9000-7465726d6f69";
constexpr char WRITE_UUID[]="dca10005-4e70-4a22-9000-7465726d6f69";
constexpr char RESULT_UUID[]="dca10004-4e70-4a22-9000-7465726d6f69";
OneWire bus(SENSOR_PIN);
DallasTemperature sensor(&bus);
Preferences nvs;
Config config;
Controller control(0);
BLECharacteristic* telemetry=nullptr;
BLECharacteristic* configChar=nullptr;
BLECharacteristic* resultChar=nullptr;
QueueHandle_t configQueue=nullptr;
struct ConfigRequest { uint8_t bytes[20]; };
bool remoteReady=false;
uint32_t passkey=0;
void publishConfig();
uint32_t lastRequest=0,lastSample=0;
uint16_t sequence=0;
bool converting=false, sampled=false, storageReady=false;
float raw=NAN;
char line[160]; size_t used=0; bool overflow=false;

// Persistir campos explicitamente em um único blob versionado, sem padding de struct.
struct Stored { uint32_t version; float target,hy,offset,low,high; uint32_t delay; uint8_t mode,enabled,resume,reserved; };
static_assert(sizeof(Stored)==32,"Formato NVS inesperado");
Stored pack(const Config& c) {
    return {1,c.target,c.hysteresis,c.offset,c.low,c.high,c.minOffMs,
        static_cast<uint8_t>(c.mode),uint8_t(c.enabled),uint8_t(c.resume),0};
}
bool loadConfig() {
    if(!storageReady||nvs.getBytesLength("config")!=sizeof(Stored)) return false;
    Stored s{};
    if(nvs.getBytes("config",&s,sizeof(s))!=sizeof(s)||s.version!=1||s.enabled>1||s.resume>1||s.reserved!=0) return false;
    Config c; c.target=s.target;c.hysteresis=s.hy;c.offset=s.offset;c.low=s.low;c.high=s.high;
    c.minOffMs=s.delay;c.mode=static_cast<Mode>(s.mode);c.enabled=s.enabled;c.resume=s.resume;
    if(!valid(c)) return false;
    config=c;
    // Reinicialização sem retomada autorizada exige novo comando local.
    if(!config.resume) config.enabled=false;
    return true;
}
bool applyConfig(const Config& next) {
    if(!valid(next)||!storageReady) { Serial.println("ERR invalid configuration/storage");return false; }
    digitalWrite(BENCH_LED,LOW);bench::write(false);
    control.reset(millis());
    Stored s=pack(next), old{};
    if(nvs.getBytesLength("config")!=sizeof(old)||nvs.getBytes("config",&old,sizeof(old))!=sizeof(old)||memcmp(&s,&old,sizeof(s))!=0) {
        if(nvs.putBytes("config",&s,sizeof(s))!=sizeof(s)) {
            config.enabled=false; Serial.println("ERR NVS write; control disabled");return false;
        }
    }
    config=next; Serial.println("OK saved");publishConfig();return true;
}
// USB física é o canal de provisionamento e recuperação de bancada.
void command(char* input) {
    if(strcmp(input,"PAIR")==0) {
        // PIN gerado por dispositivo, nunca versionado ou anunciado pelo BLE.
        // A serial física funciona como display de pareamento.
        if(remoteReady) Serial.printf("BLE PIN: %06lu\n",(unsigned long)passkey);
        else Serial.println("ERR remote configuration unavailable");
        return;
    }
    if(strcmp(input,"SHOW")==0) {
        Serial.printf("mode=%u enabled=%d resume=%d target=%.2f hy=%.2f offset=%.2f low=%.2f high=%.2f delay=%lu\n",
          unsigned(config.mode),config.enabled,config.resume,config.target,config.hysteresis,config.offset,config.low,config.high,(unsigned long)config.minOffMs);
        return;
    }
    if(strcmp(input,"STOP")==0) {
        Config next=config;next.enabled=false;
        // STOP imediato mesmo se a persistência falhar.
        config.enabled=false;digitalWrite(BENCH_LED,LOW);bench::write(false);control.reset(millis());applyConfig(next);return;
    }
    Config next=config;
    int mode=0,en=0,resume=0,n=0; unsigned long delaySec=0;
    if(sscanf(input,"CONFIG %d %d %d %f %f %f %f %f %lu %n",&mode,&en,&resume,
        &next.target,&next.hysteresis,&next.offset,&next.low,&next.high,&delaySec,&n)==9 &&
        input[n]=='\0'&&mode>=0&&mode<=2&&en>=0&&en<=1&&resume>=0&&resume<=1&&delaySec>=300&&delaySec<=3600) {
        next.mode=static_cast<Mode>(mode);next.enabled=en;next.resume=resume;next.minOffMs=uint32_t(delaySec*1000);
        applyConfig(next);return;
    }
    float offset=0;n=0;
    if(sscanf(input,"CAL %f %n",&offset,&n)==1&&n>0&&input[n]=='\0') {
        next.offset=offset;applyConfig(next);return;
    }
    Serial.println("ERR command; use SHOW, STOP, CAL <offset>, CONFIG");
}
void serialPoll() {
    // Limitar trabalho por iteração para não monopolizar o controle.
    for(int i=0;i<64&&Serial.available();++i) {
        char c=char(Serial.read());
        if(c=='\r') continue;
        if(c=='\n') { if(!overflow){line[used]='\0';command(line);} used=0;overflow=false; }
        else if(used<sizeof(line)-1&&!overflow) line[used++]=c;
        else overflow=true;
    }
}
// A pilha GATT exige link autenticado (MITM) nas características de configuração.
// Callback apenas enfileira; NVS e controle permanecem na tarefa principal.
class ConfigCallbacks:public BLECharacteristicCallbacks {
    void onWrite(BLECharacteristic* c) override {
        auto value=c->getValue();
        ConfigRequest r{};
        if(value.size()!=sizeof(r.bytes)||!configQueue)return;
        memcpy(r.bytes,value.data(),sizeof(r.bytes));
        xQueueSend(configQueue,&r,0);
    }
};
void put16(uint8_t* p,int16_t v);
void publishConfig(){
    if(!configChar)return;
    uint8_t p[16]={1,uint8_t(config.mode),uint8_t((config.enabled?1:0)|(config.resume?2:0)),0};
    put16(p+4,int16_t(lroundf(config.target*100)));put16(p+6,int16_t(lroundf(config.hysteresis*100)));
    put16(p+8,int16_t(lroundf(config.offset*100)));put16(p+10,int16_t(lroundf(config.low*100)));
    put16(p+12,int16_t(lroundf(config.high*100)));put16(p+14,int16_t(config.minOffMs/1000));
    configChar->setValue(p,sizeof(p));
}
void processRemote(){
    ConfigRequest r{};
    if(!configQueue||xQueueReceive(configQueue,&r,0)!=pdTRUE)return;
    Config next;
    const bool ok=decodeConfig(r.bytes,16,next)&&applyConfig(next);
    // ACK correlacionado ao identificador aleatório da transação; somente após NVS.
    uint8_t ack[5]={uint8_t(ok?1:0)};memcpy(ack+1,r.bytes+16,4);
    resultChar->setValue(ack,sizeof(ack));
    resultChar->notify();
}
class ServerCallbacks:public BLEServerCallbacks {
    void onDisconnect(BLEServer*) override {BLEDevice::startAdvertising();}
};
void setup() {
    bench::begin();digitalWrite(BENCH_LED,LOW);pinMode(BENCH_LED,OUTPUT);
    Serial.begin(115200);
    storageReady=nvs.begin("termoio",false);
    if(!loadConfig()) {config=Config{};Serial.println("Safe defaults: monitor disabled");}
    control.reset(millis());
    sensor.begin();sensor.setWaitForConversion(false);sensor.setResolution(12);
    // Watchdog da tarefa de loop, incluindo bloqueios na comunicação.
    esp_task_wdt_init(8,true);esp_task_wdt_add(nullptr);
    BLEDevice::init("TermoIO-Monitor");
    // Provisionamento inicial por serial. Falha em NVS mantém configuração remota desabilitada.
    if(storageReady){
        passkey=nvs.getUInt("blepin",0);
        if(passkey<100000||passkey>999999){
            passkey=100000+esp_random()%900000;
            if(nvs.putUInt("blepin",passkey)!=sizeof(uint32_t))passkey=0;
        }
        if(passkey>=100000){
            auto* security=new BLESecurity();
            security->setAuthenticationMode(ESP_LE_AUTH_REQ_SC_MITM_BOND);
            security->setCapability(ESP_IO_CAP_OUT);
            security->setStaticPIN(passkey);
            configQueue=xQueueCreate(1,sizeof(ConfigRequest));
            remoteReady=configQueue!=nullptr;
        }
    }
    auto* server=BLEDevice::createServer();server->setCallbacks(new ServerCallbacks());
    auto* svc=server->createService(SERVICE);
    telemetry=svc->createCharacteristic(TELEMETRY,BLECharacteristic::PROPERTY_READ|BLECharacteristic::PROPERTY_NOTIFY);
    telemetry->addDescriptor(new BLE2902());
    uint8_t initial[12]={2,0};telemetry->setValue(initial,sizeof(initial));
    if(remoteReady){
        configChar=svc->createCharacteristic(CONFIG_UUID,BLECharacteristic::PROPERTY_READ);
        configChar->setAccessPermissions(ESP_GATT_PERM_READ_ENC_MITM);
        auto* writeChar=svc->createCharacteristic(WRITE_UUID,BLECharacteristic::PROPERTY_WRITE);
        writeChar->setAccessPermissions(ESP_GATT_PERM_WRITE_ENC_MITM);
        writeChar->setCallbacks(new ConfigCallbacks());
        resultChar=svc->createCharacteristic(RESULT_UUID,BLECharacteristic::PROPERTY_READ|BLECharacteristic::PROPERTY_NOTIFY);
        resultChar->setAccessPermissions(ESP_GATT_PERM_READ_ENC_MITM);
        auto* d=new BLE2902();
        d->setAccessPermissions(ESP_GATT_PERM_READ_ENC_MITM|ESP_GATT_PERM_WRITE_ENC_MITM);
        resultChar->addDescriptor(d);
        uint8_t initialAck[5]={0};resultChar->setValue(initialAck,sizeof(initialAck));publishConfig();
    }
    svc->start();auto* adv=BLEDevice::getAdvertising();adv->addServiceUUID(SERVICE);adv->setScanResponse(true);BLEDevice::startAdvertising();
}
void put16(uint8_t* p,int16_t v) {auto u=uint16_t(v);p[0]=uint8_t(u);p[1]=uint8_t(u>>8);}
void loop() {
    esp_task_wdt_reset();
    serialPoll();
    processRemote();
    uint32_t now=millis();bool publish=false;
    if(!converting&&(!sampled||now-lastRequest>=1000)) {sensor.requestTemperatures();lastRequest=now;converting=true;}
    if(converting&&now-lastRequest>=750) {
        raw=sensor.getTempCByIndex(0);lastSample=now;sampled=true;converting=false;publish=true;
    }
    const bool fresh=sampled&&now-lastSample<=2500;
    const auto r=control.step(config,raw,fresh,now);
    digitalWrite(BENCH_LED,r.demand?HIGH:LOW);
    bench::write(r.demand&&!r.fault);
    if(publish) {
        // v2: temperatura bruta/corrigida, offset e setpoint; estado é DEMANDA virtual.
        const bool ok=fresh&&sensorValid(raw)&&sensorValid(r.corrected);
        uint8_t p[12]={2,uint8_t((ok?1:0)|(r.demand?2:0)|(r.fault?4:0)|(r.waiting?8:0))};
        put16(p+2,int16_t(++sequence));put16(p+4,ok?int16_t(lroundf(raw*100)):0);
        put16(p+6,ok?int16_t(lroundf(r.corrected*100)):0);
        put16(p+8,int16_t(lroundf(config.offset*100)));put16(p+10,int16_t(lroundf(config.target*100)));
        telemetry->setValue(p,sizeof(p));telemetry->notify();
        Serial.printf("raw=%.2f corrected=%.2f demand=%d fault=%d waiting=%d\n",raw,r.corrected,r.demand,r.fault,r.waiting);
    }
    delay(10);
}
