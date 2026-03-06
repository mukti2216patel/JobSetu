package com.jobsetu.authuserservice.clients;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "profile-service" , path = "/api/v1/profile")
public interface UserClient {
    @PostMapping("/jobseeker/{userId}")
    ResponseEntity<String> createJobSeeker(@PathVariable("userId") Long userId);

    @PostMapping("/recruiter/{userId}")
    ResponseEntity<String> createRecruiter(@PathVariable("userId")  Long userId);
}
