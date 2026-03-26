package com.jobsetu.aimatchingservice.kafka;

import com.jobsetu.aimatchingservice.component.ApplicationTextBuilder;
import com.jobsetu.aimatchingservice.repositories.AIMatchResultRepository;
import com.jobsetu.events.JobApplicationCreatedEvent;
import com.jobsetu.events.JobApplicationStatusUpdatedEvent;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationListener {

    private final VectorStore vectorStore;
    private final ApplicationTextBuilder applicationTextBuilder;
    private final AIMatchResultRepository aiMatchResultRepository;

    private String buildUUID(Long applicationId) {
        return UUID.nameUUIDFromBytes(
                ("application-" + applicationId).getBytes()
        ).toString();
    }
    @KafkaListener(topics = "job-application-created", groupId = "ai-matching-service")
    public void handleApplicationCreated(JobApplicationCreatedEvent event) {
        log.info("Processing Application ID: {}", event.getApplicationId());

        try {
            // 1. Generate the same UUID every time for this ID
            String uuid = buildUUID(event.getApplicationId());
            String text = applicationTextBuilder.build(event);

            // 2. Create the document
            Document document = new Document(
                    uuid,
                    text,
                    Map.of(
                            "type", "application",
                            "applicationId", String.valueOf(event.getApplicationId()),
                            "jobId", String.valueOf(event.getJobId()),
                            "userId", String.valueOf(event.getUserId())
                    )
            );

            // 3. Add to store. If uuid exists, it OVERWRITES. No more duplicates.
            vectorStore.add(List.of(document));
            log.info("Application vector upserted (overwritten if existed): {}", event.getApplicationId());

        } catch (Exception e) {
            log.error("Error processing application event", e);
        }
    }

    @Transactional
    @KafkaListener(
            topics = "job-application-status-updated",
            groupId = "ai-matching-service"
    )
    public void handleStatusUpdate(JobApplicationStatusUpdatedEvent event) {

        log.info("Received JobApplicationStatusUpdatedEvent: applicationId={}, status={}",
                event.getApplicationId(), event.getStatus() ,event.getJobId());
        log.info("-------------------------------------------------");
            try {
                aiMatchResultRepository.deleteByApplicationIdAndJobId(
                        event.getApplicationId(),
                        event.getJobId()
                );

                String uuid = buildUUID(event.getApplicationId());
                vectorStore.delete(List.of(uuid));

                log.info("Cleaned up application from AI matching. applicationId={}",
                        event.getApplicationId());

            } catch (Exception e) {
                log.error("Error while handling status update. applicationId={}",
                        event.getApplicationId(), e);
            }
    }
}