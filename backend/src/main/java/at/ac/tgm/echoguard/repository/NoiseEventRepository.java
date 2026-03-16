package at.ac.tgm.echoguard.repository;

import at.ac.tgm.echoguard.entity.NoiseEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository für Lärm-Ereignisse / Alarme (noise_events).
 *
 * @author Aron Handan
 * @version 1.1
 */
@Repository
public interface NoiseEventRepository extends JpaRepository<NoiseEventEntity, Long> {

    List<NoiseEventEntity> findAllByOrderByStartTimeDesc();

    List<NoiseEventEntity> findByStartTimeAfterOrderByStartTimeDesc(Instant since);

    List<NoiseEventEntity> findByStartTimeBetweenOrderByStartTimeDesc(Instant start, Instant end);

    List<NoiseEventEntity> findByEndTimeIsNullOrderByStartTimeDesc();
}