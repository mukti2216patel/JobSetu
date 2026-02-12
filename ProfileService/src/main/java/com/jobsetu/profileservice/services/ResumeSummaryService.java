package com.jobsetu.profileservice.services;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeSummaryService {

    private final OllamaChatModel ollamaChatModel;

    public String extractText(MultipartFile file) throws IOException {
        Resource resource = new InputStreamResource(file.getInputStream()) {
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };

        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> documents = reader.read();

        return documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));
    }

    @Async
    public CompletableFuture<String> generateSummary(String resumeText) {
        String prompt = """
You are an AI assistant that writes professional resume summaries.
Requirements:
- Write a natural, human-like summary of the candidate.
- Use first person (“I”, “me”) instead of third person (“he/she” or “they”)
- Avoid clichés like "highly motivated", "detail-oriented", "proven experience".
- Focus on real skills, projects, achievements, and education.
- Keep it simple and readable, like a human wrote it.
- Keep it between 50 and 100 words.
- Output ONLY the summary text strictly not a single word before summary and after summary like here is your summary : or in end generally u ask do you need any more etc.
Candidate Resume:
%s
""".formatted(resumeText);

        String summary = ollamaChatModel.call(prompt);
        return CompletableFuture.completedFuture(summary);
    }
}
