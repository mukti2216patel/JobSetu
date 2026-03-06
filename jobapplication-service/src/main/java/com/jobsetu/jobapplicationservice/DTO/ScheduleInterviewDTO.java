package com.jobsetu.jobapplicationservice.DTO;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleInterviewDTO {

    private Long applicationId;
    private LocalDateTime dateTime;
    private String interviewer;
    private String link;
}