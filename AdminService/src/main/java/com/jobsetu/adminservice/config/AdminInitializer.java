package com.jobsetu.adminservice.config;

import com.jobsetu.adminservice.entities.AdminEntity;
import com.jobsetu.adminservice.repositories.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String email;

    @Value("${admin.pwd}")
    private String pwd;

    @Override
    public void run(String... args) throws Exception {

        if (adminRepository.findByEmail(email).isPresent()) {
            return;
        }

        AdminEntity admin = new AdminEntity();
        admin.setId(1L);
        admin.setEmail(email);
        admin.setPwd(passwordEncoder.encode(pwd));

        adminRepository.save(admin);
    }
}
