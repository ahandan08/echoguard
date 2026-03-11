package at.ac.tgm.echoguard.repository;

import at.ac.tgm.echoguard.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository für tagesgenaue Aggregatdaten (noise_days).
 *
 * @author Aron Handan
 * @version 1.0
 */
@Repository
public interface NoiseDayRepository extends JpaRepository<NoiseDayEntity, Instant> {

    // Neuester Tag
    Optional<NoiseDayEntity> findFirstByOrderByBucketDesc();

    // Zeitbereich
    List<NoiseDayEntity> findByBucketBetweenOrderByBucketAsc(
            Instant start,
            Instant end);

    @Query("SELECT AVG(e.avgDb) FROM NoiseDayEntity e " +
            "WHERE e.bucket >= :start AND e.bucket < :end")
    Double findAverageDays(@Param("start") Instant start,
                           @Param("end") Instant end);
}