package com.jobsetu.jobpostservice.consumers;

import com.jobsetu.events.JobApplicationCreatedEvent;
import com.jobsetu.jobpostservice.entities.JobPostEntity;
import com.jobsetu.jobpostservice.repositories.JobPostRepository;
import com.netflix.discovery.converters.Auto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class JobApplicationConsumer {
    private JobPostRepository jobPostRepository;

    @KafkaListener(
            topics = "job-application-created",
            groupId = "jobpost-group"
    )
    public void handleJobApplicationCreated(JobApplicationCreatedEvent event) {
        log.info("Received JobApplicationCreatedEvent for applicationId={}",
                event.getApplicationId());
        JobPostEntity jobPost = jobPostRepository.findById(event.getJobId()).orElseThrow(()->new RuntimeException("JobApplicationCreatedEvent not found"));
        Integer count = jobPost.getApplicationCount();
        jobPost.setApplicationCount(count + 1);
        jobPostRepository.save(jobPost);
    }
}