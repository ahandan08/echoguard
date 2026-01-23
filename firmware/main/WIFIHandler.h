#pragma once
#include <WiFi.h>
#include <Arduino.h>

// Sensible Daten werden aus config/include geladen
#include "config.h"

class WiFiHandler {
public:
    WiFiHandler() = default;

    /**
     * Startet den Verbindungsprozess. 
     * @param block Wenn true, wartet die Funktion bis zu 10 Sek (für setup).
     * Wenn false, startet sie nur den Prozess (für loop).
     */
    void connect(bool block = true) {
        // Bereinigt den Stack und verhindert "wifi:sta is connecting" Fehler
        WiFi.disconnect(true); 
        WiFi.persistent(false); 
        WiFi.mode(WIFI_STA);
        
        WiFi.setSleep(false);

        Serial.printf("WiFi: Connecting to %s...\n", WIFI_SSID);
        WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

        if (block) {
            unsigned long start = millis();
            // Blockierendes Warten nur während des Setups sinnvoll
            while (WiFi.status() != WL_CONNECTED && millis() - start < 10000) {
                delay(500);
                Serial.print(".");
            }
            
            if (isConnected()) {
                Serial.printf("\n[OK] WiFi connected. IP: %s\n", WiFi.localIP().toString().c_str());
            } else {
                Serial.println("\n[ERROR] WiFi Timeout!");
            }
        }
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