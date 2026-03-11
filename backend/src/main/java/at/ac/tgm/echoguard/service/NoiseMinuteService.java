package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.NoiseMinuteDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für den Zugriff auf minutengenaue Aggregatdaten.
 * <p>
 * Bietet Abfragen für Zeitbereiche und neueste Werte.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
public interface NoiseMinuteService {

    /**
     * Findet alle Minuten-Aggregate in einem Zeitbereich und mapped sie zu DTOs.
     *
     * @param from Startzeitpunkt (inklusiv)
     * @param to Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert nach Bucket
     * @throws IllegalArgumentException wenn from nach to liegt
     * @throws DataNotFoundException wenn keine Daten gefunden werden
     */
    List<NoiseMinuteDto> findInRange(Instant from, Instant to);

    /**
     * Findet die neueste Minuten-Aggregation und mapped sie zu einem DTO.
     *
     * @return das DTO der neuesten Aggregation
     * @throws DataNotFoundException wenn keine Daten verfügbar sind
     */
    NoiseMinuteDto findLatest();

}