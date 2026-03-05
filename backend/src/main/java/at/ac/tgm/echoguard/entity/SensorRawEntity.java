package at.ac.tgm.echoguard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Table(name = "sensor_data")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SensorRawEntity {

    @Id
    @Column(name = "time", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant timestamp;

    @Column(name = "value", nullable = false)
    private Double value;

    @Column(name = "host", columnDefinition = "TEXT", nullable = false)
    private String host;

    @Column(name = "topic", columnDefinition = "TEXT", nullable = false)
    private String topic;
}
