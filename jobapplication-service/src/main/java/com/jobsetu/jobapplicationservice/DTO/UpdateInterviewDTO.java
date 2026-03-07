package com.jobsetu.jobapplicationservice.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateInterviewDTO {

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]", timezone = "Asia/Kolkata")
    private LocalDateTime dateTime;

    @NotBlank
    private String interviewer;

    @NotBlank
    private String link;
}