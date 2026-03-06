package com.jobsetu.aimatchingservice.services;

import com.jobsetu.aimatchingservice.DTO.MatchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecruiterSemanticMatchService {

    @Autowired
    private final VectorStore vectorStore;
    private final AITagService aiTagService;

    public List<MatchResponse> rankApplicationsForJob(Long jobId) {

        String jobIdString = String.valueOf(jobId);
        SearchRequest jobFetchRequest = SearchRequest.builder()
                .query("job search")
                .topK(1)
                .filterExpression("type == 'job' && jobId == '" + jobIdString + "'")
                .build();

        List<Document> jobDocs = vectorStore.similaritySearch(jobFetchRequest);

        if (jobDocs.isEmpty()) {
            System.out.println("No job document found for jobId=" + jobId);
            return List.of();
        }

        String jobText = jobDocs.get(0).getText();
        if (jobText == null || jobText.isBlank()) {
            System.out.println("Job text is empty for jobId=" + jobId);
            return List.of();
        }

        SearchRequest rankingRequest = SearchRequest.builder()
                .query(jobText)
                .topK(20)
                .filterExpression("type == 'application' && jobId == '" + jobIdString + "'")
                .build();

        List<Document> results = vectorStore.similaritySearch(rankingRequest);

        if (results.isEmpty()) {
            System.out.println("No applications found for jobId=" + jobId);
            return List.of();
        }

        return results.stream()
                .map(doc -> {
                    String candidateText = doc.getText();

                    Map<String, Object> tags = aiTagService.extractTags(jobText, candidateText);
                    List<String> skillsMatched = (List<String>) tags.get("skillsMatched");
                    boolean experienceMatch = (Boolean) tags.get("experienceMatch");

                    return new MatchResponse(
                            doc.getMetadata().get("applicationId").toString(),
                            doc.getMetadata().get("userId").toString(),
                            doc.getScore(),
                            skillsMatched,
                            experienceMatch
                    );
                })
                .toList();
    }
}