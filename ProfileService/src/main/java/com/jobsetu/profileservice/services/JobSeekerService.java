package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.DTO.JobSeekerDTO;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.repositories.JobSeekerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobSeekerService {

    private final JobSeekerRepository jobSeekerRepository;

    public JobSeekerEntity createJobSeekerProfile(String userId, JobSeekerDTO dto) {

        if (jobSeekerRepository.existsByUserId(userId)) {
            throw new RuntimeException("JobSeeker profile already exists");
        }

        JobSeekerEntity entity = JobSeekerEntity.builder()
                .userId(userId)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .phoneNumber(dto.getPhoneNumber())
                .countryCode(dto.getCountryCode())
                .currentRole(dto.getCurrentRole())
                .totalExperience(dto.getTotalExperience())
                .experienceLevel(dto.getExperienceLevel())
                .currentLocation(dto.getCurrentLocation())
                .expectedSalaryMin(dto.getExpectedSalaryMin())
                .expectedSalaryMax(dto.getExpectedSalaryMax())
                .skills(dto.getSkills())
                .build();

        return jobSeekerRepository.save(entity);
    }
}
