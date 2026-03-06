package com.jobsetu.jobapplicationservice.DTO;
import lombok.Data;

@Data
public class ExperienceDTO {
    private String company;
    private String position;
    private String fromDate; // YYYY-MM
    private String toDate;   // YYYY-MM
    private String description;
}
