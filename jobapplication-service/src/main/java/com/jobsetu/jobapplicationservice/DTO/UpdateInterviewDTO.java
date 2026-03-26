package com.jobsetu.jobapplicationservice.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateInterviewDTO {

    @NotNull
    private LocalDateTime dateTime;

    @NotBlank
    private String interviewer;

    @NotBlank
    private String link;
}