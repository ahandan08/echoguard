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
 * Repository für minutengenaue Aggregatdaten (noise_minutes).
 *
 * @author Aron Handan
 * @version 1.0
 */
@Repository
public interface NoiseMinuteRepository extends JpaRepository<NoiseMinuteEntity, Instant> {

    // Neueste Minute
    Optional<NoiseMinuteEntity> findFirstByOrderByBucketDesc();

    // Zeitbereich
    List<NoiseMinuteEntity> findByBucketBetweenOrderByBucketAsc(
            Instant start,
            Instant end);

    // Durchschnitt der letzten Minute
    @Query("SELECT AVG(e.avgDb) FROM NoiseMinuteEntity e " +
            "WHERE e.bucket >= :start AND e.bucket < :end")
    Double findAverageLastMinutes(@Param("start") Instant start, @Param("end") Instant end);
}
