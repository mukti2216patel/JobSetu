package com.jobsetu.apigateway.security;

import com.jobsetu.shared.security.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtReactiveAuthenticationManager implements ReactiveAuthenticationManager {

    private final JwtUtil jwtUtil;

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        String token = authentication.getCredentials().toString();

        try {
            log.info("Authenticating token: {}", token);
            Claims claims = jwtUtil.getClaims(token);
            log.info("claims extracted: {}", claims);

            Long userId = Long.parseLong(claims.get("userId").toString());
            log.info("userId extracted: {}", userId);

            List<SimpleGrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority("ROLE_USER"));  // default authority
            log.info("authorities: {}", authorities);
            JwtAuthenticationToken auth = new JwtAuthenticationToken(claims, authorities);
            log.info("auth: {}", auth);
            return Mono.just(auth);
        } catch(Exception e) {
            log.info("Authentication failed: {}", e.getMessage());
            e.printStackTrace();
            return Mono.empty();
        }
    }
}
