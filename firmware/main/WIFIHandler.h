#pragma once
#include <WiFi.h>
#include <Arduino.h>

// Sensible Daten werden aus config/include geladen
#include "config.h"

class WiFiHandler {
public:
    WiFiHandler() = default;

    // Verbindet mit WLAN, blockiert bis verbunden oder Timeout
    void connect(unsigned long timeoutMs = 10000) {
        WiFi.disconnect(true); // Löscht alte Config & beendet laufende Versuche
        delay(100);
        Serial.print("Connecting to WiFi: ");
        Serial.println(WIFI_SSID);

        WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

        unsigned long start = millis();
        while (WiFi.status() != WL_CONNECTED) {
            delay(500);
            Serial.print(".");
            if (millis() - start > timeoutMs) {
                Serial.println("\nWiFi connection timed out!");
                return;
            }
        }

        Serial.println("\nWiFi connected!");
        Serial.print("IP address: ");
        Serial.println(WiFi.localIP());
    }

    // Status abfragen
    bool isConnected() {
        return WiFi.status() == WL_CONNECTED;
    }

    // Trennen
    void disconnect() {
        WiFi.disconnect();
        Serial.println("WiFi disconnected");
    }
};