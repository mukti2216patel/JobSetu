package com.jobsetu.jobpostservice.DTO;

import com.jobsetu.jobpostservice.entities.JobStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostResponseDTO {

    private Long recruiterId;
    private Long companyId;
    private String comapanyName;

    private Integer applicationCount;

    private Long jobId;
    private LocalDateTime createdAt;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

    private String jobCategory;
    private String department;

    @NotBlank(message = "Country is required")
    private String country;
    private String state;
    private String city;

    @NotBlank(message = "Work mode is required")
    private String workMode;

    private Boolean isLocationRestricted;
    private Boolean isRemote;

    @NotBlank(message = "Job type is required")
    private String jobType;

    @NotBlank(message = "Recruitment timeline is required")
    private String recruitmentTimeline;

    @NotNull(message = "Number of openings is required")
    @Min(value = 1, message = "At least one opening is required")
    private Integer openingsCount;

    @NotBlank(message = "Minimum education level is required")
    private String minEducationLevel;

    @NotNull(message = "Minimum experience is required")
    @Min(value = 0, message = "Minimum experience cannot be negative")
    private Integer minExperience;

    private String languages;
    private List<String> tags;

    private Integer viewCount;

    @Min(value = 0)
    @Max(value = 100)
    private Integer travelPercentage;

    private String shiftType;

    @NotBlank(message = "Salary type is required")
    private String salaryType;

    @NotBlank(message = "Pay display mode is required")
    private String payDisplayMode;

    private Boolean salaryVisible;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal salaryMin;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal salaryMax;

    @NotBlank(message = "Currency is required")
    private String currency;

    private Boolean salaryNegotiable;
    private Boolean performanceBonus;
    private Boolean equityEsop;

    @NotNull(message = "Application deadline is required")
    @Future(message = "Application deadline must be in the future")
    private LocalDate applicationDeadline;

    @NotNull(message = "Job expiry date is required")
    @Future(message = "Job expiry date must be in the future")
    private LocalDate jobExpiryDate;

    private LocalDateTime activatedAt;

    @Valid
    private JobBenefitsDTO benefits;

    @Valid
    @NotNull(message = "Application settings are required")
    private JobApplicationSettingsDTO applicationSettings;

    @Valid
    private JobInterviewProcessDTO interviewProcess;

    @NotBlank(message = "Job status is required")
    private JobStatus status;
}
