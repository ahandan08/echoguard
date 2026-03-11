package at.ac.tgm.echoguard.repository;

import at.ac.tgm.echoguard.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository für sekundengenaue Aggregatdaten (noise_seconds).
 *
 * @author Aron Handan
 * @version 1.0
 */
@Repository
public interface NoiseSecondRepository extends JpaRepository<NoiseSecondEntity, Instant> {

    // Neueste Sekunde
    Optional<NoiseSecondEntity> findFirstByOrderByBucketDesc();

    // Zeitbereich (meist sehr kurz – z. B. letzte 5–10 Minuten)
    List<NoiseSecondEntity> findByBucketBetweenOrderByBucketAsc(
            Instant start,
            Instant end);

    // Letzte N Sekunden (für sehr hochaufgelöste Live-Ansicht)
    List<NoiseSecondEntity> findTop300ByOrderByBucketDesc();   // ~5 Minuten
}
