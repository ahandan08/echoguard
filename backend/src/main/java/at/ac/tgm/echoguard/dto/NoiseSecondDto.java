package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Minimales Data Transfer Object für sekundengenaue Lärm-Aggregatdaten.
 * <p>
 * Wird für Live-Ansichten, sehr kurze Zeiträume oder Debugging verwendet.
 * </p>
 * <p>
 * <strong>Design-Ziele:</strong>
 * <ul>
 *   <li>Sehr kleine Payload (nur 4 Felder)</li>
 *   <li>Keine internen Entity-Details werden exponiert</li>
 *   <li>Immutable Record → thread-sicher & klar</li>
 *   <li>Null-Werte werden im JSON nicht ausgegeben</li>
 * </ul>
 * </p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NoiseSecondDto(

        /**
         * Start des 1-Sekunden-Intervalls (UTC).
         * <p>
         * ISO-8601-Format im JSON (z. B. "2026-03-11T14:32:45Z")
         * </p>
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