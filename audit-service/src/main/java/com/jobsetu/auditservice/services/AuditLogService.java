package com.jobsetu.auditservice.services;

import com.jobsetu.auditservice.DTO.AuditLogDTO;
import com.jobsetu.auditservice.entities.AuditLog;
import com.jobsetu.auditservice.repositories.AuditLogRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository repository;
    private final ModelMapper modelMapper;

    @Transactional
    public AuditLog createLog(AuditLog log) {
        if (log.getTimestamp() == null) {
            log.setTimestamp(Instant.now());
        }
        return repository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getLogs(String entityType, Long entityId) {
        return repository.findByEntityTypeAndEntityIdOrderByTimestampDesc(entityType, entityId);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getLogs(String entityType, Long entityId, String action, Instant from, Instant to, Pageable pageable) {
        Specification<AuditLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (entityType != null) predicates.add(cb.equal(root.get("entityType"), entityType));
            if (entityId != null) predicates.add(cb.equal(root.get("entityId"), entityId));
            if (action != null) predicates.add(cb.equal(root.get("action"), action));
            if (from != null) predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), from));
            if (to != null) predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), to));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return repository.findAll(spec, pageable);
    }

    @Transactional
    public void cleanupOldLogs(int months) {
        Instant cutoff = Instant.now().minus(months, ChronoUnit.MONTHS);
        repository.deleteByTimestampBefore(cutoff);
    }

    public List<AuditLogDTO> getRecentActivities() {

        log.info("Fetching recent audit activities...");

        List<AuditLog> audits = repository.findTop10ByOrderByTimestampDesc();
        log.debug("Total audit logs fetched from DB: {}", audits.size());

        List<AuditLogDTO> dtos = new ArrayList<>();

        for (AuditLog auditLog : audits) {

            log.debug("Mapping audit log: id={}, action={}, entity={}",
                    auditLog.getId(),
                    auditLog.getAction(),
                    auditLog.getEntityType());

            AuditLogDTO auditLogDTO = modelMapper.map(auditLog, AuditLogDTO.class);
            dtos.add(auditLogDTO);
        }

        log.info("Total audit DTOs prepared: {}", dtos.size());

        return dtos;
    }
}
