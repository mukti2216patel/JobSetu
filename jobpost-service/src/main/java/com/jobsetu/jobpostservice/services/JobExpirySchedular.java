package com.jobsetu.jobpostservice.services;
//
//import com.jobsetu.auditcommon.AuditActionType;
//import com.jobsetu.auditcommon.AuditEntityType;
//import com.jobsetu.auditcommon.AuditServiceName;
//import com.jobsetu.auditcommon.AuditServiceProducer;
//import com.jobsetu.auditcommon.avro.AuditLogEvent;
//import com.jobsetu.events.JobDocumentDeletedEvent;
//import com.jobsetu.jobpostservice.entities.JobStatus;
//import com.jobsetu.jobpostservice.kafka.JobEventProducer;
//import com.jobsetu.jobpostservice.repositories.JobPostRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.time.ZoneId;
//import java.util.*;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
public class JobExpirySchedular {
//
//    private final JobPostRepository jobPostRepository;
//    private final AuditServiceProducer auditServiceProducer;
//    private final JobEventProducer jobEventProducer;
//
//    @Transactional
//    @Scheduled(cron = "0 0 * * * ?")
//    public void expireJobs() {
//
//        List<UUID> expiredJobIds = jobPostRepository.expireJobsAndReturnIds();
//
//        if (expiredJobIds.isEmpty()) return;
//
//        log.info("Expired {} jobs automatically", expiredJobIds.size());
//
//        for (UUID jobId : expiredJobIds) {
//            JobDocumentDeletedEvent event = JobDocumentDeletedEvent.newBuilder()
//                    .setId(jobId.toString())
//                    .setExpiredAt(Instant.now().toEpochMilli())
//                    .build();
//            jobEventProducer.sendJobDeleted(event);
//        }
//
//        Map<CharSequence, CharSequence> details = new HashMap<>();
//        details.put("expiredCount", String.valueOf(expiredJobIds.size()));
//        details.put("fromStatus", JobStatus.ACTIVE.name());
//        details.put("toStatus", JobStatus.EXPIRED.name());
//
//        AuditLogEvent auditEvent = AuditLogEvent.newBuilder()
//                .setEventId(UUID.randomUUID().toString())
//                .setDetails(details)
//                .setEntityType(AuditEntityType.JOB.name())
//                .setAction(AuditActionType.JOB_EXPIRED.name())
//                .setPerformedBy("SYSTEM")
//                .setTimestamp(System.currentTimeMillis())
//                .setServiceName(AuditServiceName.JOBPOSTSERVICE.name())
//                .build();
//
//        auditServiceProducer.send(auditEvent);
//    }
//
}
