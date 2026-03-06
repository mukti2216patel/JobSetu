package com.jobsetu.jobapplicationservice.repositories;

import com.jobsetu.jobapplicationservice.entities.InterviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<InterviewEntity , Long> {

    List<InterviewEntity> findByDateTimeBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);

    List<InterviewEntity> findByRecruiterIdAndDateTimeBetween(Long recruiterId, LocalDateTime startOfDay, LocalDateTime endOfDay);
}
