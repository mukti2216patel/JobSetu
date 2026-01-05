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

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        authService.login(request);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully for login"));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequestDTO request) {
        try{
            authService.signup(request);
        } catch (RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully for signup"));
    }

    @PostMapping("/details")
    public ResponseEntity<?> completeProfile(@Valid @RequestBody UserDTO request) {
        log.info("Received profile completion request: {}", request);
        try {
            UserEntity updatedUser = authService.completeProfile(request);
            return ResponseEntity.ok(Map.of(
                    "message", "Profile completed successfully",
                    "user", updatedUser
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }


    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody OtpRequestDTO request) {
        String token = authService.verifyOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(Map.of("message", "OTP verified successfully", "token", token));
    }
}
