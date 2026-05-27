package at.ac.tgm.echoguard.repository;

import at.ac.tgm.echoguard.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository für Rohdaten-Messwerte (sensor_data).
 *
 * @author Aron Handan
 * @version 1.0
 */
@Repository
public interface SensorRawRepository extends JpaRepository<SensorRawEntity, Instant> {

    // Neueste Messung insgesamt
    Optional<SensorRawEntity> findFirstByOrderByTimestampDesc();

    // Neueste Messung, die seit dem letzten WebSocket-Push dazugekommen ist
    Optional<SensorRawEntity> findFirstByTimestampAfterOrderByTimestampDesc(Instant timestamp);

    // Messungen in einem Zeitfenster
    List<SensorRawEntity> findByTimestampBetweenOrderByTimestampAsc(
            Instant from,
            Instant to);

    // Letzte N Werte
    List<SensorRawEntity> findTopByOrderByTimestampDesc();
}
