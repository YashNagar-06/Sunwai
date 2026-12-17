package com.sunwai.admin;

import com.sunwai.audit.AlertEntity;
import com.sunwai.audit.AlertRepository;
import com.sunwai.audit.AuditLog;
import com.sunwai.audit.AuditLogRepository;
import com.sunwai.auth.AuthService;
import com.sunwai.user.User;
import com.sunwai.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final AlertRepository alertRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminController(UserRepository userRepository,
                           AuthService authService,
                           AlertRepository alertRepository,
                           AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.alertRepository = alertRepository;
        this.auditLogRepository = auditLogRepository;
    }

    /** Unlock a locked account. ADMIN role only — enforced in SecurityConfig. */
    @PostMapping("/users/{id}/unlock")
    public ResponseEntity<?> unlock(@PathVariable Long id,
                                    HttpSession session,
                                    HttpServletRequest request) {
        Long adminId = (Long) session.getAttribute("userId");
        authService.unlockUser(id, adminId, request.getRemoteAddr());
        return ResponseEntity.ok(Map.of("message", "User unlocked"));
    }

    /** List unacknowledged lockout alerts. Never returns complaint content. */
    @GetMapping("/alerts")
    public ResponseEntity<List<AlertEntity>> alerts() {
        return ResponseEntity.ok(alertRepository.findByAcknowledgedByIsNullOrderByCreatedAtDesc());
    }

    /** Acknowledge an alert. */
    @PostMapping("/alerts/{id}/acknowledge")
    public ResponseEntity<?> acknowledge(@PathVariable Long id, HttpSession session) {
        Long adminId = (Long) session.getAttribute("userId");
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
            .map(u -> Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "role", u.getRole(),
                "displayName", u.getDisplayName() != null ? u.getDisplayName() : "",
                "active", u.isActive()
            ))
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
}
