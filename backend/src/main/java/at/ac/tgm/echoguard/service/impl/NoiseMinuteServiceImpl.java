package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.NoiseMinuteDto;
import at.ac.tgm.echoguard.entity.NoiseMinuteEntity;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.repository.NoiseMinuteRepository;
import at.ac.tgm.echoguard.service.NoiseMinuteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementierung des NoiseMinuteService.
 * <p>
 * Handhabt Lesezugriffe auf Minuten-Aggregate, Mapping zu DTOs und Recalculation.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Service
public class NoiseMinuteServiceImpl implements NoiseMinuteService {

    private static final Logger log = LoggerFactory.getLogger(NoiseMinuteServiceImpl.class);

    private final NoiseMinuteRepository repository;
    private final NoiseDataConverter converter;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param repository das Repository für Minuten-Aggregate
     * @param converter der Converter für Entity-zu-DTO-Mapping
     */
    public NoiseMinuteServiceImpl(NoiseMinuteRepository repository, NoiseDataConverter converter) {
        this.repository = repository;
        this.converter = converter;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoiseMinuteDto> findInRange(Instant from, Instant to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Startzeitpunkt muss vor Endzeitpunkt liegen.");
        }
        List<NoiseMinuteEntity> entities = repository.findByBucketBetweenOrderByBucketAsc(from, to);
        if (entities.isEmpty()) {
            throw new DataNotFoundException("Keine Minuten-Aggregate im Bereich " + from + " bis " + to + " gefunden.");
        }
        return entities.stream()
                .map(converter::toNoiseMinuteDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NoiseMinuteDto findLatest() {
        Optional<NoiseMinuteEntity> entityOpt = repository.findFirstByOrderByBucketDesc();
        return entityOpt.map(converter::toNoiseMinuteDto)
                .orElseThrow(() -> new DataNotFoundException("Keine Minuten-Aggregate verfügbar."));
    }

}