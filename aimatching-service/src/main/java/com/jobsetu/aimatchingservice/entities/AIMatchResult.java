package com.jobsetu.aimatchingservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
        name = "ai_match_results",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"job_id", "application_id"})
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIMatchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long jobId;

    private Long applicationId;

    private Long userId;

    private Double score;

    @ElementCollection
    private List<String> skillsMatched;

    private Boolean experienceMatch;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}