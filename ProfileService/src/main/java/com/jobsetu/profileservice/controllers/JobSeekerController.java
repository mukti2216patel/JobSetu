package com.jobsetu.profileservice.controllers;

import com.jobsetu.profileservice.DTO.ApplyCheckResponse;
import com.jobsetu.profileservice.DTO.JobSeekerDTO;
//import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.DTO.UpdateJobSeekerProfileDTO;
import com.jobsetu.profileservice.DTO.UploadJobseekerDocDTO;
import com.jobsetu.profileservice.services.JobSeekerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/profile/jobseeker")
@RequiredArgsConstructor
@Slf4j
public class JobSeekerController {

    private final JobSeekerService jobSeekerService;

    @GetMapping("/details")
    public ResponseEntity<String> getDetails() {
        return ResponseEntity.ok("JobSeeker Profile Service is up and running!");
    }

    @PostMapping("/{userId}")
    public ResponseEntity<String> createJobSeeker(
            @PathVariable  Long userId,
            HttpServletRequest request
    ) {
        log.info("Inside createJobSeeker profile for userId: {}", userId);
        try {
            jobSeekerService.createJobSeekerProfile(userId);
            return ResponseEntity.status(HttpStatus.CREATED).body("JobSeeker profile created successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<JobSeekerDTO> getJobseekerProfile(@RequestHeader("X-USER-ID") String userId)
    {
       JobSeekerDTO jobSeekerDTO=  jobSeekerService.getJobseekerProfile(Long.valueOf(userId));
       return ResponseEntity.ok(jobSeekerDTO);
    }

    @PostMapping("/uploadfile")
    public ResponseEntity<String> uploadFile(
            @RequestHeader("X-USER-ID") String userId,
            @ModelAttribute UploadJobseekerDocDTO docDTO
    ) {
        String fileUrl = jobSeekerService.uploadFile(Long.valueOf(userId), docDTO);
        return ResponseEntity.ok(fileUrl);
    }

    @DeleteMapping("/deletefile")
    public ResponseEntity<String> deleteFile(
            @RequestParam("type") String type,
            @RequestHeader("X-USER-ID") String userId  // or get from auth principal
    ) {
        try {
            jobSeekerService.deleteJobSeekerFile(Long.valueOf(userId), type);
            return ResponseEntity.ok("File deleted successfully");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete file: " + ex.getMessage());
        }
    }

    @GetMapping("/completion-check")
    public ResponseEntity<ApplyCheckResponse> checkCompleteProfile(@RequestHeader("X-USER-ID") String userId){
        ApplyCheckResponse response = jobSeekerService.checkProfileCompletion(Long.valueOf(userId));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/complete-profile")
    public ResponseEntity<String> completeProfile(@RequestBody @Valid UpdateJobSeekerProfileDTO jobSeekerProfileDTO, @RequestHeader("X-USER-ID") String userId)
    {
        log.info("DTO : {}" , jobSeekerProfileDTO.toString());
        jobSeekerService.updateProfile(Long.valueOf(userId), jobSeekerProfileDTO);
        return ResponseEntity.ok("Profile updated successfully");
    }
}
