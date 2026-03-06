package com.jobsetu.profileservice.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobSeekerExperienceEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String company;
    private String position;
    private String fromDate;
    private String toDate;

    @Column(length = 1000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "job_seeker_id")
    @JsonBackReference
    private JobSeekerEntity jobSeeker;
}
