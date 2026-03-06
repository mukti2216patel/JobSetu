package com.jobsetu.jobapplicationservice.clients;

import com.jobsetu.jobapplicationservice.DTO.JobSeekerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "profile-service" , path = "/api/v1/profile/jobseeker")
public interface ProfileServiceClient {

    @GetMapping("/me")
    ResponseEntity<JobSeekerDTO> getJobSeekerProfile(@RequestHeader("X-USER-ID") Long userId);
}

