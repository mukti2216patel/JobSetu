package com.jobsetu.profileservice.repositories;

import com.jobsetu.profileservice.entities.RecruiterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface RecruiterRepository extends JpaRepository<RecruiterEntity , Long> {
    boolean existsByUserId(Long userId);

    Optional<RecruiterEntity> findByUserId(Long userId);
}
