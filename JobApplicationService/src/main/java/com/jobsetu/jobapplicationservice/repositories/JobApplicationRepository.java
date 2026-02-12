package com.jobsetu.jobapplicationservice.repositories;

import com.jobsetu.jobapplicationservice.entities.JobApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplicationEntity, Long> {
    Optional<JobApplicationEntity> findByJobIdAndUserId(Long jobId, Long userId);

    List<JobApplicationEntity> findByUserId(Long userId);

    List<JobApplicationEntity> findByJobId(Long jobId);
}
