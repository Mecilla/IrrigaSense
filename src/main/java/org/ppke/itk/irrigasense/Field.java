package org.ppke.itk.irrigasense;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "fields")
public class Field {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    Farm farm;
    @Column(nullable = false)
    String name;
    @Column(nullable = false)
    String cropType;
    @Column(name = "area_m2", nullable = false)
    double areaM2;
    @Column(nullable = false)
    double thresholdPct;

    protected Field() {}
}
