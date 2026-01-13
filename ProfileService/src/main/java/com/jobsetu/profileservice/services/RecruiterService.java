package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.DTO.WorkDetailDTO;
import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.entities.RecruiterEntity;
import com.jobsetu.profileservice.repositories.CompanyRepository;
import com.jobsetu.profileservice.repositories.RecruiterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;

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
}
