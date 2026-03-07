package com.jobsetu.jobapplicationservice.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ScheduleInterviewDTO {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotNull(message = "Interview date and time is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]", timezone = "Asia/Kolkata")
    private LocalDateTime dateTime;

    @NotBlank(message = "Interviewer name is required")
    private String interviewer;

    @NotBlank(message = "Interview link is required")
    private String link;
}