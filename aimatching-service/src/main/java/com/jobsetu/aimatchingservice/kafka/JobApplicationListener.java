package com.jobsetu.aimatchingservice.kafka;

import com.jobsetu.aimatchingservice.component.ApplicationTextBuilder;
import com.jobsetu.events.JobApplicationCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationListener {
    @Autowired
    private final VectorStore vectorStore;
    private final ApplicationTextBuilder applicationTextBuilder;

    @KafkaListener(
            topics = "job-application-created",
            groupId = "ai-matching-service"
    )
    public void handleJobApplicationCreated(JobApplicationCreatedEvent event) {

        String applicationId = String.valueOf(event.getApplicationId());
        String documentId = "application-" + applicationId;
        UUID uuid = UUID.nameUUIDFromBytes(documentId.getBytes());
        log.info("Received JobApplicationCreatedEvent for applicationId={}", applicationId);

        String text = applicationTextBuilder.build(event);

        Document document = new Document(
                uuid.toString(),
                text,
                Map.of(
                        "type", "application",
                        "applicationId", applicationId,
                        "jobId", String.valueOf(event.getJobId()),
                        "userId", String.valueOf(event.getUserId()),
                        "jobSeekerId", event.getJobSeekerId() != null
                                ? String.valueOf(event.getJobSeekerId())
                                : "null",
                        "status", event.getStatus()
                )
        );

        vectorStore.add(List.of(document));

        log.info("Stored embedding for applicationId={}", applicationId);
    }
}