package com.jobsetu.jobpostservice.repositories;

import com.jobsetu.jobpostservice.entities.JobPostEntity;
import com.jobsetu.jobpostservice.entities.JobStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface JobPostRepository extends JpaRepository<JobPostEntity, Long> {

    List<JobPostEntity> getAllByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);

    List<JobPostEntity> findAllByStatus(JobStatus status);

    @Query("""
            
                        SELECT COUNT(j) FROM JobPostEntity j 
            WHERE j.status = :status 
            AND j.activatedAt BETWEEN :start AND :end
            """)
    long countActiveJobsBetweenDates(
            @Param("status") JobStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE job_posts 
        SET status = 'EXPIRED',
            expired_at = NOW() 
        WHERE status = 'ACTIVE'
          AND job_expiry_date < CURRENT_DATE
        RETURNING id
        """, nativeQuery = true)
    List<Long> expireJobsAndReturnIds();

    List<JobPostEntity> getAllByStatusAndRecruiterId(JobStatus status, Long recruiterId);

    List<JobPostEntity> findTop10ByStatusOrderByApplicationCountDesc(JobStatus jobStatus);
}
