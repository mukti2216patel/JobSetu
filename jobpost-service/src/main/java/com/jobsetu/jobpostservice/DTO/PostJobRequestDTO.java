package com.jobsetu.jobpostservice.DTO;

import com.jobsetu.jobpostservice.entities.JobStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostJobRequestDTO {

    private Long recruiterId;
    private Long companyId;
    private String companyName;

    // ---------- CORE ----------
    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

    private String jobCategory;
    private String department;

    // ---------- LOCATION ----------
    @NotBlank(message = "Country is required")
    private String country;

    private String state;
    private String city;

    @NotBlank(message = "Work mode is required")
    private String workMode; // ONSITE | REMOTE | HYBRID

    private Boolean isLocationRestricted;
    private Boolean isRemote;

    // ---------- JOB STRUCTURE ----------
    @NotBlank(message = "Job type is required")
    private String jobType; // FULL_TIME | PART_TIME | INTERNSHIP | FREELANCE | TEMPORARY | VOLUNTEER | FRESHER

    @NotBlank(message = "Recruitment timeline is required")
    private String recruitmentTimeline; // IMMEDIATE | 1_2_WEEKS | 1_MONTH

    @NotNull(message = "Number of openings is required")
    @Min(value = 1, message = "At least one opening is required")
    private Integer openingsCount;

    // ---------- QUALIFICATIONS ----------
    @NotBlank(message = "Minimum education level is required")
    private String minEducationLevel;

    @NotNull(message = "Minimum experience is required")
    @Min(value = 0, message = "Minimum experience cannot be negative")
    private Integer minExperience;

    private Integer applicationCount;

    private String languages; // comma-separated

    @Min(value = 0)
    @Max(value = 100)
    private Integer travelPercentage;

    private String shiftType; // DAY | NIGHT | ROTATIONAL | FLEXIBLE

    // ---------- COMPENSATION ----------
    @NotBlank(message = "Salary type is required")
    private String salaryType; // YEARLY | MONTHLY

    @NotBlank(message = "Pay display mode is required")
    private String payDisplayMode; // SHOW | HIDE | RANGE_ONLY

    private Boolean salaryVisible; // legacy (kept for compatibility)

    private Integer viewCount;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal salaryMin;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal salaryMax;

    @NotBlank(message = "Currency is required")
    private String currency;

    private Boolean salaryNegotiable;
    private Boolean performanceBonus;
    private Boolean equityEsop;

    // ---------- DATES ----------
    @NotNull(message = "Application deadline is required")
    @Future(message = "Application deadline must be in the future")
    private LocalDate applicationDeadline;

    @NotNull(message = "Job expiry date is required")
    @Future(message = "Job expiry date must be in the future")
    private LocalDate jobExpiryDate;

    // ---------- BENEFITS ----------
    @Valid
    private JobBenefitsDTO benefits;

    // ---------- APPLICATION ----------
    @Valid
    @NotNull(message = "Application settings are required")
    private JobApplicationSettingsDTO applicationSettings;

    // ---------- INTERVIEW ----------
    @Valid
    private JobInterviewProcessDTO interviewProcess;

    // ---------- SYSTEM ----------
    @NotNull(message = "Job status is required")
    private JobStatus status;
}
