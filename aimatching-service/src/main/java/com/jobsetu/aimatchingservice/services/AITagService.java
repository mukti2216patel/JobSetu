package com.jobsetu.aimatchingservice.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public final class AITagService {

    private final OpenAiChatModel chatModel;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> extractTags(String jobText, String candidateText) {

        String prompt = """
                You are a recruiter assistant.
                Given the JOB description and CANDIDATE profile:

                1. Extract all skills from the candidate that match the job requirements.
                2. Check if the candidate meets the experience requirement (true/false).

                Respond ONLY in JSON with this format:
                {
                  "skillsMatched": ["Skill1", "Skill2"],
                  "experienceMatch": true
                }

                JOB: %s

                CANDIDATE: %s
                """.formatted(jobText, candidateText);

        try {

            String response = chatModel.call(prompt);

            if (response == null || response.isBlank()) {
                throw new RuntimeException("AI returned empty response");
            }

            response = response.trim();

            if (response.startsWith("```json")) {
                response = response.replaceAll("```json|```", "").trim();
            }

            int start = response.indexOf("{");
            int end = response.lastIndexOf("}");
            if (start == -1 || end == -1 || end <= start) {
                throw new RuntimeException("AI did not return valid JSON");
            }

            response = response.substring(start, end + 1);

            Map<String, Object> tags = objectMapper.readValue(
                    response,
                    new TypeReference<Map<String, Object>>() {}
            );

            List<String> skills = (List<String>) tags.getOrDefault("skillsMatched", Collections.emptyList());
            Boolean expMatch = (Boolean) tags.getOrDefault("experienceMatch", false);

            return Map.of(
                    "skillsMatched", skills,
                    "experienceMatch", expMatch
            );

        } catch (Exception e) {
            e.printStackTrace();

            return Map.of(
                    "skillsMatched", Collections.emptyList(),
                    "experienceMatch", false
            );
        }
    }
}