package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.NoiseSecondDto;
import at.ac.tgm.echoguard.entity.NoiseSecondEntity;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.repository.NoiseSecondRepository;
import at.ac.tgm.echoguard.service.NoiseSecondService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementierung des NoiseSecondService.
 * <p>
 * Handhabt Lesezugriffe auf Sekunden-Aggregate, Mapping zu DTOs und Lückenprüfung.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Service
public class NoiseSecondServiceImpl implements NoiseSecondService {

    private static final Logger log = LoggerFactory.getLogger(NoiseSecondServiceImpl.class);

    private final NoiseSecondRepository repository;
    private final NoiseDataConverter converter;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param repository das Repository für Sekunden-Aggregate
     * @param converter der Converter für Entity-zu-DTO-Mapping
     */
    public NoiseSecondServiceImpl(NoiseSecondRepository repository, NoiseDataConverter converter) {
        this.repository = repository;
        this.converter = converter;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoiseSecondDto> findInRange(Instant from, Instant to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Startzeitpunkt muss vor Endzeitpunkt liegen.");
        }
        List<NoiseSecondEntity> entities = repository.findByBucketBetweenOrderByBucketAsc(from, to);
        if (entities.isEmpty()) {
            throw new DataNotFoundException("Keine Sekunden-Aggregate im Bereich " + from + " bis " + to + " gefunden.");
        }
        return entities.stream()
                .map(converter::toNoiseSecondDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NoiseSecondDto findLatest() {
        Optional<NoiseSecondEntity> entityOpt = repository.findFirstByOrderByBucketDesc();
        return entityOpt.map(converter::toNoiseSecondDto)
                .orElseThrow(() -> new DataNotFoundException("Keine Sekunden-Aggregate verfügbar."));
    }

    @Override
    @Transactional(readOnly = true)
    public void checkForGaps() {
        List<NoiseSecondEntity> lastSamples = repository.findTop300ByOrderByBucketDesc();
        if (lastSamples.size() < 2) {
            log.warn("Nicht genug Samples für Lückenprüfung (mindestens 2 benötigt).");
            return;
        }
        Instant prevBucket = null;
        for (NoiseSecondEntity sample : lastSamples) {
            if (prevBucket != null) {
                Duration gap = Duration.between(sample.getBucket(), prevBucket);
                if (gap.compareTo(Duration.ofSeconds(1)) > 0) { // Toleranz: 1 Sekunde
                    log.warn("Lücke in Sekunden-Daten erkannt: {} Sekunden zwischen {} und {}",
                            gap.getSeconds(), sample.getBucket(), prevBucket);
                }
            }
            prevBucket = sample.getBucket();
        }
        log.info("Lückenprüfung abgeschlossen – keine kritischen Lücken gefunden.");
    }
}