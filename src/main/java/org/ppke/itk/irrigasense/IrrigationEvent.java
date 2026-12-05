package org.ppke.itk.irrigasense;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "irrigation_events")
public class IrrigationEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    Field field;
    @Column(nullable = false)
    Instant startedAt;
    @Column(nullable = false)
    int durationMin;
    @Column(nullable = false)
    String status;

    protected IrrigationEvent() {}
}
