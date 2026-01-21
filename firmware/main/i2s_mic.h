#pragma once
#include <Arduino.h>
#include <driver/i2s.h>

/**
 * @brief Struktur für die kombinierten Stereo-Messwerte
 */
struct StereoData {
    float left;    // Entspricht leftSPL
    float right;   // Entspricht rightSPL
    float avg;     // Entspricht avgSPL
};

class I2SMicrophone {
public:
    /**
     * @param calibrationOffset Standardmäßig auf 120.0 für INMP441 Projekte
     */
    I2SMicrophone(int ws, int sd, int sck, float calibrationOffset = 120.0);

    void begin();

    /**
     * @brief Die zentrale Funktion für dein duales Projekt.
     * Liest beide Mikrofone gleichzeitig aus und berechnet die Werte.
     */
    StereoData readStereo(); 

    // Alte Funktionen für Abwärtskompatibilität (optional)
    float readDBFS();
    float readDBSPL();
    
private:
    void install();
    void setPins();
    float calculateRMS(int32_t* data, int len);
    float rmsToDBFS(float rms);

    int _ws, _sd, _sck;
    float _calibrationOffset;

    static const int samples = 512;
    // WICHTIG: Buffer vergrößert, da Stereo doppelt so viele Samples liefert (L+R)
    int32_t buffer[samples * 2]; 
};