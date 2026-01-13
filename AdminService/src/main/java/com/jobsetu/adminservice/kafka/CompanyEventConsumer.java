//package com.jobsetu.adminservice.kafka;
//
//import com.jobsetu.events.CompanyEvent;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//
//@Slf4j
//@Service
//public class CompanyEventConsumer {
//
//    @KafkaListener(topics = "company-events", groupId = "admin-service-group")
//    public void consumeCompanyEvent(CompanyEvent event) {
//
//        log.info("=== NEW COMPANY EVENT RECEIVED ===");
//        log.info("ID: {}", event.getId());
//        log.info("Name: {}", event.getName());
//        log.info("Description: {}", event.getDescription());
//        log.info("Industry: {}", event.getIndustry());
//        log.info("Company Size: {}", event.getCompanySize());
//        log.info("Founded Year: {}", event.getFoundedYear());
//        log.info("Website: {}", event.getWebsite());
//        log.info("Country: {}", event.getCountry());
//        log.info("State: {}", event.getState());
//        log.info("City: {}", event.getCity());
//        log.info("Headquarter: {}", event.getHeadquarterLocation());
//        log.info("Registration Doc URL: {}", event.getRegistrationDocUrl());
//        log.info("Tax Doc URL: {}", event.getTaxDocUrl());
//        log.info("Address Proof URL: {}", event.getAddressProofUrl());
//        log.info("Email : {}" , event.getEmail());
//        log.info("==================================");
//
//
//
//
//    }
//}
//

package com.jobsetu.adminservice.kafka;

import com.jobsetu.adminservice.Utils.EmailUtil;
import com.jobsetu.adminservice.entities.AdminCompanyRequest;
import com.jobsetu.adminservice.repositories.AdminCompanyRequestRepository;
import com.jobsetu.adminservice.services.AdminService;
import com.jobsetu.events.CompanyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    public void consumeCompanyEvent(CompanyEvent event) {
        log.info("=== NEW COMPANY EVENT RECEIVED ===");
        log.info("ID: {}", event.getId());
        log.info("Name: {}", event.getName());
        log.info("Email: {}", event.getEmail());
        AdminCompanyRequest request = AdminCompanyRequest.builder()
                .companyId(event.getId())
                .name(event.getName().toString())
                .email(event.getEmail().toString())
                .description(event.getDescription() != null ? event.getDescription().toString() : null)
                .industry(event.getIndustry() != null ? event.getIndustry().toString() : null)
                .companySize(event.getCompanySize() != null ? event.getCompanySize().toString() : null)
                .foundedYear(event.getFoundedYear() != null ? event.getFoundedYear().toString() : null)
                .website(event.getWebsite() != null ? event.getWebsite().toString() : null)
                .country(event.getCountry() != null ? event.getCountry().toString() : null)
                .state(event.getState() != null ? event.getState().toString() : null)
                .city(event.getCity() != null ? event.getCity().toString() : null)
                .headquarterLocation(event.getHeadquarterLocation() != null ? event.getHeadquarterLocation().toString() : null)
                .registrationDocUrl(event.getRegistrationDocUrl() != null ? event.getRegistrationDocUrl().toString() : null)
                .taxDocUrl(event.getTaxDocUrl() != null ? event.getTaxDocUrl().toString() : null)
                .addressProofUrl(event.getAddressProofUrl() != null ? event.getAddressProofUrl().toString() : null)
                .status(AdminCompanyRequest.Status.PENDING)
                .build();

        requestRepository.save(request);
        adminService.addCompanyRequest(request);

        log.info("Company request saved for admin approval: {}", request.getId());

        emailutil.sendEmail(event.getEmail().toString(), "Company request received",
                "Hello,\n\nYour request for the company '" + event.getName() + "' has been received. " +
                        "It is currently pending verification by admin. You will be notified once it is verified.\n\n— Admin Team");
    }
}
