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

    private final KafkaTemplate<String, Object> jobKafkaTemplate;

    public void sendJobDocumentCreated(JobDocumentCreatedEvent jobDocumentCreatedEvent)
    {
        jobKafkaTemplate.send("job.document.created" , jobDocumentCreatedEvent);
    }

    public void sendJobCreated(JobCreatedEvent  jobCreatedEvent)
    {
        jobKafkaTemplate.send("job.created" , jobCreatedEvent);
    }

    public void sendJobDeleted(JobDocumentDeletedEvent jobDocumentDeletedEvent)
    {
        jobKafkaTemplate.send("job.document.deleted" , jobDocumentDeletedEvent);
    }
}
