package com.jobsetu.auditcommon;

import com.jobsetu.auditcommon.avro.AuditLogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuditServiceProducer {

    private final KafkaTemplate<String, AuditLogEvent> kafkaTemplate;
    private static final String TOPIC = "audit-logs";

    public void send(AuditLogEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.getEntityId().toString(), event);
        } catch (Exception e) {
            log.error("Exception while sending audit event: {}", event, e);
        }
    }
}
