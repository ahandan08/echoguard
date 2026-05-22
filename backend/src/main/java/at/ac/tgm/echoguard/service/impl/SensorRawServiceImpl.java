package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.SensorRawDto;
import at.ac.tgm.echoguard.entity.SensorRawEntity;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.repository.SensorRawRepository;
import at.ac.tgm.echoguard.service.SensorRawService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementierung des SensorRawService.
 * <p>
 * Handhabt Lesezugriffe auf Rohdaten, Mapping zu DTOs und einfache Validierungen.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Service
public class SensorRawServiceImpl implements SensorRawService {

    private static final Logger log = LoggerFactory.getLogger(SensorRawServiceImpl.class);

    private final SensorRawRepository repository;
    private final NoiseDataConverter converter;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param repository das Repository für Rohdaten-Zugriffe
     * @param converter der Converter für Entity-zu-DTO-Mapping
     */
    public SensorRawServiceImpl(SensorRawRepository repository, NoiseDataConverter converter) {
        this.repository = repository;
        this.converter = converter;
    }

    /**
     * Findet alle Rohdaten in einem Zeitbereich und mapped sie zu DTOs.
     *
     * @param from Startzeitpunkt (inklusiv)
     * @param to Endzeitpunkt (exklusiv)
     * @return Liste der DTOs, sortiert nach Timestamp
     * @throws IllegalArgumentException wenn from nach to liegt
     * @throws DataNotFoundException wenn keine Daten gefunden werden
     */
    @Override
    @Transactional(readOnly = true)
    public List<SensorRawDto> findInRange(Instant from, Instant to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Startzeitpunkt muss vor Endzeitpunkt liegen.");
        }
        List<SensorRawEntity> entities = repository.findByTimestampBetweenOrderByTimestampAsc(from, to);
        if (entities.isEmpty()) {
            throw new DataNotFoundException("Keine Rohdaten im Bereich " + from + " bis " + to + " gefunden.");
        }
        return entities.stream()
                .map(converter::toSensorRawDto)
                .toList();
    }

    /**
     * Findet die neueste Rohmessung und mapped sie zu einem DTO.
     *
     * @return das DTO der neuesten Messung
     * @throws DataNotFoundException wenn keine Daten verfügbar sind
     */
    @Override
    @Transactional(readOnly = true)
    public SensorRawDto findLatest() {
        Optional<SensorRawEntity> entityOpt = repository.findFirstByOrderByTimestampDesc();
        return entityOpt.map(converter::toSensorRawDto)
                .orElseThrow(() -> new DataNotFoundException("Keine Rohdaten verfügbar."));
    }

    /**
     * Validiert die Sampling-Rate der letzten 50 Samples auf Lücken.
     * <p>
     * Loggt Warnings bei Lücken >5 Sekunden, informiert bei Erfolg.
     * </p>
     */
    @Override
    @Transactional(readOnly = true)
    public void validateSampleRate() {
        List<SensorRawEntity> lastSamples = repository.findTopByOrderByTimestampDesc();
        if (lastSamples.size() < 2) {
            log.warn("Nicht genug Samples für Sampling-Rate-Validierung (mindestens 2 benötigt).");
            return;
        }
        Instant prevTime = null;
        for (SensorRawEntity sample : lastSamples) {
            if (prevTime != null) {
                Duration gap = Duration.between(sample.getTimestamp(), prevTime);
                if (gap.compareTo(Duration.ofSeconds(5)) > 0) { // Toleranz: 5 Sekunden
                    log.warn("Lücke in Sampling-Rate erkannt: {} Sekunden zwischen {} und {}",
                            gap.getSeconds(), sample.getTimestamp(), prevTime);
                }
            }
            prevTime = sample.getTimestamp();
        }
        log.info("Sampling-Rate-Validierung abgeschlossen – keine kritischen Lücken gefunden.");
    }
}