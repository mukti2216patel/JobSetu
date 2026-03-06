package com.jobsetu.aimatchingservice.DTO;

import java.util.List;

public record MatchResponse(
        String applicationId,
        String userId,
        double score,
        List<String> skillsMatched,
        boolean experienceMatch
) {}