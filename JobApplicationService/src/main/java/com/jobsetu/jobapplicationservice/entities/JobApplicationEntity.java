package com.jobsetu.jobapplicationservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "job_applications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "user_id"})) // Prevent duplicate apply
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------- CORE REFERENCES ----------------

    @Column(name = "job_id", nullable = false)
    private Long jobId;   // from JobPostService

    @Column(name = "user_id", nullable = false)
    private Long userId;  // from Auth/Profile Service

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    // ---------------- SNAPSHOT OF PROFILE ----------------

    private String fullName;
    private String email;
    private String phoneNumber;

    @Column(name = "resume_url", nullable = false)
    private String resumeUrl;

    @Column(name = "cover_letter_url")
    private String coverLetterUrl;

    @ElementCollection
    @CollectionTable(name = "application_skills", joinColumns = @JoinColumn(name = "application_id"))
    @Column(name = "skill")
    private List<String> skills;

    private Double totalExperience;
    private String experienceLevel;
    private String education;
    @Column(name = "current_job_role")
    private String currentRole;
    private String currentLocation;

    private Double expectedSalaryMin;
    private Double expectedSalaryMax;

    // ---------------- APPLICATION SPECIFIC ----------------

    @Column(length = 2000)
    private String applicantMessage; // why are you applying?

    private Boolean willingToRelocate;
    private Boolean sponsorshipRequired;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    private LocalDateTime reviewedAt;
    private Long reviewedByRecruiterId;

    private Boolean shortlisted;
    private Boolean rejected;
    private Boolean hired;

    @CreationTimestamp
    private LocalDateTime appliedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
