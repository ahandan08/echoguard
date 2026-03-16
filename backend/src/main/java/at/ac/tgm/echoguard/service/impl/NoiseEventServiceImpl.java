package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.NoiseEventDto;
import at.ac.tgm.echoguard.entity.NoiseEventEntity;
import at.ac.tgm.echoguard.repository.NoiseEventRepository;
import at.ac.tgm.echoguard.service.NoiseEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Implementierung des NoiseEventService.
 * <p>
 * Nutzt das NoiseEventRepository für Abfragen und NoiseDataConverter für DTO-Mapping.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@Service
@RequiredArgsConstructor
public class NoiseEventServiceImpl implements NoiseEventService {

    private final NoiseEventRepository repository;
    private final NoiseDataConverter converter;

    @Override
    public List<NoiseEventDto> findRecent(int limit) {
        return repository.findAllByOrderByStartTimeDesc()
                .stream()
                .limit(limit)
                .map(converter::toDto)
                .toList();
    }

    @Override
    public List<NoiseEventDto> findSince(Instant since) {
        return repository.findByStartTimeAfterOrderByStartTimeDesc(since)
                .stream()
                .map(converter::toDto)
                .toList();
    }

    @Override
    public List<NoiseEventDto> findInRange(Instant start, Instant end) {
        return repository.findByStartTimeBetweenOrderByStartTimeDesc(start, end)
                .stream()
                .map(converter::toDto)
                .toList();
    }

    @Override
    public List<NoiseEventDto> findActiveEvents() {
        return repository.findByEndTimeIsNullOrderByStartTimeDesc()
                .stream()
                .map(converter::toDto)
                .toList();
    }
}