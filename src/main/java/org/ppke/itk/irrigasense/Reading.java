package org.ppke.itk.irrigasense;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "readings")
public class Reading {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    Sensor sensor;
    @Column(nullable = false)
    double moisturePct;
    @Column(nullable = false)
    Instant recordedAt;

    protected Reading() {}
}
