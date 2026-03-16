package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/**
 * Data Transfer Object für die tägliche Lärm-Zusammenfassung (daily_noise_summary).
 * <p>
 * - Immutable Record → thread-safe und kompakt
 * - @JsonInclude(NON_NULL) → keine unnötigen null-Felder im JSON
 * - snake_case JSON-Namen für REST-Konsistenz
 * - Vollständige Javadoc für Swagger/Scalar-Dokumentation
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DailyNoiseSummaryDto(

        /**
         * Start des Tages-Buckets (UTC, 00:00 Uhr).
         */
        @JsonProperty("bucket") Instant bucket,

        /**
         * Durchschnittlicher Pegel des Tages (dB).
         */
        @JsonProperty("avg_db") Double avgDb,

        /**
         * Höchster Pegel des Tages (dB).
         */
        @JsonProperty("max_db") Double maxDb,

        /**
         * Niedrigster Pegel des Tages (dB).
         */
        @JsonProperty("min_db") Double minDb,

        /**
         * Anzahl der GREEN-Messungen.
         */
        @JsonProperty("green") Long greenCount,

        /**
         * Anzahl der YELLOW-Messungen.
         */
        @JsonProperty("yellow") Long yellowCount,

        /**
         * Anzahl der RED-Messungen.
         */
        @JsonProperty("red") Long redCount,

        /**
         * Anzahl der Alarme.
         */
        @JsonProperty("alarm") Long alarmCount

) {}