package com.jobsetu.authuserservice.services;

import com.jobsetu.shared.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RefreshScope
public class JwtService {

    private final JwtUtil jwtUtil;

    public JwtService(
            @Value("${jwt.secretkey}") String secret,
            @Value("${jwt.expiration}") long expiration
    ) {
        this.jwtUtil = new JwtUtil(secret, expiration);
    }

    public String generateToken(String email, Map<String, Object> claims) {
        return jwtUtil.generateToken(email, claims);
    }

    public Claims getClaims(String token) {
        return jwtUtil.getClaims(token);
    }

    public String getEmailFromToken(String token) {
        return getClaims(token).getSubject();
    }

    public Long getUserIdFromToken(String token) {
        return getClaims(token).get("userId", Long.class);
    }

    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }
}

