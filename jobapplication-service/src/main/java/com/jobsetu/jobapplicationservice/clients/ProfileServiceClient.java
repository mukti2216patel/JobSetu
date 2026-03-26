package com.jobsetu.jobapplicationservice.clients;

import com.jobsetu.jobapplicationservice.DTO.JobSeekerDTO;
import com.jobsetu.jobapplicationservice.DTO.RecruiterDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "profile-service", path = "/api/v1/profile")
public interface ProfileServiceClient {

    @GetMapping("/jobseeker/me")
    ResponseEntity<JobSeekerDTO> getJobSeekerProfile(
            @RequestHeader("X-USER-ID") Long userId
    );

    @GetMapping("/recruiter/details/{userId}")
    ResponseEntity<RecruiterDTO> getRecruiterProfile(
            @PathVariable("userId") Long userId
    );
}

