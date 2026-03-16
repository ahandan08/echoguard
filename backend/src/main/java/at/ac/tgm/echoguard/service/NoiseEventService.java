package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.NoiseEventDto;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für Lärm-Ereignisse und Alarme (noise_events).
 * <p>
 * Bietet Methoden zum Abrufen von Ereignissen nach Zeitraum, Neueste oder aktiven Alarme.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
public interface NoiseEventService {

    /**
     * Holt die neuesten Ereignisse (sortiert absteigend nach Startzeit).
     *
     * @param limit maximale Anzahl der zurückzugebenden Ereignisse
     * @return Liste der DTOs
     */
    List<NoiseEventDto> findRecent(int limit);

    /**
     * Holt alle Ereignisse seit einem bestimmten Zeitpunkt.
     *
     * @param since ab diesem Zeitpunkt (inklusiv)
     * @return Liste der DTOs, sortiert absteigend
     */
    List<NoiseEventDto> findSince(Instant since);

    /**
     * Holt Ereignisse in einem Zeitbereich.
     *
     * @param start Startzeitpunkt (inklusiv)
     * @param end Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert absteigend
     */
    List<NoiseEventDto> findInRange(Instant start, Instant end);

    /**
     * Holt alle noch offenen Ereignisse (end_time ist null).
     *
     * @return Liste der aktiven Ereignisse
     */
    List<NoiseEventDto> findActiveEvents();
}