#include <Arduino.h>
#include "i2s_mic.h"
#include "WiFiHandler.h"
#include "MQTTHandler.h"
#include "config.h"

// I2S Pins
#define I2S_WS 15
#define I2S_SD 32
#define I2S_SCK 14

// Kalibrierung
const float OFFSET = 120.0;

// Objekte initialisieren
I2SMicrophone mic(I2S_WS, I2S_SD, I2S_SCK, OFFSET);
WiFiHandler wifi;
WiFiClient wifiClient;
MQTTHandler mqtt(wifiClient);

// MQTT Konfiguration
const char* MQTT_CLIENT_ID = "esp32-echo-guard";

void setup() {
  Serial.begin(115200);
  delay(500);

  Serial.println("\n========================================");
  Serial.println("  ECHOGUARD STEREO JSON PUBLISHER");
  Serial.println("========================================");

  // WiFi Verbindung starten
  wifi.connect();

  // MQTT Server konfigurieren (Daten kommen aus config.h, Beispiel wurde config_example genommen)
  mqtt.setServer(MQTT_SERVER, MQTT_PORT);

  // Mikrofon Hardware initialisieren
  mic.begin();

  Serial.println("[OK] System bereit.");
}

void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("WiFi lost! Reconnecting...");
    wifi.connect();

    // Warte hier kurz, damit der Hintergrund-Prozess Zeit hat
    // und die Loop nicht sofort wieder von vorne ballert
    for (int i = 0; i < 10; i++) {
      Serial.print(".");
      delay(500);
    }
    return;
  }

  // 2. MQTT Connection Management mit Bremse
  if (!mqtt.connected()) {
    Serial.print("Attempting MQTT connection... ");
    if (mqtt.connect(MQTT_CLIENT_ID, MQTT_USERNAME, MQTT_PASSWORD)) {
      Serial.println("connected");
    } else {
      Serial.print("failed, rc=");
      Serial.println(mqtt.state());
      delay(5000);  // WICHTIG: 5 Sekunden warten vor dem nächsten Versuch!
      return;
    }
  }

  // Stereo-Daten vom I2S Bus lesen
  StereoData data = mic.readStereo();

  // Lokale Diagnose im Serial Monitor für debugging
  Serial.print("L: ");
  Serial.print(data.left, 1);
  Serial.print(" dB | R: ");
  Serial.print(data.right, 1);
  Serial.print(" dB | AVG: ");
  Serial.print(data.avg, 1);
  Serial.print(" dB | DIFF: ");
  Serial.print(abs(data.left - data.right), 1);
  Serial.println(" dB");

  // Hardware-Check (Falls ein Kanal "tot" ist)
  if (data.left < 10.0 || data.right < 10.0) {
    Serial.println("[!] HW-WARNUNG: Ein Kanal liefert extrem niedrige Werte (Check L/R Pin!)");
  }

  // JSON Payload erstellen (ESP32 als Publisher)
  // Format: {"value": 65.42}
  String jsonPayload = "{\"value\": " + String(data.avg, 2) + "}";

  // Daten an Broker senden
  mqtt.publish(MQTT_TOPIC, jsonPayload.c_str());
  // Erfolg im Monitor anzeigen, falls man weiter debuggen muss
  Serial.println("JSON published: " + jsonPayload);

  // MQTT Loop und Timing
  mqtt.loop();

  // 500ms Delay für eine flüssige Datenrate (2 Messungen pro Sekunde)
  delay(500);
}