package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Minimales Data Transfer Object für tagesgenaue Lärm-Aggregatdaten.
 * <p>
 * Wird für Langzeit-Statistiken, Monats-/Jahresübersichten oder Berichte verwendet.
 * </p>
 * <p>
 * <strong>Design-Ziele:</strong>
 * <ul>
 *   <li>Sehr kleine Payload (nur 4 Felder)</li>
 *   <li>Immutable Record</li>
 *   <li>Null-Werte werden im JSON nicht ausgegeben</li>
 * </ul>
 * </p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NoiseDayDto(

        /**
         * Start des 1-Tages-Intervalls (UTC, meist 00:00 Uhr).
         */
        Instant bucket,

        /**
         * Durchschnittlicher Pegel in dB
         */
        double avgDb,

        /**
         * Maximaler Pegel in dB
         */
        double maxDb,

        /**
         * Minimaler Pegel in dB
         */
        double minDb

) { }