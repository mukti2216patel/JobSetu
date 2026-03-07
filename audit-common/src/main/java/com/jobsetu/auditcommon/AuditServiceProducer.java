package com.jobsetu.auditcommon;

import com.jobsetu.auditcommon.avro.AuditLogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuditServiceProducer {

    @Autowired
    @Qualifier("auditKafkaTemplate")
    private final KafkaTemplate<String, Object> auditKafkaTemplate;
    private static final String TOPIC = "audit-logs";

    public void send(AuditLogEvent event) {
        try {
            auditKafkaTemplate.send(TOPIC, event.getEntityId().toString(), event);
        } catch (Exception e) {
            log.error("Exception while sending audit event: {}", event, e);
        }
    }
}
