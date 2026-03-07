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

    @Transactional
    public void analyzeAndStoreMatches(Long jobId) {

        log.info("🚀 [START] analyzeAndStoreMatches called for jobId={}", jobId);

        String jobIdString = String.valueOf(jobId);

        // 🔹 1. Fetch job vector
        SearchRequest jobReq = SearchRequest.builder()
                .query("job")
                .topK(1)
                .filterExpression("type == 'job' && jobId == '" + jobIdString + "'")
                .build();

        List<Document> jobDocs = vectorStore.similaritySearch(jobReq);

        log.info("📌 Job vectors found: {}", jobDocs.size());

        if (jobDocs.isEmpty()) {
            log.warn("❌ No job vector found for jobId={}", jobId);
            return;
        }

        // 🔹 2. Fetch application vectors
        SearchRequest rankingReq = SearchRequest.builder()
                .query(jobDocs.get(0).getText())
                .topK(50)
                .filterExpression("type == 'application' && jobId == '" + jobIdString + "'")
                .build();

        List<Document> results = vectorStore.similaritySearch(rankingReq);

        log.info("📌 Application vectors retrieved: {}", results.size());

        // 🔹 3. Group by applicationId
        Map<Long, List<Document>> grouped = results.stream()
                .filter(d -> d.getMetadata().get("applicationId") != null)
                .collect(Collectors.groupingBy(
                        d -> Long.valueOf(d.getMetadata().get("applicationId").toString())
                ));

        log.info("📊 Grouped applications count: {}", grouped.size());

        for (Map.Entry<Long, List<Document>> entry : grouped.entrySet()) {

            Long applicationId = entry.getKey();

            log.info("➡️ Processing applicationId={}", applicationId);

            Document bestDoc = entry.getValue().stream()
                    .max(Comparator.comparingDouble(Document::getScore))
                    .orElse(null);

            if (bestDoc == null) {
                log.warn("⚠️ No best document found for applicationId={}", applicationId);
                continue;
            }

            log.info("⭐ Best score for applicationId={} is {}", applicationId, bestDoc.getScore());

            Map<String, Object> tags =
                    aiTagService.extractTags(jobDocs.get(0).getText(), bestDoc.getText());

            Optional<AIMatchResult> existing =
                    aiMatchResultRepository.findByApplicationIdAndJobId(applicationId, jobId);

            if (existing.isPresent()) {

                log.info("♻️ Updating existing match for applicationId={} jobId={}", applicationId, jobId);

                AIMatchResult old = existing.get();

                old.setScore(bestDoc.getScore());
                old.setSkillsMatched((List<String>) tags.get("skillsMatched"));
                old.setExperienceMatch((Boolean) tags.get("experienceMatch"));

                aiMatchResultRepository.save(old);

            } else {

                log.info("🆕 Creating new match for applicationId={} jobId={}", applicationId, jobId);

                AIMatchResult result = AIMatchResult.builder()
                        .jobId(jobId)
                        .applicationId(applicationId)
                        .userId(Long.valueOf(bestDoc.getMetadata().get("userId").toString()))
                        .score(bestDoc.getScore())
                        .skillsMatched((List<String>) tags.get("skillsMatched"))
                        .experienceMatch((Boolean) tags.get("experienceMatch"))
                        .build();

                aiMatchResultRepository.save(result);
            }
        }

        log.info("✅ [END] analyzeAndStoreMatches completed for jobId={}", jobId);
    }

    public List<MatchResponse> getMatches(Long jobId) {

        log.info("📥 getMatches called for jobId={}", jobId);

        analyzeAndStoreMatches(jobId);

        List<MatchResponse> response = aiMatchResultRepository.findByJobIdOrderByScoreDesc(jobId)
                .stream()
                .map(r -> new MatchResponse(
                        String.valueOf(r.getApplicationId()),
                        String.valueOf(r.getUserId()),
                        r.getScore(),
                        r.getSkillsMatched(),
                        r.getExperienceMatch()
                ))
                .toList();

        log.info("📤 getMatches returning {} results for jobId={}", response.size(), jobId);

        return response;
    }
}