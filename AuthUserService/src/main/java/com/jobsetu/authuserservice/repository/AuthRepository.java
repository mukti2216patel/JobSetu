package com.jobsetu.authuserservice.repository;

import com.jobsetu.authuserservice.entities.UserEntity;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<UserEntity , Long> {
    Optional<UserEntity> findByEmail(String email);
}
