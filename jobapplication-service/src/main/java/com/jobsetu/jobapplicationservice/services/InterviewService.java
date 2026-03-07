package com.jobsetu.jobapplicationservice.services;

import com.jobsetu.events.JobApplicationStatusUpdatedEvent;
import com.jobsetu.jobapplicationservice.DTO.InterviewResponseDTO;
import com.jobsetu.jobapplicationservice.DTO.RecruiterDTO;
import com.jobsetu.jobapplicationservice.DTO.ScheduleInterviewDTO;
import com.jobsetu.jobapplicationservice.DTO.UpdateInterviewDTO;
import com.jobsetu.jobapplicationservice.clients.ProfileServiceClient;
import com.jobsetu.jobapplicationservice.entities.*;
import com.jobsetu.jobapplicationservice.kafka.JobApplicationProducer;
import com.jobsetu.jobapplicationservice.repositories.InterviewRepository;
import com.jobsetu.jobapplicationservice.repositories.JobApplicationRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final JobApplicationProducer jobApplicationProducer;
    private final ProfileServiceClient profileClient;

    private static final int INTERVIEW_DURATION_MINUTES = 120;
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    public List<InterviewResponseDTO> getInterviewsByDate(
            LocalDate date,
            Long userId
    ) {

        RecruiterDTO recruiter = profileClient.getRecruiterProfile(userId).getBody();

        if (recruiter == null)
            throw new RuntimeException("Recruiter profile not found");

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        return interviewRepository
                .findByRecruiterIdAndDateTimeBetween(
                        recruiter.getId(),
                        start,
                        end
                )
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public InterviewResponseDTO scheduleInterview(
            ScheduleInterviewDTO request,
            Long userId
    ) {

        RecruiterDTO recruiter = profileClient.getRecruiterProfile(userId).getBody();

        if (recruiter == null)
            throw new RuntimeException("Recruiter profile not found");

        Long recruiterId = recruiter.getId();

        JobApplicationEntity application = jobApplicationRepository
                .findById(request.getApplicationId())
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() != ApplicationStatus.SHORTLISTED)
            throw new RuntimeException("Interview can only be scheduled for shortlisted candidates");

        if (interviewRepository.existsByApplicationId(application.getId()))
            throw new RuntimeException("Interview already exists");

        LocalDateTime now = LocalDateTime.now(ZONE);
        LocalDateTime start = request.getDateTime().atZone(ZONE).toLocalDateTime();

        if (start.isBefore(now))
            throw new RuntimeException("Interview cannot be scheduled in the past");

        LocalDateTime end = start.plusMinutes(INTERVIEW_DURATION_MINUTES);

        boolean conflict = interviewRepository.existsOverlappingInterview(
                recruiterId,
                start,
                end
        );

        if (conflict)
            throw new RuntimeException("Recruiter already has interview in this slot");

        InterviewEntity interview = InterviewEntity.builder()
                .application(application)
                .jobId(application.getJobId())
                .recruiterId(recruiterId)
                .dateTime(start)
                .interviewer(request.getInterviewer())
                .link(request.getLink())
                .status(InterviewStatus.SCHEDULED)
                .score(application.getTotalExperience())
                .build();

        InterviewEntity saved = interviewRepository.save(interview);

        application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        jobApplicationRepository.save(application);

        jobApplicationProducer.publishJobApplicationStatusUpdatedEvent(
                JobApplicationStatusUpdatedEvent.newBuilder()
                        .setUserId(application.getUserId())
                        .setApplicationId(application.getId())
                        .setJobId(saved.getJobId())
                        .setStatus(ApplicationStatus.INTERVIEW_SCHEDULED.toString())
                        .build()
        );

        return mapToDTO(saved);
    }

    @Transactional
    public InterviewResponseDTO updateInterview(
            Long interviewId,
            UpdateInterviewDTO request
    ) {

        InterviewEntity interview = interviewRepository
                .findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        LocalDateTime newTime = request.getDateTime().atZone(ZONE).toLocalDateTime();

        LocalDateTime now = LocalDateTime.now(ZONE);

        if (newTime.isBefore(now))
            throw new RuntimeException("Interview cannot be scheduled in past");

        LocalDateTime end = newTime.plusMinutes(INTERVIEW_DURATION_MINUTES);

        boolean conflict = interviewRepository.existsOverlappingInterview(
                interview.getRecruiterId(),
                newTime,
                end
        );

        if (conflict)
            throw new RuntimeException("Time slot already booked");

        interview.setDateTime(newTime);
        interview.setInterviewer(request.getInterviewer());
        interview.setLink(request.getLink());

        return mapToDTO(interviewRepository.save(interview));
    }

    @Transactional
    public void deleteInterview(Long interviewId) {

        InterviewEntity interview = interviewRepository
                .findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        JobApplicationEntity application = interview.getApplication();

        interviewRepository.delete(interview);

        application.setStatus(ApplicationStatus.SHORTLISTED);
        jobApplicationRepository.save(application);
    }

    public List<AvailabilitySlot> getAvailability(
            LocalDate date,
            Long userId
    ) {

        RecruiterDTO recruiter = profileClient.getRecruiterProfile(userId).getBody();

        if (recruiter == null)
            throw new RuntimeException("Recruiter profile not found");

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);

        return interviewRepository
                .findByRecruiterIdAndDateTimeBetween(
                        recruiter.getId(),
                        start,
                        end
                )
                .stream()
                .map(i -> new AvailabilitySlot(
                        i.getDateTime(),
                        i.getDateTime().plusMinutes(INTERVIEW_DURATION_MINUTES),
                        "busy"
                ))
                .collect(Collectors.toList());
    }

    private InterviewResponseDTO mapToDTO(InterviewEntity entity) {

        return InterviewResponseDTO.builder()
                .id(entity.getId())
                .applicationId(entity.getApplication().getId())
                .jobId(entity.getJobId())
                .recruiterId(entity.getRecruiterId())
                .candidateName(entity.getApplication().getFullName())
                .interviewer(entity.getInterviewer())
                .dateTime(entity.getDateTime())
                .link(entity.getLink())
                .status(entity.getStatus())
                .score(entity.getScore())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<InterviewResponseDTO> getInterviewsForJobSeeker(Long userId) {

        return interviewRepository
                .findByApplicationUserIdOrderByDateTimeAsc(userId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public Integer getTotalInterviews(Long userId) {
        List<InterviewEntity> interviewEntities = interviewRepository.findByApplication_UserId(userId);
        if(interviewEntities.isEmpty())
            return 0;
        return interviewEntities.size();
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class AvailabilitySlot {

        private LocalDateTime start;
        private LocalDateTime end;
        private String status;
    }
}