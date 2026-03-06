package com.jobsetu.profileservice.DTO;

import com.jobsetu.profileservice.entities.ExperienceLevel;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class JobSeekerDTO {
    private Long id;

    private String headline;
    private String resumeUrl;
    private String coverLetterUrl;

    private Double totalExperience;
    private String experienceLevel;
    private String profileSummary;

    private List<String> preferredJobLocations;
    private List<String> skills;

    private String currentLocation;
    private String currentRole;

    private Double expectedSalaryMin;
    private Double expectedSalaryMax;

    private List<EducationDTO> educationList;
    private List<ExperienceDTO> experienceList;

}
