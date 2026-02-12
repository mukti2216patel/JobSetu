package com.jobsetu.profileservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.profileservice.DTO.*;
import com.jobsetu.profileservice.entities.JobSeekerEducationEntity;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.entities.JobSeekerExperienceEntity;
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
    private final ResumeProcessingService resumeProcessingService;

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
    public String uploadFile(Long userId, UploadJobseekerDocDTO docDTO) {
        JobSeekerEntity jobSeekerEntity = jobSeekerRepository
                .findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("JobSeeker profile not found"));

        MultipartFile file = docDTO.getFile();
        FileType fileType = docDTO.getType();
        String basePath = "jobseekers/" + jobSeekerEntity.getUserId() + "/uploads";

        String fileSuffix = fileType == FileType.RESUME ? "resume" : "coverletter";
        String fileName = fileSuffix + "-" + UUID.randomUUID() + "-" + file.getOriginalFilename();

        String s3Key = fileUploadService.uploadFile(file, basePath + "/" + fileName);

        if (fileType == FileType.RESUME) {
            jobSeekerEntity.setResumeUrl(s3Key);
            resumeProcessingService.processResumeSummary(jobSeekerEntity, file); // async
        } else {
            jobSeekerEntity.setCoverLetterUrl(s3Key);
        }

        jobSeekerRepository.save(jobSeekerEntity);

        return "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + s3Key;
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

        if (seeker.getResumeUrl() == null || seeker.getResumeUrl().isEmpty()) {
            missing.add("RESUME");
        }

        if(seeker.getCoverLetterUrl() == null || seeker.getCoverLetterUrl().isEmpty()) {
            missing.add("COVERLETTER");
        }

        if (seeker.getSkills() == null || seeker.getSkills().isEmpty()) {
            missing.add("SKILLS");
        }

        if (seeker.getTotalExperience() == null || seeker.getTotalExperience() == 0) {
            missing.add("EXPERIENCE");
        }

        if (seeker.getEducationList() == null || seeker.getEducationList().isEmpty()) {
            missing.add("EDUCATION");
        }
        boolean canApply = missing.isEmpty();
        return new ApplyCheckResponse(canApply, missing);
    }

    @Transactional
    public JobSeekerEntity updateProfile(Long userId, UpdateJobSeekerProfileDTO dto) {
        JobSeekerEntity entity = jobSeekerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("JobSeeker not found"));

        // --- Skills ---
        log.info("Before update: " + entity.toString());
        if (dto.getSkills() != null) {
            if (entity.getSkills() == null) {
                entity.setSkills(new ArrayList<>());
            } else {
                entity.getSkills().clear();
            }
            entity.getSkills().addAll(dto.getSkills());
        }

        // --- Profile Summary ---
        entity.setProfileSummary(dto.getProfileSummary());

        // --- Education ---
        if (dto.getEducationList() != null) {
            List<JobSeekerEducationEntity> eduList = new ArrayList<>();
            for (var ed : dto.getEducationList()) {
                JobSeekerEducationEntity edu = new JobSeekerEducationEntity();
                edu.setSchool(ed.getSchool());
                edu.setDegree(ed.getDegree());
                edu.setFromDate(ed.getFromDate());
                edu.setToDate(ed.getToDate());
                edu.setJobSeeker(entity);
                eduList.add(edu);
            }
            if (entity.getEducationList() == null) {
                entity.setEducationList(eduList);
            } else {
                entity.getEducationList().clear();
                entity.getEducationList().addAll(eduList);
            }
        }

        // --- Experience ---
        if (dto.getExperienceList() != null) {
            List<JobSeekerExperienceEntity> expList = new ArrayList<>();
            for (var exp : dto.getExperienceList()) {
                JobSeekerExperienceEntity e = new JobSeekerExperienceEntity();
                e.setCompany(exp.getCompany());
                e.setPosition(exp.getPosition());
                e.setFromDate(exp.getFromDate());
                e.setToDate(exp.getToDate());
                e.setDescription(exp.getDescription());
                e.setJobSeeker(entity); // ✅ Set back-reference
                expList.add(e);
            }
            if (entity.getExperienceList() == null) {
                entity.setExperienceList(expList);
            } else {
                entity.getExperienceList().clear();
                entity.getExperienceList().addAll(expList);
            }
        }

        log.info("Before save: " + entity.toString());
        JobSeekerEntity jobSeekerEntity = jobSeekerRepository.save(entity);
        log.info("After save: " + jobSeekerEntity.toString());

        return jobSeekerEntity;
    }

}
