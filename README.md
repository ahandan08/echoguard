# EchoGuard

EchoGuard macht Lärmpegel in Schulen sichtbar. Eine ESP32-Messstation erfasst den Schallpegel und überträgt Messwerte per MQTT. Das Web-Dashboard zeigt aktuelle Pegel, historische Statistiken und Lärmereignisse.

## Aufbau

| Bereich | Inhalt |
| --- | --- |
| [`backend/`](backend/) | Spring-Boot-Anwendung mit REST-API und Live-Daten über STOMP/WebSocket |
| [`backend/frontend/`](backend/frontend/) | Vue-Dashboard mit TypeScript und Vite |
| [`firmware/`](firmware/) | PlatformIO-Grundgerüst für den ESP32 |
| [`docs/`](docs/) | Architekturdiagramm des Backends |

Die Firmware für die Messstation mit zwei INMP441-Mikrofonen und die Beschreibung der Verdrahtung liegen im Branch [`firmware-production`](https://github.com/ahandan08/echoguard/tree/firmware-production/firmware). Für diesen Branch dient `firmware/main/config_example.h` als Vorlage für eine lokale `config.h` mit den eigenen WLAN- und MQTT-Einstellungen.

## Lokal starten

Voraussetzungen sind ein JDK 21 und eine PostgreSQL-Datenbank mit dem EchoGuard-Schema einschließlich der verwendeten TimescaleDB-Aggregate. Das Backend erwartet ein vorhandenes Schema. Der Gradle Wrapper lädt Gradle sowie die für den integrierten Frontend-Build konfigurierte Node.js-Version.

Setze die Datenbankverbindung und die Zugangsdaten als Umgebungsvariablen im Prozess, der das Backend startet.

| Variable | Wert |
| --- | --- |
| `SPRING_DATASOURCE_URL` | JDBC-URL, z. B. `jdbc:postgresql://localhost:5432/echoguard` |
| `SPRING_DATASOURCE_USERNAME` | Datenbankbenutzer |
| `SPRING_DATASOURCE_PASSWORD` | Datenbankpasswort |

```sh
cd backend
./gradlew bootRun
```

Unter Windows kannst du `gradlew.bat bootRun` verwenden. Das Dashboard läuft auf `http://localhost:9080/`, die REST-Dokumentation auf `/api-docs` und der Live-Kanal auf `/ws/noise`.

## Frontend separat entwickeln

Für den direkten Frontend-Build und die Tests eignet sich Node.js 22 ab Version 22.12.

```sh
cd backend/frontend
npm ci
npm run dev
npm run build
npm run test:unit -- --run
```

Für das integrierte Dashboard mit Live-Daten starte die Anwendung wie oben beschrieben über Gradle. `VITE_API_BASE_URL` kann beim Frontend-Build gesetzt werden, wenn die API anders erreichbar ist.
