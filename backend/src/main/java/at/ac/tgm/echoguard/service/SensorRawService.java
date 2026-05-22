package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.SensorRawDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für den Zugriff auf Roh-Sensordaten.
 * <p>
 * Bietet Abfragen für Zeitbereiche, neueste Werte und Validierung der Sampling-Rate.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
public interface SensorRawService {

    /**
     * Findet alle Rohdaten in einem Zeitbereich und mapped sie zu DTOs.
     *
     * @param from Startzeitpunkt (inklusiv)
     * @param to Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert nach Timestamp
     * @throws IllegalArgumentException wenn from nach to liegt
     * @throws DataNotFoundException wenn keine Daten gefunden werden
     */
    List<SensorRawDto> findInRange(Instant from, Instant to);

    /**
     * Findet die neueste Rohmessung und mapped sie zu einem DTO.
     *
     * @return das DTO der neuesten Messung
     * @throws DataNotFoundException wenn keine Daten verfügbar sind
     */
    SensorRawDto findLatest();

    /**
     * Validiert die Sampling-Rate der letzten Samples auf Lücken.
     * <p>
     * Loggt Warnings bei Lücken >5 Sekunden, informiert bei Erfolg.
     * </p>
     */
    void validateSampleRate();
}