package com.jobsetu.adminservice.dto;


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
public class JobDTO {

    private Long recruiterId;
    private Long companyId;
    private String comapanyName;

    private Integer applicationCount;

    private Long jobId;
    private LocalDateTime createdAt;

    private String jobTitle;

    private String jobCategory;
    private String department;

    private String country;
    private String state;
    private String city;

    private String workMode;

    private Boolean isLocationRestricted;
    private Boolean isRemote;

    private String jobType;

    private String recruitmentTimeline;

    private Integer openingsCount;

    private String minEducationLevel;

    private Integer minExperience;

    private String languages;
    private List<String> tags;

    private Integer viewCount;

    private Integer travelPercentage;

    private String shiftType;

    private String salaryType;

    private String payDisplayMode;

    private Boolean salaryVisible;

    private BigDecimal salaryMin;

    private BigDecimal salaryMax;

    private String currency;

    private Boolean salaryNegotiable;
    private Boolean performanceBonus;
    private Boolean equityEsop;

    private LocalDate applicationDeadline;

    private LocalDate jobExpiryDate;

    private LocalDateTime activatedAt;
}
