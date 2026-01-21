#include <Arduino.h>
#include "i2s_mic.h"
// MQTT und WiFi Handler fallen weg

// Pins bleiben gleich
#define I2S_WS   15
#define I2S_SD   32
#define I2S_SCK  14

// Kalibrierung (dB SPL Anpassung)
const float OFFSET = 120.0;

// Objekt initialisieren
I2SMicrophone mic(I2S_WS, I2S_SD, I2S_SCK, OFFSET);

void setup() {
    // Hohe Baudrate für flüssige Grafiken im Serial Plotter
    Serial.begin(115200);
    while (!Serial); 

    Serial.println("\n========================================");
    Serial.println("  INMP441 DUAL-SENSOR DEEP TEST (NO MQTT)");
    Serial.println("========================================");

    // I2S Hardware starten
    mic.begin();
    
    Serial.println("[OK] I2S initialisiert.");
    Serial.println("[INFO] Mikro 1: L/R an GND (Links)");
    Serial.println("[INFO] Mikro 2: L/R an VDD/3.3V (Rechts)");
    Serial.println("----------------------------------------");
    Serial.println("L_dB  R_dB  AVG_dB  DIFF"); // Header für Serial Monitor
}

void loop() {
    // Stereo-Daten auslesen (nutzt die energetische Berechnung)
    StereoData data = mic.readStereo();

    // --- Ausgabe für den Serial Plotter (Werkzeuge -> Serieller Plotter) ---
    // Damit kannst du die Kurven von L und R gleichzeitig sehen
    /*
    Serial.print(data.left);
    Serial.print(",");
    Serial.print(data.right);
    Serial.print(",");
    Serial.println(data.avg);
    */

    // --- Detaillierte Text-Ausgabe für den Serial Monitor ---
    Serial.print("L: "); 
    if (data.left < 10) Serial.print(" "); // Formatierung
    Serial.print(data.left, 1); 
    Serial.print(" dB | R: ");
    if (data.right < 10) Serial.print(" ");
    Serial.print(data.right, 1); 
    Serial.print(" dB | AVG: ");
    Serial.print(data.avg, 1); 
    Serial.print(" dB | DIFF: ");
    Serial.print(abs(data.left - data.right), 1);
    Serial.println(" dB");

    // --- Deep Logic: Hardware-Fehlererkennung ---
    if (data.left < -100.0 || data.right < -100.0) {
        Serial.println("[!] FEHLER: Ein Sensor liefert keine Daten (Check SD/DATA Pin)");
    }
    
    if (abs(data.left - data.right) < 0.01 && data.left > 0) {
        Serial.println("[!] WARNUNG: L und R sind exakt identisch. Wahrscheinlich beide L/R Pins auf GND/VDD!");
    }

    // Kurze Pause für die Lesbarkeit (2000ms = 1 Messungen alle zwei Sekunden)
    delay(2000);
}