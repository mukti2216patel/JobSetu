package com.jobsetu.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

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
    private Map<String, String> details;
    private String serviceName;
}
