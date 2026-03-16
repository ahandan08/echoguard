package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/**
 * Data Transfer Object für ML-Analyse-Ergebnisse pro Messpunkt (sensor_analysis).
 * <p>
 * - Immutable Record → thread-safe, klar, kein Boilerplate
 * - Nur lesende API-Responses → keine internen Details exponiert
 * - @JsonInclude(NON_NULL) → kompakte JSON (keine unnötigen null-Felder)
 * - @JsonProperty → saubere JSON-Namen (snake_case)
 * </p>
 *
 * @version 1.1
 * @author Aron Handan
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SensorAnalysisDto(

        /**
         * Zeitstempel der Analyse (ISO-8601, z. B. "2026-03-12T15:47:00Z")
         */
        @JsonProperty("time") Instant time,

        /**
         * Analysierter Schallpegel in dB
         */
        @JsonProperty("value") double value,

        /**
         * Klassifizierter Status (GREEN, YELLOW, RED)
         */
        @JsonProperty("status") String status,

        /**
         * Gelber Schwellwert (optional)
         */
        @JsonProperty("threshold_yellow") Double thresholdYellow,

        /**
         * Roter Schwellwert (optional)
         */
        @JsonProperty("threshold_red") Double thresholdRed,

        /**
         * Idealer Referenzwert (optional)
         */
        @JsonProperty("ideal") Double ideal,

        /**
         * Alarm ausgelöst? (true/false)
         */
        @JsonProperty("is_alarm") boolean isAlarm

) { }
