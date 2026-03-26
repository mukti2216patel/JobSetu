package com.jobsetu.auditservice.DTO;

import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDTO {
    private String entityType;
    private Long entityId;
    private String action;
    private String performedBy;
    private Instant timestamp;
    private String details;
    private String serviceName;
}
