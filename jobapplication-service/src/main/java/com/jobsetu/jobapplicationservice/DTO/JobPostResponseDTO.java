package com.jobsetu.jobapplicationservice.DTO;

import lombok.*;

import java.time.LocalDate;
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

    private Long jobId;
    private String jobTitle;
    private List<String> tags;

    private Boolean isRemote;

    private String city;
    private String state;
    private String country;

    private LocalDate applicationDeadline;
    private LocalDate jobExpiryDate;

    private String status;

    private JobApplicationSettingsDTO applicationSettings;
}
