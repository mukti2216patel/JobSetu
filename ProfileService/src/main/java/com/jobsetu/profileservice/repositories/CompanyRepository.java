package com.jobsetu.profileservice.repositories;

import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.CompanyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyRepository extends JpaRepository<CompanyEntity , Long> {
    List<CompanyEntity> findByVerificationStatus(CompanyStatus companyStatus);
}
