package at.ac.tgm.echoguard.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;

/**
 * Zentraler Global Exception Handler für REST-Endpunkte.
 * <p>
 * Fängt alle Exceptions ab und gibt konsistente, lesbare JSON-Fehlerantworten zurück.
 * Loggt schwere Fehler für Debugging.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Behandelt DataNotFoundException (404 Not Found).
     *
     * @param ex      die geworfene Exception
     * @param request der aktuelle Request-Kontext
     * @return ResponseEntity mit ErrorResponse und 404-Status
     */
    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDataNotFound(
            DataNotFoundException ex,
            WebRequest request) {

        log.info("DataNotFoundException: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                Instant.now()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    /**
     * Behandelt IllegalArgumentException (400 Bad Request).
     * Wird z. B. bei falschen Zeitbereichen (from > to) geworfen.
     *
     * @param ex      die geworfene Exception
     * @param request der aktuelle Request-Kontext
     * @return ResponseEntity mit ErrorResponse und 400-Status
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            WebRequest request) {

        log.warn("IllegalArgumentException: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                Instant.now()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Fängt alle unerwarteten Exceptions ab (500 Internal Server Error).
     * Loggt den vollen Stacktrace für Debugging.
     *
     * @param ex      die geworfene Exception
     * @param request der aktuelle Request-Kontext
     * @return ResponseEntity mit generischer Fehlermeldung und 500-Status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(
            Exception ex,
            WebRequest request) {

        log.error("Unerwarteter Fehler", ex);
        ErrorResponse error = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Ein unerwarteter Fehler ist aufgetreten. Bitte später erneut versuchen.",
                Instant.now()
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}