package com.jobsetu.jobapplicationservice.controllers;

import com.jobsetu.jobapplicationservice.DTO.ApplyJobDTO;
import com.jobsetu.jobapplicationservice.services.JobApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @PostMapping("/apply/{jobId}")
    public ResponseEntity<String> applyJob(
            @PathVariable Long jobId,
            @RequestHeader("X-USER-ID") Long userId,
            @RequestBody ApplyJobDTO request
    ) {
        applicationService.applyForJob(jobId, userId, request);
        return ResponseEntity.ok("Job applied successfully");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyApplications(
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return ResponseEntity.ok(applicationService.getMyApplications(userId));
    }

    @GetMapping("/me/{jobId}")
    public ResponseEntity<?> getMyApplicationForJob(
            @PathVariable Long jobId,
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return ResponseEntity.ok(applicationService.getUserApplicationForJob(jobId, userId));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<?> getAllApplicationsForJob(
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(applicationService.getAllApplicationsForJob(jobId));
    }
}