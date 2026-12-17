package com.sunwai.admin;

import com.sunwai.audit.AlertEntity;
import com.sunwai.audit.AlertRepository;
import com.sunwai.audit.AuditLog;
import com.sunwai.audit.AuditLogRepository;
import com.sunwai.auth.AuthService;
import com.sunwai.auth.SunwaiUserDetails;
import com.sunwai.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Administrative endpoints — ADMIN role only.
 *
 * ADMIN must NEVER read complaint contents or Chamber messages.
 * This controller only exposes: user management, lockout alerts, and audit log.
 *
 * Access is enforced at two layers:
 *  1. SecurityConfig: .requestMatchers("/api/admin/**").hasAuthority("ADMIN")
 *  2. @PreAuthorize("hasAuthority('ADMIN')") on each method (defence-in-depth)
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final AlertRepository alertRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminController(UserRepository userRepository,
                           AuthService authService,
                           AlertRepository alertRepository,
                           AuditLogRepository auditLogRepository) {
        this.userRepository    = userRepository;
        this.authService       = authService;
        this.alertRepository   = alertRepository;
        this.auditLogRepository = auditLogRepository;
    }

    /** Unlock a locked staff account. */
    @PostMapping("/users/{id}/unlock")
    public ResponseEntity<?> unlock(@PathVariable Long id,
                                    Authentication authentication,
                                    HttpServletRequest request) {
        Long adminId = extractUserId(authentication);
        authService.unlockUser(id, adminId, request.getRemoteAddr());
        return ResponseEntity.ok(Map.of("message", "User unlocked"));
    }

    /** List unacknowledged lockout alerts. Never returns complaint content. */
    @GetMapping("/alerts")
    public ResponseEntity<List<AlertEntity>> alerts() {
        return ResponseEntity.ok(
                alertRepository.findByAcknowledgedByIsNullOrderByCreatedAtDesc());
    }

    /** Acknowledge an alert. */
    @PostMapping("/alerts/{id}/acknowledge")
    public ResponseEntity<?> acknowledge(@PathVariable Long id,
                                         Authentication authentication) {
        Long adminId = extractUserId(authentication);
        alertRepository.findById(id).ifPresent(a -> {
            a.setAcknowledgedBy(adminId);
            a.setAcknowledgedAt(Instant.now());
            alertRepository.save(a);
        });
        return ResponseEntity.ok(Map.of("message", "Alert acknowledged"));
    }

    /** Audit log — actions only, never complaint content. */
    @GetMapping("/audit")
    public ResponseEntity<List<AuditLog>> audit() {
        return ResponseEntity.ok(auditLogRepository.findTop20ByOrderByCreatedAtDesc());
    }

    /** List staff accounts — no complaint data. */
    @GetMapping("/users")
    public ResponseEntity<?> listUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .map(u -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("id",          u.getId());
                    m.put("username",    u.getUsername());
                    m.put("role",        u.getRole());
                    m.put("displayName", u.getDisplayName() != null ? u.getDisplayName() : "");
                    m.put("active",      u.isActive());
                    return m;
                })
                .toList();
        return ResponseEntity.ok(users);
    }

    /** Deactivate a staff account. */
    @PatchMapping("/users/{id}/deactivate")
    public ResponseEntity<?> deactivate(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setActive(false);
            userRepository.save(u);
        });
        return ResponseEntity.ok(Map.of("message", "User deactivated"));
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private Long extractUserId(Authentication authentication) {
        if (authentication != null
                && authentication.getPrincipal() instanceof SunwaiUserDetails ud) {
            return ud.getUserId();
        }
        return null;
    }
}
