#include "i2s_mic.h"
#include <math.h>

#define I2S_PORT I2S_NUM_0

/**
 * Konstruktor
 */
I2SMicrophone::I2SMicrophone(int8_t ws, int8_t sd, int8_t sck, float calibrationOffset)
    : _ws(ws), _sd(sd), _sck(sck), _calibrationOffset(calibrationOffset) {}

/**
 * Initialisierung
 */
void I2SMicrophone::begin() {
    install();
    setPins();
    i2s_start(I2S_PORT);
}

/**
 * I2S Hardware-Konfiguration für Stereo (L/R)
 */
void I2SMicrophone::install() {
    const i2s_config_t cfg = {
        .mode = (i2s_mode_t)(I2S_MODE_MASTER | I2S_MODE_RX),
        .sample_rate = 44100,
        .bits_per_sample = I2S_BITS_PER_SAMPLE_32BIT,
        .channel_format = I2S_CHANNEL_FMT_RIGHT_LEFT, // Liest beide Mikrofone gleichzeitig
        .communication_format = I2S_COMM_FORMAT_I2S_MSB,
        .intr_alloc_flags = ESP_INTR_FLAG_LEVEL1,
        .dma_buf_count = 4,  // Erhöht für stabilere Stereo-Streams
        .dma_buf_len = 256,
        .use_apll = false
    };
    i2s_driver_install(I2S_PORT, &cfg, 0, NULL);
}

/**
 * Pin-Zuweisung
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
 * Die "Deep" Stereo-Messung
 * Trennt die interleaved Samples und berechnet energetische Mittelwerte.
 */
StereoData I2SMicrophone::readStereo() {
    size_t bytes_read = 0;
    // Wir füllen den Buffer (Größe: samples * 2, da L + R)
    i2s_read(I2S_PORT, buffer, sizeof(buffer), &bytes_read, portMAX_DELAY);

    int totalSamples = bytes_read / sizeof(int32_t);
    double sumL = 0, sumR = 0;
    int pairCount = totalSamples / 2;

    // Interleaved Verarbeitung: Index i ist Links, i+1 ist Rechts
    for (int i = 0; i < totalSamples; i += 2) {
        double sL = (double)buffer[i];
        double sR = (double)buffer[i+1];
        
        sumL += sL * sL;
        sumR += sR * sR;
    }

    // RMS für beide Kanäle getrennt
    float rmsL = sqrt(sumL / pairCount);
    float rmsR = sqrt(sumR / pairCount);

    StereoData data;
    data.left = rmsToDBFS(rmsL) + _calibrationOffset;
    data.right = rmsToDBFS(rmsR) + _calibrationOffset;

    // Energetische Mittelwertbildung (Physikalisch korrekt für Schalldruck)
    float mean_rms_sq = (float)((sumL + sumR) / (2.0 * pairCount));
    data.avg = rmsToDBFS(sqrt(mean_rms_sq)) + _calibrationOffset;   

    return data;
}

/**
 * Wrapper für die alte Methode readDBFS
 */
float I2SMicrophone::readDBFS() {
    return readStereo().avg - _calibrationOffset;
}

/**
 * Wrapper für die alte Methode readDBSPL
 */
float I2SMicrophone::readDBSPL() {
    return readStereo().avg;
}
