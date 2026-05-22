package at.ac.tgm.echoguard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * JPA-Entity für registrierte Lärm-Ereignisse / Warnungen (Tabelle: noise_events).
 * <p>
 * Speichert Start- und Endzeit eines Ereignisses, Maximal- und Durchschnittswert
 * während der Dauer. Wird für Alarme und Nachverfolgung verwendet.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@Entity
@Table(name = "noise_events", indexes = {
        @Index(name = "idx_noise_events_start_time", columnList = "start_time DESC")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Immutable
@ToString
public class NoiseEventEntity {

    /**
     * Automatisch generierte ID des Ereignisses.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    /**
     * Startzeitpunkt des Lärm-Ereignisses (UTC).
     */
    @Column(name = "start_time", nullable = false, columnDefinition = "timestamptz")
    private Instant startTime;

    /**
     * Endzeitpunkt des Ereignisses (kann null sein, wenn noch aktiv).
     */
    @Column(name = "end_time", columnDefinition = "timestamptz")
    private Instant endTime;

    /**
     * Maximaler gemessene Pegel während des Ereignisses (dB).
     */
    @Column(name = "max_db")
    private Double maxDb;

    /**
     * Durchschnittlicher Pegel während des Ereignisses (dB).
     */
    @Column(name = "avg_db")
    private Double avgDb;

}
