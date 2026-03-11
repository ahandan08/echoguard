package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Repräsentiert einen einzelnen Roh-Messwert aus der Hypertable <code>sensor_data</code>.
 * <p>
 * Diese Entität speichert die originalen, hochaufgelösten Sensordaten (typischerweise 1–10 Werte pro Sekunde),
 * bevor sie in die Continuous Aggregates (Minuten-, Stunden-, Tageswerte) aggregiert werden.
 * </p>
 * <p>
 * <strong>Wichtige Merkmale:</strong>
 * <ul>
 *   <li>Primärschlüssel = {@link #timestamp} (kein synthetischer ID)</li>
 *   <li>Read-only in den meisten Anwendungsfällen (Aggregates übernehmen Analysen)</li>
 *   <li>Retention-Policy: Daten werden nach 14 Tagen automatisch gelöscht</li>
 * </ul>
 * </p>
 */
@Entity
@Table(name = "sensor_data")
@Immutable // verhindert versehentliche Änderungen über JPA
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // nur für Hibernate
@AllArgsConstructor
@Builder
public class SensorRawEntity {

    /**
     * Zeitstempel der Messung (UTC).
     * <p>
     * Dient gleichzeitig als Primärschlüssel und Zeitdimension der Hypertable.
     * </p>
     */
    @Id
    @Column(name = "time", nullable = false, columnDefinition = "timestamptz")
    private Instant timestamp;

    /**
     * Gemessener Schallpegel in Dezibel (dB).
     * <p>
     * Typischerweise A-bewerteter Schalldruckpegel (dB(A)).
     * </p>
     */
    @Column(name = "value", nullable = false)
    private Double value;

    /**
     * Optionaler Sensor- oder Raum-Bezeichner.
     * <p>
     * Aktuell meist konstant (ein Raum), aber für zukünftige Erweiterung auf mehrere Messpunkte erhalten.
     * </p>
     */
    @Column(name = "host", columnDefinition = "text")
    private String host;

    /**
     * Thema / Kanal der Messung (z. B. "mic-front", "mic-back", "outdoor").
     * <p>
     * Ermöglicht die Unterscheidung mehrerer Mikrofone am selben Gerät.
     * </p>
     */
    @Column(name = "topic", columnDefinition = "text")
    private String topic;

}