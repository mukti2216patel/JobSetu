package com.jobsetu.authuserservice.security;

import com.jobsetu.authuserservice.entities.UserEntity;
//import com.jobsetu.authuserservice.entities.UserRole;
import com.jobsetu.authuserservice.entities.UserRole;
import com.jobsetu.authuserservice.entities.UserStatus;
import com.jobsetu.authuserservice.repository.AuthRepository;
import com.jobsetu.authuserservice.services.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
@Component
@RequiredArgsConstructor
@Slf4j
@RefreshScope
public class OAuth2SucessHandler implements AuthenticationSuccessHandler {

    private final AuthRepository authRepository;
    private final JwtService jwtService;
    private final RedisTemplate redisTemplate;

    @Value("${frontend.redirect.url}")
    private String redirectUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        log.info("email is : {}" + email);

        if (email == null) {
            log.info("email is null");
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Facebook account does not provide an email address"
            );
            return;
        }

        boolean isNewUser = false;
        String state = request.getParameter("state");
        String roleStr = (state != null && state.contains("__ROLE__")) ? state.split("__ROLE__")[1] : "JOBSEEKER";
        UserRole role = UserRole.valueOf(roleStr.toUpperCase());
        log.info("role is : {}" + roleStr);
        UserEntity user = authRepository.findByEmail(email).orElse(null);
        if (user == null) {
            isNewUser = true;
            redisTemplate.opsForValue().set(
                    "signup:verified:" + email,
                    "true",
                    Duration.ofMinutes(10)
            );
            user = new UserEntity();
            user.setEmail(email);
            user.setEmailVerified(true);
            user.setStatus(UserStatus.ACTIVE);
            user.setRole(role);
            user = authRepository.save(user);
        } else {
            isNewUser = false;
        }

        String token = jwtService.generateToken(
                email,
                Map.of(
                        "userId", user.getId(),
                        "role", role,
                        "isNewUser", isNewUser
                )
        );

        String fullRedirect =
                redirectUrl
                        + "?token=" + token
                        + "&isNewUser=" + isNewUser
                        + "&role=" + role
                        + "&email=" + email;

        response.sendRedirect(fullRedirect);
    }
}
