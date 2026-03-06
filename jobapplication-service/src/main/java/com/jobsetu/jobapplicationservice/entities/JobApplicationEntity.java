package com.jobsetu.jobapplicationservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
        name = "job_applications",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"jobId", "userId"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long jobId;

    private Long recruiterId;

    private Long companyId;

    private Long jobSeekerId;

    @Column(nullable = false)
    private Long userId;

    private String jobTitle;

    private String companyName;

    private Boolean isRemote;

    private String jobCity;
    private String jobState;
    private String jobCountry;

    private LocalDate applicationDeadline;
    private LocalDate jobExpiryDate;

    private String jobStatus;

    @ElementCollection
    @CollectionTable(
            name = "application_job_tags",
            joinColumns = @JoinColumn(name = "application_id")
    )
    @Column(name = "tag")
    private List<String> jobTags;

    private String fullName;

    private String email;

    private String phoneCode;

    private String phoneNumber;

    private String city;

    private String state;

    private String country;

    private String experienceLevel;

    @Column(length = 3000)
    private String profileSummary;

    private String currentLocation;

    @Column(name = "current_role_name")
    private String currentRole;

    @Column(length = 1000)
    private String resumeUrl;

    @Column(length = 1000)
    private String coverLetterUrl;

    @ElementCollection
    @CollectionTable(
            name = "application_skills",
            joinColumns = @JoinColumn(name = "application_id")
    )
    @Column(name = "skill")
    private List<String> skills;

    private Double totalExperience;

    @Column(length = 2000)
    private String applicantMessage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @CreationTimestamp
    private LocalDateTime appliedAt;

    private LocalDateTime rejectedAt;

    private LocalDateTime shortlistedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
