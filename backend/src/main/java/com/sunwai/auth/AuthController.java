package com.sunwai.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Login — creates a Spring Security session.
     * Passes HttpServletRequest/Response so AuthService can persist the
     * SecurityContext into the session via HttpSessionSecurityContextRepository.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        try {
            String ip = request.getRemoteAddr();
            LoginResponse loginResponse = authService.login(req, ip, request, response);
            return ResponseEntity.ok(loginResponse);
        } catch (AuthException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Logout — clears the SecurityContext and invalidates the session.
     * userId is read from the Spring Security Authentication, not raw session.
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(Authentication authentication, HttpSession session) {
        Long userId = null;
        if (authentication != null && authentication.getPrincipal() instanceof SunwaiUserDetails ud) {
            userId = ud.getUserId();
        }
        authService.logout(userId, session);
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    /**
     * Current user info — only accessible to authenticated staff.
     * Reads from Authentication, not raw HttpSession attributes.
     * SecurityConfig protects this endpoint with .authenticated().
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        SunwaiUserDetails ud = (SunwaiUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(new LoginResponse(ud.getRole(), ud.getDisplayName()));
    }
}
