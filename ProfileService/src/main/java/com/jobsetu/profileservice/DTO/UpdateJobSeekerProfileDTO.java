package com.jobsetu.profileservice.DTO;

import lombok.Data;

import java.util.List;

@Data
public class UpdateJobSeekerProfileDTO {

    private List<String> skills;

    private List<EducationDTO> educationList;

    private List<ExperienceDTO> experienceList;

    private String profileSummary;
}
