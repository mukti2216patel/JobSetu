
package com.jobsetu.aimatchingservice.repositories;

import com.jobsetu.aimatchingservice.entities.AIMatchResult;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;
import java.util.Optional;

public interface AIMatchResultRepository extends JpaRepository<AIMatchResult, Long> {

    List<AIMatchResult> findByJobIdOrderByScoreDesc(Long jobId);

    Optional<AIMatchResult> findByApplicationIdAndJobId(Long applicationId, Long jobId);

    @Modifying
    @Transactional
    void deleteByJobId(Long jobId);

    @Modifying
    @Transactional
    void deleteByApplicationIdAndJobId(Long appId, Long jobId);

    boolean existsByApplicationIdAndJobId(Long applicationId, Long jobId);
}