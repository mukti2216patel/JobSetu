package com.jobsetu.aimatchingservice.controllers;

import com.jobsetu.aimatchingservice.DTO.MatchResponse;
import com.jobsetu.aimatchingservice.services.RecruiterSemanticMatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recruiter/match")
@RequiredArgsConstructor
public class RecruiterMatchController {

    private final RecruiterSemanticMatchService recruiterSemanticMatchService;

    @GetMapping("/job/{jobId}")
    public List<MatchResponse> getRankedApplicants(
            @PathVariable Long jobId
    ) {
        return recruiterSemanticMatchService.rankApplicationsForJob(jobId);
    }
}