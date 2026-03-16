package at.ac.tgm.echoguard.converter;

import at.ac.tgm.echoguard.dto.*;
import at.ac.tgm.echoguard.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct Mapper zur Konvertierung von Entity-Objekten in DTOs.
 * <p>
 * Dieser Mapper dient ausschließlich der Transformation von internen JPA-Entities
 * in frontend-sichere, minimale DTOs.
 * </p>
 *
 * <p><strong>Wichtige Merkmale:</strong></p>
 * <ul>
 *   <li>componentModel = "spring" → wird als Spring Bean erzeugt</li>
 *   <li>Keine unbeabsichtigten Feld-Mappings (unmappedTargetPolicy = IGNORE)</li>
 *   <li>Direkte 1:1-Mappings – keine komplexen Transformationen nötig</li>
 * </ul>
 *
 * @version 1.1
 * @author Aron Handan
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface NoiseDataConverter {

    /**
     * Konvertiert ein Rohdaten-Entity in das entsprechende DTO.
     *
     * @param entity Rohdaten-Entity aus der Tabelle sensor_data
     * @return minimales DTO für die API-Antwort
     */
    SensorRawDto toDto(SensorRawEntity entity);

    /**
     * Konvertiert ein Sekunden-Aggregat-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der noise_seconds Materialized View
     * @return DTO für sekundengenaue Aggregatdaten
     */
    NoiseSecondDto toDto(NoiseSecondEntity entity);

    /**
     * Konvertiert ein Minuten-Aggregat-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der noise_minutes Materialized View
     * @return DTO für minutengenaue Aggregatdaten
     */
    NoiseMinuteDto toDto(NoiseMinuteEntity entity);

    /**
     * Konvertiert ein Stunden-Aggregat-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der noise_hours Materialized View
     * @return DTO für stündliche Aggregatdaten
     */
    NoiseHourDto toDto(NoiseHourEntity entity);

    /**
     * Konvertiert ein Tages-Aggregat-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der noise_days Materialized View
     * @return DTO für tagesgenaue Aggregatdaten
     */
    NoiseDayDto toDto(NoiseDayEntity entity);

    /**
     * Konvertiert ein ML-Analyse-Ergebnis-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der Tabelle sensor_analysis
     * @return DTO für ML-basierte Status- und Schwellwert-Informationen
     */
    SensorAnalysisDto toDto(SensorAnalysisEntity entity);

    /**
     * Konvertiert ein Lärm-Ereignis-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der Tabelle noise_events
     * @return DTO für Ereignis-Details (Start/Ende, Max/Avg dB)
     */
    NoiseEventDto toDto(NoiseEventEntity entity);

    /**
     * Konvertiert eine tägliche Zusammenfassung-Entity in das entsprechende DTO.
     *
     * @param entity Entity aus der Materialized View daily_noise_summary
     * @return DTO für tägliche Übersicht (Pegel + Status-Verteilung + Alarme)
     */
    DailyNoiseSummaryDto toDto(DailyNoiseSummaryEntity entity);

}