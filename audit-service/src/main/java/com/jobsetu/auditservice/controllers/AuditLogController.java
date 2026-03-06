package com.jobsetu.auditservice.controllers;

import com.jobsetu.auditservice.entities.AuditLog;
import com.jobsetu.auditservice.services.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/admin/audit")
@RequiredArgsConstructor
@Validated
public class AuditLogController {

    private final AuditLogService auditLogService;

    /** Create a new audit log */
    @PostMapping
    public ResponseEntity<AuditLog> createLog(@RequestBody AuditLog log) {
        return ResponseEntity.ok(auditLogService.createLog(log));
    }

    /** Get all logs for a specific entity (non-paginated) */
    @GetMapping("/logs")
    public ResponseEntity<List<AuditLog>> getLogs(
            @RequestParam String entityType,
            @RequestParam Long entityId
    ) {
        List<AuditLog> logs = auditLogService.getLogs(entityType, entityId);
        return ResponseEntity.ok(logs);
    }

    /** Admin endpoint: Get logs with pagination & filters */
    @GetMapping("/logs/admin")
    public ResponseEntity<Page<AuditLog>> getAdminLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AuditLog> logs = auditLogService.getLogs(entityType, entityId, action, from, to, pageable);
        return ResponseEntity.ok(logs);
    }

    /** Cleanup old logs manually */
    @DeleteMapping("/logs/cleanup")
    public ResponseEntity<String> cleanupLogs(@RequestParam(defaultValue = "6") int months) {
        auditLogService.cleanupOldLogs(months);
        return ResponseEntity.ok("Deleted audit logs older than " + months + " months.");
    }
}
