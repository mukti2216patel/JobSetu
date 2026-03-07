package com.jobsetu.jobapplicationservice.kafka;

import com.jobsetu.events.JobApplicationCreatedEvent;
import com.jobsetu.events.JobApplicationStatusUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationProducer {

    @Autowired
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishJobApplicationCreatedEvent(JobApplicationCreatedEvent event) {

        String key = String.valueOf(event.getApplicationId());
        String TOPIC = "job-application-created";
        kafkaTemplate.send(TOPIC, key, event);
        log.info("Published JobApplicationCreatedEvent for applicationId={}",
                event.getApplicationId());
    }

    public void publishJobApplicationStatusUpdatedEvent(JobApplicationStatusUpdatedEvent event)
    {
        String key = String.valueOf(event.getApplicationId());
        String TOPIC = "job-application-status-updated";
        kafkaTemplate.send(TOPIC, key, event);
        log.info("Published JobApplicationStatusUpdatedEvent for applicationId={}",
                event.getApplicationId());
    }
}