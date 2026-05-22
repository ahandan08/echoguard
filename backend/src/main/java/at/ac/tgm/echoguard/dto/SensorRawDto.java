package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Data Transfer Object für die Übertragung einzelner Roh-Messwerte an das Frontend.
 * <p>
 * <strong>Design-Ziele:</strong>
 * <ul>
 *   <li>Minimale Payload (nur wirklich benötigte Felder)</li>
 *   <li>Keine internen Entity-Details (keine JPA-Metadaten, keine Sensitivdaten)</li>
 *   <li>Immutable (Record) → thread-sicher & klar lesbar</li>
 *   <li>Null-Werte werden im JSON nicht ausgegeben (@JsonInclude)</li>
 * </ul>
 * </p>
 * <p>
 * Wird vor allem für Live-Ansichten, letzte Werte oder Debugging verwendet.
 * </p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SensorRawDto(

        /**
         * Zeitpunkt der Messung (UTC).
         * <p>
         * ISO-8601-Format im JSON (z. B. "2026-03-11T14:32:45Z")
         * </p>
         */
        Instant timestamp,

        /**
         * Schallpegel in dB.
         */
        double value,

        /**
         * Sensor-/Raum-Bezeichner (nur gesendet, wenn relevant / vorhanden).
         */
        String host,

        /**
         * Messkanal / Mikrofon-Bezeichner (nur gesendet, wenn relevant).
         */
        String topic

) { }