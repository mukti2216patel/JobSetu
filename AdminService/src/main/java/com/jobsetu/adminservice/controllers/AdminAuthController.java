package com.jobsetu.adminservice.controllers;

import com.jobsetu.adminservice.dto.AdminLoginRequest;
import com.jobsetu.adminservice.services.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminAuthController {

    private final AdminService adminService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AdminLoginRequest request) {
        log.info("Login request: {}", request);
        String token = adminService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(token);
    }
}

