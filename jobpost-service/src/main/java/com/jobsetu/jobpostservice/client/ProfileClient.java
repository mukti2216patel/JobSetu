package com.jobsetu.jobpostservice.client;

import com.jobsetu.jobpostservice.DTO.CompanyDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "profile-service" , path = "/api/v1/profile")
public interface ProfileClient {

    @GetMapping("/recruiter/jobs/{userId}")
    Map<String , Long> getRecruiterByUserId(@PathVariable("userId") String userId);
    @GetMapping("/company/{companyId}")
    CompanyDTO getCompanyById(@PathVariable("companyId") String companyId);
}
