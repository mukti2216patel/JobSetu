package com.jobsetu.adminservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AuditLogDTO {
    private String entityType;
    private Long entityId;
    private String action;
    private String performedBy;
    private Instant timestamp;
    private String details;
    private String serviceName;
}
