package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * JPA-Entity, die eine Zeile der Continuous Aggregate View <code>noise_minutes</code> abbildet.
 * <p>
 * Enthält minutengenaue Aggregatwerte der Lärmmessungen:
 * Durchschnitt, Maximum und Minimum pro Minute.
 * </p>
 * <p>
 * <strong>Wichtige Merkmale:</strong>
 * <ul>
 *   <li>Primärschlüssel = {@link #bucket} (einfacher Schlüssel, da nur ein Raum/Sensor)</li>
 *   <li>Read-only – @Immutable verhindert versehentliche Schreibzugriffe</li>
 *   <li>Retention-Policy: Daten werden nach 14 Tagen automatisch gelöscht</li>
 *   <li>Hauptgranularität für detaillierte Charts und Analysen</li>
 * </ul>
 * </p>
 */
@Entity
@Immutable
@Table(name = "noise_minutes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NoiseMinuteEntity {

    /**
     * Startzeitpunkt des 1-Minuten-Buckets (UTC).
     * <p>
     * Dient als Primärschlüssel der Materialized View.
     * Beispiel: 2026-03-11T14:32:00Z
     * </p>
     */
    @Id
    @Column(name = "bucket", nullable = false, columnDefinition = "timestamptz")
    private Instant bucket;

    /**
     * Durchschnittlicher Schallpegel in dieser Minute (dB).
     */
    @Column(name = "avg_db")
    private Double avgDb;

    /**
     * Höchster Schallpegel in dieser Minute (dB).
     */
    @Column(name = "max_db")
    private Double maxDb;

    /**
     * Niedrigster Schallpegel in dieser Minute (dB).
     */
    @Column(name = "min_db")
    private Double minDb;

}