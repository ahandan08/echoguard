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
    I2SMicrophone(int8_t ws, int8_t sd, int8_t sck, float calibrationOffset = 120.0);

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
    
    inline float rmsToDBFS(float rms) const {
        if (rms <= 0) return -120.0f;
        return 20.0f * log10f(rms / 2147483647.0f);
    }

    int8_t _ws, _sd, _sck;
    float _calibrationOffset;

    static constexpr int SAMPLES = 512;
    static constexpr int BUFFER_SIZE = SAMPLES * 2;

    // Speicher-Alignment für schnelleren DMA-Zugriff
    alignas(16) int32_t buffer[BUFFER_SIZE];
};