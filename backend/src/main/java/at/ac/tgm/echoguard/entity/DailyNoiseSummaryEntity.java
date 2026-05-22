package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Read-only JPA-Entity für die tägliche Lärm-Zusammenfassung (Materialized View: daily_noise_summary).
 * <p>
 * Diese View fasst die Lärmdaten eines Tages zusammen:
 * - Durchschnitt, Maximum und Minimum des Pegels
 * - Anzahl der Status-Werte (GREEN, YELLOW, RED)
 * - Anzahl der ausgelösten Alarme
 * </p>
 * <p>
 * <strong>Wichtige Merkmale:</strong>
 * <ul>
 *   <li>Read-only – durch @Immutable geschützt</li>
 *   <li>Primärschlüssel = bucket (täglicher Zeitstempel)</li>
 *   <li>Optimierte Abfragen durch Index auf bucket</li>
 *   <li>Generiert durch TimescaleDB Continuous Aggregate</li>
 * </ul>
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@Entity
@Immutable
@Table(name = "daily_noise_summary", indexes = {
        @Index(name = "idx_daily_noise_summary_bucket", columnList = "bucket DESC")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyNoiseSummaryEntity {

    /**
     * Start des Tages-Buckets (UTC, 00:00 Uhr).
     * Dient als Primärschlüssel der Materialized View.
     */
    @Id
    @Column(name = "bucket", nullable = false, columnDefinition = "timestamptz")
    private Instant bucket;

    /**
     * Durchschnittlicher Pegel des gesamten Tages (dB).
     */
    @Column(name = "avg_db")
    private Double avgDb;

    /**
     * Höchster Pegel des Tages (dB).
     */
    @Column(name = "max_db")
    private Double maxDb;

    /**
     * Niedrigster Pegel des Tages (dB).
     */
    @Column(name = "min_db")
    private Double minDb;

    /**
     * Anzahl der GREEN-Messungen im Tagesverlauf.
     */
    @Column(name = "green")
    private Long greenCount;

    /**
     * Anzahl der YELLOW-Messungen im Tagesverlauf.
     */
    @Column(name = "yellow")
    private Long yellowCount;

    /**
     * Anzahl der RED-Messungen im Tagesverlauf.
     */
    @Column(name = "red")
    private Long redCount;

    /**
     * Anzahl der ausgelösten Alarme im Tagesverlauf.
     */
    @Column(name = "alarm")
    private Long alarmCount;
}