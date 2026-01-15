#include <Arduino.h>
#include "i2s_mic.h"
#include "WiFiHandler.h"
#include "MQTTHandler.h"
#include "config.h"

// Pins für I2S Mikrofon
#define I2S_WS   22
#define I2S_SD   21
#define I2S_SCK  26

const float OFFSET = 120.0;

// Objekte
I2SMicrophone mic(I2S_WS, I2S_SD, I2S_SCK, OFFSET);
WiFiHandler wifi;
WiFiClient wifiClient;
MQTTHandler mqtt(wifiClient);

const char* MQTT_TOPIC = "sensor/mic/db";
const char* MQTT_CLIENT_ID = "esp32-mic";

void setup() {
    Serial.begin(115200);
    delay(300);

    wifi.connect();
    if (wifi.isConnected()) Serial.println("WiFi verbunden, IP: " + WiFi.localIP().toString());
    else Serial.println("WiFi nicht verbunden");

    mqtt.setServer(MQTT_SERVER, MQTT_PORT);

    mic.begin();
    Serial.println("Mic initialized!");
}

void loop() {
    // MQTT verbinden, falls nicht verbunden
    if (!mqtt.connected()) {
        Serial.print("Verbinde mit MQTT ... ");
        if (mqtt.connect(MQTT_CLIENT_ID, MQTT_USERNAME, MQTT_PASSWORD)) {
            Serial.println("OK");
        } else {
            Serial.print("Fehler ");
            Serial.println(mqtt.state());
            delay(2000);
            return;
        }
    }

    // dB SPL lesen
    float spl = mic.readDBSPL();
    Serial.print("dB SPL: ");
    Serial.println(spl);

    // senden
    char payload[16];
    dtostrf(spl, 6, 2, payload);
    mqtt.publish(MQTT_TOPIC, payload);

    mqtt.loop();
    delay(500); // 1 Sekunde warten
}
