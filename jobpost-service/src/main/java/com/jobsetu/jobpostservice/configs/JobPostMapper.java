package com.jobsetu.jobpostservice.configs;

import com.jobsetu.jobpostservice.DTO.*;
import com.jobsetu.jobpostservice.entities.*;

import java.util.ArrayList;

public class JobPostMapper {

    private JobPostMapper() {
    }

    public static JobPostResponseDTO toDto(JobPostEntity entity) {
        if (entity == null) return null;

        JobPostResponseDTO.JobPostResponseDTOBuilder dto = JobPostResponseDTO.builder();

        dto.jobTitle(entity.getJobTitle());
        dto.jobDescription(entity.getJobDescription());
        dto.jobCategory(entity.getJobCategory());
        dto.department(entity.getDepartment());
        dto.applicationCount(entity.getApplicationCount());
        dto.country(entity.getCountry());
        dto.state(entity.getState());
        dto.city(entity.getCity());
        dto.workMode(entity.getWorkMode());
        dto.isLocationRestricted(entity.getIsLocationRestricted());
        dto.isRemote(entity.getIsRemote());
        dto.comapanyName(entity.getCompanyName());
        dto.jobType(entity.getJobType());
        dto.recruitmentTimeline(entity.getRecruitmentTimeline());
        dto.openingsCount(entity.getOpeningsCount());
        dto.viewCount(entity.getViewCount());
        dto.minExperience(entity.getMinExperience());
        dto.languages(entity.getLanguages());
        dto.activatedAt(entity.getActivatedAt());

        if (entity.getEducationRequirement() != null) {
            dto.minEducationLevel(
                    entity.getEducationRequirement().getMinEducationLevel()
            );
        }

        if (entity.getWorkSchedule() != null) {
            dto.shiftType(entity.getWorkSchedule().getShiftType());
            dto.travelPercentage(entity.getWorkSchedule().getTravelPercentage());
        }
        dto.tags(entity.getTags());
        dto.salaryType(entity.getSalaryType());
        dto.payDisplayMode(entity.getPayDisplayMode());
        dto.salaryVisible(entity.getSalaryVisible());
        dto.salaryMin(entity.getSalaryMin());
        dto.salaryMax(entity.getSalaryMax());
        dto.currency(entity.getCurrency());
        dto.salaryNegotiable(entity.getSalaryNegotiable());
        dto.performanceBonus(entity.getPerformanceBonus());
        dto.equityEsop(entity.getEquityEsop());

        dto.applicationDeadline(entity.getApplicationDeadline());
        dto.jobExpiryDate(entity.getJobExpiryDate());

        if (entity.getBenefits() != null) {
            JobBenefitsEntity b = entity.getBenefits();
            dto.benefits(
                    JobBenefitsDTO.builder()
                            .healthInsurance(b.getHealthInsurance())
                            .workFromHome(b.getWorkFromHome())
                            .paidTimeOff(b.getPaidTimeOff())
                            .paidSickLeave(b.getPaidSickLeave())
                            .providentFund(b.getProvidentFund())
                            .internetReimbursement(b.getInternetReimbursement())
                            .lifeInsurance(b.getLifeInsurance())
                            .foodProvided(b.getFoodProvided())
                            .cellPhoneReimbursement(b.getCellPhoneReimbursement())
                            .flexibleSchedule(b.getFlexibleSchedule())
                            .build()
            );
        }

        if (entity.getApplicationSettings() != null) {
            JobApplicationSettings a = entity.getApplicationSettings();
            dto.applicationSettings(
                    JobApplicationSettingsDTO.builder()
                            .resumeRequired(a.getResumeRequired())
                            .coverLetterRequired(a.getCoverLetterRequired())
                            .build()
            );
        }

        if (entity.getInterviewProcess() != null) {
            JobInterviewProcessEntity i = entity.getInterviewProcess();
            dto.interviewProcess(
                    JobInterviewProcessDTO.builder()
                            .interviewMode(i.getInterviewMode())
                            .interviewRounds(i.getInterviewRounds())
                            .assessmentRequired(i.getAssessmentRequired())
                            .build()
            );
        }

        dto.status(entity.getStatus());
        dto.jobId(entity.getId());
        dto.createdAt(entity.getCreatedAt());
        return dto.build();
    }

    public static JobPostEntity toEntity(
            PostJobRequestDTO dto,
            Long recruiterId,
            Long companyId
    ) {
        if (dto == null) return null;

        JobPostEntity entity = JobPostEntity.builder()

                .jobTitle(dto.getJobTitle())
                .jobDescription(dto.getJobDescription())
                .jobCategory(dto.getJobCategory())
                .department(dto.getDepartment())
                .country(dto.getCountry())
                .viewCount(dto.getViewCount())
                .applicationCount(dto.getApplicationCount())
                .state(dto.getState())
                .city(dto.getCity())
                .workMode(dto.getWorkMode())
                .isLocationRestricted(dto.getIsLocationRestricted())
                .isRemote(dto.getIsRemote())
                .jobType(dto.getJobType())
                .recruitmentTimeline(dto.getRecruitmentTimeline())
                .openingsCount(dto.getOpeningsCount())
                .tags(new ArrayList<>())
                .minExperience(dto.getMinExperience())
                .languages(dto.getLanguages())
                .salaryType(dto.getSalaryType())
                .payDisplayMode(dto.getPayDisplayMode())
                .salaryVisible(dto.getSalaryVisible())
                .salaryMin(dto.getSalaryMin())
                .salaryMax(dto.getSalaryMax())
                .currency(dto.getCurrency())
                .salaryNegotiable(dto.getSalaryNegotiable())
                .performanceBonus(dto.getPerformanceBonus())
                .equityEsop(dto.getEquityEsop())
                .companyName(dto.getCompanyName())
                .applicationDeadline(dto.getApplicationDeadline())
                .jobExpiryDate(dto.getJobExpiryDate())

                .status(dto.getStatus())

                .recruiterId(recruiterId)
                .companyId(companyId)
                .build();

        if (dto.getMinEducationLevel() != null) {
            JobEducationRequirementEntity edu =
                    JobEducationRequirementEntity.builder()
                            .jobPost(entity)
                            .minEducationLevel(dto.getMinEducationLevel())
                            .build();
            entity.setEducationRequirement(edu);
        }

        if (dto.getShiftType() != null || dto.getTravelPercentage() != null) {
            JobWorkScheduleEntity schedule =
                    JobWorkScheduleEntity.builder()
                            .jobPost(entity)
                            .shiftType(dto.getShiftType())
                            .travelPercentage(dto.getTravelPercentage())
                            .build();
            entity.setWorkSchedule(schedule);
        }

        if (dto.getBenefits() != null) {
            JobBenefitsDTO b = dto.getBenefits();
            JobBenefitsEntity benefits =
                    JobBenefitsEntity.builder()
                            .jobPost(entity)
                            .healthInsurance(b.getHealthInsurance())
                            .workFromHome(b.getWorkFromHome())
                            .paidTimeOff(b.getPaidTimeOff())
                            .paidSickLeave(b.getPaidSickLeave())
                            .providentFund(b.getProvidentFund())
                            .internetReimbursement(b.getInternetReimbursement())
                            .lifeInsurance(b.getLifeInsurance())
                            .foodProvided(b.getFoodProvided())
                            .cellPhoneReimbursement(b.getCellPhoneReimbursement())
                            .flexibleSchedule(b.getFlexibleSchedule())
                            .build();
            entity.setBenefits(benefits);
        }

        if (dto.getApplicationSettings() != null) {
            JobApplicationSettingsDTO a = dto.getApplicationSettings();
            JobApplicationSettings settings =
                    JobApplicationSettings.builder()
                            .jobPost(entity)
                            .resumeRequired(a.getResumeRequired())
                            .coverLetterRequired(a.getCoverLetterRequired())
                            .build();
            entity.setApplicationSettings(settings);
        }

        if (dto.getInterviewProcess() != null) {
            JobInterviewProcessDTO i = dto.getInterviewProcess();
            JobInterviewProcessEntity interview =
                    JobInterviewProcessEntity.builder()
                            .jobPost(entity)
                            .interviewMode(i.getInterviewMode())
                            .interviewRounds(i.getInterviewRounds())
                            .assessmentRequired(i.getAssessmentRequired())
                            .build();
            entity.setInterviewProcess(interview);
        }

        return entity;
    }

    public static JobPostEntity updateEntity(JobPostEntity existing, PostJobRequestDTO dto) {
        if (existing == null || dto == null) return null;

        existing.setJobTitle(dto.getJobTitle());
        existing.setJobDescription(dto.getJobDescription());
        existing.setJobCategory(dto.getJobCategory());
        existing.setDepartment(dto.getDepartment());
        existing.setCountry(dto.getCountry());
        existing.setState(dto.getState());
        existing.setCity(dto.getCity());
        existing.setWorkMode(dto.getWorkMode());
        existing.setIsLocationRestricted(dto.getIsLocationRestricted());
        existing.setIsRemote(dto.getIsRemote());

        existing.setJobType(dto.getJobType());
        existing.setRecruitmentTimeline(dto.getRecruitmentTimeline());
        existing.setOpeningsCount(dto.getOpeningsCount());
        existing.setMinExperience(dto.getMinExperience());
        existing.setLanguages(dto.getLanguages());
        existing.setTravelPercentage(dto.getTravelPercentage());

        existing.setSalaryType(dto.getSalaryType());
        existing.setPayDisplayMode(dto.getPayDisplayMode());
        existing.setSalaryVisible(dto.getSalaryVisible());
        existing.setSalaryMin(dto.getSalaryMin());
        existing.setSalaryMax(dto.getSalaryMax());
        existing.setCurrency(dto.getCurrency());
        existing.setSalaryNegotiable(dto.getSalaryNegotiable());
        existing.setPerformanceBonus(dto.getPerformanceBonus());
        existing.setEquityEsop(dto.getEquityEsop());

        existing.setApplicationDeadline(dto.getApplicationDeadline());
        existing.setJobExpiryDate(dto.getJobExpiryDate());
        existing.setStatus(dto.getStatus());

        if (dto.getBenefits() != null) {
            JobBenefitsEntity benefits = existing.getBenefits();
            if (benefits == null) {
                benefits = JobBenefitsEntity.builder().jobPost(existing).build();
                existing.setBenefits(benefits);
            }
            var b = dto.getBenefits();
            benefits.setHealthInsurance(b.getHealthInsurance());
            benefits.setWorkFromHome(b.getWorkFromHome());
            benefits.setPaidTimeOff(b.getPaidTimeOff());
            benefits.setPaidSickLeave(b.getPaidSickLeave());
            benefits.setProvidentFund(b.getProvidentFund());
            benefits.setInternetReimbursement(b.getInternetReimbursement());
            benefits.setLifeInsurance(b.getLifeInsurance());
            benefits.setFoodProvided(b.getFoodProvided());
            benefits.setCellPhoneReimbursement(b.getCellPhoneReimbursement());
            benefits.setFlexibleSchedule(b.getFlexibleSchedule());
        }

        // ===== APPLICATION SETTINGS =====
        if (dto.getApplicationSettings() != null) {
            var settings = existing.getApplicationSettings();
            if (settings == null) {
                settings = JobApplicationSettings.builder().jobPost(existing).build();
                existing.setApplicationSettings(settings);
            }
            settings.setResumeRequired(dto.getApplicationSettings().getResumeRequired());
            settings.setCoverLetterRequired(dto.getApplicationSettings().getCoverLetterRequired());
        }

        if (dto.getInterviewProcess() != null) {
            var interview = existing.getInterviewProcess();
            if (interview == null) {
                interview = JobInterviewProcessEntity.builder().jobPost(existing).build();
                existing.setInterviewProcess(interview);
            }
            interview.setInterviewMode(dto.getInterviewProcess().getInterviewMode());
            interview.setInterviewRounds(dto.getInterviewProcess().getInterviewRounds());
            interview.setAssessmentRequired(dto.getInterviewProcess().getAssessmentRequired());
        }

        if (dto.getMinEducationLevel() != null) {
            var education = existing.getEducationRequirement();
            if (education == null) {
                education = JobEducationRequirementEntity.builder().jobPost(existing).build();
                existing.setEducationRequirement(education);
            }
            education.setMinEducationLevel(dto.getMinEducationLevel());
        }

        if (dto.getShiftType() != null || dto.getTravelPercentage() != null) {
            var schedule = existing.getWorkSchedule();
            if (schedule == null) {
                schedule = JobWorkScheduleEntity.builder().jobPost(existing).build();
                existing.setWorkSchedule(schedule);
            }
            schedule.setShiftType(dto.getShiftType());
            schedule.setTravelPercentage(dto.getTravelPercentage());
        }
        return existing;
    }


}
