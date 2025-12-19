package com.jobsetu.authservice.controllers;


import com.jobsetu.authservice.DTO.AuthRequestDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @PostMapping("/login")
    public String login(@Valid @RequestBody AuthRequestDTO authRequestDTO) {
        return "Login endpoint for email: " + authRequestDTO.getEmail();
    }

    @GetMapping("/signup")
    public String signup() {
        return "Signup endpoint";
    }
}
