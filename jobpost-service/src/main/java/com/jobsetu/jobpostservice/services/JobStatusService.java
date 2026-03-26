package com.jobsetu.jobpostservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.events.*;
import com.jobsetu.jobpostservice.client.ProfileClient;
import com.jobsetu.jobpostservice.entities.JobPostEntity;
import com.jobsetu.jobpostservice.entities.JobStatus;
import com.jobsetu.jobpostservice.kafka.JobEventProducer;
import com.jobsetu.jobpostservice.kafka.JobVectorProducer;
import com.jobsetu.jobpostservice.repositories.JobPostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobStatusService {

    private final JobPostRepository jobPostRepository;
    private final ProfileClient profileClient;
    private final AuditServiceProducer auditServiceProducer;
    private final JobEventProducer jobEventProducer;
    private final JobVectorProducer jobVectorProducer;


    @Transactional
    public void activateJob(Long jobId, String userId) {

        Map<String, Long> mp = profileClient.getRecruiterByUserId(userId);
        Long recruiterId = mp.get("RecruiterId");

        JobPostEntity job = jobPostRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getRecruiterId().equals(recruiterId)) {
            throw new RuntimeException("Unauthorized job activation");
        }

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT jobs can be activated");
        }

        if (job.getApplicationDeadline() == null ||
                job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new RuntimeException("Invalid or expired deadline");
        }

        job.setStatus(JobStatus.ACTIVE);
        job.setActivatedAt(LocalDateTime.now());
        jobPostRepository.save(job);

        JobDocumentCreatedEvent event = JobDocumentCreatedEvent.newBuilder()
                .setId(job.getId().toString())
                .setJobTitle(safeString(job.getJobTitle()))
                .setJobDescription(job.getJobDescription() != null ? job.getJobDescription() : null)
                .setTags(job.getTags() != null ? job.getTags() : java.util.Collections.emptyList())
                .setCompanyName(safeString(job.getCompanyName())) // required
                .setDepartment(job.getDepartment() != null ? job.getDepartment() : null)
                .setCountry(safeString(job.getCountry()))
                .setState(job.getState() != null ? job.getState() : null)
                .setCity(job.getCity() != null ? job.getCity() : null)
                .setWorkMode(safeString(job.getWorkMode().toString()))
                .setJobType(safeString(job.getJobType().toString()))
                .setMinExperience(job.getMinExperience() != null ? job.getMinExperience() : 0)
                .setSalaryMin(job.getSalaryMin() != null ? job.getSalaryMin().doubleValue() : null)
                .setSalaryMax(job.getSalaryMax() != null ? job.getSalaryMax().doubleValue() : null)
                .setStatus(safeString(job.getStatus().toString()))
                .setCreatedAt(System.currentTimeMillis())
                .setExpiryAt(job.getJobExpiryDate() != null
                        ? job.getJobExpiryDate()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                        : System.currentTimeMillis())
                .build();

        jobEventProducer.sendJobDocumentCreated(event);

        JobCreatedEvent jobCreatedEvent = new JobCreatedEvent();
        jobCreatedEvent.setJobId(job.getId());
        jobCreatedEvent.setCompanyId(job.getCompanyId());

        jobEventProducer.sendJobCreated(jobCreatedEvent);

        JobVectorEvent vectorEvent = JobVectorEvent.newBuilder()
                .setJobId(job.getId().toString())
                .setTitle(safeString(job.getJobTitle()))
                .setDescription(job.getJobDescription() != null ? job.getJobDescription() : null)
                .setSkills(job.getTags() != null ? job.getTags() : Collections.emptyList())
                .setMinExperience(job.getMinExperience() != null ? job.getMinExperience() : 0)
                .setStatus(job.getStatus().name())
                .setEventType(JobVectorEventType.CREATED)
                .setTimestamp(System.currentTimeMillis())
                .build();

        jobVectorProducer.send(vectorEvent);

        auditServiceProducer.send(AuditLogEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEntityType(AuditEntityType.JOB.name())
                .setServiceName(AuditServiceName.JOBPOSTSERVICE.name())
                .setAction(AuditActionType.JOB_ACTIVATED.name())
                .setTimestamp(System.currentTimeMillis())
                .setPerformedBy(userId)
                .setEntityId(jobId.toString())
                .build());

        log.info("Job {} activated successfully", jobId);
    }

    private String safeString(String value) {
        return value != null ? value : "";
    }


    @Transactional
    public void expireJob(Long jobId, String userId) {

        Map<String, Long> mp = profileClient.getRecruiterByUserId(userId);
        Long recruiterId = mp.get("RecruiterId");

        JobPostEntity job = jobPostRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getRecruiterId().equals(recruiterId)) {
            throw new RuntimeException("Unauthorized job expiry");
        }

        if (job.getStatus() != JobStatus.ACTIVE) {
            throw new RuntimeException("Only ACTIVE jobs can be expired");
        }

        job.setStatus(JobStatus.EXPIRED);
        job.setExpiredAt(LocalDateTime.now());

        jobPostRepository.save(job);

        JobDocumentDeletedEvent event = JobDocumentDeletedEvent.newBuilder()
                .setId(job.getId().toString())
                .setExpiredAt(Instant.now().toEpochMilli())
                .build();

        jobEventProducer.sendJobDeleted(event);

        auditServiceProducer.send(
                AuditLogEvent.newBuilder()
                        .setEventId(UUID.randomUUID().toString())
                        .setEntityType(AuditEntityType.JOB.name())
                        .setServiceName(AuditServiceName.JOBPOSTSERVICE.name())
                        .setAction(AuditActionType.JOB_EXPIRED.name())
                        .setTimestamp(System.currentTimeMillis())
                        .setPerformedBy(userId)
                        .setEntityId(jobId.toString())
                        .build()
        );

        log.info("Job {} expired manually", jobId);
    }

}
