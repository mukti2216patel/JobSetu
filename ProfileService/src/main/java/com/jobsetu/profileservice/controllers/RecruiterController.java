package com.jobsetu.profileservice.controllers;

import com.jobsetu.profileservice.DTO.RecruiterDTO;
import com.jobsetu.profileservice.DTO.WorkDetailDTO;
import com.jobsetu.profileservice.entities.RecruiterEntity;
import com.jobsetu.profileservice.services.JobSeekerService;
import com.jobsetu.profileservice.services.RecruiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.jdbc.Work;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/profile/recruiter")
@RequiredArgsConstructor
@Slf4j
public class RecruiterController {

    private final RecruiterService recruiterService;

    @GetMapping("/check-completion")
    public ResponseEntity<?> checkProfileCompletion(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getHeader("X-USER-ID"));
        boolean isProfileCompleted = recruiterService.checkProfileCompletion(userId);
        return ResponseEntity.status(HttpStatus.OK).body(isProfileCompleted);
    }

    @GetMapping("/details/{userId}")
    public ResponseEntity<RecruiterDTO> getDetails(@PathVariable String userId) {
            return ResponseEntity.ok(recruiterService.getDetails(userId));
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateRecruiter(@Valid @RequestBody WorkDetailDTO workDetailDTO,@RequestHeader("X-USER-ID") String userId) {
        recruiterService.updateRecruiter(workDetailDTO , Long.valueOf(userId));
        return ResponseEntity.ok("Profile updated sucessfully");
    }

    @PostMapping("/{userId}")
    public ResponseEntity<String> createRecruiter(
            @PathVariable Long userId,
            HttpServletRequest request
    ) {
        log.info("Inside createRecruiter profile for userId: {}", userId);
        try {
            recruiterService.createRecruiterProfile(userId);
            return ResponseEntity.status(HttpStatus.CREATED).body("Recruiter profile created successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/join/{companyId}")
    public ResponseEntity<String> joinCompany(@PathVariable String companyId, @RequestHeader("X-USER-ID") String userId) {
        log.info("CompanyId : {}", companyId);
        log.info("userId : {}", userId);
        recruiterService.joinCompany(Long.valueOf(userId), Long.valueOf(companyId));
        return ResponseEntity.status(HttpStatus.OK).body("Company joined successfully");
    }

    @PostMapping("/work-details")
    public ResponseEntity<RecruiterEntity> completeWorkDetail(@Valid @RequestBody WorkDetailDTO workDetailDTO , @RequestHeader("X-USER-ID") String userId)
    {
        log.info("Fill work detail of Recruiter");
        RecruiterEntity saved = recruiterService.completeWorkDetail(workDetailDTO , Long.valueOf(userId));
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/jobs/{userId}")
    public Map<String , Long> getRecruiterByUserId(@PathVariable String userId)
    {
        return recruiterService.getRecruiterId(userId);
    }

}
