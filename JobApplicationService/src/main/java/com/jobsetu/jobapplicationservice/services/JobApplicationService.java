package com.jobsetu.jobapplicationservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.jobapplicationservice.DTO.ApplyJobDTO;
import com.jobsetu.jobapplicationservice.entities.ApplicationStatus;
import com.jobsetu.jobapplicationservice.entities.JobApplicationEntity;
import com.jobsetu.jobapplicationservice.repositories.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;

    private final ModelMapper modelMapper;

    private final AuditServiceProducer auditServiceProducer;

    public void applyForJob(Long jobId, Long userId, ApplyJobDTO request) {

        jobApplicationRepository.findByJobIdAndUserId(jobId, userId)
                .ifPresent(a -> {
                    throw new RuntimeException("You already applied for this job");
                });

        JobApplicationEntity application = modelMapper.map(request, JobApplicationEntity.class);

        application.setJobId(jobId);
        application.setUserId(userId);
        application.setStatus(ApplicationStatus.APPLIED);

        JobApplicationEntity saved = jobApplicationRepository.save(application);

        auditServiceProducer.send(AuditLogEvent.newBuilder()
                        .setServiceName(AuditServiceName.JOBAPPLICATIONSERVICE.name())
                        .setEventId(UUID.randomUUID().toString())
                        .setEntityId(saved.getId().toString())
                        .setEntityType(AuditEntityType.APPLICATION.name())
                        .setPerformedBy(userId.toString())
                        .setTimestamp(System.currentTimeMillis())
                        .setAction(AuditActionType.APPLICATION_CREATED.name())
                .build());
    }

    public List<JobApplicationEntity> getMyApplications(Long userId) {
        return jobApplicationRepository.findByUserId(userId);
    }

    public JobApplicationEntity getUserApplicationForJob(Long jobId, Long userId) {
        return jobApplicationRepository.findByJobIdAndUserId(jobId, userId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    public List<JobApplicationEntity> getAllApplicationsForJob(Long jobId) {
        return jobApplicationRepository.findByJobId(jobId);
    }
}
