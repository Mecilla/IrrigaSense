package org.ppke.itk.irrigasense;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "sensors")
public class Sensor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    Field field;
    @Column(nullable = false)
    String code;
    @Column(nullable = false)
    boolean active;

    protected Sensor() {}
}
