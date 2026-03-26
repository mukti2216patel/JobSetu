package com.jobsetu.aimatchingservice.kafka;

import com.jobsetu.aimatchingservice.component.JobTextBuilder;
import com.jobsetu.events.JobVectorEvent;
import com.jobsetu.events.JobVectorEventType;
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
public class JobVectorListener {

    private final VectorStore vectorStore;
    private final JobTextBuilder jobTextBuilder;

    private String buildUUID(String jobId) {
        return UUID.nameUUIDFromBytes(
                ("job-" + jobId).getBytes()
        ).toString();
    }

    @KafkaListener(
            topics = "job-vector-events",
            groupId = "ai-matching-service"
    )
    public void listen(JobVectorEvent event) {

        String uuid = buildUUID(event.getJobId());

        if (event.getEventType() == JobVectorEventType.DELETED) {

            vectorStore.delete(List.of(uuid));
            log.info("Job vector deleted: {}", event.getJobId());
            return;
        }

        String text = jobTextBuilder.build(event);

        Document document = new Document(
                uuid,
                text,
                Map.of(
                        "type", "job",
                        "jobId", event.getJobId()
                )
        );

        vectorStore.delete(List.of(uuid));
        vectorStore.add(List.of(document));

        log.info("Job vector stored: {}", event.getJobId());
    }
}