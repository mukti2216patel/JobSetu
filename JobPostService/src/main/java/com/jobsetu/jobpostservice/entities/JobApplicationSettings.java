package com.jobsetu.jobpostservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_application_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationSettings {

    @Id
    private Long jobId;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "job_id")
    private JobPostEntity jobPost;

    @Column(nullable = false)
    private Boolean resumeRequired;

    private Boolean coverLetterRequired;
}
