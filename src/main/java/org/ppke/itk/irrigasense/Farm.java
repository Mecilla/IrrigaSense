package org.ppke.itk.irrigasense;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "farms")
public class Farm {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    AppUser owner;
    @Column(nullable = false)
    String name;
    @Column(nullable = false)
    String location;

    protected Farm() {}
}
