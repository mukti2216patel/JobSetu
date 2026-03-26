package com.jobsetu.aimatchingservice.kafka;

import com.jobsetu.aimatchingservice.component.JobSeekerTextBuilder;
import com.jobsetu.events.JobSeekerVectorEvent;
import com.jobsetu.events.JobSeekerVectorEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSeekerVectorListener {

    private final VectorStore vectorStore;
    private final JobSeekerTextBuilder jobSeekerTextBuilder;

    private String buildUUID(String userId) {
        return UUID.nameUUIDFromBytes(
                ("jobseeker-" + userId).getBytes()
        ).toString();
    }

    @KafkaListener(
            topics = "jobseeker-vector-topic",
            groupId = "ai-matching-service"
    )
    public void listen(JobSeekerVectorEvent event) {

        if (event == null || event.getUserId() == null) {
            log.warn("Invalid JobSeekerVectorEvent received");
            return;
        }

        String userId = String.valueOf(event.getUserId());
        String documentId = buildUUID(userId);

        log.info("Received JobSeekerVectorEvent for userId={}", userId);

        if (event.getEventType() == JobSeekerVectorEventType.DELETED) {

            vectorStore.delete(List.of(documentId));

            log.info("Deleted embedding for userId={}", userId);
            return;
        }

        String text = jobSeekerTextBuilder.build(event);

        Document document = new Document(
                documentId,
                text,
                Map.of(
                        "type", "jobseeker",
                        "userId", userId
                )
        );

        // remove old vector
        vectorStore.delete(List.of(documentId));

        // store new vector
        vectorStore.add(List.of(document));

        log.info("Stored/Updated embedding for userId={}", userId);
    }
}