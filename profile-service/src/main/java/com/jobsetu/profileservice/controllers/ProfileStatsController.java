package com.jobsetu.profileservice.controllers;

import com.jobsetu.profileservice.DTO.CompanyStatsDTO;
import com.jobsetu.profileservice.DTO.ProfileStatsDTO;
import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.services.ProfileStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/profile/stats")
@RequiredArgsConstructor
public class ProfileStatsController {

    private final ProfileStatsService profileStatsService;

    @GetMapping
    public ResponseEntity<ProfileStatsDTO> getStats() {
        return ResponseEntity.ok(profileStatsService.getStats());
    }

    @GetMapping("/company/top")
    public List<CompanyStatsDTO> getTopCompanies()
    {
        return profileStatsService.getTopCompanies();
    }
}
