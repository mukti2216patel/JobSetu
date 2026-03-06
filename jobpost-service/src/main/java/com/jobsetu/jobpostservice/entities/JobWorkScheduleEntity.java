package com.jobsetu.jobpostservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_work_schedule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobWorkScheduleEntity {

    @Id
    private Long jobId;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "job_id")
    private JobPostEntity jobPost;

    private String shiftType;
    private Integer travelPercentage;
}
