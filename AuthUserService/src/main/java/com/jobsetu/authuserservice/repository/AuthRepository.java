package com.jobsetu.authuserservice.repository;

import com.jobsetu.authuserservice.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<UserEntity , Long> {
}
