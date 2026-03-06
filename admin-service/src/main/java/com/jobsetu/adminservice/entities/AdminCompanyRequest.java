package com.jobsetu.adminservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "admin_company_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCompanyRequest {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    private AdminEntity admin;


    private Long companyId;
    private String name;
    private String email;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String industry;
    private String companySize;
    private String foundedYear;
    private String website;
    private String country;
    private String state;
    private String city;
    @Column(columnDefinition = "TEXT")
    private String headquarterLocation;
    @Column(columnDefinition = "TEXT")
    private String registrationDocUrl;
    @Column(columnDefinition = "TEXT")
    private String taxDocUrl;
    private String addressProofUrl;

    @Enumerated(EnumType.STRING)
    private Status status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum Status {
        PENDING,
        ACCEPTED,
        REJECTED
    }
}
