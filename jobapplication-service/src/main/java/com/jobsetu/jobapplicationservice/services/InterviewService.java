package com.jobsetu.jobapplicationservice.services;

import com.jobsetu.jobapplicationservice.DTO.InterviewResponseDTO;
import com.jobsetu.jobapplicationservice.DTO.ScheduleInterviewDTO;
import com.jobsetu.jobapplicationservice.entities.InterviewEntity;
import com.jobsetu.jobapplicationservice.entities.InterviewStatus;
import com.jobsetu.jobapplicationservice.entities.JobApplicationEntity;
import com.jobsetu.jobapplicationservice.repositories.InterviewRepository;
import com.jobsetu.jobapplicationservice.repositories.JobApplicationRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public List<InterviewResponseDTO> getInterviewsByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        List<InterviewEntity> interviews = interviewRepository
                .findByDateTimeBetween(startOfDay, endOfDay);

        return interviews.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional
    public InterviewResponseDTO scheduleInterview(ScheduleInterviewDTO request, Long recruiterId) {
        JobApplicationEntity application = jobApplicationRepository
                .findById(request.getApplicationId())
                .orElseThrow(() -> new RuntimeException("Application not found"));

        InterviewEntity interview = InterviewEntity.builder()
                .application(application)
                .jobId(application.getJobId())
                .recruiterId(recruiterId)
                .dateTime(request.getDateTime())
                .interviewer(request.getInterviewer())
                .link(request.getLink())
                .status(InterviewStatus.SCHEDULED)
                .score(application.getTotalExperience())
                .build();

        InterviewEntity saved = interviewRepository.save(interview);
        return mapToDTO(saved);
    }

    @Transactional
    public InterviewResponseDTO updateInterview(Long interviewId, ScheduleInterviewDTO request) {
        InterviewEntity interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        if (request.getDateTime() != null) interview.setDateTime(request.getDateTime());
        if (request.getInterviewer() != null) interview.setInterviewer(request.getInterviewer());
        if (request.getLink() != null) interview.setLink(request.getLink());

        InterviewEntity updated = interviewRepository.save(interview);
        return mapToDTO(updated);
    }

    @Transactional
    public void deleteInterview(Long interviewId) {
        InterviewEntity interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));
        interviewRepository.delete(interview);
    }

    public List<AvailabilitySlot> getAvailability(LocalDate date, Long recruiterId) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        List<InterviewEntity> interviews = interviewRepository
                .findByRecruiterIdAndDateTimeBetween(recruiterId, startOfDay, endOfDay);

        // Map interviews to busy slots
        return interviews.stream()
                .map(i -> new AvailabilitySlot(i.getDateTime(), i.getDateTime().plusMinutes(60), "busy"))
                .collect(Collectors.toList());
    }

    // ---------------- DTO MAPPING ----------------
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

    // ---------------- AVAILABILITY SLOT CLASS ----------------
    @Getter
    @Setter
    @AllArgsConstructor
    public static class AvailabilitySlot {
        private LocalDateTime start;
        private LocalDateTime end;
        private String status; // busy / free
    }

}