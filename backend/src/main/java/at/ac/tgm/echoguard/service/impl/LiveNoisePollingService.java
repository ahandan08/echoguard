package at.ac.tgm.echoguard.service.impl;

import at.ac.tgm.echoguard.converter.NoiseDataConverter;
import at.ac.tgm.echoguard.dto.SensorRawDto;
import at.ac.tgm.echoguard.entity.SensorRawEntity;
import at.ac.tgm.echoguard.repository.SensorRawRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

/**
 * Polling-Service für WebSocket-Push von neuen Rohwerten.
 * Prüft alle 500 ms auf neuen Wert und pusht nur bei Änderung.
 *
 * @author Aron Handan
 * @version 1.0
 */
@Service
public class LiveNoisePollingService {

    private static final Logger log = LoggerFactory.getLogger(LiveNoisePollingService.class);

    private final SensorRawRepository repository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NoiseDataConverter converter;

    private Instant lastPushedTimestamp = Instant.EPOCH;

    public LiveNoisePollingService(
            SensorRawRepository repository,
            SimpMessagingTemplate messagingTemplate,
            NoiseDataConverter converter) {
        this.repository = repository;
        this.messagingTemplate = messagingTemplate;
        this.converter = converter;
    }

    @Scheduled(fixedRate = 100)  // alle 500 ms
    public void pollAndPush() {
        Optional<SensorRawEntity> latestOpt = repository.findFirstByOrderByTimestampDesc();
        if (latestOpt.isPresent()) {
            SensorRawEntity latest = latestOpt.get();
            if (latest.getTimestamp().isAfter(lastPushedTimestamp)) {
                SensorRawDto dto = converter.toSensorRawDto(latest);
                messagingTemplate.convertAndSend("/topic/sensor-raw", dto);
                lastPushedTimestamp = latest.getTimestamp();
                log.debug("Polled & pushed new value: {} dB um {}", dto.value(), dto.timestamp());
            }
        }
    }
}