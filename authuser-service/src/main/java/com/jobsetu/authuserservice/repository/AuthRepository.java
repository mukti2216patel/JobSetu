package com.jobsetu.authuserservice.repository;

import com.jobsetu.authuserservice.entities.UserEntity;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AuthRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);

    @Query("""
            SELECT COUNT(u) FROM UserEntity u 
            WHERE u.createdAt BETWEEN :start AND :end
            """)
    long countUsersBetween(OffsetDateTime start, OffsetDateTime end);

    List<UserEntity> findTop10ByDeletedFalseOrderByCreatedAtDesc();
}
