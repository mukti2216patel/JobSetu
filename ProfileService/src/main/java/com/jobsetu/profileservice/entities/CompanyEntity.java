package com.jobsetu.profileservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "companies",
        indexes = {
                @Index(name = "idx_company_name", columnList = "name"),
                @Index(name = "idx_company_verified", columnList = "is_verified")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* Basic Info */
    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 100)
    private String industry;

    @Column(length = 50)
    private String companySize; // 1-10, 11-50, 51-200 etc.

    @Column(length = 200)
    private String website;

    /* Branding */
    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "banner_url")
    private String bannerUrl;

    /* Location */
    private String country;
    private String state;
    private String city;

    @Column(name = "headquarter_location")
    private String headquarterLocation;

    /* Verification */
    @Column(name = "is_verified")
    private Boolean isVerified = false;

    private String verificationReason;

    /* Audit */
    @CreationTimestamp
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    private OffsetDateTime updatedAt;
}
