package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.repositories.JobSeekerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeProcessingService {

    private final ResumeSummaryService resumeSummaryService;
    private final JobSeekerRepository jobSeekerRepository;

    @Async
    public void processResumeSummary(JobSeekerEntity jobSeekerEntity, MultipartFile file) {
        try {
            log.info("inside processResumeSummary");
            String resumeText = resumeSummaryService.extractText(file);
            log.info(resumeText);
            String summary = resumeSummaryService.generateSummary(resumeText).join(); // wait for async call
            jobSeekerEntity.setProfileSummary(summary);
            jobSeekerRepository.save(jobSeekerEntity);
            log.info("Resume summary generated and saved for userId={}", jobSeekerEntity.getUserId());
        } catch (Exception e) {
            log.error("Error generating summary for userId={}", jobSeekerEntity.getUserId(), e);
        }
    }
}
