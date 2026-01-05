package com.jobsetu.profileservice.DTO;

import com.jobsetu.profileservice.entities.ExperienceLevel;
import lombok.Data;

import java.util.List;

@Data
public class JobSeekerDTO {

    private String firstName;
    private String lastName;

    private String phoneNumber;
    private String countryCode;
    private String currentRole;

    private Double totalExperience;
    private ExperienceLevel experienceLevel;
    private String currentLocation;

    private Integer expectedSalaryMin;
    private Integer expectedSalaryMax;

    private List<String> skills;
}
