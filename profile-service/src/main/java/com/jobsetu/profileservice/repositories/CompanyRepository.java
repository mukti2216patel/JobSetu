package com.jobsetu.profileservice.repositories;

import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.CompanyStatus;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

public interface CompanyRepository extends JpaRepository<CompanyEntity , Long> {
    List<CompanyEntity> findByVerificationStatus(CompanyStatus companyStatus);

    @Nullable Long getAllByVerificationStatus(CompanyStatus verificationStatus);

    @Query("""
    SELECT COUNT(c) FROM CompanyEntity c 
    WHERE c.verificationStatus = :status 
    AND c.createdAt BETWEEN :start AND :end
    """)
    long countByStatusBetweenDates(
            @Param("status") CompanyStatus status,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    List<CompanyEntity> findTop10ByOrderByJobCountAsc();
}
