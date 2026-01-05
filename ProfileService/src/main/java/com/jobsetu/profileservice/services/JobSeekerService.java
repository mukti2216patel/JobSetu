package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.DTO.JobSeekerDTO;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.repositories.JobSeekerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
@Slf4j
@Service
@RequiredArgsConstructor
public class JobSeekerService {

    private final JobSeekerRepository jobSeekerRepository;

    public JobSeekerEntity createJobSeekerProfile(Long userId) {
        log.info("inside service createJobSeekerProfile for userId: {}", userId);
        if (jobSeekerRepository.existsByUserId(userId)) {
            throw new RuntimeException("JobSeeker profile already exists");
        }

        JobSeekerEntity entity = JobSeekerEntity.builder()
                .userId(userId)
                .build();
        log.info("Created JobSeekerEntity: {}", entity);
        return jobSeekerRepository.save(entity);
    }
}
