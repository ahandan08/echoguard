package at.ac.tgm.echoguard.service;

import at.ac.tgm.echoguard.dto.DailyNoiseSummaryDto;

import java.time.Instant;
import java.util.List;

/**
 * Service-Interface für tägliche Lärm-Zusammenfassungen (daily_noise_summary).
 *
 * @author Aron Handan
 * @version 1.1
 */
public interface DailyNoiseSummaryService {

    /**
     * Holt die neueste tägliche Zusammenfassung.
     *
     * @return DTO der neuesten Zusammenfassung
     */
    DailyNoiseSummaryDto findLatest();

    /**
     * Holt Zusammenfassungen in einem Zeitbereich.
     *
     * @param start Startzeitpunkt (inklusiv)
     * @param end Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert absteigend
     */
    List<DailyNoiseSummaryDto> findInRange(Instant start, Instant end);
}