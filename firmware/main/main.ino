#include <Arduino.h>
#include "i2s_mic.h"
#include "WiFiHandler.h"
#include "MQTTHandler.h"
#include "config.h"

// I2S Pins (angepasst an deine Hardware)
#define I2S_WS 15
#define I2S_SD 32
#define I2S_SCK 14

// Kalibrierung & Timing
const float OFFSET = 120.0;
const unsigned long MEASURE_INTERVAL = 500;    // 2 Messungen pro Sekunde
const unsigned long RECONNECT_INTERVAL = 10000; // 10 Sek. Pause zwischen Reconnect-Versuchen

// Objekte initialisieren
I2SMicrophone mic(I2S_WS, I2S_SD, I2S_SCK, OFFSET);
WiFiHandler wifi;
WiFiClient wifiClient;
MQTTHandler mqtt(wifiClient);

// MQTT Konfiguration
const char* MQTT_CLIENT_ID = "esp32-echo-guard";

// Globale Variablen für das Timing
unsigned long lastMeasureTime = 0;
unsigned long lastReconnectAttempt = 0;

void setup() {
  Serial.begin(115200);
  
  Serial.println("\n========================================");
  Serial.println("   ECHOGUARD STEREO - OPTIMIZED v2");
  Serial.println("========================================");

  setCpuFrequencyMhz(240);

  // Mikrofon Hardware initialisieren
  mic.begin();

  // WiFi Verbindung starten (Blockierend im Setup, damit wir nicht ohne Netz starten)
  wifi.connect(true);

  // MQTT Server konfigurieren
  wifiClient.setNoDelay(true); // Schickt Pakete sofort raus
  mqtt.setServer(MQTT_SERVER, MQTT_PORT);

  Serial.println("[OK] System bereit.");
}

void loop() {
  unsigned long now = millis();

  // 1. WiFi & MQTT Status Check (Non-blocking)
  if (!wifi.isConnected()) {
    if (now - lastReconnectAttempt > RECONNECT_INTERVAL) {
      lastReconnectAttempt = now;
      Serial.println("[!] WiFi lost! Reconnecting...");
      wifi.connect(false); // Nur Prozess anstoßen, nicht blockieren
    }
    return; // Loop abbrechen, solange keine Verbindung besteht
  }

  if (!mqtt.connected()) {
    if (now - lastReconnectAttempt > RECONNECT_INTERVAL) {
      lastReconnectAttempt = now;
      Serial.print("[!] MQTT attempting connection... ");
      if (mqtt.connect(MQTT_CLIENT_ID, MQTT_USERNAME, MQTT_PASSWORD)) {
        Serial.println("connected.");
      } else {
        Serial.printf("failed, rc=%d\n", mqtt.state());
      }
    }
    return;
  }

  // 2. Messintervall (Alle 500ms)
  if (now - lastMeasureTime >= MEASURE_INTERVAL) {
    lastMeasureTime = now;

    // Stereo-Daten vom I2S Bus lesen (Optimierte Single-Pass Berechnung)
    StereoData data = mic.readStereo();

    // Lokale Diagnose (Nutzt printf für bessere Performance)
    Serial.printf("L: %.1f dB | R: %.1f dB | AVG: %.1f dB | DIFF: %.1f dB\n", 
                  data.left, data.right, data.avg, abs(data.left - data.right));

    // Hardware-Check
    if (data.left < 10.0 || data.right < 10.0) {
      Serial.println("[!] HW-WARNUNG: Ein Kanal liefert keine validen Daten!");
    }

    // 3. Daten senden (Nutzt optimiertes publishValue mit snprintf)
    if (mqtt.publishValue(MQTT_TOPIC, data.avg)) {
      Serial.println("[OK] JSON published.");
    } else {
      Serial.println("[ERR] Publish failed.");
    }
  }

  // MQTT Hintergrund-Prozesse (Keep-alive etc.)
  mqtt.loop();
}