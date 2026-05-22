package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.SensorAnalysisDto;
import at.ac.tgm.echoguard.repository.SensorAnalysisRepository;
import at.ac.tgm.echoguard.service.SensorAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Implementierung des SensorAnalysisService.
 *
 * @author Aron Handan
 * @version 1.1
 */
@Service
@RequiredArgsConstructor
public class SensorAnalysisServiceImpl implements SensorAnalysisService {

    private final SensorAnalysisRepository repository;
    private final NoiseDataConverter converter;

    @Override
    public SensorAnalysisDto findLatest() {
        return repository.findFirstByOrderByTimeDesc()
                .map(converter::toSensorAnalysisDto)
                .orElse(null);
    }

    @Override
    public List<SensorAnalysisDto> findSince(Instant since) {
        return repository.findByTimeAfterOrderByTimeDesc(since)
                .stream()
                .map(converter::toSensorAnalysisDto)
                .toList();
    }

    @Override
    public List<SensorAnalysisDto> findInRange(Instant start, Instant end) {
        return repository.findByTimeBetweenOrderByTimeDesc(start, end)
                .stream()
                .map(converter::toSensorAnalysisDto)
                .toList();
    }

    @Override
    public List<SensorAnalysisDto> findAlarms() {
        return repository.findByIsAlarmTrueOrderByTimeDesc()
                .stream()
                .map(converter::toSensorAnalysisDto)
                .toList();
    }
}