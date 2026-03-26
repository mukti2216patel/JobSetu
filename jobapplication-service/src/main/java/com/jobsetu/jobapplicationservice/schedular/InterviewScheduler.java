package com.jobsetu.jobapplicationservice.schedular;

import com.jobsetu.jobapplicationservice.entities.ApplicationStatus;
import com.jobsetu.jobapplicationservice.entities.InterviewEntity;
import com.jobsetu.jobapplicationservice.entities.InterviewStatus;
import com.jobsetu.jobapplicationservice.entities.JobApplicationEntity;
import com.jobsetu.jobapplicationservice.repositories.InterviewRepository;
import com.jobsetu.jobapplicationservice.repositories.JobApplicationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewScheduler{

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;

    @Scheduled(cron = "0 0 * * * *") // every hour
    @Transactional
    public void closeExpiredInterviews() {

        LocalDateTime now = LocalDateTime.now();

        List<InterviewEntity> expiredInterviews =
                interviewRepository.findByDateTimeBeforeAndStatus(now, InterviewStatus.SCHEDULED);

        for (InterviewEntity interview : expiredInterviews) {

            interview.setStatus(InterviewStatus.COMPLETED);
            interviewRepository.save(interview);

            JobApplicationEntity application = interview.getApplication();

            if (application.getStatus() == ApplicationStatus.INTERVIEW_SCHEDULED) {
                application.setStatus(ApplicationStatus.CLOSED);
                jobApplicationRepository.save(application);
            }
        }
    }
}
