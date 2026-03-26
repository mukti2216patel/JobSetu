package com.jobsetu.profileservice.kafka;

import com.jobsetu.events.JobCreatedEvent;
import com.jobsetu.profileservice.services.CompanyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobPostConsumer {

    private final CompanyService companyService;

    @KafkaListener(
            topics = "job.created",
            groupId = "profile-service-group"
    )
    public void handleJobCreated(JobCreatedEvent event) {

        log.info("Received JobDocumentCreatedEvent for jobId={} companyId={}",
                event.getJobId(),
                event.getCompanyId());

        companyService.incrementJobCount(event.getCompanyId());
    }
}
