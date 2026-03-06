package com.jobsetu.jobapplicationservice.kafka;

import com.jobsetu.events.JobApplicationCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationProducer {

    @Qualifier("jobProducerKafkaTemplate")
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "job-application-created";

    public void publishJobApplicationCreatedEvent(JobApplicationCreatedEvent event) {

        String key = String.valueOf(event.getApplicationId());

        kafkaTemplate.send(TOPIC, key, event);

        log.info("Published JobApplicationCreatedEvent for applicationId={}",
                event.getApplicationId());
    }
}