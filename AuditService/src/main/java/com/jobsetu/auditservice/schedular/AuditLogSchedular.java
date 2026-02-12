package com.jobsetu.auditservice.schedular;


import com.jobsetu.auditservice.services.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditLogSchedular {

    private final AuditLogService auditLogService;

    // Run every day at midnight
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanup() {
        auditLogService.cleanupOldLogs(12); // delete logs older than 12 months
    }
}
