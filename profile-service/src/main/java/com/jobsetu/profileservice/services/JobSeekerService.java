package com.jobsetu.profileservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.events.Education;
import com.jobsetu.events.Experience;
import com.jobsetu.events.JobSeekerVectorEvent;
import com.jobsetu.events.JobSeekerVectorEventType;
import com.jobsetu.profileservice.DTO.*;
import com.jobsetu.profileservice.entities.JobSeekerEducationEntity;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.entities.JobSeekerExperienceEntity;
import com.jobsetu.profileservice.kafka.JobSeekerVectorProducer;
import com.jobsetu.profileservice.repositories.JobSeekerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSeekerService {

    private final JobSeekerRepository jobSeekerRepository;
    private final ModelMapper modelMapper;
    private final FileUploadService fileUploadService;
    private final ResumeService resumeService;
    private final JobSeekerVectorProducer jobSeekerVectorProducer;

    @Value("${aws.region}")
    private String region;
    @Value("${aws.s3.bucket.name}")
    private String bucketName;


    public JobSeekerEntity createJobSeekerProfile(Long userId) {
        log.info("inside service createJobSeekerProfile for userId: {}", userId);
        if (jobSeekerRepository.existsByUserId(userId)) {
            throw new RuntimeException("JobSeeker profile already exists");
        }

        JobSeekerEntity entity = JobSeekerEntity.builder()
                .userId(userId)
                .build();
        log.info("Created JobSeekerEntity: {}", entity);
        return jobSeekerRepository.save(entity);
    }

    public JobSeekerDTO getJobseekerProfile(Long userId) {
       JobSeekerEntity jobSeekerEntity =  jobSeekerRepository.findByUserId(userId).orElseThrow(()->{throw new RuntimeException("JobSeeker profile not found");});
       JobSeekerDTO jobSeekerDTO = modelMapper.map(jobSeekerEntity , JobSeekerDTO.class);
       return jobSeekerDTO;
    }

    @Transactional
    public CandidateResumeDTO uploadFile(Long userId, UploadJobseekerDocDTO docDTO) {

        JobSeekerEntity jobSeekerEntity = jobSeekerRepository
                .findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("JobSeeker profile not found"));

        MultipartFile file = docDTO.getFile();
        FileType fileType = docDTO.getType();

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is missing");
        }

        String basePath = "jobseekers/" + jobSeekerEntity.getUserId() + "/uploads";
        String fileSuffix = fileType == FileType.RESUME ? "resume" : "coverletter";
        String fileName = fileSuffix + "-" + UUID.randomUUID() + "-" + file.getOriginalFilename();

        String s3Key = fileUploadService.uploadFile(file, basePath + "/" + fileName);

        String fullUrl = "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + s3Key;

        if (fileType == FileType.RESUME) {

            jobSeekerEntity.setResumeUrl(fullUrl);
            JobSeekerEntity updatedEntity = jobSeekerRepository.save(jobSeekerEntity);

            CandidateResumeDTO dto = new CandidateResumeDTO();
            try {
                dto = resumeService.parseAndSaveResume(userId, file);
            } catch (Exception e) {
                throw new RuntimeException("Resume parsing failed", e);
            }

            dto.setResumeUrl(fullUrl);
//            JobSeekerVectorEvent event = buildVectorEvent(updatedEntity, "UPDATED");
//            jobSeekerVectorProducer.send(event);
            return dto;
        }
        jobSeekerEntity.setCoverLetterUrl(fullUrl);
        jobSeekerRepository.save(jobSeekerEntity);

        CandidateResumeDTO dto = new CandidateResumeDTO();
        dto.setCoverLetterUrl(fullUrl);
        return dto;
    }


    public void deleteJobSeekerFile(Long userId, String fileType) {
        JobSeekerEntity jobSeeker = jobSeekerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("JobSeeker profile not found"));

        String s3Key = null;

        if ("RESUME".equalsIgnoreCase(fileType)) {
            s3Key = jobSeeker.getResumeUrl();
            jobSeeker.setResumeUrl(null);
        } else if ("COVERLETTER".equalsIgnoreCase(fileType)) {
            s3Key = jobSeeker.getCoverLetterUrl();
            jobSeeker.setCoverLetterUrl(null);
        } else {
            throw new RuntimeException("Invalid file type");
        }

        if (s3Key != null) {
            fileUploadService.deleteFile(s3Key);
        }

        jobSeekerRepository.save(jobSeeker);
    }

    public ApplyCheckResponse checkProfileCompletion(Long userId) {

        JobSeekerEntity seeker = jobSeekerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        List<String> missing = new ArrayList<>();

        if (seeker.getResumeUrl() == null || seeker.getResumeUrl().isBlank()) {
            missing.add("RESUME");
        }

        if (seeker.getCoverLetterUrl() == null || seeker.getCoverLetterUrl().isBlank()) {
            missing.add("COVERLETTER");
        }

        boolean canApply = missing.isEmpty();
        return new ApplyCheckResponse(canApply, missing);
    }


    @Transactional
    public JobSeekerEntity updateProfile(Long userId, UpdateJobSeekerProfileDTO dto) {

        JobSeekerEntity entity = jobSeekerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("JobSeeker not found"));

        if (dto.getSkills() != null) {
            entity.setSkills(dto.getSkills());
        }

        if (dto.getProfileSummary() != null) {
            entity.setProfileSummary(dto.getProfileSummary());
        }

        return jobSeekerRepository.save(entity);
    }

    private JobSeekerVectorEvent buildVectorEvent(JobSeekerEntity entity, String eventType) {

        return JobSeekerVectorEvent.newBuilder()
                .setUserId(String.valueOf(entity.getUserId()))
                .setFullName(null) // if you store separately, set it
                .setProfileSummary(entity.getProfileSummary())
                .setCurrentRole(entity.getCurrentRole())
                .setSkills(
                        entity.getSkills() != null
                                ? entity.getSkills().stream()
                                .map(s -> (CharSequence) s)
                                .toList()
                                : List.of()
                )
                .setTotalExperienceYears(entity.getTotalExperience())
                .setLanguages(
                        entity.getLanguages() != null
                                ? entity.getLanguages().stream()
                                .map(l -> (CharSequence) l)
                                .toList()
                                : List.of()
                )
                .setCertifications(
                        entity.getCertifications() != null
                                ? entity.getCertifications().stream()
                                .map(c -> (CharSequence) c)
                                .toList()
                                : List.of()
                )
                .setPreferredWorkMode(
                        entity.getPreferredWorkMode() != null
                                ? entity.getPreferredWorkMode().name()
                                : null
                )
                .setExperiences(
                        entity.getExperienceList().stream().map(exp ->
                                Experience.newBuilder()
                                        .setCompany(exp.getCompany())
                                        .setPosition(exp.getPosition())
                                        .setDescription(exp.getDescription())
                                        .build()
                        ).toList()
                )
                .setEducation(
                        entity.getEducationList().stream().map(edu ->
                               Education.newBuilder()
                                        .setDegree(edu.getDegree())
                                        .setInstitution(edu.getInstitution())
                                        .build()
                        ).toList()
                )
                .setEventType(
                        JobSeekerVectorEventType.valueOf(eventType)
                )
                .setTimestamp(System.currentTimeMillis())
                .build();
    }
}
