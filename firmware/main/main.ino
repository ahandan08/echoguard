#include <Arduino.h>
#include "i2s_mic.h"
#include "WiFiManager.h"  // Deine Klasse/Manager für WLAN

// Pins für I2S Mikrofon
#define I2S_WS   22
#define I2S_SD   21
#define I2S_SCK  26

// Kalibrierungswert
const float OFFSET = 120.0;

// Mikrofon-Objekt
I2SMicrophone mic(I2S_WS, I2S_SD, I2S_SCK, OFFSET);

// WiFi-Objekt
WiFiHandler wifi;

void setup() {
    Serial.begin(115200);
    delay(300);

    // WLAN verbinden
    wifi.connect();  // wartet bis verbunden oder Timeout
    
    if (!wifi.isConnected()) {
        Serial.println("WiFi konnte nicht verbunden werden, trotzdem Mikrofon starten.");
    } else {
        Serial.println("WiFi verbunden, IP: " + WiFi.localIP().toString());
    }

    // Mikrofon initialisieren
    mic.begin();
    Serial.println("Mic initialized!\n");
}

void loop() {
    float dbfs = mic.readDBFS();
    float spl  = mic.readDBSPL();

    Serial.printf("dBFS: %.2f | dB SPL: %.2f\n", dbfs, spl);
    delay(1000);
}
