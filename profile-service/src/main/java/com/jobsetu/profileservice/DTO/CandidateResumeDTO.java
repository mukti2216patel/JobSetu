package com.jobsetu.profileservice.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidateResumeDTO {

    private String fullName;
    private String email;
    private String phone;

    private List<String> skills;
    private Double totalExperienceYears;

    private String currentJobTitle;
    private String currentRole;

    private List<EducationDTO> education;
    private List<String> languages;
    private List<String> certifications;
    private String resumeUrl;
    private String coverLetterUrl;
    private List<ExperienceDTO> experiences;

    private String profileSummary;
}
