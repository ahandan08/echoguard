package at.ac.tgm.echoguard.entity;

import at.ac.tgm.echoguard.enums.NoiseStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * JPA-Entity für ML-basierte Lärm-Analyse-Ergebnisse pro Zeitpunkt.
 * <p>
 * - Hypertable auf Spalte "time" (TimescaleDB)
 * - Primärschlüssel = time (typisch für Zeitreihendaten)
 * - Status als Enum (typsicher, kein String-Vergleich)
 * - Alle Felder nullable wo sinnvoll
 * - Audit-Timestamps (created/updated) für Debugging & Tracing
 * - Lombok für Boilerplate-Reduktion
 * </p>
 *
 * @version 1.1
 * @author Aron Handan
 */
@Entity
@Table(name = "sensor_analysis", indexes = {
        @Index(name = "idx_sensor_analysis_time", columnList = "time DESC")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Immutable
@Builder
public class SensorAnalysisEntity {

    /**
     * Zeitstempel der Analyse (Primärschlüssel & Hypertable-Key).
     */
    @Id
    @Column(name = "time", nullable = false, columnDefinition = "timestamptz")
    private Instant time;

    /**
     * Gemessener / analysierter Schallpegel in dB.
     */
    @Column(name = "value", nullable = false)
    private double value;

    /**
     * Klassifizierter Status (Enum für Typsicherheit).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10)
    private NoiseStatus status;

    /**
     * Gelber Schwellwert (ab hier YELLOW).
     */
    @Column(name = "threshold_yellow")
    private Double thresholdYellow;

    /**
     * Roter Schwellwert (ab hier RED / Alarm).
     */
    @Column(name = "threshold_red")
    private Double thresholdRed;

    /**
     * Idealer / Referenzwert (z. B. Zielpegel).
     */
    @Column(name = "ideal")
    private Double ideal;

    /**
     * Alarm-Flag (true = Alarm ausgelöst).
     */
    @Column(name = "is_alarm")
    @Builder.Default
    private boolean isAlarm = false;

}