package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Minimales Data Transfer Object für stündliche Lärm-Aggregatdaten.
 * <p>
 * Wird für Tagesverläufe, Stunden-Übersichten oder Exporte verwendet.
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
public record NoiseHourDto(

        /**
         * Start des 1-Stunden-Intervalls (UTC).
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

) {
}