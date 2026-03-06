package com.jobsetu.jobapplicationservice.DTO;

import lombok.Data;

@Data
public class EducationDTO {
    private String institution;
    private String degree;
    private String fromDate; // YYYY-MM
    private String toDate;   // YYYY-MM
}