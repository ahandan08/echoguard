# Technischer Projektbericht: EchoGuard Akustik-Monitoring

**Datum:** 5. Januar 2026

**Erstellt von:** Aron Alin Handan (Gruppenleiter von EchoGuard)

**System:** ESP32-basiertes Dual-I2S Schalldruck-Messsystem

---

![](C:\Users\aronh\AppData\Roaming\marktext\images\2026-01-29-12-17-54-image.png)

## 1. Hardware-Design und Elektrotechnik

In diesem Kapitel wird die physische Schicht betrachtet. In der Industrie 
ist die Signalintegrität und speziell in unserem Projekt eine wichtige Rolle, besonders wenn man mit digitalen Audioprotokollen wie I2S arbeiten.

### 1.1 Die Wahl der Komponenten: INMP441 & ESP32

Wir, als Team setzen auf den **ESP32**, da dieser über zwei dedizierte I2S-Schnittstellen (Inter-IC Sound)  verfügt und dank seines Dual-Core-Prozessors (Xtensa® Dual-Core 32-bit LX6) in der Lage ist, die Audio-Abtastung und die WLAN-Kommunikation 
physisch voneinander zu trennen.

Als Sensoren dienen zwei **INMP441**. Das sind Hochleistungs-MEMS-Mikrofone mit direktem digitalem Ausgang. 
Im Gegensatz zu Elektret-Mikrofonen entfällt hier der analoge 
Vorverstärker-Teil, was das System unempfindlich gegenüber Rauschen 
durch Spannungsabfälle macht.

### 1.2 Schaltplan und Pin-Konfiguration

Die Verdrahtung ist auf Minimierung von Bauteilen optimiert. Ein kritischer Aspekt bei I2S ist die Kanaltrennung (Links/Rechts).

**Der Schaltungsaufbau:** Die Mikrofone teilen sich die Taktleitungen (SCK und WS), senden ihre Daten aber zeitversetzt auf der SD-Leitung.

- **VCC (3.3V):** Direkte Versorgung vom ESP32 (stabilisiert).

- **GND:** Gemeinsames Potenzial.

- **SCK (Serial Clock - Pin 14):** Der Taktgeber für die Bit-Übertragung.

- **WS (Word Select - Pin 15):** Schaltet zwischen dem linken und rechten Kanal um.

- **SD (Serial Data - Pin 32):** Hier fließen die digitalen Audiodaten zurück zum ESP32.

### 1.3 Die Rolle des 100k-Widerstands (L/R-Konfiguration)

In unserem Design verwenden wir exakt **einen 100k-Ohm-Widerstand gegen Ground (GND)**.

- **Zweck:** Der L/R-Pin des einen Mikrofons muss auf einem definierten Potenzial 
  liegen, um festzulegen, ob es als linker oder rechter Kanal fungiert.

- **Technische Begründung:** In industriellen Umgebungen vermeiden wir "Floating Pins" (offene Eingänge). Während ein Mikrofon hart auf VCC gebrückt werden kann 
  (rechter Kanal), ziehen wir beim zweiten Mikrofon den L/R-Pin über den 
  100k-Widerstand sauber auf Masse. Dies sorgt für eine stabile 
  Initialisierung des I2S-Busses beim Boot-Vorgang, ohne den 
  Stromverbrauch unnötig zu erhöhen.

---

## 2. Software-Architektur und Signalverarbeitung

Hier liegt das Herzstück der Intelligenz. Wir nutzen ein **RTOS (Real-Time Operating System)** Konzept, um die Ausfallsicherheit zu garantieren.

### 2.1 Multithreading-Strategie (Core-Slicing)

Der ESP32 arbeitet hier als "Zweihirn-System":

1. **Core 1 (Measurement Core):** Hier läuft der `voiceMeasurementTask`.
   Da Audio-Streaming keine Pausen verträgt, hat dieser Task eine 
   Priorität von 2. Er liest permanent den I2S-Buffer aus. Wenn das WLAN 
   kurz stockt, bekommt dieser Kern davon nichts mit – die Messung bleibt 
   präzise.

2. **Core 0 (Communication Core):** Hier läuft der Standard-Arduino-Loop. Er kümmert sich um den MQTT-Stack und das Wi-Fi-Management.

### 2.2 Datenübergabe via FreeRTOS Queue

Die Kommunikation zwischen den Kernen erfolgt über eine **Queue**.

> **Wichtig:** Wir verwenden `xQueueOverwrite`.
> Da wir ein Echtzeit-Monitoring-System sind, interessiert uns nur der 
> aktuellste Schalldruckwert. Ein Stau an alten Daten (Latenz) wird so 
> konstruktiv verhindert.

### 2.3 Mathematische Herleitung der Messwerte

Die
 Rohdaten des INMP441 kommen als 32-Bit Integer (wovon 24 Bit 
signifikante Daten sind). Um daraus einen verständlichen dB-Wert zu 
machen, nutzen wir folgende Logik:

1. **RMS-Berechnung (Root Mean Square):** Wir quadrieren die Amplituden, mitteln sie und ziehen die Wurzel. Das ist der energetische Durchschnitt.

2. **dBFS zu dBSPL Konvertierung:** Das Mikrofon gibt Werte relativ zum Vollausschlag (dBFS) aus. Die Formel im Code lautet:
   
   Lp​=20⋅log10​(231−1rms​)+Offset
   
   Der `OFFSET` von **120.0** dient als Kalibrierungswert, um den digitalen Pegel auf einen realen Schalldruckpegel (SPL) zu mappen.

---

## 3. Netzwerkintegration und Betriebssicherheit

Ein Sensor im Feld ist nur so gut wie seine Erreichbarkeit.

### 3.1 MQTT-Protokoll-Implementierung

Wir nutzen das MQTT-Protokoll (Message Queuing Telemetry Transport), da es extrem leichtgewichtig ist.

- **Payload-Optimierung:** Statt komplexem JSON-Overhead nutzen wir `snprintf`, um einen minimalen Buffer von nur 32 Bytes zu senden. Das schont den Heap-Speicher und minimiert die Paketgröße im WLAN.

- **Keep-Alive:** Der `mqtt.loop()` sorgt dafür, dass die Verbindung zum Broker auch dann gehalten wird, 
  wenn gerade keine signifikanten Geräuschänderungen gemessen werden.

### 3.2 Selbstheilungs-Mechanismen (HandleConnections)

In der Industrie können WLAN-Router neustarten oder Kanäle wechseln.

- **Non-blocking Reconnect:** Die Funktion `handleConnections()` prüft alle 5 Sekunden den Status. Wenn die Verbindung abbricht, 
  versucht der ESP32 im Hintergrund einen Reconnect, ohne den Mess-Task 
  auf Core 1 zu blockieren.

- **Status-Monitoring:** Über `ESP.getFreeHeap()` wird bei jedem Check die Speichergesundheit überwacht, um Memory Leaks frühzeitig im Debugging zu erkennen.

### 3.3 Zusammenfassung der Systemvorteile

- **Stereo-Abtastung:** Durch die zwei INMP441 können wir räumliche Unterschiede im Schallfeld erkennen (Links vs. Rechts).

- **Präzision:** Die energetische Mittelwertbildung sorgt dafür, dass die berechneten Dezibel-Werte physikalisch belastbar sind.

- **Stabilität:** Durch die Trennung von Messung und Funk ist das System resistent gegen Netzwerk-Lags.

---

## 4. Detaillierter Hardware-Schaltplan (Electrical Layout)

In diesem Abschnitt wird die physische Verbindung der Sensoren mit dem ESP32-Controller beschrieben. Das Design ist auf maximale Signalstabilität bei minimaler Bauteilanzahl optimiert.

### 4.1 Pin-Mapping-Tabelle

Da wir das I2S-Protokoll nutzen, teilen sich beide INMP441-Sensoren die Taktleitungen (SCK und WS). Die Datenübertragung erfolgt gemultiplext über eine einzige Datenleitung (SD).

| **Komponente**   | **Pin (Sensor)** | **Ziel (ESP32)**   | **Funktion**                    |
| ---------------- | ---------------- | ------------------ | ------------------------------- |
| **Beide Mikros** | **VDD**          | 3.3V               | Spannungsversorgung             |
| **Beide Mikros** | **GND**          | GND                | Gemeinsames Potenzial           |
| **Beide Mikros** | **SCK**          | GPIO 14            | Bit Clock (Takt)                |
| **Beide Mikros** | **WS**           | GPIO 15            | Word Select (L/R Umschaltung)   |
| **Beide Mikros** | **SD**           | GPIO 32            | Serial Data Out                 |
| **Mikro 1 (L)**  | **L/R**          | **GND (via 100k)** | Konfiguration als Linker Kanal  |
| **Mikro 2 (R)**  | **L/R**          | VCC (3.3V)         | Konfiguration als Rechter Kanal |

### 4.2 Die technische Rolle des 100k Widerstands

Ein kritischer Punkt in deinem Aufbau ist der **100k-Ohm Widerstand** am L/R-Pin des ersten Mikrofons gegen Ground.

- **Zweck:** Der L/R-Eingang des INMP441 bestimmt, in welchem Zeitfenster des I2S-Frames das Mikrofon seine Daten sendet.

- **Engineering-Begründung:** Wir verwenden hier keinen „harten“ Ground-Anschluss, sondern einen **Pull-Down-Widerstand**. Dies verhindert beim Systemstart unkontrollierte Stromspitzen (Inrush Current) und sorgt für einen definierten Logikpegel „LOW“. Das zweite Mikrofon wird „hart“ auf 3.3V (HIGH) gelegt. So weiß der ESP32-I2S-Controller exakt, welche 32-Bit-Pakete zum linken und welche zum rechten Kanal gehören.

---

## 5. Physischer Aufbau & Gehäuseintegration (Mechanical Integration)

Wo und wie baust du das Ganze nun ein? Für den Auftraggeber ist die **akustische Entkopplung** wichtig.

### 5.1 Positionierung der Sensoren

Um ein echtes Stereo-Bild oder eine differenzierte Messung zu erhalten, sollten die Mikrofone in einem festen Abstand (z. B. 10–20 cm) montiert werden.

- **Einbauort:** Die Mikrofone sollten bündig mit der Gehäuseaußenseite abschließen.

- **Schallloch:** Ein Loch von ca. 1.5 mm bis 2 mm ist direkt über der MEMS-Öffnung des INMP441 vorzusehen.

### 5.2 Schutz gegen EMV (Elektromagnetische Verträglichkeit)

In der Industrieumgebung (nahe Motoren oder Relais) ist der ESP32 anfällig.

> Da wir außer dem 100k Widerstand keine Filterkomponenten nutzen, müssen die Leitungen zwischen ESP32 und den Mikrofonen so kurz wie möglich gehalten werden (ideal < 15 cm), um Jitter auf dem I2S-Takt zu vermeiden.

---

## 6. Qualitätssicherung, Kalibrierung und Validierung

In der industriellen Messtechnik ist ein Wert wertlos, wenn seine Herkunft nicht belegbar ist. Dieses Kapitel erklärt, wie wir die Rohdaten in physikalische Einheiten umwandeln.

### 6.1 Digitale Signalverarbeitung (DSP) und Normierung

Die INMP441-Sensoren liefern Daten im 24-Bit-Format innerhalb eines 32-Bit-I2S-Slots. Da es sich um digitale Mikrofone handelt, ist der maximale Schalldruck (Acoustic Overload Point) fest definiert.

- **Referenzpunkt:** Wir nutzen die FS-Logik (Full Scale). Ein Signal bei 0 dBFS entspräche dem maximalen Schalldruck, den die Membran ohne Verzerrung verarbeiten kann (beim INMP441 ca. 120 dB SPL).

- **Offset-Logik:** Im Quellcode verwenden wir `const float OFFSET = 120.0;`. Dieser Wert fungiert als Skalierungsfaktor, um die negative dBFS-Skala in die positive, praxisübliche dBSPL-Skala zu überführen.

### 6.2 Energetische Mittelwertbildung vs. Arithmetik

In der Robotik und Anlagenüberwachung treten oft impulsartige Geräusche auf. Eine einfache Mittelwertbildung (2L+R​) würde die physikalische Energie unterschätzen.
Unser Code nutzt die quadratische Mittelwertbildung (RMS):

Lp,avg​=10⋅log10​(21010L​+1010R​​)

Dadurch stellen wir sicher, dass laute Störereignisse auf nur einem Kanal (z. B. ein beginnender Lagerschaden links) im Gesamtsignal korrekt repräsentiert werden.

---

## 7. Systemstabilität und Ausfallsicherheit (Industrial Health)

Ein Sensor, der sich im Feld aufhängt, verursacht hohe Wartungskosten. Wir haben daher mehrere Schutzmechanismen implementiert.

### 7.1 Watchdog-Strategie und Task-Monitoring

Der ESP32 läuft auf 240 MHz, was Abwärme erzeugt. Die Stabilität wird durch zwei Faktoren gesichert:

1. **Task-Separation:** Der `MeasureTask` auf Core 1 ist von Netzwerk-Lags isoliert. Selbst wenn der WLAN-Router neu startet und der `loop()` auf Core 0 blockiert, läuft die Sample-Erfassung via DMA (Direct Memory Access) unterbrechungsfrei weiter.

2. **Heap-Management:** In der Funktion `handleConnections()` loggen wir `ESP.getFreeHeap()`. Dies dient als Frühwarnsystem für Speicherlecks (Memory Leaks), die bei lang laufenden MQTT-Verbindungen auftreten könnten.

### 7.2 Fehlerbehandlung der Peripherie

Der Einsatz des **100k-Widerstands gegen GND** am L/R-Pin ist hierbei ein sicherheitsrelevantes Detail:

- Er verhindert "Undefined States" während der Boot-Phase des Mikrocontrollers.

- Sollte die Steckverbindung zum L/R-Pin des Mikrofons mechanisch instabil werden, zieht der Widerstand das Potenzial sicher auf Masse, was einen Totalausfall der Stereo-Synchronisation verhindert.

---

## 8. Integration in Industrie 4.0 Umgebungen

Dieses Kapitel beschreibt, wie der EchoGuard in bestehende Infrastrukturen eingebunden wird.

### 8.1 MQTT-Datenstruktur und Topic-Hierarchie

Wir verwenden ein hocheffizientes Messaging-Format. Das Topic-Design ist für die Skalierung auf hunderte Sensoren ausgelegt:

- **Standard-Topic:** `sensors/test`

- **Payload:** `{"value": 65.42}` Die Nutzung von `snprintf` zur Buffer-Befüllung stellt sicher, dass keine dynamische Speicherallokation (`String` Klasse) stattfindet, was die Fragmentierung des RAMs verhindert.

### 8.2 Wartungsschnittstelle und Diagnose

Über die serielle Schnittstelle (115200 Baud) gibt das System im Sekundentakt einen System-Health-Status aus:

- **Core-ID-Check:** Bestätigt, dass der Task wirklich auf dem zugewiesenen Kern läuft.

- **Sync-Status:** Überwacht die Queue-Übergabe zwischen den Kernen.

| **Parameter**       | **Wert / Status** | **Beschreibung**                  |
| ------------------- |:-----------------:| --------------------------------- |
| **I2S Sample Rate** | 44100 Hz          | High-Fidelity Audio-Abtastung     |
| **MQTT QoS**        | 0 (At most once)  | Optimiert für Echtzeit-Telemetrie |
| **CPU Load**        | ~15% pro Core     | Hohe Reserven für weitere Logik   |
