package com.jobsetu.jobapplicationservice.DTO;

import lombok.Data;

import java.util.List;

@Data
public class ApplyJobDTO {

    private String fullName;
    private String email;
    private String phoneNumber;

    private String resumeUrl;
    private String coverLetterUrl;

    private List<String> skills;
    private Double totalExperience;
    private String experienceLevel;
    private String education;
    private String currentRole;
    private String currentLocation;

    private Double expectedSalaryMin;
    private Double expectedSalaryMax;

    private String applicantMessage;
    private Boolean willingToRelocate;
    private Boolean sponsorshipRequired;
}
