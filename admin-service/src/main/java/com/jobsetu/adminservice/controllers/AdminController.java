package com.jobsetu.adminservice.controllers;

import com.jobsetu.adminservice.dto.AdminCompanyRequestDTO;
import com.jobsetu.adminservice.dto.AdminLoginRequest;
import com.jobsetu.adminservice.entities.AdminCompanyRequest;
import com.jobsetu.adminservice.repositories.AdminCompanyRequestRepository;
import com.jobsetu.adminservice.repositories.AdminRepository;
import com.jobsetu.adminservice.services.AdminCompanyRequestService;
import com.jobsetu.adminservice.services.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminCompanyRequestService adminCompanyRequestService;

    @GetMapping("/pending-companies")
    public ResponseEntity<List<AdminCompanyRequest>> getPendingCompanies() {
        List<AdminCompanyRequest> pending = adminCompanyRequestService.findByStatus(AdminCompanyRequest.Status.PENDING);
        return ResponseEntity.ok(pending);
    }

    @PostMapping("/approve/{id}")
    public ResponseEntity<String> approveCompany(@PathVariable Long id, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getHeader("X-USER-ID"));
        adminCompanyRequestService.approveCompanyRequest(id , userId);
        return ResponseEntity.ok("Company approved successfully");
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<String> rejectCompany(@PathVariable Long id) {
        adminCompanyRequestService.rejectCompanyRequest(id);
        return ResponseEntity.ok("Company rejected successfully");
    }

    @GetMapping("/all")
    public ResponseEntity<List<AdminCompanyRequestDTO>> getAllCompanies() {
        return ResponseEntity.ok(adminCompanyRequestService.findAllRequests());
    }

}
