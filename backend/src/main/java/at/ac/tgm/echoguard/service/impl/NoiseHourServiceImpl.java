package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.NoiseHourDto;
import at.ac.tgm.echoguard.entity.NoiseHourEntity;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.repository.NoiseHourRepository;
import at.ac.tgm.echoguard.service.NoiseHourService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementierung des NoiseHourService.
 * <p>
 * Handhabt Lesezugriffe auf Stunden-Aggregate und Mapping zu DTOs.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Service
public class NoiseHourServiceImpl implements NoiseHourService {

    private static final Logger log = LoggerFactory.getLogger(NoiseHourServiceImpl.class);

    private final NoiseHourRepository repository;
    private final NoiseDataConverter converter;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param repository das Repository für Stunden-Aggregate
     * @param converter der Converter für Entity-zu-DTO-Mapping
     */
    public NoiseHourServiceImpl(NoiseHourRepository repository, NoiseDataConverter converter) {
        this.repository = repository;
        this.converter = converter;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoiseHourDto> findInRange(Instant from, Instant to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Startzeitpunkt muss vor Endzeitpunkt liegen.");
        }
        List<NoiseHourEntity> entities = repository.findByBucketBetweenOrderByBucketAsc(from, to);
        if (entities.isEmpty()) {
            throw new DataNotFoundException("Keine Stunden-Aggregate im Bereich " + from + " bis " + to + " gefunden.");
        }
        return entities.stream()
                .map(converter::toNoiseHourDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NoiseHourDto findLatest() {
        Optional<NoiseHourEntity> entityOpt = repository.findFirstByOrderByBucketDesc();
        return entityOpt.map(converter::toNoiseHourDto)
                .orElseThrow(() -> new DataNotFoundException("Keine Stunden-Aggregate verfügbar."));
    }
}