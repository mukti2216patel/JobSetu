package com.jobsetu.jobpostservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "job_posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String jobTitle;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String jobDescription;

    private String jobCategory;
    private String department;

    // ---------- LOCATION ----------
    @Column(nullable = false)
    private String country;

    private String state;
    private String city;

    @Column(nullable = false)
    private String workMode; // ONSITE | REMOTE | HYBRID

    private Boolean isLocationRestricted;
    private Boolean isRemote;

    // ---------- JOB STRUCTURE ----------
    @Column(nullable = false)
    private String jobType;

    @Column(nullable = false)
    private String recruitmentTimeline;

    @Column(nullable = false)
    private Integer openingsCount;

    // ---------- QUALIFICATIONS ----------
    @Column(nullable = false)
    private Integer minExperience;

    private String languages;

    private Integer travelPercentage;

    // ---------- COMPENSATION ----------
    @Column(nullable = false)
    private String salaryType; // YEARLY | MONTHLY

    @Column(nullable = false)
    private String payDisplayMode; // SHOW | HIDE | RANGE_ONLY

    @Column(nullable = false)
    private Boolean salaryVisible;

    private BigDecimal salaryMin;
    private BigDecimal salaryMax;

    @Column(nullable = false)
    private String currency;

    private Boolean salaryNegotiable;
    private Boolean performanceBonus;
    private Boolean equityEsop;

    @ElementCollection
    @CollectionTable(name = "job_tags", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "tag")
    private List<String> tags;

    // ---------- DATES ----------
    @Column(nullable = false)
    private LocalDate applicationDeadline;

    @Column(nullable = false)
    private LocalDate jobExpiryDate;

    private Integer viewCount=0;

    private Integer applicationCount=0;

    @Column(nullable = false)
    private Long recruiterId;

    @Column(nullable = false)
    private Long companyId;

    private  String companyName;
    // ---------- RELATIONS ----------
    @OneToOne(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private JobBenefitsEntity benefits;

    @OneToOne(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private JobEducationRequirementEntity educationRequirement;

    @OneToOne(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private JobWorkScheduleEntity workSchedule;

    @OneToOne(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private JobApplicationSettings applicationSettings;

    @OneToOne(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private JobInterviewProcessEntity interviewProcess;


    // ---------- STATUS ----------
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private JobStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime activatedAt;
    private LocalDateTime expiredAt;
}
