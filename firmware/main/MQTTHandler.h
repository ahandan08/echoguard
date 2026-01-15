#pragma once
#include <PubSubClient.h>
#include <WiFiClient.h>

class MQTTHandler {
public:
    MQTTHandler(WiFiClient& client) : mqttClient(client) {}

    void setServer(const char* server, int port) {
        mqttClient.setServer(server, port);
    }

    bool connect(const char* clientID, const char* user, const char* pass) {
        return mqttClient.connect(clientID, user, pass);
    }

    bool connected() {
        return mqttClient.connected();
    }

    int state() {
        return mqttClient.state();
    }

    void publish(const char* topic, const char* payload) {
        mqttClient.publish(topic, payload);
    }

    void loop() {
        mqttClient.loop();
    }

private:
    PubSubClient mqttClient;
};
