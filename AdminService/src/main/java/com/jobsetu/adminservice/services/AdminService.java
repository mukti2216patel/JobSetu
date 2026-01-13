package com.jobsetu.adminservice.services;

import com.jobsetu.adminservice.entities.AdminCompanyRequest;
import com.jobsetu.adminservice.entities.AdminEntity;
import com.jobsetu.adminservice.repositories.AdminRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final AdminRepository adminRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public String login(String email, String password) {
        log.info("email : {}"  , email);
        log.info("password : {}" , password);

        AdminEntity admin = adminRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email "));

        if (!passwordEncoder.matches(password, admin.getPwd())) {
            throw new RuntimeException("Invalid password");
        }

        Map<String , Object> claims = new HashMap<>();
        claims.put("id", admin.getId());
        return jwtService.generateToken(email , claims);
    }

    public void addCompanyRequest(AdminCompanyRequest request) {

    }
}
