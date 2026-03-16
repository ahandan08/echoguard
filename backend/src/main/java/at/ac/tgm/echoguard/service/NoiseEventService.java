package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.NoiseEventDto;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für Lärm-Ereignisse und Alarme (noise_events).
 * <p>
 * Bietet ausschließlich lesende Zugriffe auf Ereignisse, die durch externe Prozesse (z. B. Alarm-Trigger oder ML) erzeugt wurden.
 * Keine Schreiboperationen – die Tabelle wird extern befüllt.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
public interface NoiseEventService {

    /**
     * Liefert die neuesten Lärm-Ereignisse, sortiert absteigend nach Startzeit.
     *
     * @param limit maximale Anzahl zurückzugebender Ereignisse (muss > 0 sein)
     * @return Liste der DTOs (sortiert absteigend nach startTime)
     */
    List<NoiseEventDto> findRecent(int limit);

    /**
     * Liefert alle Ereignisse, die nach einem bestimmten Zeitpunkt gestartet wurden.
     *
     * @param since Zeitpunkt, ab dem Ereignisse berücksichtigt werden (inklusiv)
     * @return Liste der DTOs (sortiert absteigend nach startTime)
     * @throws IllegalArgumentException wenn since in der Zukunft liegt
     */
    List<NoiseEventDto> findSince(Instant since);

    /**
     * Liefert alle Ereignisse in einem definierten Zeitbereich.
     *
     * @param start Start des Zeitraums (inklusiv)
     * @param end Ende des Zeitraums (exklusiv)
     * @return Liste der DTOs (sortiert absteigend nach startTime)
     * @throws IllegalArgumentException wenn start nach end liegt
     */
    List<NoiseEventDto> findInRange(Instant start, Instant end);

    /**
     * Liefert alle noch offenen (aktiven) Ereignisse, bei denen end_time null ist.
     *
     * @return Liste der DTOs (sortiert absteigend nach startTime)
     */
    List<NoiseEventDto> findActiveEvents();
}