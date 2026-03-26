package com.jobsetu.profileservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.OffsetDateTime;

@Entity
@Table(name = "companies")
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

    private Integer jobCount=0;

    @Column(length = 50)
    private String companySize;

    @Column(length = 200)
    private String website;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "banner_url")
    private String bannerUrl;

    private String country;
    private String foundedYear;
    private String state;
    private String city;

    @Column(name = "headquarter_location")
    private String headquarterLocation;

    private String verificationReason;

    @Column(name = "registration_doc_url" , columnDefinition = "TEXT")
    private String registrationDocUrl;

    @Column(name = "tax_doc_url" , columnDefinition = "TEXT")
    private String taxDocUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", length = 20)
    private CompanyStatus verificationStatus = CompanyStatus.PENDING;

    @Column(name = "address_proof_url" , columnDefinition = "TEXT")
    private String addressProofUrl;

    @CreationTimestamp
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    private OffsetDateTime updatedAt;
}

