package com.jobsetu.jobapplicationservice.clients;

import com.jobsetu.jobapplicationservice.DTO.JobPostResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "jobpost-service" , path = "/api/v1/jobs")
public interface JobPostServiceClient {

    @GetMapping("/{jobId}")
    ResponseEntity<JobPostResponseDTO> getJobById(@PathVariable("jobId") Long jobId);

    @GetMapping("/add/{jobId}")
    void updateApplicationCount(@PathVariable("jobId") Long jobId);
}
