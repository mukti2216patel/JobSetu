package com.jobsetu.profileservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(
        name = "job_seekers",
        indexes = {
                @Index(name = "idx_jobseeker_userid", columnList = "user_id"),
                @Index(name = "idx_jobseeker_current_role", columnList = "current_role")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSeekerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* Reference from AuthUserService */
    @Column(name = "user_id", nullable = false, unique = true, updatable = false)
    private String userId;

    private String headline;

    @Column(name = "resume_url")
    private String resumeUrl;

    @ElementCollection
    @CollectionTable(
            name = "jobseeker_skills",
            joinColumns = @JoinColumn(name = "jobseeker_id")
    )
    @Column(name = "skill")
    private List<String> skills;

    @Column(name = "total_experience")
    private Double totalExperience;

    @Column(name = "experience_level")
    private String experienceLevel; // Fresher / Junior / Mid / Senior

    @Column(columnDefinition = "jsonb")
    private String education;

    @Column(length = 1000)
    private String profileSummary;

    @ElementCollection
    @CollectionTable(
            name = "preferred_job_locations",
            joinColumns = @JoinColumn(name = "jobseeker_id")
    )
    @Column(name = "location")
    private List<String> preferredJobLocations;

    private String currentLocation;

    @Column(name = "current_role")
    private String currentRole;

    private Double expectedSalaryMin;

    private Double expectedSalaryMax;
}
