package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.DailyNoiseSummaryDto;
import at.ac.tgm.echoguard.repository.DailyNoiseSummaryRepository;
import at.ac.tgm.echoguard.service.DailyNoiseSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Implementierung des DailyNoiseSummaryService.
 *
 * @author Aron Handan
 * @version 1.1
 */
@Service
@RequiredArgsConstructor
public class DailyNoiseSummaryServiceImpl implements DailyNoiseSummaryService {

    private final DailyNoiseSummaryRepository repository;
    private final NoiseDataConverter converter;

    @Override
    public DailyNoiseSummaryDto findLatest() {
        return repository.findFirstByOrderByBucketDesc()
                .map(converter::toDailySummaryDto)
                .orElse(null);
    }

    @Override
    public List<DailyNoiseSummaryDto> findInRange(Instant start, Instant end) {
        return repository.findByBucketBetweenOrderByBucketAsc(start, end)
                .stream()
                .map(converter::toDailySummaryDto)
                .toList();
    }
}