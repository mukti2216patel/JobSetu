package com.jobsetu.jobapplicationservice.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jobsetu.jobapplicationservice.entities.InterviewStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponseDTO {

    private Long id;

    private Long applicationId;
    private Long jobId;
    private Long recruiterId;

    private String candidateName; // snapshot from JobApplication
    private String interviewer;   // optional

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dateTime;
    private String link;          // Zoom / Meet / Teams link

    private InterviewStatus status;

    private Double score;         // AI match score for UI

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}