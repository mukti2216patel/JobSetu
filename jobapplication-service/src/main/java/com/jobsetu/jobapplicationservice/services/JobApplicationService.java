package com.jobsetu.jobapplicationservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.events.JobApplicationCreatedEvent;
import com.jobsetu.events.JobApplicationStatusUpdatedEvent;
import com.jobsetu.jobapplicationservice.DTO.*;
import com.jobsetu.jobapplicationservice.clients.AuthServiceClient;
import com.jobsetu.jobapplicationservice.clients.JobPostServiceClient;
import com.jobsetu.jobapplicationservice.clients.ProfileServiceClient;
import com.jobsetu.jobapplicationservice.entities.ApplicationStatus;

import com.jobsetu.jobapplicationservice.entities.JobApplicationEntity;
//import com.jobsetu.jobapplicationservice.kafka.JobApplicationProducer;
import com.jobsetu.jobapplicationservice.kafka.JobApplicationProducer;
import com.jobsetu.jobapplicationservice.repositories.JobApplicationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;

    private final JobPostServiceClient jobPostServiceClient;
    private final AuthServiceClient authServiceClient;
    private final ProfileServiceClient profileServiceClient;

    private final AuditServiceProducer auditServiceProducer;
    private final JobApplicationProducer jobApplicationProducer;
    private final EmailService emailService;
    private final ModelMapper modelMapper;

    public void applyForJob(Long jobId, Long userId, ApplyJobDTO request) {


        JobPostResponseDTO job = jobPostServiceClient.getJobById(jobId).getBody();


        if (job == null) {
            throw new RuntimeException("Job not found");
        }

        if (job.getStatus() != null && !job.getStatus().equalsIgnoreCase("ACTIVE")) {
            throw new RuntimeException("This job is not active anymore");
        }

        UserDTO user = authServiceClient.getCurrentUser(userId).getBody();

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        JobSeekerDTO profile = profileServiceClient.getJobSeekerProfile(userId).getBody();

        if (profile == null) {
            throw new RuntimeException("Profile not found");
        }

        boolean resumeRequired = job.getApplicationSettings() == null
                || job.getApplicationSettings().getResumeRequired() == null
                || job.getApplicationSettings().getResumeRequired();

        boolean coverLetterRequired = job.getApplicationSettings() != null
                && Boolean.TRUE.equals(job.getApplicationSettings().getCoverLetterRequired());

        if (resumeRequired && (profile.getResumeUrl() == null || profile.getResumeUrl().isEmpty())) {
            throw new RuntimeException("Resume is required for this job");
        }

        if (coverLetterRequired && (profile.getCoverLetterUrl() == null || profile.getCoverLetterUrl().isEmpty())) {
            throw new RuntimeException("Cover letter is required for this job");
        }

        JobApplicationEntity application = JobApplicationEntity.builder()
                .jobId(job.getJobId())
                .jobTitle(job.getJobTitle())
                .recruiterId(job.getRecruiterId())
                .companyId(job.getCompanyId())
                .companyName(job.getComapanyName())
                .isRemote(job.getIsRemote())
                .jobCity(job.getCity())
                .jobState(job.getState())
                .jobCountry(job.getCountry())
                .applicationDeadline(job.getApplicationDeadline())
                .jobExpiryDate(job.getJobExpiryDate())
                .jobStatus(job.getStatus())
                .jobTags(job.getTags())

                .userId(userId)
                .fullName(buildFullName(user))
                .email(user.getEmail())
                .phoneCode(user.getPhoneCode())
                .phoneNumber(user.getPhoneNumber())
                .city(user.getCity())
                .state(user.getState())
                .country(user.getCountry())

                // ---------------- PROFILE SNAPSHOT ----------------
                .experienceLevel(profile.getExperienceLevel())
                .profileSummary(profile.getProfileSummary())
                .currentLocation(profile.getCurrentLocation())
                .currentRole(profile.getCurrentRole())
                .jobSeekerId(profile.getId())

                // ---------------- DOCUMENT SNAPSHOT ----------------
                .resumeUrl(profile.getResumeUrl())
                .coverLetterUrl(profile.getCoverLetterUrl())

                // ---------------- MATCHING ----------------
                .skills(profile.getSkills())
                .totalExperience(profile.getTotalExperience())

                // ---------------- APPLICATION INFO ----------------
                .applicantMessage(request != null ? request.getApplicantMessage() : null)
                .status(ApplicationStatus.APPLIED)

                .build();

        JobApplicationEntity saved;
        try {
            saved = jobApplicationRepository.save(application);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new RuntimeException("You already applied for this job");
        }

        JobApplicationCreatedEvent event = JobApplicationCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setApplicationId(saved.getId())
                .setJobId(saved.getJobId())
                .setProfileSummary(saved.getProfileSummary())
                .setUserId(saved.getUserId())
                .setJobSeekerId(saved.getJobSeekerId())
                .setSkills(saved.getSkills() != null
                        ? saved.getSkills().stream()
                        .map(s -> (CharSequence) s)
                        .toList()
                        : List.of())
                .setTotalExperience(saved.getTotalExperience() != null ? saved.getTotalExperience() : null)
                .setStatus(saved.getStatus().name())
                .setAppliedAt(System.currentTimeMillis())
                .build();

        jobApplicationProducer.publishJobApplicationCreatedEvent(event);

        auditServiceProducer.send(
                AuditLogEvent.newBuilder()
                        .setServiceName(AuditServiceName.JOBAPPLICATIONSERVICE.name())
                        .setEventId(UUID.randomUUID().toString())
                        .setEntityId(saved.getId().toString())
                        .setEntityType(AuditEntityType.APPLICATION.name())
                        .setPerformedBy(userId.toString())
                        .setTimestamp(System.currentTimeMillis())
                        .setAction(AuditActionType.APPLICATION_CREATED.name())
                        .build()
        );

        jobPostServiceClient.updateApplicationCount(jobId);
    }

    private String buildFullName(UserDTO user) {
        String first = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String last = user.getLastName() == null ? "" : user.getLastName().trim();

        String full = (first + " " + last).trim();
        return full.isEmpty() ? null : full;
    }

    public List<JobApplicationResponseDTO> getMyApplications(Long userId) {

        return jobApplicationRepository.findAllByUserIdOrderByAppliedAtDesc(userId)
                .stream()
                .map(this::toFullDTO)
                .toList();
    }

    public List<JobApplicationResponseDTO> getRecruiterApplications(Long userId) {

//        return jobApplicationRepository.findAllByUserIdAndApplicationStatusOrderByAppliedAtDesc(userId , ApplicationStatus.APPLIED)
//                .stream()
//                .map(this::toFullDTO)
//                .toList();
        return null;
    }

    public List<JobApplicationResponseDTO> getCompanyApplications(Long companyId) {

        return jobApplicationRepository.findAllByCompanyIdOrderByAppliedAtDesc(companyId)
                .stream()
                .map(this::toFullDTO)
                .toList();
    }

    public List<JobApplicationResponseDTO> getRecruiterApplicationsByJob(Long userId, Long jobId) {

        return jobApplicationRepository
                .findAllByJobIdOrderByAppliedAtDesc(jobId)
                .stream()
                .map(this::toFullDTO)
                .toList();
    }

    private JobApplicationResponseDTO toFullDTO(JobApplicationEntity e) {

        return JobApplicationResponseDTO.builder()
                .id(e.getId())

                .jobId(e.getJobId())
                .jobTitle(e.getJobTitle())
                .recruiterId(e.getRecruiterId())
                .companyId(e.getCompanyId())
                .jobSeekerId(e.getJobSeekerId())
                .userId(e.getUserId())

                .companyName(e.getCompanyName())
                .isRemote(e.getIsRemote())
                .jobCity(e.getJobCity())
                .jobState(e.getJobState())
                .jobCountry(e.getJobCountry())

                .applicationDeadline(e.getApplicationDeadline())
                .jobExpiryDate(e.getJobExpiryDate())
                .jobStatus(e.getJobStatus())
                .jobTags(e.getJobTags())

                .fullName(e.getFullName())
                .email(e.getEmail())
                .phoneCode(e.getPhoneCode())
                .phoneNumber(e.getPhoneNumber())
                .city(e.getCity())
                .state(e.getState())
                .country(e.getCountry())

                .experienceLevel(e.getExperienceLevel())
                .profileSummary(e.getProfileSummary())
                .currentLocation(e.getCurrentLocation())
                .currentRole(e.getCurrentRole())

                .resumeUrl(e.getResumeUrl())
                .coverLetterUrl(e.getCoverLetterUrl())

                .skills(e.getSkills())
                .totalExperience(e.getTotalExperience())

                .applicantMessage(e.getApplicantMessage())
                .status(e.getStatus())

                .appliedAt(e.getAppliedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    @Transactional
    public void rejectApplication(Long applicationId, String userId) {

        JobApplicationEntity application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() == ApplicationStatus.REJECTED) {
            throw new RuntimeException("Application already rejected");
        }

        application.setStatus(ApplicationStatus.REJECTED);
        application.setRejectedAt(LocalDateTime.now());

        JobApplicationEntity saved = jobApplicationRepository.save(application);
        emailService.sendRejectionEmail(
                saved.getEmail(),
                saved.getFullName(),
                saved.getJobTitle(),
                saved.getCompanyName()
        );

        JobApplicationStatusUpdatedEvent event =
                JobApplicationStatusUpdatedEvent.newBuilder()
                        .setApplicationId(application.getId())
                        .setJobId(application.getJobId())
                        .setUserId(application.getUserId())
                        .setStatus(application.getStatus().name())
                        .build();

        jobApplicationProducer.publishJobApplicationStatusUpdatedEvent(event);
    }

    @Transactional
    public void shortlistApplication(Long applicationId, String userId) {

        JobApplicationEntity application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() == ApplicationStatus.SHORTLISTED) {
            throw new RuntimeException("Application already shortlisted");
        }

        if (application.getStatus() == ApplicationStatus.REJECTED) {
            throw new RuntimeException("Cannot shortlist a rejected candidate");
        }
        application.setStatus(ApplicationStatus.SHORTLISTED);
        application.setShortlistedAt(LocalDateTime.now());

        JobApplicationEntity saved = jobApplicationRepository.save(application);
        emailService.sendShortlistEmail(
                saved.getEmail(),
                saved.getFullName(),
                saved.getJobTitle(),
                saved.getCompanyName()
        );

        JobApplicationStatusUpdatedEvent event =
                JobApplicationStatusUpdatedEvent.newBuilder()
                        .setApplicationId(application.getId())
                        .setJobId(application.getJobId())
                        .setUserId(application.getUserId())
                        .setStatus(application.getStatus().name())
                        .build();

            jobApplicationProducer.publishJobApplicationStatusUpdatedEvent(event);
    }

    public List<JobApplicationResponseDTO> getShortlistedApplications() {
        List<JobApplicationEntity> applications =  jobApplicationRepository.findAllByStatus(ApplicationStatus.SHORTLISTED);
        List<JobApplicationResponseDTO> dtos = new ArrayList<>();
        for (JobApplicationEntity application : applications) {
           JobApplicationResponseDTO dto =  modelMapper.map(application, JobApplicationResponseDTO.class);
           dtos.add(dto);
        }
        return dtos;
    }

    public JobApplicationResponseDTO getJobApplicationById(Long applicationId) {
        JobApplicationEntity entity =  jobApplicationRepository.findById(applicationId).orElseThrow(()-> new RuntimeException("Application not found"));
        JobApplicationResponseDTO dto =  modelMapper.map(entity, JobApplicationResponseDTO.class);
        return dto;
    }

    public List<LocalDateTime> getWeeklyApplications() {

        log.info("Fetching applications from last 7 days...");

        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);
        log.debug("Filtering applications after: {}", lastWeek);

        List<JobApplicationEntity> allApplications = jobApplicationRepository.findAll();
        log.debug("Total applications fetched from DB: {}", allApplications.size());

        List<LocalDateTime> result = allApplications.stream()
                .filter(app -> {
                    boolean isValid = app.getAppliedAt() != null &&
                            app.getAppliedAt().isAfter(lastWeek);

                    if (isValid) {
                        log.debug("Valid application found: id={}, appliedAt={}",
                                app.getId(), app.getAppliedAt());
                    }

                    return isValid;
                })
                .map(JobApplicationEntity::getAppliedAt)
                .toList();

        log.info("Total applications in last 7 days: {}", result.size());

        return result;
    }

    public StatsResponseDTO getTotalApplications() {
        Integer total =  jobApplicationRepository.findAll().size();
        return new StatsResponseDTO(total , 0);
    }

    public @Nullable Integer getShortlistedApplicationsCount() {
        return getShortlistedApplications().size();
    }
}
