package com.jobsetu.jobapplicationservice.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationSettingsDTO {

    private Boolean resumeRequired;
    private Boolean coverLetterRequired;
}
