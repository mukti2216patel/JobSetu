package com.jobsetu.profileservice.kafka;

import com.jobsetu.events.CompanyEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class CompanyEventProducer {

    private static final String TOPIC = "company-events";

    @Autowired
    private KafkaTemplate<String, CompanyEvent> companyKafkaTemplate;

    public void sendCompanyEvent(CompanyEvent event) {
        companyKafkaTemplate.send(TOPIC, event);
        System.out.println("Sent event: " + event);
    }
}
