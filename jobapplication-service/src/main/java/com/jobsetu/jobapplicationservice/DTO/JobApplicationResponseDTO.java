package com.jobsetu.jobapplicationservice.DTO;

import com.jobsetu.jobapplicationservice.entities.ApplicationStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationResponseDTO {

    private Long id;

    // ---------------- JOB SNAPSHOT ----------------
    private Long jobId;
    private String jobTitle;

    private Long recruiterId;
    private Long companyId;
    private Long jobSeekerId;
    private Long userId;

    private String companyName;

    private Boolean isRemote;
    private String jobCity;
    private String jobState;
    private String jobCountry;

    private LocalDate applicationDeadline;
    private LocalDate jobExpiryDate;

    private String jobStatus;
    private List<String> jobTags;

    // ---------------- USER SNAPSHOT ----------------
    private String fullName;
    private String email;
    private String phoneCode;
    private String phoneNumber;

    private String city;
    private String state;
    private String country;

    // ---------------- PROFILE SNAPSHOT ----------------
    private String experienceLevel;

    private String profileSummary;
    private String currentLocation;
    private String currentRole;

    // ---------------- DOCUMENT SNAPSHOT ----------------
    private String resumeUrl;
    private String coverLetterUrl;

    // ---------------- MATCHING ----------------
    private List<String> skills;
    private Double totalExperience;

    // ---------------- APPLICATION INFO ----------------
    private String applicantMessage;
    private ApplicationStatus status;

    // ---------------- TIMESTAMPS ----------------
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}
