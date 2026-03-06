package com.jobsetu.jobapplicationservice.repositories;

import com.jobsetu.jobapplicationservice.entities.ApplicationStatus;
import com.jobsetu.jobapplicationservice.entities.JobApplicationEntity;
import com.netflix.spectator.api.NoopRegistry;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplicationEntity, Long> {

    Optional<JobApplicationEntity> findByJobIdAndUserId(Long jobId, Long userId);

    List<JobApplicationEntity> findAllByUserIdOrderByAppliedAtDesc(Long userId);

    List<JobApplicationEntity> findAllByRecruiterIdOrderByAppliedAtDesc(Long recruiterId);

    List<JobApplicationEntity> findAllByRecruiterIdAndJobIdOrderByAppliedAtDesc(Long recruiterId, Long jobId);

    List<JobApplicationEntity> findAllByCompanyIdOrderByAppliedAtDesc(Long companyId);

    List<JobApplicationEntity>  findAllByUserIdAndJobIdOrderByAppliedAtDesc(Long userId, Long jobId);

    List<JobApplicationEntity> findAllByJobIdOrderByAppliedAtDesc(Long jobId);

    List<JobApplicationEntity> findAllByUserId(Long userId);

    List<JobApplicationEntity> findAllByStatus(ApplicationStatus status);
}
