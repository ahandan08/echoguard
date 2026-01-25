#include <Arduino.h>                    
#include "i2s_mic.h"
#include "WiFiHandler.h"
#include "MQTTHandler.h"
#include "config.h"
#include "RecordingTask.h"

// Hardware-Pins
#define I2S_WS 15
#define I2S_SD 32
#define I2S_SCK 14

// Konstanten
const float OFFSET = 120.0;
const char* MQTT_CLIENT_ID = "esp32-echo-guard";

// Objekte & Kommunikation
I2SMicrophone mic(I2S_WS, I2S_SD, I2S_SCK, OFFSET);
WiFiHandler wifi;
WiFiClient wifiClient;
MQTTHandler mqtt(wifiClient);

// Handle für die Datenübergabe zwischen den Kernen
QueueHandle_t audioQueue;

// Prototyp für Reconnect-Logik
void handleConnections();

void setup() {
    Serial.begin(115200);
    delay(1000); 
    Serial.println("\n[SYSTEM] Booting ESP32 EchoGuard...");

    // Maximale Performance für Audio-Verarbeitung
    setCpuFrequencyMhz(240); 
    Serial.printf("[SYSTEM] CPU Clock: %d MHz\n", getCpuFrequencyMhz());

    // 1. Queue Setup (Größe 1, da wir nur den aktuellsten Wert brauchen)
    audioQueue = xQueueCreate(1, sizeof(AudioResult));
    if (audioQueue == NULL) {
        Serial.println("[FATAL] Queue creation failed!");
        while(1); 
    }

    // 2. Hardware Initialisierung
    mic.begin();
    Serial.println("[SYSTEM] I2S Microphone initialized.");

    // 3. WiFi Setup
    wifi.connect(true); 
    if (wifi.isConnected()) {
        wifiClient.setNoDelay(true); 
        mqtt.setServer(MQTT_SERVER, MQTT_PORT);
    }

    // 4. Task Start auf CORE 1
    // Core 1 kümmert sich exklusiv um die Zeit-kritische Messung
    xTaskCreatePinnedToCore(
        voiceMeasurementTask,
        "MeasureTask",
        8192,
        &mic,
        2,      // Höhere Priorität als der Loop
        NULL,
        1       // Kern 1
    );

    Serial.println("========================================");
    Serial.printf(" RUNNING: Loop on Core %d | Task on Core 1\n", xPortGetCoreID());
    Serial.println("========================================\n");
}

void loop() {
    // MQTT Background-Prozesse (Keep-Alive etc.)
    mqtt.loop();

    // --- VERBINDUNGSMANAGEMENT & MONITORING ---
    handleConnections();

    // Wenn nicht verbunden, Loop hier abbrechen und Queue leeren
    if (!wifi.isConnected() || !mqtt.connected()) {
        AudioResult trash;
        xQueueReceive(audioQueue, &trash, 0);
        return; 
    }

    // --- DATEN-BRÜCKE (Core 1 -> Core 0) ---
    AudioResult latestData;
    
    // Wir schauen, ob Core 1 neue Daten in die Queue gelegt hat (max. 10ms warten)
    if (xQueueReceive(audioQueue, &latestData, pdMS_TO_TICKS(10))) {
        
        // Daten per MQTT senden
        if (mqtt.publishValue(MQTT_TOPIC, latestData.avg)) {
            
            // Debug-Ausgabe alle 2 Sekunden, um den Datenfluss zu sehen
            static unsigned long lastDataLog = 0;
            if (millis() - lastDataLog > 2000) {
                Serial.printf("[DATA] Core 1 -> Core 0 Sync OK | Avg: %.1f dB | L: %.1f R: %.1f\n", 
                              latestData.avg, latestData.left, latestData.right);
                lastDataLog = millis();
            }
        } else {
            Serial.println("[WARN] MQTT Publish failed!");
        }
    }

    // Dem IDLE-Task Zeit geben (wichtig für Core-Stabilität)
    yield();
}

/**
 * Kümmert sich um WiFi/MQTT Status und Reconnects
 */
void handleConnections() {
    static unsigned long lastStatusCheck = 0;
    unsigned long now = millis();

    // Alle 5 Sekunden den Systemstatus prüfen
    if (now - lastStatusCheck > 5000) {
        lastStatusCheck = now;

        if (!wifi.isConnected()) {
            Serial.println("[CONN] WiFi lost! Reconnecting...");
            wifi.connect(false); // Nicht-blockierend versuchen
        } 
        else if (!mqtt.connected()) {
            Serial.printf("[CONN] MQTT lost (State: %d). Retrying...\n", mqtt.state());
            if (mqtt.connect(MQTT_CLIENT_ID, MQTT_USERNAME, MQTT_PASSWORD)) {
                Serial.println("[CONN] MQTT Reconnected.");
            }
        }

        // System-Gesundheits-Check
        Serial.printf("[MONITOR] Free Heap: %u bytes | Core: %d\n", ESP.getFreeHeap(), xPortGetCoreID());
    }
}