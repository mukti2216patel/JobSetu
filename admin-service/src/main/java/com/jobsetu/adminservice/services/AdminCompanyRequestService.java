package com.jobsetu.adminservice.services;

import com.jobsetu.adminservice.Utils.EmailUtil;
import com.jobsetu.adminservice.dto.AdminCompanyRequestDTO;
import com.jobsetu.adminservice.entities.AdminCompanyRequest;
import com.jobsetu.adminservice.repositories.AdminCompanyRequestRepository;
import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.AuditServiceProducer;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.events.CompanyVerificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminCompanyRequestService {

    private final AdminCompanyRequestRepository requestRepository;
    @Autowired
    @Qualifier("companyVerificationKafkaTemplate")
    private final KafkaTemplate<String, CompanyVerificationEvent> kafkaTemplate;
    private final EmailUtil emailUtil;
    private static final String VERIFICATION_TOPIC = "company-verification-events";
    private final AuditServiceProducer auditServiceProducer;
    private final ModelMapper modelMapper;

    @Transactional
    public void approveCompanyRequest(Long requestId , Long userId) {

        AdminCompanyRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(AdminCompanyRequest.Status.ACCEPTED);
        requestRepository.save(request);

        emailUtil.sendEmail(request.getEmail(),
                "Company request approved",
                "Your company '" + request.getName() + "' has been approved by admin."
        );
        CompanyVerificationEvent event = CompanyVerificationEvent.newBuilder()
                .setCompanyId(request.getCompanyId())
                .setStatus("APPROVED")
                .build();

        kafkaTemplate.send(VERIFICATION_TOPIC, event);
        auditServiceProducer.send(AuditLogEvent.newBuilder()
                        .setEventId(UUID.randomUUID().toString())
                        .setEntityId(request.getCompanyId().toString())
                        .setAction(AuditActionType.COMPANY_APPROVED.name())
                        .setServiceName(AuditServiceName.ADMINSERVICE.name())
                        .setEntityType(AuditEntityType.COMPANY.name())
                        .setTimestamp(System.currentTimeMillis())
                        .setPerformedBy("ADMIN")
                .build());

        log.info("Company approved and verification event sent for companyId: {}", request.getCompanyId());
    }

    @Transactional
    public void rejectCompanyRequest(Long requestId) {
        AdminCompanyRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(AdminCompanyRequest.Status.REJECTED);
        requestRepository.save(request);

        emailUtil.sendEmail(request.getEmail(),
                "Company request rejected",
                "Your company '" + request.getName()
        );

        CompanyVerificationEvent event = CompanyVerificationEvent.newBuilder()
                .setCompanyId(request.getCompanyId())
                .setStatus("REJECTED")
                .build();
        kafkaTemplate.send(VERIFICATION_TOPIC, event);
        auditServiceProducer.send(AuditLogEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEntityId(request.getCompanyId().toString())
                .setAction(AuditActionType.COMPANY_REJECTED.name())
                .setServiceName(AuditServiceName.ADMINSERVICE.name())
                .setEntityType(AuditEntityType.COMPANY.name())
                .setTimestamp(System.currentTimeMillis())
                .setPerformedBy("ADMIN")
                .build());

        log.info("Company rejected and verification event sent for companyId: {}", request.getCompanyId());
    }

    public List<AdminCompanyRequest> findByStatus(AdminCompanyRequest.Status status) {
        return requestRepository.findByStatus(status);
    }

    public List<AdminCompanyRequestDTO> findAllRequests() {

        List<AdminCompanyRequest> requests =  requestRepository.findAll();
        List<AdminCompanyRequestDTO> requestDTOS = new ArrayList<>();
        for (AdminCompanyRequest request : requests) {
            AdminCompanyRequestDTO dto = modelMapper.map(request , AdminCompanyRequestDTO.class);
            requestDTOS.add(dto);
        }
        return requestDTOS;
    }
}
