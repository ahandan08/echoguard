#pragma once
#include <Arduino.h>
#include "i2s_mic.h"

struct AudioResult {
    float avg;
    float left;
    float right;
};

extern QueueHandle_t audioQueue;

void voiceMeasurementTask(void* pvParameters) {
    I2SMicrophone* mic = (I2SMicrophone*)pvParameters;
    
    Serial.printf("[TASK] Measurement started on Core %d\n", xPortGetCoreID());

    TickType_t xLastWakeTime = xTaskGetTickCount();
    const TickType_t xFrequency = pdMS_TO_TICKS(500); 

    for (;;) {
        StereoData data = mic->readStereo();

        AudioResult res;
        res.avg = data.avg;
        res.left = data.left;
        res.right = data.right;

        xQueueOverwrite(audioQueue, &res);

        vTaskDelayUntil(&xLastWakeTime, xFrequency);
    }
}