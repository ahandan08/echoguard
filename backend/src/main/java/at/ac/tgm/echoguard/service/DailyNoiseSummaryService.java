package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.DailyNoiseSummaryDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für tägliche Lärm-Zusammenfassungen (daily_noise_summary).
 * <p>
 * Bietet ausschließlich lesende Zugriffe auf die automatisch generierten Tagesberichte.
 * Keine Schreiboperationen – die View wird von TimescaleDB befüllt.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
public interface DailyNoiseSummaryService {

    /**
     * Liefert die neueste tägliche Zusammenfassung.
     *
     * @return DTO der neuesten Zusammenfassung
     * @throws DataNotFoundException wenn keine Tagesdaten vorhanden sind
     */
    DailyNoiseSummaryDto findLatest();

    /**
     * Liefert tägliche Zusammenfassungen in einem Zeitbereich.
     *
     * @param start Start des Zeitraums (inklusiv)
     * @param end Ende des Zeitraums (exklusiv)
     * @return Liste der DTOs (sortiert aufsteigend nach bucket)
     * @throws IllegalArgumentException wenn start nach end liegt
     */
    List<DailyNoiseSummaryDto> findInRange(Instant start, Instant end);
}