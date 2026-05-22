package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.NoiseDayDto;
import at.ac.tgm.echoguard.entity.NoiseDayEntity;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.repository.NoiseDayRepository;
import at.ac.tgm.echoguard.service.NoiseDayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementierung des NoiseDayService.
 * <p>
 * Handhabt Lesezugriffe auf Tages-Aggregate und Mapping zu DTOs.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Service
public class NoiseDayServiceImpl implements NoiseDayService {

    private static final Logger log = LoggerFactory.getLogger(NoiseDayServiceImpl.class);

    private final NoiseDayRepository repository;
    private final NoiseDataConverter converter;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param repository das Repository für Tages-Aggregate
     * @param converter der Converter für Entity-zu-DTO-Mapping
     */
    public NoiseDayServiceImpl(NoiseDayRepository repository, NoiseDataConverter converter) {
        this.repository = repository;
        this.converter = converter;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoiseDayDto> findInRange(Instant from, Instant to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Startzeitpunkt muss vor Endzeitpunkt liegen.");
        }
        List<NoiseDayEntity> entities = repository.findByBucketBetweenOrderByBucketAsc(from, to);
        if (entities.isEmpty()) {
            throw new DataNotFoundException("Keine Tages-Aggregate im Bereich " + from + " bis " + to + " gefunden.");
        }
        return entities.stream()
                .map(converter::toNoiseDayDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NoiseDayDto findLatest() {
        Optional<NoiseDayEntity> entityOpt = repository.findFirstByOrderByBucketDesc();
        return entityOpt.map(converter::toNoiseDayDto)
                .orElseThrow(() -> new DataNotFoundException("Keine Tages-Aggregate verfügbar."));
    }
}