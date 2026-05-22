package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * JPA-Entity, die eine Zeile der Continuous Aggregate View <code>noise_seconds</code> abbildet.
 * <p>
 * Diese View enthält sekundengenaue Aggregatwerte der Lärmmessungen:
 * Durchschnitt, Maximum und Minimum pro Sekunde.
 * </p>
 * <p>
 * <strong>Wichtige Merkmale:</strong>
 * <ul>
 *   <li>Primärschlüssel = {@link #bucket} (einfacher Schlüssel, da nur ein Raum/Sensor)</li>
 *   <li>Read-only – @Immutable verhindert versehentliche Schreibzugriffe</li>
 *   <li>Retention-Policy: Daten werden nach 14 Tagen automatisch gelöscht</li>
 *   <li>Sehr hohe Granularität – nur für Live-Ansichten oder sehr kurze Zeiträume sinnvoll</li>
 * </ul>
 * </p>
 */
@Entity
@Immutable
@Table(name = "noise_seconds")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // Hibernate benötigt protected NoArgs
public class NoiseSecondEntity {

    /**
     * Startzeitpunkt des 1-Sekunden-Buckets (UTC).
     * <p>
     * Dient als Primärschlüssel der Materialized View.
     * Beispiel: 2026-03-11T14:32:45Z
     * </p>
     */
    @Id
    @Column(name = "bucket", nullable = false, columnDefinition = "timestamptz")
    private Instant bucket;

    /**
     * Durchschnittlicher Schallpegel in dieser Sekunde (dB).
     * <p>
     * Entspricht <code>avg(value)</code> aus den Rohdaten.
     * </p>
     */
    @Column(name = "avg_db")
    private Double avgDb;

    /**
     * Höchster Schallpegel in dieser Sekunde (dB).
     * <p>
     * Entspricht <code>max(value)</code>.
     * </p>
     */
    @Column(name = "max_db")
    private Double maxDb;

    /**
     * Niedrigster Schallpegel in dieser Sekunde (dB).
     * <p>
     * Entspricht <code>min(value)</code>.
     * </p>
     */
    @Column(name = "min_db")
    private Double minDb;

}