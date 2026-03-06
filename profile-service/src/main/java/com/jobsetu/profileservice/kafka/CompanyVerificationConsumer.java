package com.jobsetu.profileservice.kafka;

import com.jobsetu.events.CompanyVerificationEvent;
import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.CompanyStatus;
import com.jobsetu.profileservice.repositories.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyVerificationConsumer {

    private final CompanyRepository companyRepository;

    @KafkaListener(
            topics = "company-verification-events",
            groupId = "profile-service"
    )
    @Transactional
    public void handleCompanyVerification(CompanyVerificationEvent event) {

        log.info(
                "Received CompanyVerificationEvent: companyId={}, status={}",
                event.getCompanyId(),
                event.getStatus().toString()
        );

        CompanyEntity company = companyRepository.findById(event.getCompanyId())
                .orElseThrow(() ->
                        new RuntimeException("Company not found: " + event.getCompanyId())
                );

        CompanyStatus currentStatus = company.getVerificationStatus();

        log.info(
                "Current company status BEFORE update: companyId={}, verificationStatus={}",
                company.getId(),
                currentStatus
        );

        if ("APPROVED".equals(event.getStatus().toString())
                && currentStatus != CompanyStatus.APPROVED) {

            company.setVerificationStatus(CompanyStatus.APPROVED);
            companyRepository.save(company);

            log.info(
                    "Company APPROVED: companyId={}, newStatus={}",
                    company.getId(),
                    company.getVerificationStatus()
            );
            return;
        }

        if ("REJECTED".equals(event.getStatus().toString())
                && currentStatus != CompanyStatus.REJECTED) {

            company.setVerificationStatus(CompanyStatus.REJECTED);
            companyRepository.save(company);

            log.info(
                    "Company REJECTED: companyId={}, newStatus={}",
                    company.getId(),
                    company.getVerificationStatus()
            );
            return;
        }

        log.info(
                "No update needed for companyId={}, currentStatus={}",
                company.getId(),
                currentStatus
        );
    }
}
