package com.jobsetu.jobapplicationservice.repositories;

import com.jobsetu.jobapplicationservice.entities.InterviewEntity;
import com.jobsetu.jobapplicationservice.entities.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<InterviewEntity, Long> {

    List<InterviewEntity> findByRecruiterIdAndDateTimeBetween(
            Long recruiterId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<InterviewEntity> findByApplicationUserIdOrderByDateTimeAsc(Long userId);

    boolean existsByApplicationId(Long applicationId);

    List<InterviewEntity> findByDateTimeBeforeAndStatus(
            LocalDateTime now,
            InterviewStatus status
    );

    @Query("""
    SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END
    FROM InterviewEntity i
    WHERE i.recruiterId = :recruiterId
    AND i.dateTime < :end
    AND i.dateTime > :start
""")
    boolean existsOverlappingInterview(
            Long recruiterId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<InterviewEntity> findByApplication_UserId(Long applicationUserId);
}