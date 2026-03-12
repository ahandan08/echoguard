package at.ac.tgm.echoguard.exception;

import java.time.Instant;

/**
 * Standard-Fehlerantwort für alle REST-Fehler.
 *
 * @author Aron Handan
 * @version 1.0
 */
public record ErrorResponse(
        int status,
        String message,
        Instant timestamp
) {
}