package com.jobsetu.jobsearchservice.kafka;

import com.jobsetu.events.JobDocumentCreatedEvent;
import com.jobsetu.events.JobDocumentDeletedEvent;
import com.jobsetu.jobsearchservice.document.JobDocument;
import com.jobsetu.jobsearchservice.repositories.JobSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobSearchEventConsumer {

    private final JobSearchRepository jobSearchRepository;

    @KafkaListener(topics = "job.document.created", groupId = "job-search-service")
    public void consumeJobCreated(JobDocumentCreatedEvent event) {

        log.info("Received JobDocumentCreatedEvent: {}", event);

        LocalDateTime createdAt = Instant.ofEpochMilli(event.getCreatedAt())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        JobDocument doc = JobDocument.builder()
                .id(event.getId())
                .jobTitle(event.getJobTitle())
                .jobDescription(event.getJobDescription())
                .tags(event.getTags())
                .companyName(event.getCompanyName())
                .country(event.getCountry())
                .state(event.getState())
                .city(event.getCity())
                .department(event.getDepartment())
                .workMode(event.getWorkMode())
                .jobType(event.getJobType())
                .minExperience(event.getMinExperience())
                .salaryMin(event.getSalaryMin())
                .salaryMax(event.getSalaryMax())
                .status(event.getStatus())
                .createdAt(event.getCreatedAt())
                .build();

        jobSearchRepository.save(doc);
        log.info("Indexed job {} into Elasticsearch", event.getId());
    }

    @KafkaListener(topics = "job.document.deleted", groupId = "job-search-service")
    public void consumeJobDeleted(JobDocumentDeletedEvent event) {

        log.info("Received JobDocumentDeletedEvent: {}", event.getId());

        jobSearchRepository.deleteById(event.getId());
        log.info("Deleted job {} from Elasticsearch expired At : {}", event.getId() , event.getExpiredAt());
    }
}