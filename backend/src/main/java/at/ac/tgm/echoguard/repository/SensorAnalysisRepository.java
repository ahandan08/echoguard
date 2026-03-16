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

    List<SensorAnalysisEntity> findByTimeBetweenOrderByTimeAsc(Instant start, Instant end);
}