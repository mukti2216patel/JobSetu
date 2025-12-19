package com.jobsetu.authservice.repository;

import com.jobsetu.authservice.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<UserEntity , Long> {
}
