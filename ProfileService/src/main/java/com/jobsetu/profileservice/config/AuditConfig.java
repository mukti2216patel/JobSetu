package com.jobsetu.profileservice.config;

import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class AuditConfig {

    @Bean
    public AuditServiceProducer auditServiceProducer(
            KafkaTemplate<String, AuditLogEvent> auditKafkaTemplate
    ) {
        return new AuditServiceProducer(auditKafkaTemplate);
    }
}
