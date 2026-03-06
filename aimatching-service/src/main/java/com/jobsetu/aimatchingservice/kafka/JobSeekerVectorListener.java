package com.jobsetu.aimatchingservice.kafka;


import com.jobsetu.aimatchingservice.component.JobSeekerTextBuilder;
import com.jobsetu.events.JobSeekerVectorEvent;
import com.jobsetu.events.JobSeekerVectorEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSeekerVectorListener {
    @Autowired
    private final VectorStore vectorStore;
    private final JobSeekerTextBuilder jobSeekerTextBuilder;

    @KafkaListener(
            topics = "jobseeker-vector-topic",
            groupId = "ai-matching-service"
    )
    public void listen(JobSeekerVectorEvent event) {

        String userId = (String) event.getUserId();
        String documentId = "jobseeker-" + userId;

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

        vectorStore.add(List.of(document));

        log.info("Stored/Updated embedding for userId={}", userId);
    }
}