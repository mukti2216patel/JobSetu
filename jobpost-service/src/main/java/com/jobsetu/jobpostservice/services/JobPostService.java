package com.jobsetu.jobpostservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.events.JobDocumentDeletedEvent;
import com.jobsetu.jobpostservice.DTO.*;
import com.jobsetu.jobpostservice.client.ProfileClient;
import com.jobsetu.jobpostservice.configs.JobPostMapper;
import com.jobsetu.jobpostservice.entities.*;
import com.jobsetu.jobpostservice.kafka.JobEventProducer;
import com.jobsetu.jobpostservice.repositories.JobPostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobPostService {

    private final JobPostRepository jobPostRepository;
    private final ProfileClient profileClient;
    private final AuditServiceProducer auditProducer;
    private final JobEventProducer jobEventProducer;

    @Transactional
    public JobPostEntity createJob(PostJobRequestDTO dto, String userId) {
        Map<String, Long> mp = profileClient.getRecruiterByUserId(userId);
        Long recruiterId = mp.get("RecruiterId");
        Long companyId = mp.get("CompanyId");
        CompanyDTO companyDTO = profileClient.getCompanyById(companyId.toString());
        dto.setStatus(JobStatus.DRAFT);
        dto.setCompanyName(companyDTO.getName());
        JobPostEntity jobPost = JobPostMapper.toEntity(dto, recruiterId, companyId);
        JobPostEntity saved = jobPostRepository.save(jobPost);
        auditProducer.send(AuditLogEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEntityType(AuditEntityType.JOB.name())
                .setEntityId(saved.getId().toString())
                .setAction(AuditActionType.JOB_CREATED.name())
                .setTimestamp(System.currentTimeMillis())
                .setServiceName(AuditServiceName.JOBPOSTSERVICE.name())
                        .setPerformedBy(userId.toString())
                .build()
        );
        return saved;
    }

    public List<JobPostResponseDTO> getAllJobsByRecruiter(String userId) {
        Map<String, Long> mp = profileClient.getRecruiterByUserId(userId);
        Long recruiterId = mp.get("RecruiterId");
        List<JobPostEntity> alljobs = jobPostRepository.getAllByRecruiterIdOrderByCreatedAtDesc(recruiterId);
        List<JobPostResponseDTO> dtos = new ArrayList<>();
        for (JobPostEntity jobPostEntity : alljobs) {
            dtos.add(JobPostMapper.toDto(jobPostEntity));
        }
        return dtos;
    }

    public String deleteJob(String jobId) {
         jobPostRepository.deleteById(Long.valueOf(jobId));
        auditProducer.send(AuditLogEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEntityType(AuditEntityType.JOB.name())
                .setEntityId(jobId)
                .setAction(AuditActionType.JOB_DELETED.name())
                .setTimestamp(System.currentTimeMillis())
                .setServiceName(AuditServiceName.JOBPOSTSERVICE.name())
                .build()
        );

        jobEventProducer.sendJobDeleted(JobDocumentDeletedEvent.newBuilder()
                .setId(jobId)
                .setExpiredAt(Instant.now().toEpochMilli())
                .build()
        );

        return "Delete Job Succesfully : {}" + jobId;
    }

    @Transactional
    public JobPostResponseDTO updateJob(String jobId, PostJobRequestDTO dto, String userId) {

        Map<String, Long> mp = profileClient.getRecruiterByUserId(userId);
        Long recruiterId = mp.get("RecruiterId");

        JobPostEntity existing = jobPostRepository.findById(Long.valueOf(jobId))
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!existing.getRecruiterId().equals(recruiterId)) {
            throw new RuntimeException("Unauthorized job update");
        }

        log.info("Updating Job Id: {} ", existing.getId());

        JobPostMapper.updateEntity(existing, dto);

        log.info("Existing obj : {}", existing.toString());
        JobPostEntity updated = jobPostRepository.save(existing);

        log.info("Updated Job : {}", updated.toString());

        return JobPostMapper.toDto(updated);
    }

    public JobPostResponseDTO getJobById(String jobId) {
        JobPostEntity jobPost = jobPostRepository.findById(Long.valueOf(jobId))
                .orElseThrow(() -> new RuntimeException("Job not found"));
        log.info(jobPost.getStatus().toString());
        return JobPostMapper.toDto(jobPost);
    }

    public List<String> addTagsToJob(Long jobId, List<String> tags) {
        JobPostEntity jobPost = jobPostRepository.findById(Long.valueOf(jobId))
                .orElseThrow(() -> new RuntimeException("Job not found"));
        List<String> existingTags = jobPost.getTags();
        existingTags.addAll(tags);
        jobPost.setTags(existingTags);
        jobPostRepository.save(jobPost);
        return tags;
    }

    public List<JobPostResponseDTO> getAllJobs() {
        List<JobPostEntity> jobPosts = jobPostRepository.findAllByStatus(JobStatus.ACTIVE);

        List<JobPostResponseDTO> dtos = new ArrayList<>();
        for (JobPostEntity job : jobPosts) {
            JobPostResponseDTO dto = JobPostMapper.toDto(job); // companyName is already in entity
            dtos.add(dto);
        }
        return dtos;
    }

    public Integer incrementViewCount(String jobId) {
        JobPostEntity jobPost = jobPostRepository.findById(Long.valueOf(jobId)).orElseThrow(() -> new RuntimeException("Job not found"));

        Integer currentViews = jobPost.getViewCount();
        if (currentViews == null) currentViews = 0;
        jobPost.setViewCount(currentViews + 1);
        JobPostEntity saved = jobPostRepository.save(jobPost);
        return saved.getViewCount();
    }

    public StatsResponseDTO getActiveJobStats() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        LocalDateTime lastStart = currentStart.minusMonths(1);
        LocalDateTime lastEnd = currentStart.minusSeconds(1);

        long current = jobPostRepository.countActiveJobsBetweenDates(JobStatus.ACTIVE, currentStart, now);
        long last = jobPostRepository.countActiveJobsBetweenDates(JobStatus.ACTIVE,lastStart, lastEnd);

        double percent = 0;
        if (last > 0) {
            percent = ((double)(current - last) / last) * 100;
        }

        return new StatsResponseDTO(current, percent);
    }


    public List<JobPostResponseDTO> getAllActiveJobs(Long userId) {
        Map<String, Long> mp = profileClient.getRecruiterByUserId(userId.toString());
        Long recruiterId = mp.get("RecruiterId");
        List<JobPostEntity> jobPostEntities = jobPostRepository.getAllByStatusAndRecruiterId(JobStatus.ACTIVE, recruiterId);
        List<JobPostResponseDTO> dtos = jobPostEntities.stream().map(JobPostMapper::toDto).collect(Collectors.toList());
        return dtos;
    }

    public List<LocalDateTime> getWeeklyActivatedJobs() {
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);

        return jobPostRepository.findAll().stream()
                .filter(job -> job.getActivatedAt() != null &&
                        job.getActivatedAt().isAfter(lastWeek))
                .map(JobPostEntity::getActivatedAt)
                .toList();
    }

    public List<JobPostResponseDTO> getTopJobs() {
        List<JobPostEntity> jobs = jobPostRepository.findTop10ByStatusOrderByApplicationCountDesc(JobStatus.ACTIVE);
        return jobs.stream().map(JobPostMapper::toDto).collect(Collectors.toList());
    }

    public void updateApplicationCount(Long jobId) {
        JobPostEntity entity = jobPostRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        entity.setApplicationCount(entity.getApplicationCount() + 1);
        jobPostRepository.save(entity);
    }
}