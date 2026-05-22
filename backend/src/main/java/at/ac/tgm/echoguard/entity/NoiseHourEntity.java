package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * JPA-Entity, die eine Zeile der Continuous Aggregate View <code>noise_hours</code> abbildet.
 * <p>
 * Enthält stündliche Aggregatwerte der Lärmmessungen:
 * Durchschnitt, Maximum und Minimum pro Stunde.
 * </p>
 * <p>
 * <strong>Wichtige Merkmale:</strong>
 * <ul>
 *   <li>Primärschlüssel = {@link #bucket} (einfacher Schlüssel, da nur ein Raum/Sensor)</li>
 *   <li>Read-only – @Immutable verhindert versehentliche Schreibzugriffe</li>
 *   <li>Retention-Policy: Daten werden nach 14 Tagen automatisch gelöscht (sollte ggf. verlängert werden)</li>
 *   <li>Gute Granularität für Tagesverläufe und mittelfristige Analysen</li>
 * </ul>
 * </p>
 */
@Entity
@Immutable
@Table(name = "noise_hours")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NoiseHourEntity {

    /**
     * Startzeitpunkt des 1-Stunden-Buckets (UTC).
     * <p>
     * Dient als Primärschlüssel der Materialized View.
     * Beispiel: 2026-03-11T14:00:00Z
     * </p>
     */
    @Id
    @Column(name = "bucket", nullable = false, columnDefinition = "timestamptz")
    private Instant bucket;

    /**
     * Durchschnittlicher Schallpegel in dieser Stunde (dB).
     */
    @Column(name = "avg_db")
    private Double avgDb;

    /**
     * Höchster Schallpegel in dieser Stunde (dB).
     */
    @Column(name = "max_db")
    private Double maxDb;

    /**
     * Niedrigster Schallpegel in dieser Stunde (dB).
     */
    @Column(name = "min_db")
    private Double minDb;

}