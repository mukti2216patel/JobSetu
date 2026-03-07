package com.jobsetu.profileservice.kafka;

import com.jobsetu.events.CompanyEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class CompanyEventProducer {

    private static final String TOPIC = "company-events";
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendCompanyEvent(CompanyEvent event) {
        kafkaTemplate.send(TOPIC, event);
        System.out.println("Sent event: " + event);
    }
}
