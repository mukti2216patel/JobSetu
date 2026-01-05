package com.jobsetu.authuserservice.clients;

import com.jobsetu.authuserservice.DTO.JobSeekerProfileRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ProfileService")
public interface UserClient {
    @PostMapping("/api/v1/profile/jobseeker")
    ResponseEntity<?> createJobSeeker(@RequestBody JobSeekerProfileRequest request , HttpServletRequest request);

//    @PostMapping("/api/profiles/recruiter")
//    void createRecruiter(@RequestBody RecruiterProfileRequest request);
}
