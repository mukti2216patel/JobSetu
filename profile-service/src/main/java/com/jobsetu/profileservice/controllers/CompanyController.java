package com.jobsetu.profileservice.controllers;

import com.jobsetu.events.CompanyEvent;
import com.jobsetu.profileservice.DTO.*;
import com.jobsetu.profileservice.entities.*;
import com.jobsetu.profileservice.kafka.CompanyEventProducer;
import com.jobsetu.profileservice.services.CompanyService;
import com.jobsetu.profileservice.services.ProfileStatsService;
import com.jobsetu.profileservice.services.RecruiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/profile/company")
public class CompanyController {

    private final CompanyService companyService;
    private final RecruiterService recruiterService;
    private final ProfileStatsService profileStatsService;

    @GetMapping("/{companyId}")
    public  CompanyDTO getCompanyById(@PathVariable String companyId)
    {
        return companyService.getCompany(companyId);
    }

    @GetMapping("/verified")
    public ResponseEntity<List<CompanyEntity>>  getAllCompany()
    {
        List<CompanyEntity> all = companyService.getAllCompany();
        return ResponseEntity.ok(all);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createCompany(
            @Valid @ModelAttribute CompanyDTO companyDTO,
            @RequestHeader("X-USER-ID") String id,
            @RequestHeader("X-USER-EMAIL") String email,
            BindingResult bindingResult
    ) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        companyService.createCompany(companyDTO , Long.valueOf(id) , email);
        return ResponseEntity.ok("Company created successfully and event sent to admin!");
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateCompany(@Valid @RequestBody UpdateCompanyDTO companyDTO , @RequestHeader("X-USER-ID") String userId)
    {
        recruiterService.updateCompany(companyDTO , Long.valueOf(userId));
        return ResponseEntity.ok("Company updated successfully");
    }

    @GetMapping("/pending/count")
    public ResponseEntity<StatsResponseDTO> getPendingCount()
    {
        return ResponseEntity.ok(companyService.getPendingCompanyStats());
    }


}

