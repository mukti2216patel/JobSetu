package com.jobsetu.profileservice.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_seekers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"educationList", "experienceList"})
public class JobSeekerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true, updatable = false)
    private Long userId;

    private String headline;

    @Column(name = "resume_url" , columnDefinition = "TEXT")
    private String resumeUrl;

    @Column(name="coverletter_url" , columnDefinition = "TEXT")
    private String coverLetterUrl;

    @ElementCollection
    @CollectionTable(
            name = "jobseeker_skills",
            joinColumns = @JoinColumn(name = "jobseeker_id")
    )
    @Column(name = "skill")
    private List<String> skills;

    @Column(name = "total_experience")
    private Double totalExperience;

    @Column(columnDefinition = "TEXT")
    private String profileSummary;

    @ElementCollection
    @CollectionTable(
            name = "preferred_job_locations",
            joinColumns = @JoinColumn(name = "jobseeker_id")
    )
    @Column(name = "location")
    private List<String> preferredJobLocations;

    private String currentLocation;

    @Column(name = "current_job_role")
    private String currentRole;

    private Double expectedSalaryMin;

    private Double expectedSalaryMax;

    @Column(columnDefinition = "TEXT")
    private String resumeText;

    @OneToMany(
            mappedBy = "jobSeeker",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @JsonManagedReference
    private List<JobSeekerEducationEntity> educationList = new ArrayList<>();

    @OneToMany(
            mappedBy = "jobSeeker",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @JsonManagedReference
    private List<JobSeekerExperienceEntity> experienceList = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "jobseeker_languages", joinColumns = @JoinColumn(name = "jobseeker_id"))
    @Column(name = "language")
    private List<String> languages;

    @Enumerated(EnumType.STRING)
    private WorkMode preferredWorkMode;

    @ElementCollection
    @CollectionTable(name = "jobseeker_certifications", joinColumns = @JoinColumn(name = "jobseeker_id"))
    @Column(name = "certification")
    private List<String> certifications;
}
