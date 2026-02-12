package com.jobsetu.auditservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.auditservice.entities.AuditLog;
import com.jobsetu.auditservice.services.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogKafkaConsumer {

    private final AuditLogService auditLogService;
    private final KafkaTemplate<String, AuditLogEvent> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(
            topics = "audit-logs",
            groupId = "audit-service-group"
    )
    public void consume(AuditLogEvent event) {
        try {
            AuditLog log = AuditLog.builder()
                    .entityType(event.getEntityType().toString())
                    .entityId(Long.parseLong(event.getEntityId().toString()))
                    .action(event.getAction().toString())
                    .performedBy(event.getPerformedBy() == null ? null : event.getPerformedBy().toString())
                    .timestamp(Instant.ofEpochMilli(event.getTimestamp()))
                    .details(event.getDetails() == null ? null :
                            event.getDetails().entrySet().stream()
                                    .collect(Collectors.toMap(
                                            e -> e.getKey().toString(),
                                            e -> e.getValue().toString()
                                    ))
                    )
                    .serviceName(event.getServiceName() == null ? null : event.getServiceName().toString())
                    .build();

            auditLogService.createLog(log);

        } catch (Exception e) {
            log.error("Failed to consume audit event: {}", event, e);
            kafkaTemplate.send("audit-logs-dlq", event.getEntityId().toString(), event);
        }
    }
}
