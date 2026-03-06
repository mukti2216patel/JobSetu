package com.jobsetu.profileservice.kafka;

import com.jobsetu.events.JobSeekerVectorEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSeekerVectorProducer {

    @Qualifier("jobSeekerVectorKafkaTemplate")
    private final KafkaTemplate<String, JobSeekerVectorEvent> kafkaTemplate;

    private static final String TOPIC = "jobseeker-vector-topic";

    public void send(JobSeekerVectorEvent event) {

        kafkaTemplate.send(TOPIC, event.getUserId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("JobSeekerVectorEvent sent for userId={}", event.getUserId());
                    } else {
                        log.error("Failed to send JobSeekerVectorEvent for userId={}", event.getUserId(), ex);
                    }
                });
    }
}
