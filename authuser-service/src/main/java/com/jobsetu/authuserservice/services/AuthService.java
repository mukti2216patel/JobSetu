package com.jobsetu.authuserservice.services;

import com.jobsetu.auditcommon.AuditActionType;
import com.jobsetu.auditcommon.AuditEntityType;
import com.jobsetu.auditcommon.AuditServiceName;
import com.jobsetu.auditcommon.avro.AuditLogEvent;
import com.jobsetu.auditcommon.AuditServiceProducer;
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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;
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

    private final AuditServiceProducer auditServiceProducer;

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
        try {
            redisTemplate.opsForValue().set("signup:otp:" + email, otp, OTP_TTL_SECONDS, TimeUnit.SECONDS);
        }
        catch(Exception e) {
            log.error("Error occurred while trying to set OTP for email: {}", email, e);
            throw new UserExistsException("Redis Not Connected");
        }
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

        UserEntity user = authRepository.findByEmail(email).orElse(null);

        if (user == null) {
            // OTP signup flow
            user = new UserEntity();
            user.setEmail(email);
            user.setEmailVerified(true);
        }

        user.setStatus(UserStatus.ACTIVE);
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneCode(dto.getPhoneCode());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setCountry(dto.getCountry());
        user.setState(dto.getState());
        user.setCity(dto.getCity());
        user.setRole(dto.getRole());
        user.setLastActiveAt(OffsetDateTime.now());

        UserEntity savedUser = authRepository.save(user);

        try {
                userClient.createJobSeeker(savedUser.getId());
                userClient.createRecruiter(savedUser.getId());
        } catch (Exception e) {
            log.warn("Profile creation failed: {}", e.getMessage());
        }

        redisTemplate.delete("signup:verified:" + email);

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", savedUser.getId());

        log.info("Login successful for user: {}", savedUser.getEmail());

        AuditLogEvent auditEvent = AuditLogEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setAction(AuditActionType.USER_CREATED.name())
                .setEntityId(savedUser.getId().toString())
                .setEntityType(AuditEntityType.USER.name())
                .setTimestamp(System.currentTimeMillis())
                .setServiceName(AuditServiceName.AUTHUSERSERVICE.name())
                .setPerformedBy("USER")
                .build();

        auditServiceProducer.send(auditEvent);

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
        user.setLastActiveAt(OffsetDateTime.now());
        authRepository.save(user);
        // Generate JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        log.info("Login successful for user: {}", user.getEmail());
        AuditLogEvent auditEvent = AuditLogEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setAction(AuditActionType.USER_LOGIN.name())
                .setEntityId(user.getId().toString())
                .setEntityType(AuditEntityType.USER.name())
                .setTimestamp(System.currentTimeMillis())
                .setServiceName(AuditServiceName.AUTHUSERSERVICE.name())
                .setPerformedBy("USER")
                .build();

        auditServiceProducer.send(auditEvent);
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

    public UserDTO findUser(Long userId) {
        Optional<UserEntity> userEntityOptional = authRepository.findById(userId);
        if (!userEntityOptional.isPresent()) {
            throw new UserNotFoundException("User not found");
        }
        UserEntity userEntity = userEntityOptional.get();
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail(userEntity.getEmail());
        userDTO.setFirstName(userEntity.getFirstName());
        userDTO.setLastName(userEntity.getLastName());
        userDTO.setRole(userEntity.getRole());
        userDTO.setPhoneCode(userEntity.getPhoneCode());
        userDTO.setPhoneNumber(String.valueOf(userEntity.getPhoneNumber()));
        userDTO.setState(userEntity.getState());
        userDTO.setCity(userEntity.getCity());
        userDTO.setCountry(userEntity.getCountry());
        userDTO.setId(userEntity.getId().toString());
        return userDTO;
    }

    public void updateUserDetails(UserDTO userDTO, Long userId) {
        UserEntity userEntity = authRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        userEntity.setFirstName(userDTO.getFirstName());
        userEntity.setLastName(userDTO.getLastName());
        userEntity.setCity(userDTO.getCity());
        userEntity.setCountry(userDTO.getCountry());
        userEntity.setState(userDTO.getState());
        userEntity.setPhoneCode(userDTO.getPhoneCode());
        userEntity.setPhoneNumber(userDTO.getPhoneNumber());
        authRepository.save(userEntity);
    }

    public String changeRole(Long userId) {
        UserEntity user = authRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        String oldRole = user.getRole().name();

        if (user.getRole() == UserRole.JOBSEEKER) {
            user.setRole(UserRole.RECRUITER);
        } else {
            user.setRole(UserRole.JOBSEEKER);
        }

        UserEntity saved = authRepository.save(user);

        return "User changed role : {}" + saved.getRole();
    }

    public StatsResponseDTO getUserStats() {

        log.info("Fetching user stats...");

        OffsetDateTime now = OffsetDateTime.now();

        OffsetDateTime currentStart = now.withDayOfMonth(1)
                .toLocalDate()
                .atStartOfDay()
                .atOffset(now.getOffset());

        OffsetDateTime lastStart = currentStart.minusMonths(1);
        OffsetDateTime lastEnd = currentStart.minusSeconds(1);

        long currentMonth = authRepository.countUsersBetween(currentStart, now);
        long lastMonth = authRepository.countUsersBetween(lastStart, lastEnd);

        log.info("Current month users: {}", currentMonth);
        log.info("Last month users: {}", lastMonth);

        double percent;

        if (lastMonth == 0) {
            percent = currentMonth > 0 ? 100.0 : 0.0;  // 🔥 FIX
        } else {
            percent = ((double) (currentMonth - lastMonth) / lastMonth) * 100;
        }

        log.info("User stats computed: currentMonth={}, lastMonth={}, percent={}",
                currentMonth, lastMonth, percent);

        return new StatsResponseDTO(currentMonth, percent);
    }

    public void deleteUser(Long userId) {
        UserEntity user = authRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setDeleted(true);
        authRepository.save(user);
    }

    public List<RecentUserDTO> getRecentUsers() {

        log.info("Fetching recent users...");

        List<RecentUserDTO> users = authRepository
                .findTop10ByDeletedFalseOrderByCreatedAtDesc()
                .stream()
                .map(user -> {
                    log.debug("Mapping user: id={}, email={}", user.getId(), user.getEmail());

                    return new RecentUserDTO(
                            user.getId(),
                            user.getFirstName(),
                            user.getEmail(),
                            user.getRole().toString(),
                            user.getStatus().toString(),
                            user.getLastActiveAt()
                    );
                })
                .toList();

        log.info("Total recent users fetched: {}", users.size());

        return users;
    }

    public enum AuthAction {LOGIN, SIGNUP}
}
