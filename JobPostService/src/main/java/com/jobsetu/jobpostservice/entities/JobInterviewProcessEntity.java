package com.jobsetu.jobpostservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_interview_process")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobInterviewProcessEntity {

    @Id
    private Long jobId;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "job_id")
    private JobPostEntity jobPost;

    private String interviewMode;
    private Integer interviewRounds;
    private Boolean assessmentRequired;
}
