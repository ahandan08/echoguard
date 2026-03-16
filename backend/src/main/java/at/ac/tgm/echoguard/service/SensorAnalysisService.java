package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.SensorAnalysisDto;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für ML-Analyse-Ergebnisse (sensor_analysis).
 *
 * @author Aron Handan
 * @version 1.1
 */
public interface SensorAnalysisService {

    /**
     * Holt das neueste Analyse-Ergebnis.
     *
     * @return DTO des neuesten Eintrags
     */
    SensorAnalysisDto findLatest();

    /**
     * Holt alle Analyse-Ergebnisse seit einem Zeitpunkt.
     *
     * @param since ab diesem Zeitpunkt (inklusiv)
     * @return Liste der DTOs, sortiert absteigend
     */
    List<SensorAnalysisDto> findSince(Instant since);

    /**
     * Holt Analyse-Ergebnisse in einem Zeitbereich.
     *
     * @param start Startzeitpunkt (inklusiv)
     * @param end Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert absteigend
     */
    List<SensorAnalysisDto> findInRange(Instant start, Instant end);

    /**
     * Holt alle aktuellen Alarme (is_alarm = true).
     *
     * @return Liste der DTOs
     */
    List<SensorAnalysisDto> findAlarms();
}