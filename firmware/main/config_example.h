// config.example.h (safe)
#pragma once

#include <Arduino.h>

// WiFi Zugangsdaten der Schule
const char* WIFI_SSID     = "SSID";
const char* WIFI_PASSWORD = "passwort";

// MQTT Konfiguration des Servers
const char* MQTT_SERVER   = "192.168.x.x";
const uint16_t MQTT_PORT  = 1883;
const char* MQTT_USERNAME = "your_user";
const char* MQTT_PASSWORD = "your_password";

// Topics
const char* MQTT_TOPIC    = "topic";
