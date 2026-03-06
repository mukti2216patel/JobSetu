package com.jobsetu.jobapplicationservice.clients;

import com.jobsetu.jobapplicationservice.DTO.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "authuser-service", path = "/api/v1/auth")
public interface AuthServiceClient {

    @GetMapping("/users/me")
    ResponseEntity<UserDTO> getCurrentUser(@RequestHeader("X-USER-ID") Long userId);
}
