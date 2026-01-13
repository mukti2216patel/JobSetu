package com.jobsetu.adminservice.repositories;

import com.jobsetu.adminservice.entities.AdminCompanyRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AdminCompanyRequestRepository extends JpaRepository<AdminCompanyRequest, Long> {
    List<AdminCompanyRequest> findByStatus(AdminCompanyRequest.Status status);
}
