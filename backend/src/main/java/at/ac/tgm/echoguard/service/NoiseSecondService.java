package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.NoiseSecondDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für den Zugriff auf sekundengenaue Aggregatdaten.
 * <p>
 * Bietet Abfragen für Zeitbereiche und neueste Werte.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
public interface NoiseSecondService {

    /**
     * Findet alle Sekunden-Aggregate in einem Zeitbereich und mapped sie zu DTOs.
     *
     * @param from Startzeitpunkt (inklusiv)
     * @param to Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert nach Bucket
     * @throws IllegalArgumentException wenn from nach to liegt
     * @throws DataNotFoundException wenn keine Daten gefunden werden
     */
    List<NoiseSecondDto> findInRange(Instant from, Instant to);

    /**
     * Findet die neueste Sekunden-Aggregation und mapped sie zu einem DTO.
     *
     * @return das DTO der neuesten Aggregation
     * @throws DataNotFoundException wenn keine Daten verfügbar sind
     */
    NoiseSecondDto findLatest();

    /**
     * Überprüft auf Lücken in den Sekunden-Daten.
     * <p>
     * Loggt Warnings bei fehlenden Buckets.
     * </p>
     */
    void checkForGaps();
}