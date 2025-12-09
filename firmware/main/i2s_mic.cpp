#include "i2s_mic.h"
#include <math.h>

#define I2S_PORT I2S_NUM_0

/**
 * Konstruktor der I2SMicrophone-Klasse.
 * 
 * @param ws   GPIO-Pin für Word Select (LRCLK)
 * @param sd   GPIO-Pin für Serial Data vom Mikrofon
 * @param sck  GPIO-Pin für Bit Clock (BCLK)
 * @param calibrationOffset Offset in dB, um dBFS → dBSPL kalibriert umzurechnen
 */
I2SMicrophone::I2SMicrophone(int ws, int sd, int sck, float calibrationOffset)
: _ws(ws), _sd(sd), _sck(sck), _calibrationOffset(calibrationOffset) {}

//=================================================================
// Public API
//=================================================================

/**
 * Initialisiert das I2S-Interface und setzt die Pins.
 * Startet anschließend die I2S-Hardware des ESP32.
 */
void I2SMicrophone::begin() {
    install();
    setPins();
    i2s_start(I2S_PORT);
}

/**
 * Liest den aktuellen Pegel des Mikrofons und berechnet den dBFS-Wert.
 * 
 * dBFS = Decibel Full Scale
 * → 0 dBFS = maximal möglicher digitaler Wert
 * → typische Werte bei Mikrofonmessungen: -20 bis -60 dBFS
 *
 * @return Lautstärke in dBFS (digitaler Pegel)
 */
float I2SMicrophone::readDBFS() {
    size_t bytes_read = 0;
    i2s_read(I2S_PORT, buffer, samples * sizeof(int32_t), &bytes_read, portMAX_DELAY);

    float rms = calculateRMS(buffer, samples);
    return rmsToDBFS(rms);
}

/**
 * Berechnet den Lautstärkepegel in dBSPL.
 *
 * dBSPL = physikalischer Schalldruckpegel
 * Formel: dBSPL = dBFS + Kalibrierungswert
 *
 * → Der Kalibrierungswert sollte durch Referenzmessungen
 *   (z. B. Schallpegelmessgerät im Raum) bestimmt werden.
 *
 * @return Lautstärke in dBSPL
 */
float I2SMicrophone::readDBSPL() {
    float dbfs = readDBFS();
    return dbfs + _calibrationOffset;
}

//=================================================================
// Private
//=================================================================

/**
 * Installiert die I2S-Konfiguration auf dem ESP32.
 * Diese Einstellungen sind auf den INMP441 abgestimmt.
 */
void I2SMicrophone::install() {
    const i2s_config_t cfg = {
        .mode = (i2s_mode_t)(I2S_MODE_MASTER | I2S_MODE_RX),
        .sample_rate = 44100,
        .bits_per_sample = I2S_BITS_PER_SAMPLE_32BIT,
        .channel_format = I2S_CHANNEL_FMT_ONLY_LEFT,
        .communication_format = I2S_COMM_FORMAT_I2S_MSB,
        .intr_alloc_flags = ESP_INTR_FLAG_LEVEL1,
        .dma_buf_count = 4,
        .dma_buf_len = 512,
        .use_apll = false
    };

    i2s_driver_install(I2S_PORT, &cfg, 0, NULL);
}

/**
 * Konfiguriert die GPIO-Pins für das I2S-Mikrofon.
 */
void I2SMicrophone::setPins() {
    const i2s_pin_config_t pins = {
        .bck_io_num = _sck,
        .ws_io_num = _ws,
        .data_out_num = -1,
        .data_in_num = _sd
    };

    i2s_set_pin(I2S_PORT, &pins);
}

/**
 * Berechnet den RMS-Wert der eingelesenen Samples.
 *
 * RMS = Root Mean Square
 * → Effektiver Durchschnittspegel
 *
 * @param data Zeiger auf Sample-Array
 * @param len  Anzahl Samples
 * @return     RMS-Wert
 */
float I2SMicrophone::calculateRMS(int32_t* data, int len) {
    long double sum = 0;
    for (int i = 0; i < len; i++) {
        long double v = (long double)data[i];
        sum += v * v;
    }
    return sqrt((double)(sum / len));
}


/**
 * Wandelt RMS-Werte in dBFS um.
 *
 * Formel: dBFS = 20 * log10(rms / maxAmplitude)
 *
 * @param rms Effektivwert des Signals
 * @return    Pegel in dBFS
 */
float I2SMicrophone::rmsToDBFS(float rms) {
    const float max_amp = 2147483647.0f;
    if (rms <= 0) return -120.0f;
    return 20.0f * log10(rms / max_amp);
}
