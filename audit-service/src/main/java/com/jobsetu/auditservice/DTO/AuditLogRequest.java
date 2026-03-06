package com.jobsetu.auditservice.DTO;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AuditLogRequest {
    private String entityType;    // e.g., "COMPANY", "JOB", "USER"
    private Long entityId;        // ID of the entity
    private String action;        // e.g., "CREATED", "APPROVED", "LOGIN", "JOB_EXPIRED"
    private Long performedBy;     // userId or adminId
    private Instant timestamp;    // optional, default to now
    private String details;       // JSON string with extra info
    private String serviceName;
}
