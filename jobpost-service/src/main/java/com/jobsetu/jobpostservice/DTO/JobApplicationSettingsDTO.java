package com.jobsetu.jobpostservice.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationSettingsDTO {

    @NotNull(message = "Resume required must be specified")
    private Boolean resumeRequired;

    private Boolean coverLetterRequired;
}
