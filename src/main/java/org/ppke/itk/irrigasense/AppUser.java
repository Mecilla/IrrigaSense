package org.ppke.itk.irrigasense;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false)
    String email;
    @Column(nullable = false)
    String passwordHash;
    @Column(nullable = false)
    String role;

    protected AppUser() {}
}
