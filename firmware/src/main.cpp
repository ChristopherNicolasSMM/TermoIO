#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLE2902.h>
#include <OneWire.h>
#include <DallasTemperature.h>

// v0.4: monitoramento somente. Não conectar cargas ao GPIO26.
// O relé não é configurado nem acionado nesta versão experimental.
constexpr int SENSOR_PIN = 4;
constexpr char SERVICE[] = "dca10001-4e70-4a22-9000-7465726d6f69";
constexpr char TELEMETRY[] = "dca10002-4e70-4a22-9000-7465726d6f69";
OneWire bus(SENSOR_PIN);
DallasTemperature sensor(&bus);
BLECharacteristic* telemetry = nullptr;
uint32_t lastRequest = 0;
uint16_t sequence = 0;
bool converting = false;

class ServerCallbacks : public BLEServerCallbacks {
    void onDisconnect(BLEServer*) override {
        // Retomar descoberta após o cliente sair; não depender de Wi-Fi.
        BLEDevice::startAdvertising();
    }
};

void setup() {
    Serial.begin(115200);
    sensor.begin();
    sensor.setWaitForConversion(false);
    sensor.setResolution(12);
    BLEDevice::init("TermoIO-Monitor");
    auto* server = BLEDevice::createServer();
    server->setCallbacks(new ServerCallbacks());
    auto* service = server->createService(SERVICE);
    telemetry = service->createCharacteristic(TELEMETRY,
        BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
    telemetry->addDescriptor(new BLE2902());
    // Pacote inicial inválido até a primeira conversão concluída.
    uint8_t initial[6] = {1,0,0,0,0,0};
    telemetry->setValue(initial,sizeof(initial));
    service->start();
    auto* advertising = BLEDevice::getAdvertising();
    advertising->addServiceUUID(SERVICE);
    advertising->setScanResponse(true);
    BLEDevice::startAdvertising();
}

void loop() {
    const uint32_t now = millis();
    if (!converting && (sequence == 0 || now - lastRequest >= 1000)) {
        sensor.requestTemperatures();
        lastRequest = now;
        converting = true;
    }
    if (converting && now - lastRequest >= 750) {
        const float c = sensor.getTempCByIndex(0);
        const bool valid = isfinite(c) && c >= -55.0f && c <= 125.0f && c != DEVICE_DISCONNECTED_C;
        const int16_t centi = valid ? static_cast<int16_t>(lroundf(c * 100.0f)) : 0;
        const uint16_t bits = static_cast<uint16_t>(centi);
        ++sequence;
        // 6 bytes, little endian, cabe no MTU BLE padrão sem fragmentação.
        uint8_t packet[6] = {1, static_cast<uint8_t>(valid ? 1 : 0),
            static_cast<uint8_t>(sequence), static_cast<uint8_t>(sequence >> 8),
            static_cast<uint8_t>(bits), static_cast<uint8_t>(bits >> 8)};
        telemetry->setValue(packet,sizeof(packet));
        telemetry->notify();
        Serial.printf("seq=%u valid=%d temp=%.2f\n", sequence, valid, c);
        converting = false;
    }
    delay(10);
}
