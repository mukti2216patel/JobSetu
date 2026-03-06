package com.jobsetu.aimatchingservice.kafka;

import com.jobsetu.aimatchingservice.component.JobTextBuilder;
import com.jobsetu.events.JobVectorEvent;
import com.jobsetu.events.JobVectorEventType;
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
public class JobVectorListener {
    @Autowired
    private final VectorStore vectorStore;
    private final JobTextBuilder jobTextBuilder;

    @KafkaListener(
            topics = "job-vector-events",
            groupId = "ai-matching-service"
    )
    public void listen(JobVectorEvent event) {

        String jobId =  event.getJobId();
        String uuidSource = "job-" + jobId;
        UUID uuid = UUID.nameUUIDFromBytes(uuidSource.getBytes());

        log.info("Received JobVectorEvent for jobId={}", jobId);
        log.info("Received JobVectorEvent for jobId={}", jobId);
        log.info("Received JobVectorEvent for jobId={}", jobId);
        log.info("Received JobVectorEvent for jobId={}", jobId);

        if (event.getEventType() == JobVectorEventType.DELETED) {

            vectorStore.delete(List.of(uuid.toString()));

            log.info("Deleted embedding for jobId={}", jobId);
            return;
        }

        String text = jobTextBuilder.build(event);
        Document document = new Document(
                uuid.toString(),
                text,
                Map.of(
                        "type", "job",
                        "jobId", jobId
                )
        );

        vectorStore.add(List.of(document));

        log.info("Stored/Updated embedding for jobId={}", jobId);
    }
}