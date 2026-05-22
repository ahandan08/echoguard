package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.NoiseDayDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für den Zugriff auf tagesgenaue Aggregatdaten.
 * <p>
 * Bietet Abfragen für Zeitbereiche und neueste Werte.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
public interface NoiseDayService {

    /**
     * Findet alle Tages-Aggregate in einem Zeitbereich und mapped sie zu DTOs.
     *
     * @param from Startzeitpunkt (inklusiv)
     * @param to Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert nach Bucket
     * @throws IllegalArgumentException wenn from nach to liegt
     * @throws DataNotFoundException wenn keine Daten gefunden werden
     */
    List<NoiseDayDto> findInRange(Instant from, Instant to);

    /**
     * Findet die neueste Tages-Aggregation und mapped sie zu einem DTO.
     *
     * @return das DTO der neuesten Aggregation
     * @throws DataNotFoundException wenn keine Daten verfügbar sind
     */
    NoiseDayDto findLatest();
}