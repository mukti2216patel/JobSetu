package com.jobsetu.authuserservice.clients;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ProfileService" , path = "/api/v1/profile")
public interface UserClient {
    @PostMapping("/jobseeker")
    ResponseEntity<?> createJobSeeker(String userId);

    @PostMapping("/recruiter")
    ResponseEntity<?> createRecruiter(String userId);
}
