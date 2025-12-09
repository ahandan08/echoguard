#pragma once
#include <Arduino.h>
#include <driver/i2s.h>

/**
 * @brief Klasse zum Auslesen eines INMP441 I2S-Mikrofons.
 * 
 * Diese Klasse kapselt:
 *  - Initialisierung von I2S
 *  - Lesen von 32-bit PCM Samples
 *  - Berechnung von RMS
 *  - Umrechnung in dBFS und dB SPL (mit Kalibrierung)
 */
class I2SMicrophone {
public:

    /**
     * @brief Konstruktor
     * 
     * @param ws  I2S WS/LRCLK Pin
     * @param sd  I2S SD/DATA Pin
     * @param sck I2S BCLK Pin
     * @param calibrationOffset Offset zur Umrechnung von dBFS in dB SPL
     * 
     * Beispiel:
     *   dB_SPL = dB_FS + calibrationOffset
     */
    I2SMicrophone(int ws, int sd, int sck, float calibrationOffset = 75.0);

    /**
     * @brief Initialisiert I2S und startet das Mikrofon.
     * 
     * Führt i2s_driver_install(), Pin-Zuweisung und i2s_start() aus.
     */
    void begin();

    
    /**
     * @brief Liest Samples und gibt Pegel in dBFS zurück.
     * 
     * dBFS = Full-Scale-Pegel des 32-bit Signals.
     * 0 dBFS = maximaler digitaler Pegel  
     * Typisch sind Werte von -20 bis -90 dBFS.
     */
    float readDBFS();

    
    /**
     * @brief Liest Pegel in dB SPL zurück (realer Schallpegel).
     * 
     * Nutzt dBFS + calibrationOffset.
     * Der Offset muss per Kalibrierung bestimmt werden.
     */
    float readDBSPL();
    
private:

    /**
     * @brief Installiert I2S mit 44.1 kHz, 32-bit, RX, Left-channel.
     */
    void install();

    
    /**
     * @brief Weist die I2S-Pins zu.
     */
    void setPins();

        /**
     * @brief Berechnet den RMS-Wert eines Buffers.
     * 
     * RMS = ∑(x²) / N  →  sqrt()
     * 
     * @param data Array mit PCM-Samples
     * @param len  Anzahl Samples
     */
    float calculateRMS(int32_t* data, int len);

    /**
     * @brief Wandelt einen RMS-Wert in dBFS um.
     * 
     * Formel:  
     * dBFS = 20 * log10(rms / MAX_INT_32)
     */
    float rmsToDBFS(float rms);

    // I2S Pins
    int _ws, _sd, _sck;

    // Kalibrierungswert für dB SPL
    float _calibrationOffset;


    // Sample Buffer
    static const int samples = 512;

    // 512 Samples, jeweils 32-bit
    int32_t buffer[samples];
};