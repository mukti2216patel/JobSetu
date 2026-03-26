package com.jobsetu.aimatchingservice.services;

import com.jobsetu.aimatchingservice.DTO.MatchResponse;
import com.jobsetu.aimatchingservice.entities.AIMatchResult;
import com.jobsetu.aimatchingservice.repositories.AIMatchResultRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class RecruiterSemanticMatchService {

    private final VectorStore vectorStore;
    private final AITagService aiTagService;
    private final AIMatchResultRepository aiMatchResultRepository;

    // ✅ ADDED @Transactional to ensure delete and save happen in one safe block
    @Transactional
    public void analyzeAndStoreMatches(Long jobId) {
        String jobIdString = String.valueOf(jobId);

        SearchRequest jobReq = SearchRequest.builder().query("job").topK(1)
                .filterExpression("type == 'job' && jobId == '" + jobIdString + "'").build();
        List<Document> jobDocs = vectorStore.similaritySearch(jobReq);
        if (jobDocs.isEmpty()) return;

        SearchRequest rankingReq = SearchRequest.builder().query(jobDocs.get(0).getText()).topK(50)
                .filterExpression("type == 'application' && jobId == '" + jobIdString + "'").build();
        List<Document> results = vectorStore.similaritySearch(rankingReq);

        Map<Long, List<Document>> grouped = results.stream()
                .filter(d -> d.getMetadata().get("applicationId") != null)
                .collect(Collectors.groupingBy(d -> Long.valueOf(d.getMetadata().get("applicationId").toString())));

        // ✅ CRITICAL: Delete and then FLUSH to ensure DB is empty before we add new ones
        aiMatchResultRepository.deleteByJobId(jobId);
        aiMatchResultRepository.flush();

        for (Map.Entry<Long, List<Document>> entry : grouped.entrySet()) {
            Document bestDoc = entry.getValue().stream()
                    .max(Comparator.comparingDouble(Document::getScore)).get();

            Map<String, Object> tags = aiTagService.extractTags(jobDocs.get(0).getText(), bestDoc.getText());

            AIMatchResult result = AIMatchResult.builder()
                    .jobId(jobId)
                    .applicationId(entry.getKey())
                    .userId(Long.valueOf(bestDoc.getMetadata().get("userId").toString()))
                    .score(bestDoc.getScore())
                    .skillsMatched((List<String>) tags.get("skillsMatched"))
                    .experienceMatch((Boolean) tags.get("experienceMatch"))
                    .build();

            aiMatchResultRepository.saveAndFlush(result); // ✅ Force save now
        }
    }

    public List<MatchResponse> getMatches(Long jobId) {
        // Run the analysis
        analyzeAndStoreMatches(jobId);

        // Fetch fresh data from DB
        return aiMatchResultRepository.findByJobIdOrderByScoreDesc(jobId).stream()
                .map(r -> new MatchResponse(
                        String.valueOf(r.getApplicationId()),
                        String.valueOf(r.getUserId()),
                        r.getScore(),
                        r.getSkillsMatched(),
                        r.getExperienceMatch()
                ))
                .toList();
    }
}
