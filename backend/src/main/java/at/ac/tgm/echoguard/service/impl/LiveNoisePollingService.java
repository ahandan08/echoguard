package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.SensorAnalysisDto;
import at.ac.tgm.echoguard.dto.SensorRawDto;
import at.ac.tgm.echoguard.entity.SensorAnalysisEntity;
import at.ac.tgm.echoguard.entity.SensorRawEntity;
import at.ac.tgm.echoguard.repository.SensorAnalysisRepository;
import at.ac.tgm.echoguard.repository.SensorRawRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class LiveNoisePollingService {

    private static final Logger log = LoggerFactory.getLogger(LiveNoisePollingService.class);

    private final SensorRawRepository rawRepository;
    private final SensorAnalysisRepository analysisRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NoiseDataConverter converter;

    private volatile Instant lastPushedRawTimestamp = Instant.EPOCH;
    private volatile Instant lastPushedAnalysisTimestamp = Instant.EPOCH;

    public LiveNoisePollingService(
            SensorRawRepository rawRepository,
            SensorAnalysisRepository analysisRepository,
            SimpMessagingTemplate messagingTemplate,
            NoiseDataConverter converter) {
        this.rawRepository = rawRepository;
        this.analysisRepository = analysisRepository;
        this.messagingTemplate = messagingTemplate;
        this.converter = converter;
    }

    @Scheduled(fixedDelayString = "${echoguard.live.poll-interval-ms:25}")
    @Transactional(readOnly = true)
    public void pollAndPush() {
        pushLatestRawValue();
        pushLatestAnalysisValue();
    }

    private void pushLatestRawValue() {
        Optional<SensorRawEntity> latestOpt =
                rawRepository.findFirstByTimestampAfterOrderByTimestampDesc(lastPushedRawTimestamp);

        latestOpt.ifPresent(latest -> {
            SensorRawDto dto = converter.toSensorRawDto(latest);
            messagingTemplate.convertAndSend("/topic/sensor-raw", dto);
            lastPushedRawTimestamp = latest.getTimestamp();
            log.trace("Live raw push: {} dB at {}", dto.value(), dto.timestamp());
        });
    }

    private void pushLatestAnalysisValue() {
        Optional<SensorAnalysisEntity> latestOpt =
                analysisRepository.findFirstByTimeAfterOrderByTimeDesc(lastPushedAnalysisTimestamp);

        latestOpt.ifPresent(latest -> {
            SensorAnalysisDto dto = converter.toSensorAnalysisDto(latest);
            messagingTemplate.convertAndSend("/topic/sensor-analysis", dto);
            lastPushedAnalysisTimestamp = latest.getTime();
            log.trace("Live analysis push: {} dB / {} at {}", dto.value(), dto.status(), dto.time());
        });
    }
}
