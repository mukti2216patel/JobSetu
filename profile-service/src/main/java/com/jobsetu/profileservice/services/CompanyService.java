package com.jobsetu.profileservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.events.CompanyEvent;
import com.jobsetu.profileservice.DTO.CompanyDTO;
import com.jobsetu.profileservice.DTO.StatsResponseDTO;
import com.jobsetu.profileservice.DTO.UpdateCompanyDTO;
import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.CompanyStatus;
import com.jobsetu.profileservice.kafka.CompanyEventProducer;
import com.jobsetu.profileservice.repositories.CompanyRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final FileUploadService fileUploadService;
    private final CompanyEventProducer producer;
    private final AuditServiceProducer auditServiceProducer;
    private final ModelMapper modelMapper;

    public List<CompanyEntity> getAllCompany()
    {
        List<CompanyEntity> allVerifiedCompanies = companyRepository.findByVerificationStatus(CompanyStatus.APPROVED);
        log.info(allVerifiedCompanies.toString());
        return allVerifiedCompanies;
    }

    @Transactional
    public CompanyEntity createCompany(CompanyDTO companyDTO, Long userId, String email) {

        log.info("Creating company profile for userId={} email={}", userId, email);

        CompanyEntity companyEntity = CompanyEntity.builder()
                .name(companyDTO.getName())
                .description(companyDTO.getDescription())
                .industry(companyDTO.getIndustry())
                .companySize(companyDTO.getCompanySize())
                .foundedYear(companyDTO.getFoundedYear())
                .website(companyDTO.getWebsite())
                .country(companyDTO.getCountry())
                .state(companyDTO.getState())
                .city(companyDTO.getCity())
                .headquarterLocation(companyDTO.getHeadquarterLocation())
                .verificationStatus(CompanyStatus.PENDING)
                .build();

        CompanyEntity savedEntity = companyRepository.save(companyEntity);

        List<MultipartFile> docs = companyDTO.getDocuments();
        if (docs == null || docs.size() != 3) {
            throw new IllegalArgumentException("Exactly 3 documents are required");
        }

        String basePath = "companies/" + savedEntity.getId();

        if (!docs.get(0).isEmpty()) {
            savedEntity.setRegistrationDocUrl(
                    fileUploadService.uploadFile(docs.get(0), basePath + "/registration")
            );
        }

        if (!docs.get(1).isEmpty()) {
            savedEntity.setTaxDocUrl(
                    fileUploadService.uploadFile(docs.get(1), basePath + "/tax")
            );
        }

        if (!docs.get(2).isEmpty()) {
            savedEntity.setAddressProofUrl(
                    fileUploadService.uploadFile(docs.get(2), basePath + "/address")
            );
        }

        CompanyEntity finalEntity = companyRepository.save(savedEntity);

        CompanyEvent event = CompanyEvent.newBuilder()
                .setId(finalEntity.getId())
                .setName(finalEntity.getName())
                .setDescription(finalEntity.getDescription())
                .setIndustry(finalEntity.getIndustry())
                .setCompanySize(finalEntity.getCompanySize())
                .setFoundedYear(finalEntity.getFoundedYear())
                .setWebsite(finalEntity.getWebsite())
                .setCountry(finalEntity.getCountry())
                .setState(finalEntity.getState())
                .setCity(finalEntity.getCity())
                .setHeadquarterLocation(finalEntity.getHeadquarterLocation())
                .setRegistrationDocUrl(finalEntity.getRegistrationDocUrl())
                .setTaxDocUrl(finalEntity.getTaxDocUrl())
                .setAddressProofUrl(finalEntity.getAddressProofUrl())
                .setEmail(email)
                .build();
        try {
            producer.sendCompanyEvent(event);
        }
        catch(Exception e)
        {
            log.info("Failed to send company event : {}", e);
        }
        auditServiceProducer.send(AuditLogEvent.newBuilder()
                        .setEventId(UUID.randomUUID().toString())
                        .setEntityType(AuditEntityType.COMPANY.name())
                        .setEntityId(finalEntity.getId().toString())
                        .setAction(AuditActionType.COMPANY_CREATED.name())
                        .setTimestamp(System.currentTimeMillis())
                        .setServiceName(AuditServiceName.PROFILESERVICE.name())
                        .setPerformedBy(finalEntity.getId().toString())
                .build());
        return finalEntity;
    }

    public @Nullable CompanyDTO getCompany(String companyId) {
        CompanyEntity companyEntity = companyRepository.getById(Long.parseLong(companyId));
        if (companyEntity == null) {
            return null;
        }
        else
        {
            return modelMapper.map(companyEntity, CompanyDTO.class);
        }
    }
    public StatsResponseDTO getPendingCompanyStats() {

        OffsetDateTime now = OffsetDateTime.now();

        // Start of current month with same offset as now
        OffsetDateTime currentStart = now.withDayOfMonth(1)
                .toLocalDate()
                .atStartOfDay()
                .atOffset(now.getOffset());

        OffsetDateTime lastStart = currentStart.minusMonths(1);
        OffsetDateTime lastEnd = currentStart.minusSeconds(1);

        long current = companyRepository.countByStatusBetweenDates(
                CompanyStatus.PENDING, currentStart, now);

        long last = companyRepository.countByStatusBetweenDates(
                CompanyStatus.PENDING, lastStart, lastEnd);

        double percent = 0;
        if (last > 0) {
            percent = ((double) (current - last) / last) * 100;
        }

        return new StatsResponseDTO(current, percent);
    }

    public void incrementJobCount(long companyId) {
        companyRepository.findById(companyId).ifPresent(company -> {
            company.setJobCount(company.getJobCount() + 1);
        });
    }


}
