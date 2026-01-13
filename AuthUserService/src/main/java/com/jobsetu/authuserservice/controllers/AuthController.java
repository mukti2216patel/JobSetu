package com.jobsetu.authuserservice.controllers;

import com.jobsetu.authuserservice.DTO.*;
import com.jobsetu.authuserservice.entities.UserEntity;
import com.jobsetu.authuserservice.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequestDTO request) {
        try {
            authService.signup(request);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully for signup"));
    }

    @PostMapping("/verify-signup-otp")
    public ResponseEntity<?> verifySignupOtp(@Valid @RequestBody OtpRequestDTO request) {
        try {
            String message = authService.verifySignupOtp(request.getEmail(), request.getOtp());
            return ResponseEntity.ok(Map.of("message", message));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/complete-profile")
    public ResponseEntity<?> completeProfile(@Valid @RequestBody UserDTO request) {
        log.info("Received profile completion request: {}", request);
        try {
            String token = authService.completeProfile(request);
            return ResponseEntity.ok(Map.of(
                    "message", "Profile completed successfully",
                    "token" , token
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        authService.login(request);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully for login"));
    }

    @PostMapping("/verify-login-otp")
    public ResponseEntity<?> verifyLoginOtp(@Valid @RequestBody OtpRequestDTO request) {
        try {
            String token = authService.verifyLoginOtp(request.getEmail(), request.getOtp());
            return ResponseEntity.ok(Map.of("message", "OTP verified successfully", "token", token));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
