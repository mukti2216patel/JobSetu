package com.jobsetu.jobpostservice.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobInterviewProcessDTO {

    private String interviewMode; // ONLINE | OFFLINE | HYBRID
    private Integer interviewRounds;
    private Boolean assessmentRequired;
}
