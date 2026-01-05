package com.jobsetu.profileservice.controllers;

import com.jobsetu.profileservice.DTO.JobSeekerDTO;
//import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.services.JobSeekerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile/jobseeker")
@RequiredArgsConstructor
public class JobSeekerController {

    private final JobSeekerService jobSeekerService;

    @GetMapping("/details")
    public ResponseEntity<String> getDetails() {
        return ResponseEntity.ok("JobSeeker Profile Service is up and running!");
    }

    @PostMapping
    public ResponseEntity<JobSeekerEntity> createProfile(
            @RequestBody JobSeekerDTO jobSeekerDTO,
            HttpServletRequest request
    ) {
        String userId = request.getHeader("X-USER-ID");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        JobSeekerEntity profile =
                jobSeekerService.createJobSeekerProfile(userId, jobSeekerDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(profile);
    }

}
