package com.jobsetu.authservice.services;


import com.jobsetu.authservice.repository.AuthRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor(onConstructor_ =  @Autowired)
public class AuthService {
    private final AuthRepository authRepository;

}
