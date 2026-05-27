package at.ac.tgm.echoguard.repository;

import at.ac.tgm.echoguard.entity.SensorAnalysisEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository für ML-Analyse-Ergebnisse (sensor_analysis).
 *
 * @author Aron Handan
 * @version 1.1
 */
@Repository
public interface SensorAnalysisRepository extends JpaRepository<SensorAnalysisEntity, Instant> {

    Optional<SensorAnalysisEntity> findFirstByOrderByTimeDesc();

    Optional<SensorAnalysisEntity> findFirstByTimeAfterOrderByTimeDesc(Instant time);

    List<SensorAnalysisEntity> findByTimeBetweenOrderByTimeDesc(Instant start, Instant end);

    List<SensorAnalysisEntity> findByTimeAfterOrderByTimeDesc(Instant since);

    List<SensorAnalysisEntity> findByIsAlarmTrueOrderByTimeDesc();
}
