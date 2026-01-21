#include "i2s_mic.h"
#include <math.h>

#define I2S_PORT I2S_NUM_0

/**
 * Konstruktor
 */
I2SMicrophone::I2SMicrophone(int ws, int sd, int sck, float calibrationOffset)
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
        .dma_buf_count = 8,  // Erhöht für stabilere Stereo-Streams
        .dma_buf_len = 512,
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
    long double sumL = 0, sumR = 0;
    int pairCount = 0;

    // Interleaved Verarbeitung: Index i ist Links, i+1 ist Rechts
    for (int i = 0; i < totalSamples; i += 2) {
        long double sL = (long double)buffer[i];
        long double sR = (long double)buffer[i+1];
        
        sumL += sL * sL;
        sumR += sR * sR;
        pairCount++;
    }

    // RMS für beide Kanäle getrennt
    float rmsL = sqrt((double)(sumL / pairCount));
    float rmsR = sqrt((double)(sumR / pairCount));

    StereoData data;
    data.left = rmsToDBFS(rmsL) + _calibrationOffset;
    data.right = rmsToDBFS(rmsR) + _calibrationOffset;

    // Energetische Mittelwertbildung (Physikalisch korrekt für Schalldruck)
    float energyL = pow(10.0f, data.left / 10.0f);
    float energyR = pow(10.0f, data.right / 10.0f);
    data.avg = 10.0f * log10((energyL + energyR) / 2.0f);

    return data;
}

/**
 * Wrapper für die alte Methode readDBFS
 */
float I2SMicrophone::readDBFS() {
    StereoData data = readStereo();
    return data.avg - _calibrationOffset;
}

/**
 * Wrapper für die alte Methode readDBSPL
 */
float I2SMicrophone::readDBSPL() {
    StereoData data = readStereo();
    return data.avg;
}

/**
 * RMS zu Dezibel Umrechnung
 */
float I2SMicrophone::rmsToDBFS(float rms) {
    const float max_amp = 2147483647.0f; // Max Wert für 32-bit signed
    if (rms <= 0) return -120.0f;
    return 20.0f * log10(rms / max_amp);
}

/**
 * Legacy Support: RMS Berechnung für Mono-Buffer
 */
float I2SMicrophone::calculateRMS(int32_t* data, int len) {
    long double sum = 0;
    for (int i = 0; i < len; i++) {
        long double v = (long double)data[i];
        sum += v * v;
    }
    return sqrt((double)(sum / len));
}