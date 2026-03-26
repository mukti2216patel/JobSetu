package com.jobsetu.jobpostservice.controllers;

import com.jobsetu.jobpostservice.DTO.JobPostResponseDTO;
import com.jobsetu.jobpostservice.DTO.PostJobRequestDTO;
import com.jobsetu.jobpostservice.DTO.StatsResponseDTO;
import com.jobsetu.jobpostservice.entities.JobPostEntity;
import com.jobsetu.jobpostservice.services.JobStatusService;
import com.jobsetu.jobpostservice.services.JobPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Slf4j
public class JobPostController {

    private final JobPostService jobPostService;
    private final JobStatusService jobStatusService;

    @PostMapping("/")
    public ResponseEntity<String> createJob(
            @RequestBody @Valid PostJobRequestDTO dto,
            @RequestHeader("X-USER-ID") String userId
    ) {
        JobPostEntity jobPost = jobPostService.createJob(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Job created successfully");
    }

    @GetMapping("/all")
    public ResponseEntity<List<JobPostResponseDTO>> getAllJobs() {
        return ResponseEntity.ok(jobPostService.getAllJobs());
    }

    @GetMapping("/")
    public ResponseEntity<List<JobPostResponseDTO>> getAllJobsByRecruiter(
            @RequestHeader("X-USER-ID") String userId
    ) {
        return ResponseEntity.ok(jobPostService.getAllJobsByRecruiter(userId));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobPostResponseDTO> getJobById(
            @PathVariable String jobId
    ) {
        return ResponseEntity.ok(jobPostService.getJobById(jobId));
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<String> deleteJob(
            @PathVariable String jobId
    ) {
        return ResponseEntity.ok(jobPostService.deleteJob(jobId));
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<JobPostResponseDTO> updateJob(
            @PathVariable String jobId,
            @RequestBody @Valid PostJobRequestDTO dto,
            @RequestHeader("X-USER-ID") String userId
    ) {
        return ResponseEntity.ok(
                jobPostService.updateJob(jobId, dto, userId)
        );
    }

    @PostMapping("/{jobId}/tags")
    public ResponseEntity<List<String>> addJobTags(
            @PathVariable Long jobId,
            @RequestBody List<String> tags
    ) {
        return ResponseEntity.ok(
                jobPostService.addTagsToJob(jobId, tags)
        );
    }

    @PostMapping("/{jobId}/activate")
    public ResponseEntity<Void> activateJob(
            @PathVariable Long jobId,
            @RequestHeader("X-USER-ID") String userId
    ) {
        jobStatusService.activateJob(jobId, userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{jobId}/expiry")
    public ResponseEntity<Void> expireJob(
            @PathVariable Long jobId,
            @RequestHeader("X-USER-ID") String userId
    )
    {
        jobStatusService.expireJob(jobId, userId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{jobId}/viewCount")
    public ResponseEntity<Integer> updateJobViewCount(@PathVariable String jobId)
    {
        return ResponseEntity.ok(jobPostService.incrementViewCount(jobId));
    }


    @GetMapping("/active")
    public ResponseEntity<List<JobPostResponseDTO>> getAllActiveJobs(@RequestHeader("X-USER-ID") Long userId)
    {
        return ResponseEntity.ok(jobPostService.getAllActiveJobs(userId));
    }

    @GetMapping("/active/count")
    public ResponseEntity<StatsResponseDTO> getActiveJobs(){
        return ResponseEntity.ok(jobPostService.getActiveJobStats());
    }


    @GetMapping("/stats/weekly")
    public List<LocalDateTime> getWeeklyJobs() {
        return jobPostService.getWeeklyActivatedJobs();
    }

    @GetMapping("/stats/top")
    public List<JobPostResponseDTO> getTopJobs()
    {
        return jobPostService.getTopJobs();
    }

    @GetMapping("/add/{jobId}")
    public void updateApplicationCount(@PathVariable("jobId") Long jobId){
        jobPostService.updateApplicationCount(jobId);
    }


}
