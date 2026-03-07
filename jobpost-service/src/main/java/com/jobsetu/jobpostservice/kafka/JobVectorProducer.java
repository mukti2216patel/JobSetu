package com.jobsetu.jobpostservice.kafka;

import com.jobsetu.events.JobVectorEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobVectorProducer {

    @Autowired
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "job-vector-events";

    public void send(JobVectorEvent event) {
        kafkaTemplate.send(TOPIC, event.getJobId(), event);
        log.info("Sent JobVectorEvent for jobId={}", event.getJobId());
    }
}