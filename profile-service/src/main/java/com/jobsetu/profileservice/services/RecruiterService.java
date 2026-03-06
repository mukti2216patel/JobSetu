package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.DTO.RecruiterDTO;
import com.jobsetu.profileservice.DTO.UpdateCompanyDTO;
import com.jobsetu.profileservice.DTO.WorkDetailDTO;
import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.entities.RecruiterEntity;
import com.jobsetu.profileservice.repositories.CompanyRepository;
import com.jobsetu.profileservice.repositories.RecruiterRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;

    public void updateRecruiter(WorkDetailDTO workDetailDTO , Long userId) {
        RecruiterEntity recruiterEntity = recruiterRepository.findByUserId(userId).orElseThrow(() -> {throw new RuntimeException("Recruiter Not Found");});
        recruiterEntity.setWorkPhone(workDetailDTO.getWorkPhone());
        recruiterEntity.setDesignation(workDetailDTO.getDesignation());
        recruiterEntity.setPositionInCompany(workDetailDTO.getPositionInCompany());
        recruiterEntity.setWorkEmail(workDetailDTO.getWorkEmail());
        recruiterRepository.save(recruiterEntity);
    }

    public RecruiterEntity createRecruiterProfile(Long userId) {

        log.info("inside service createRecruiterProfile for userId: {}", userId);

        if (recruiterRepository.existsByUserId((userId))){
            throw new RuntimeException("Recruiter profile already exists");
        }

        RecruiterEntity entity = RecruiterEntity.builder()
                .userId(userId)
                .build();
        log.info("Created RecruiterEntity: {}", entity);
        return recruiterRepository.save(entity);
    }

    public boolean checkProfileCompletion(Long userId) {
        log.info("Checking recruiter profile completion...");
        RecruiterEntity recruiterEntity =  recruiterRepository.findByUserId(userId).orElseThrow(
                () -> new RuntimeException("Recruiter profile does not exist")
        );
        log.info("Recruiter profile exists for userId: {}", userId);
        return Boolean.TRUE.equals(recruiterEntity.getProfileCompleted());
    }

    public void joinCompany(Long userId, Long companyId) {
        log.info("Start Join Company");
        Optional<RecruiterEntity> optionalRecruiterEntity = recruiterRepository.findByUserId(userId);
        if(optionalRecruiterEntity.isPresent() == false)
        {
            throw new RuntimeException("Recruiter profile does not exist");
        }
        RecruiterEntity recruiterEntity = optionalRecruiterEntity.get();
        CompanyEntity companyEntity = companyRepository.findById(companyId).orElseThrow(() -> {throw new RuntimeException("Company Not Found");});
        recruiterEntity.setCompany(companyEntity);
        recruiterEntity.setIsCompanyVerified(true);
        log.info("set company with recruiter");
        RecruiterEntity savedEntity = recruiterRepository.save(recruiterEntity);
        log.info(savedEntity.toString());
    }

    public RecruiterEntity completeWorkDetail(WorkDetailDTO workDetailDTO , Long userId)
    {
        RecruiterEntity recruiterEntity = recruiterRepository.findByUserId(userId).orElseThrow(() -> {throw new RuntimeException("Recruiter profile does not exist");});
        recruiterEntity.setDesignation(workDetailDTO.getDesignation());
        recruiterEntity.setWorkEmail(workDetailDTO.getWorkEmail());
        recruiterEntity.setWorkPhone(workDetailDTO.getWorkPhone());
        recruiterEntity.setPositionInCompany(workDetailDTO.getPositionInCompany());
        recruiterEntity.setProfileCompleted(true);
        RecruiterEntity saved = recruiterRepository.save(recruiterEntity);
        return saved;
    }

    public Map<String , Long> getRecruiterId(String userId) {
        RecruiterEntity recruiterEntity = recruiterRepository.findByUserId(Long.valueOf(userId)).orElseThrow(() -> {throw new RuntimeException("Recruiter profile does not exist");});
        Map<String , Long> mp = new HashMap<>();
        mp.put("RecruiterId" , recruiterEntity.getId());
        mp.put("CompanyId" , recruiterEntity.getCompany().getId());
        return mp;
    }

    public RecruiterDTO getDetails(String userId) {
        RecruiterEntity recruiterEntity = recruiterRepository.findByUserId(Long.valueOf(userId)).orElseThrow(() -> {throw new RuntimeException("Recruiter profile does not exist");});
        RecruiterDTO recruiterDTO = new RecruiterDTO();
        recruiterDTO.setId(recruiterEntity.getId());
        recruiterDTO.setDesignation(recruiterEntity.getDesignation());
        recruiterDTO.setWorkEmail(recruiterEntity.getWorkEmail());
        recruiterDTO.setWorkPhone(recruiterEntity.getWorkPhone());
        recruiterDTO.setPositionInCompany(recruiterEntity.getPositionInCompany());

        CompanyEntity company = recruiterEntity.getCompany();
        recruiterDTO.setCompanyCity(company.getCity());
        recruiterDTO.setCompanyCountry(company.getCountry());
        recruiterDTO.setCompanyFoundedYear(company.getFoundedYear());
        recruiterDTO.setCompanyState(company.getState());
        recruiterDTO.setCompanyDescription(company.getDescription());
        recruiterDTO.setCompanyBannerUrl(company.getBannerUrl());
        recruiterDTO.setCompanyIndustry(company.getIndustry());
        recruiterDTO.setCompanyName(company.getName());
        recruiterDTO.setCompanyLogoUrl(company.getLogoUrl());
        recruiterDTO.setCompanySize(company.getCompanySize());
        recruiterDTO.setCompanyWebsite(company.getWebsite());
        return recruiterDTO;
    }

    public void updateCompany( UpdateCompanyDTO companyDTO, Long userId) {
        RecruiterEntity recruiterEntity = recruiterRepository.findByUserId(userId).orElseThrow(()->{throw new RuntimeException("User Not Found");});
        CompanyEntity companyEntity = recruiterEntity.getCompany();
        companyEntity.setCompanySize(companyDTO.getCompanySize());
        companyEntity.setCountry(companyDTO.getCountry());
        companyEntity.setCity(companyDTO.getCity());
        companyEntity.setState(companyDTO.getState());
        companyEntity.setDescription(companyDTO.getDescription());
        companyEntity.setName(companyDTO.getName());
        companyEntity.setIndustry(companyDTO.getIndustry());
        companyEntity.setFoundedYear(companyDTO.getFoundedYear());
        recruiterEntity.setCompany(companyEntity);
        recruiterRepository.save(recruiterEntity);
    }
}
