package com.jobsetu.authuserservice.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
@Entity
@Table(name = "users", indexes = {
        @Index(name = "index_email", columnList = "email")
})
@Data
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 50)
    private String firstName;

    @Column( length = 50)
    private String lastName;

    @Column(length = 20)
    private String phoneNumber;

    @Column(length = 100)
    private String country;

    @Column(length = 100)
    private String state;

    @Column(length = 10)
    private String phoneCode; // +91, +1, etc.

    @Column(length = 100)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @CreationTimestamp
    private OffsetDateTime createdAt;

    private OffsetDateTime lastActiveAt;

    private boolean deleted = false;

    @UpdateTimestamp
    private OffsetDateTime updatedAt;
}
