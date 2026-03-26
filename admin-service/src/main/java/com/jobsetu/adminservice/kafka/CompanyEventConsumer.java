package com.jobsetu.adminservice.kafka;

import com.jobsetu.adminservice.Utils.EmailUtil;
import com.jobsetu.adminservice.entities.AdminCompanyRequest;
import com.jobsetu.adminservice.repositories.AdminCompanyRequestRepository;
import com.jobsetu.adminservice.services.AdminService;
import com.jobsetu.events.CompanyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyEventConsumer {

    private final AdminCompanyRequestRepository requestRepository;
    private final AdminService adminService;
    private final EmailUtil emailutil;

    @KafkaListener(topics = "company-events", groupId = "admin-service-group")
    public void consumeCompanyEvent(ConsumerRecord<String, CompanyEvent> record) {

        CompanyEvent event = record.value();

       // log.info("=== NEW COMPANY EVENT RECEIVED ===");
//        log.info("ID: {}", event.getId());
//        log.info("Name: {}", event.getName());
//        log.info("Email: {}", event.getEmail());

        AdminCompanyRequest request = AdminCompanyRequest.builder()
                .companyId(event.getId())
                .name(event.getName().toString())
                .email(event.getEmail().toString())
                .description(event.getDescription().toString())
                .industry(event.getIndustry().toString())
                .companySize(event.getCompanySize().toString())
                .foundedYear(event.getFoundedYear().toString())
                .website(event.getWebsite().toString())
                .country(event.getCountry().toString())
                .state(event.getState().toString())
                .city(event.getCity().toString())
                .headquarterLocation(event.getHeadquarterLocation().toString())
                .registrationDocUrl(event.getRegistrationDocUrl().toString())
                .taxDocUrl(event.getTaxDocUrl().toString())
                .addressProofUrl(event.getAddressProofUrl().toString())
                .status(AdminCompanyRequest.Status.PENDING)
                .build();

        requestRepository.save(request);
//        adminService.addCompanyRequest(request);

       // log.info("Company request saved for admin approval: {}", request.getId());

        emailutil.sendEmail(
                event.getEmail().toString(),
                "Company request received",
                "Hello,\n\nYour request for the company '" + event.getName() +
                        "' has been received. It is currently pending verification by admin. " +
                        "You will be notified once it is verified.\n\n— Admin Team"
        );

     //   log.info("==================================");
    }
}
