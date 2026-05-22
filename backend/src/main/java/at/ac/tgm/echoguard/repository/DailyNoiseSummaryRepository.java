package at.ac.tgm.echoguard.repository;

import at.ac.tgm.echoguard.entity.DailyNoiseSummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository für tägliche Lärm-Zusammenfassungen (daily_noise_summary).
 *
 * @author Aron Handan
 * @version 1.1
 */
@Repository
public interface DailyNoiseSummaryRepository extends JpaRepository<DailyNoiseSummaryEntity, Instant> {

    Optional<DailyNoiseSummaryEntity> findFirstByOrderByBucketDesc();

    List<DailyNoiseSummaryEntity> findByBucketBetweenOrderByBucketAsc(Instant start, Instant end);
}