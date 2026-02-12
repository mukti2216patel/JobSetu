package com.jobsetu.profileservice.repositories;

import com.jobsetu.profileservice.DTO.ApplyCheckResponse;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobSeekerRepository extends JpaRepository<JobSeekerEntity, Long> {

    boolean existsByUserId(Long userId);

    Optional<JobSeekerEntity> findByUserId(Long userId);
}
