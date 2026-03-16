package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.SensorAnalysisDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für ML-Analyse-Ergebnisse (sensor_analysis).
 * <p>
 * Bietet ausschließlich lesende Zugriffe auf ML-Ergebnisse, die extern (z. B. ML-Prozess) erzeugt wurden.
 * Keine Schreiboperationen – die Tabelle wird extern befüllt.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
public interface SensorAnalysisService {

    /**
     * Liefert das neueste Analyse-Ergebnis (aktuellster Eintrag).
     *
     * @return DTO des neuesten Ergebnisses
     * @throws DataNotFoundException wenn keine Analyse-Daten vorhanden sind
     */
    SensorAnalysisDto findLatest();

    /**
     * Liefert alle Analyse-Ergebnisse ab einem bestimmten Zeitpunkt.
     *
     * @param since Zeitpunkt, ab dem Ergebnisse berücksichtigt werden (inklusiv)
     * @return Liste der DTOs (sortiert absteigend nach time)
     * @throws IllegalArgumentException wenn since in der Zukunft liegt
     */
    List<SensorAnalysisDto> findSince(Instant since);

    /**
     * Liefert Analyse-Ergebnisse in einem definierten Zeitbereich.
     *
     * @param start Start des Zeitraums (inklusiv)
     * @param end Ende des Zeitraums (exklusiv)
     * @return Liste der DTOs (sortiert absteigend nach time)
     * @throws IllegalArgumentException wenn start nach end liegt
     */
    List<SensorAnalysisDto> findInRange(Instant start, Instant end);

    /**
     * Liefert alle Einträge, bei denen ein Alarm ausgelöst wurde (is_alarm = true).
     *
     * @return Liste der DTOs (sortiert absteigend nach time)
     */
    List<SensorAnalysisDto> findAlarms();
}