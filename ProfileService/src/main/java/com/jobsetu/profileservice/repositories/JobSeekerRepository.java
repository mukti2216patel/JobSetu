package com.jobsetu.profileservice.repositories;

import com.jobsetu.profileservice.entities.JobSeekerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobSeekerRepository extends JpaRepository<JobSeekerEntity, Long> {

    boolean existsByUserId(String userId);

    Optional<JobSeekerEntity> findByUserId(String userId);
}
