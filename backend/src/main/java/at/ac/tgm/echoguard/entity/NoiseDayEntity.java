package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * JPA-Entity, die eine Zeile der Continuous Aggregate View <code>noise_days</code> abbildet.
 * <p>
 * Enthält tagesgenaue Aggregatwerte der Lärmmessungen:
 * Durchschnitt, Maximum und Minimum pro Kalendertag.
 * </p>
 * <p>
 * <strong>Wichtige Merkmale:</strong>
 * <ul>
 *   <li>Primärschlüssel = {@link #bucket} (einfacher Schlüssel, da nur ein Raum/Sensor)</li>
 *   <li>Read-only – @Immutable verhindert versehentliche Schreibzugriffe</li>
 *   <li>Retention-Policy: Daten sollten deutlich länger als 14 Tage behalten werden (z. B. 1–5 Jahre)</li>
 *   <li>Ideal für Langzeit-Trends, Monats-/Jahresberichte und Statistik-Seiten</li>
 * </ul>
 * </p>
 */
@Entity
@Immutable
@Table(name = "noise_days")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NoiseDayEntity {

    /**
     * Startzeitpunkt des 1-Tages-Buckets (UTC, meist Mitternacht).
     * <p>
     * Dient als Primärschlüssel der Materialized View.
     * Beispiel: 2026-03-11T00:00:00Z
     * </p>
     */
    @Id
    @Column(name = "bucket", nullable = false, columnDefinition = "timestamptz")
    private Instant bucket;

    /**
     * Durchschnittlicher Schallpegel an diesem Tag (dB).
     */
    @Column(name = "avg_db")
    private Double avgDb;

    /**
     * Höchster Schallpegel an diesem Tag (dB).
     */
    @Column(name = "max_db")
    private Double maxDb;

    /**
     * Niedrigster Schallpegel an diesem Tag (dB).
     */
    @Column(name = "min_db")
    private Double minDb;

}