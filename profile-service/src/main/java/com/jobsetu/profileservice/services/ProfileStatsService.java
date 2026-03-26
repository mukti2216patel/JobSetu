package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.DTO.CompanyStatsDTO;
import com.jobsetu.profileservice.DTO.ProfileStatsDTO;
import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.repositories.CompanyRepository;
import com.jobsetu.profileservice.repositories.JobSeekerRepository;
import com.jobsetu.profileservice.repositories.RecruiterRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileStatsService {

    private final JobSeekerRepository jobSeekerRepository;
    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;
    private final ModelMapper modelMapper;

    public ProfileStatsDTO getStats() {
        long jobSeekers = jobSeekerRepository.count();
        long recruiters = recruiterRepository.count();
        long companies = companyRepository.count();

        return new ProfileStatsDTO(jobSeekers, recruiters, companies);
    }

    public List<CompanyStatsDTO> getTopCompanies() {
        List<CompanyEntity> companyEntities = companyRepository.findTop10ByOrderByJobCountAsc();
        List<CompanyStatsDTO> dtos = new ArrayList<>();
        for(CompanyEntity companyEntity : companyEntities) {
            CompanyStatsDTO dto = modelMapper.map(companyEntity, CompanyStatsDTO.class);
            dtos.add(dto);
        }
        return dtos;
    }
}