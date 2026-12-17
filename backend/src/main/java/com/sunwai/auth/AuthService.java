package com.sunwai.auth;

import com.sunwai.audit.AlertEntity;
import com.sunwai.audit.AlertRepository;
import com.sunwai.audit.AuditLog;
import com.sunwai.audit.AuditLogRepository;
import com.sunwai.config.AppProperties;
import com.sunwai.user.User;
import com.sunwai.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    /**
     * Dummy hash used for constant-time comparison when the username does not
     * exist — prevents timing attacks from revealing valid usernames.
     */
    private static final String DUMMY_HASH =
            "$2a$10$dummyhashfortimingnobodyshouldeverusethis000000000000000";

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final AuditLogRepository auditLogRepository;
    private final AlertRepository alertRepository;
    private final HttpSessionSecurityContextRepository securityContextRepository;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       AppProperties appProperties,
                       AuditLogRepository auditLogRepository,
                       AlertRepository alertRepository,
                       HttpSessionSecurityContextRepository securityContextRepository) {
        this.userRepository            = userRepository;
        this.passwordEncoder           = passwordEncoder;
        this.appProperties             = appProperties;
        this.auditLogRepository        = auditLogRepository;
        this.alertRepository           = alertRepository;
        this.securityContextRepository = securityContextRepository;
    }

    /**
     * Authenticate a staff user and establish a Spring Security session.
     *
     * Flow:
     *  1. Look up user by loginId.
     *  2. Constant-time dummy check if user not found.
     *  3. Reject if role card does not match stored role.
     *  4. Reject if account is inactive (disabled).
     *  5. Reject if account is currently locked.
     *  6. Verify BCrypt password; increment failure counter / lock if needed.
     *  7. Reset failure counter on success.
     *  8. Create UsernamePasswordAuthenticationToken with SunwaiUserDetails.
     *  9. Write SecurityContext into the HTTP session via
     *     HttpSessionSecurityContextRepository (session fixation protection
     *     is configured in SecurityConfig — a new session ID is issued here).
     * 10. Write audit log.
     */
    public LoginResponse login(LoginRequest req,
                               String ip,
                               HttpServletRequest httpRequest,
                               HttpServletResponse httpResponse) {

        User user = userRepository.findByUsername(req.loginId()).orElse(null);

        // ── Unknown user ────────────────────────────────────────────────────
        if (user == null) {
            passwordEncoder.matches(req.password(), DUMMY_HASH); // constant-time
            writeAudit(null, "LOGIN_FAILED_UNKNOWN", null, ip);
            throw new AuthException("Invalid credentials");
        }

        // ── Wrong role card ─────────────────────────────────────────────────
        if (!user.getRole().equalsIgnoreCase(req.roleCard())) {
            writeAudit(user.getId(), "LOGIN_FAILED_WRONG_ROLE", null, ip);
            throw new AuthException("Invalid credentials");
        }

        // ── Inactive account ────────────────────────────────────────────────
        if (!user.isActive()) {
            writeAudit(user.getId(), "LOGIN_FAILED_INACTIVE", null, ip);
            throw new AuthException("Account is disabled. Contact the administrator.");
        }

        // ── Lockout check ───────────────────────────────────────────────────
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            long minutesLeft =
                    (user.getLockedUntil().getEpochSecond() - Instant.now().getEpochSecond()) / 60 + 1;
            throw new AuthException("Account locked. Try again in " + minutesLeft + " minutes.");
        }

        // ── Password verification ────────────────────────────────────────────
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

        // ── Success ──────────────────────────────────────────────────────────
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        // Build Spring Security Authentication with our custom principal
        SunwaiUserDetails principal = new SunwaiUserDetails(user);
        Authentication authentication = UsernamePasswordAuthenticationToken
                .authenticated(principal, null, principal.getAuthorities());

        // Store in SecurityContext and persist it into the HTTP session.
        // Session fixation protection in SecurityConfig will migrate the
        // attributes to a new session ID after this point.
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        writeAudit(user.getId(), "LOGIN_SUCCESS", null, ip);
        return new LoginResponse(user.getRole(), user.getDisplayName());
    }

    /**
     * Invalidate the session and clear the SecurityContext.
     * The audit entry uses the userId from the caller (already extracted
     * from Authentication by AuthController before calling this).
     */
    public void logout(Long userId, HttpSession session) {
        writeAudit(userId, "LOGOUT", null, null);
        SecurityContextHolder.clearContext();
        session.invalidate();
    }

    /**
     * Admin-only: unlock a locked account and reset its failure counter.
     */
    public void unlockUser(Long userId, Long adminId, String ip) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
            userRepository.save(user);
            writeAudit(adminId, "ADMIN_UNLOCK_USER", String.valueOf(userId), ip);
        });
    }

    // ── Private helpers ──────────────────────────────────────────────────────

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
