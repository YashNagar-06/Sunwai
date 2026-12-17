package com.sunwai.auth;

import com.sunwai.audit.AlertEntity;
import com.sunwai.audit.AlertRepository;
import com.sunwai.audit.AuditLog;
import com.sunwai.audit.AuditLogRepository;
import com.sunwai.config.AppProperties;
import com.sunwai.user.User;
import com.sunwai.user.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    // Dummy hash for timing attack prevention on unknown usernames
    private static final String DUMMY_HASH = "$2a$10$dummyhashfortimingnobodyshouldeverusethis000000000000000";

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final AuditLogRepository auditLogRepository;
    private final AlertRepository alertRepository;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       AppProperties appProperties,
                       AuditLogRepository auditLogRepository,
                       AlertRepository alertRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
        this.auditLogRepository = auditLogRepository;
        this.alertRepository = alertRepository;
    }

    public LoginResponse login(LoginRequest req, String ip, HttpSession session) {
        User user = userRepository.findByUsername(req.loginId()).orElse(null);

        if (user == null) {
            // Dummy check to prevent timing attacks revealing whether user exists
            passwordEncoder.matches(req.password(), DUMMY_HASH);
            writeAudit(null, "LOGIN_FAILED_UNKNOWN", null, ip);
            throw new AuthException("Invalid credentials");
        }

        // Role card must match stored role — same generic error either way
        if (!user.getRole().equalsIgnoreCase(req.roleCard())) {
            writeAudit(user.getId(), "LOGIN_FAILED_WRONG_ROLE", null, ip);
            throw new AuthException("Invalid credentials");
        }

        // Check lockout
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            long minutesLeft = (user.getLockedUntil().getEpochSecond() - Instant.now().getEpochSecond()) / 60 + 1;
            throw new AuthException("Account locked. Try again in " + minutesLeft + " minutes.");
        }

        // Verify password
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);

            int lockoutMinutes = appProperties.getSecurity().getLockoutMinutes();
            if (attempts >= 5) {
                user.setLockedUntil(Instant.now().plusSeconds(lockoutMinutes * 60L));
                user.setFailedAttempts(0);
                createLockoutAlert(user, ip);
                writeAudit(user.getId(), "ACCOUNT_LOCKED", null, ip);
            } else {
                writeAudit(user.getId(), "LOGIN_FAILED_BAD_PASSWORD", null, ip);
            }
            userRepository.save(user);
            throw new AuthException("Invalid credentials");
        }

        // Success — reset counters
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        session.setAttribute("userId", user.getId());
        session.setAttribute("userRole", user.getRole());
        session.setAttribute("displayName", user.getDisplayName());

        writeAudit(user.getId(), "LOGIN_SUCCESS", null, ip);
        return new LoginResponse(user.getRole(), user.getDisplayName());
    }

    public void logout(Long userId, HttpSession session) {
        writeAudit(userId, "LOGOUT", null, null);
        session.invalidate();
    }

    public void unlockUser(Long userId, Long adminId, String ip) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
            userRepository.save(user);
            writeAudit(adminId, "ADMIN_UNLOCK_USER", String.valueOf(userId), ip);
        });
    }

    private void createLockoutAlert(User user, String ip) {
        AlertEntity alert = new AlertEntity();
        alert.setType("ACCOUNT_LOCKED");
        alert.setSubjectUserId(user.getId());
        alert.setIp(ip);
        alert.setCreatedAt(Instant.now());
        alertRepository.save(alert);
    }

    private void writeAudit(Long actorId, String action, String targetRef, String ip) {
        AuditLog entry = new AuditLog();
        entry.setActorUserId(actorId);
        entry.setAction(action);
        entry.setTargetRef(targetRef);
        entry.setIp(ip);
        entry.setCreatedAt(Instant.now());
        auditLogRepository.save(entry);
    }
}
