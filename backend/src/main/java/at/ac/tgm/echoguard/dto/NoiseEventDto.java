package at.ac.tgm.echoguard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/**
 * Data Transfer Object für registrierte Lärm-Ereignisse / Warnungen (noise_events).
 * <p>
 * - Immutable Record → thread-safe & kompakt
 * - @JsonInclude(NON_NULL) → keine unnötigen null-Felder im JSON
 * - @JsonProperty → snake_case für REST-Standards
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NoiseEventDto(

        @JsonProperty("event_id") Long eventId,

        @JsonProperty("start_time") Instant startTime,

        @JsonProperty("end_time") Instant endTime,

        @JsonProperty("max_db") Double maxDb,

        @JsonProperty("avg_db") Double avgDb

) {
}