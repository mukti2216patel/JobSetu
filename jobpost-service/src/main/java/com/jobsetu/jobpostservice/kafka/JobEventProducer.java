package com.jobsetu.jobpostservice.kafka;


import com.jobsetu.events.JobCreatedEvent;
import com.jobsetu.events.JobDocumentCreatedEvent;
import com.jobsetu.events.JobDocumentDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendJobCreated(JobCreatedEvent  jobCreatedEvent)
    {
        kafkaTemplate.send("job.created" , jobCreatedEvent);
    }
}
