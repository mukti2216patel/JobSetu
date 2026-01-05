package com.jobsetu.authuserservice.services;

import com.jobsetu.authuserservice.DTO.LoginRequestDTO;
import com.jobsetu.authuserservice.DTO.SignupRequestDTO;
import com.jobsetu.authuserservice.DTO.UserDTO;
import com.jobsetu.authuserservice.clients.UserClient;
import com.jobsetu.authuserservice.entities.UserEntity;
import com.jobsetu.authuserservice.entities.UserRole;
import com.jobsetu.authuserservice.entities.UserStatus;
import com.jobsetu.authuserservice.exception.UserExistsException;
import com.jobsetu.authuserservice.exception.UserNotFoundException;
import com.jobsetu.authuserservice.repository.AuthRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepository;
    private final JavaMailSender mailSender;
    private final JwtService jwtService;
    private UserClient userClient;

    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();
    private static final long OTP_TTL_SECONDS = 300; // 5 min

    public void login(LoginRequestDTO request) {
        String email = request.getEmail().toLowerCase();
        UserEntity user = authRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User does not exist. Please sign up."));
        sendOtpEmail(email, AuthAction.LOGIN);
        log.info("LOGIN OTP sent to {}", email);
    }

    public void signup(SignupRequestDTO request) {
        String email = request.getEmail().toLowerCase();
        if (authRepository.findByEmail(email).isPresent()) throw new UserExistsException("User already exists. Please log in.");
        createUser(email);
        sendOtpEmail(email, AuthAction.SIGNUP);
        log.info("SIGNUP OTP sent to {}", email);
    }

    public String verifyOtp(String email, String otp) {
        email = email.toLowerCase();
        OtpEntry entry = otpStore.get(email);
        if (entry == null || entry.expiresAt < Instant.now().getEpochSecond()) throw new RuntimeException("OTP expired or not found");
        if (!entry.otp.equals(otp)) throw new RuntimeException("Invalid OTP");
        otpStore.remove(email);
        UserEntity user = markEmailVerified(email);
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        return jwtService.generateToken(email, claims);
    }

    public UserEntity completeProfile(UserDTO dto) {

        UserEntity user = authRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        log.info(String.valueOf(user));
        log.info(String.valueOf(user.isEmailVerified()));

        if (!user.isEmailVerified()) {
            throw new RuntimeException("Email is not verified. Please verify your email before completing profile.");
        }

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneCode(dto.getPhoneCode());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setCountry(dto.getCountry());
        user.setState(dto.getState());
        user.setCity(dto.getCity());
        user.setRole(dto.getRole());

        log.info("User created with role: {}", dto.getRole());

        if (dto.getRole() == UserRole.JOBSEEKER) {
            log.info("inside jobseeker role");
            userClient.createJobSeeker(user.getId().toString());
            log.info("user client worked for jobseeker");
        }
        else
        {
            userClient.createRecruiter(user.getId().toString());
            log.info("User client worked for recruiter");
        }

        return authRepository.save(user);
    }


    private UserEntity createUser(String email) {
        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setStatus(UserStatus.INACTIVE);
        user.setEmailVerified(false);
        return authRepository.save(user);
    }

    private UserEntity markEmailVerified(String email) {
        UserEntity user = authRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);
        return authRepository.save(user);
    }

    public void sendOtpEmail(String email, AuthAction action) {
        String otp = generateOtp();
        long expiry = Instant.now().plusSeconds(OTP_TTL_SECONDS).getEpochSecond();
        otpStore.put(email, new OtpEntry(otp, expiry));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("\"JobSetu\" <mukti2006patel@gmail.com>");
        message.setTo(email);
        message.setSubject("JobSetu - OTP Verification");
        message.setText(buildEmailBody(otp, action));

        mailSender.send(message);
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

    private String generateOtp() { return String.valueOf(new Random().nextInt(900000) + 100000); }

    private record OtpEntry(String otp, long expiresAt) {}
    public enum AuthAction { LOGIN, SIGNUP }
}
