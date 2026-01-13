package com.jobsetu.authuserservice.services;

import com.jobsetu.authuserservice.DTO.*;
import com.jobsetu.authuserservice.clients.UserClient;
import com.jobsetu.authuserservice.entities.UserEntity;
import com.jobsetu.authuserservice.entities.UserRole;
import com.jobsetu.authuserservice.entities.UserStatus;
import com.jobsetu.authuserservice.exception.UserExistsException;
import com.jobsetu.authuserservice.exception.UserNotFoundException;
import com.jobsetu.authuserservice.repository.AuthRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepository;
    private final JavaMailSender mailSender;
    private final JwtService jwtService;
    @Autowired
    private final RedisTemplate<String, String> redisTemplate;

    private UserClient userClient;

    @Autowired
    public void setUserClient(UserClient userClient) {
        this.userClient = userClient;
    }

    private static final long OTP_TTL_SECONDS = 300;
    private static final long VERIFIED_TTL_SECONDS = 900;

    public void signup(SignupRequestDTO request) {
        String email = request.getEmail().toLowerCase();
        log.info("Starting signup process for email: {}", email);

        if (authRepository.findByEmail(email).isPresent()) {
            log.warn("User with email {} already exists.", email);
            throw new UserExistsException("User already exists. Please log in.");
        }

        String otp = generateOtp();
        redisTemplate.opsForValue().set("signup:otp:" + email, otp, OTP_TTL_SECONDS, TimeUnit.SECONDS);

        log.info("Generated OTP for signup: {}", otp);
        sendOtpEmail(email, otp, AuthAction.SIGNUP);
        log.info("SIGNUP OTP sent to {}", email);
    }

    public String verifySignupOtp(String email, String otp) {
        email = email.toLowerCase();
        log.info("Verifying signup OTP for email: {}", email);

        String storedOtp = redisTemplate.opsForValue().get("signup:otp:" + email);
        if (storedOtp == null) {
            log.warn("OTP not found or expired for email: {}", email);
            throw new RuntimeException("OTP expired or not found");
        }
        if (!storedOtp.equals(otp)) {
            log.warn("Invalid OTP entered for email: {}", email);
            throw new RuntimeException("Invalid OTP");
        }

        redisTemplate.delete("signup:otp:" + email);
        redisTemplate.opsForValue().set("signup:verified:" + email, "true", VERIFIED_TTL_SECONDS, TimeUnit.SECONDS);

        log.info("Signup OTP verified successfully for email: {}", email);
        return "Email verified successfully. Please complete your profile.";
    }

    public String completeProfile(UserDTO dto) {
        String email = dto.getEmail().toLowerCase();
        log.info("Completing profile for email: {}", email);

        String verified = redisTemplate.opsForValue().get("signup:verified:" + email);
        if (!"true".equals(verified)) {
            log.warn("Email verification expired or not found for email: {}", email);
            throw new RuntimeException("Email is not verified or verification expired.");
        }

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneCode(dto.getPhoneCode());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setCountry(dto.getCountry());
        user.setState(dto.getState());
        user.setCity(dto.getCity());
        user.setRole(dto.getRole());

        UserEntity savedUser = authRepository.save(user);

        try {
            if (dto.getRole() == UserRole.JOBSEEKER) {
                userClient.createJobSeeker(savedUser.getId());
            } else {
                userClient.createRecruiter(savedUser.getId());
            }
            log.info("Role-specific profile created for user: {}", savedUser.getEmail());
        } catch (Exception e) {
            log.error("Error creating role-specific profile: {}", e.getMessage());
            throw new RuntimeException("Failed to create role-specific profile");
        }

        redisTemplate.delete("signup:verified:" + email);
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        log.info("Login successful for user: {}", user.getEmail());
        return jwtService.generateToken(email, claims);
    }

    public void login(LoginRequestDTO request) {
        String email = request.getEmail().toLowerCase();
        log.info("Starting login process for email: {}", email);

        UserEntity user = authRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User with email {} does not exist.", email);
                    return new UserNotFoundException("User does not exist. Please sign up.");
                });

        String otp = generateOtp();
        redisTemplate.opsForValue().set("login:otp:" + email, otp, OTP_TTL_SECONDS, TimeUnit.SECONDS);

        log.info("Generated OTP for login: {}", otp);
        sendOtpEmail(email, otp, AuthAction.LOGIN);
        log.info("LOGIN OTP sent to {}", email);
    }

    public String verifyLoginOtp(String email, String otp) {
        email = email.toLowerCase();
        log.info("Verifying login OTP for email: {}", email);

        String storedOtp = redisTemplate.opsForValue().get("login:otp:" + email);
        if (storedOtp == null) {
            log.warn("OTP not found or expired for email: {}", email);
            throw new RuntimeException("OTP expired or not found");
        }
        if (!storedOtp.equals(otp)) {
            log.warn("Invalid OTP entered for email: {}", email);
            throw new RuntimeException("Invalid OTP");
        }

        // OTP verified, remove it
        redisTemplate.delete("login:otp:" + email);

        UserEntity user = authRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        log.info("Login successful for user: {}", user.getEmail());
        return jwtService.generateToken(email, claims);
    }

    private void sendOtpEmail(String email, String otp, AuthAction action) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("\"JobSetu\" <mukti2006patel@gmail.com>");
        message.setTo(email);
        message.setSubject("JobSetu - OTP Verification");
        message.setText(buildEmailBody(otp, action));

        log.info("Sending OTP email to: {}", email);
        mailSender.send(message);
        log.info("OTP email sent successfully to: {}", email);
    }

    private String buildEmailBody(String otp, AuthAction action) {
        return """
                Hello,

                Your OTP for %s is: %s

                This OTP is valid for 5 minutes.
                Do not share it with anyone.

                — JobSetu Team
                """.formatted(action.name(), otp);
    }

    private String generateOtp() {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        log.info("Generated OTP: {}", otp);
        return otp;
    }


    public enum AuthAction { LOGIN, SIGNUP }
}
