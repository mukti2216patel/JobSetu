package com.jobsetu.profileservice.controllers;

import com.jobsetu.profileservice.DTO.JobSeekerDTO;
//import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.services.JobSeekerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

}
