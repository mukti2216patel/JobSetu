package com.jobsetu.auditservice.repositories;

import com.jobsetu.auditservice.DTO.AuditLogDTO;
import com.jobsetu.auditservice.entities.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, Long entityId);

    void deleteByTimestampBefore(Instant timestampBefore);

    Page<AuditLog> findAll(Specification<AuditLog> spec, Pageable pageable);

    List<AuditLog> findTop10ByOrderByTimestampDesc();
}
