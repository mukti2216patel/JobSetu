package com.jobsetu.jobpostservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_education_requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobEducationRequirementEntity {

    @Id
    private Long jobId;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "job_id")
    private JobPostEntity jobPost;

    private String minEducationLevel;
}
