package com.jobsetu.jobapplicationservice.entities;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "interviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---------------- RELATIONSHIP ----------------
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplicationEntity application;

    private Long recruiterId; // Optional: redundant for quick query
    private Long jobId;       // Optional: redundant snapshot

    // ---------------- INTERVIEW DETAILS ----------------
    private LocalDateTime dateTime;

    private String interviewer; // Name or ID of the interviewer
    private String link;        // Zoom / Meet / Teams link

    @Enumerated(EnumType.STRING)
    private InterviewStatus status; // SCHEDULED, COMPLETED, CANCELED

    private Double score; // Candidate AI score for UI color coding

    // ---------------- TIMESTAMPS ----------------
    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}