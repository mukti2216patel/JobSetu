package com.jobsetu.jobapplicationservice.controllers;

import com.jobsetu.jobapplicationservice.DTO.ApplyJobDTO;
import com.jobsetu.jobapplicationservice.DTO.JobApplicationResponseDTO;
import com.jobsetu.jobapplicationservice.DTO.StatsResponseDTO;
import com.jobsetu.jobapplicationservice.services.JobApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    @PostMapping("/apply/{jobId}")
    public ResponseEntity<String> applyJob(
            @PathVariable Long jobId,
            @RequestHeader("X-USER-ID") Long userId,
            @RequestBody(required = false) ApplyJobDTO request
    ) {
        jobApplicationService.applyForJob(jobId, userId, request);
        return ResponseEntity.ok("Job applied successfully");
    }

    @GetMapping("/shortlisted")
    public ResponseEntity<List<JobApplicationResponseDTO>> getShortlistedApplications() {
        return ResponseEntity.ok(jobApplicationService.getShortlistedApplications());
    }

    @GetMapping("/shortlisted/count")
    public ResponseEntity<Integer> getShortlistedApplicationsCount() {
        return ResponseEntity.ok(jobApplicationService.getShortlistedApplicationsCount());
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<JobApplicationResponseDTO> getJobApplicationById(@PathVariable Long applicationId)
    {
        return ResponseEntity.ok(jobApplicationService.getJobApplicationById(applicationId));
    }

    @PostMapping("/reject/{applicationId}")
    public ResponseEntity<String> rejectApplication(@PathVariable Long applicationId , @RequestHeader("X-USER-ID") String userId)
    {
        jobApplicationService.rejectApplication(applicationId , userId);
        return ResponseEntity.ok("Job rejected successfully");
    }

    @PostMapping("/shortlist/{applicationId}")
    public ResponseEntity<String> shortlistApplication(@PathVariable Long applicationId , @RequestHeader("X-USER-ID") String userId)
    {
        jobApplicationService.shortlistApplication(applicationId , userId);
        return ResponseEntity.ok("Job rejected successfully");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyApplications(
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return ResponseEntity.ok(jobApplicationService.getMyApplications(userId));
    }

    @GetMapping("/recruiter/me")
    public ResponseEntity<?> getRecruiterApplications(
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return ResponseEntity.ok(jobApplicationService.getRecruiterApplications(userId));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<?> getCompanyApplications(
            @PathVariable Long companyId
    ) {
        return ResponseEntity.ok(jobApplicationService.getCompanyApplications(companyId));
    }

    @GetMapping("/recruiter/job/{jobId}")
    public ResponseEntity<?> getRecruiterApplicationsByJob(
            @RequestHeader("X-USER-ID") Long userId,
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(jobApplicationService.getRecruiterApplicationsByJob(userId, jobId));
    }

    @GetMapping("/stats/weekly")
    public List<LocalDateTime> getWeeklyApplications() {
        return jobApplicationService.getWeeklyApplications();
    }

    @GetMapping("/stats/total")
    public StatsResponseDTO getTotalApplications() {
        return jobApplicationService.getTotalApplications();
    }
}
