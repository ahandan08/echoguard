#pragma once
#include <PubSubClient.h>
#include <WiFiClient.h>

class MQTTHandler {
public:
    // Konstruktor initialisiert den PubSubClient mit dem WiFiClient
    MQTTHandler(WiFiClient& client) : mqttClient(client) {}

    void setServer(const char* server, int port) {
        mqttClient.setServer(server, port);
    }

    /**
     * Versucht die Verbindung zum Broker aufzubauen.
     * Nutzt snprintf für die Log-Ausgabe, falls nötig.
     */
    bool connect(const char* clientID, const char* user, const char* pass) {
        if (mqttClient.connect(clientID, user, pass)) {
            return true;
        }
        return false;
    }

    bool connected() {
        return mqttClient.connected();
    }

    int state() {
        return mqttClient.state();
    }

    /**
     * Optimiertes Publishing: Akzeptiert direkt float-Werte,
     * um die JSON-Konvertierung intern und speichereffizient zu erledigen.
     */
    bool publishValue(const char* topic, float value) {
        char payload[32];
        // Erzeugt {"value": 12.34} direkt im Buffer
        snprintf(payload, sizeof(payload), "{\"value\": %.2f}", value);
        return mqttClient.publish(topic, payload);
    }

    // Standard-Publish bleibt für Flexibilität erhalten
    void publish(const char* topic, const char* payload) {
        mqttClient.publish(topic, payload);
    }

    void loop() {
        mqttClient.loop();
    }

private:
    PubSubClient mqttClient;
};