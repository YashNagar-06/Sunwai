package com.sunwai.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunwai.user.User;
import com.sunwai.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for authentication and authorization.
 *
 * Uses a full Spring Boot context with H2 in-memory database (profile "test").
 * Flyway is disabled; Hibernate creates the schema via ddl-auto=create-drop.
 *
 * Tests:
 *  T01 — Valid login returns 200 and correct role
 *  T02 — Invalid password returns 401
 *  T03 — Inactive account returns 401
 *  T04 — Session persists across requests (SecurityContext restored)
 *  T05 — COMMITTEE accesses committee endpoint (200)
 *  T06 — HOD accesses HOD endpoint (200)
 *  T07 — ADMIN accesses admin endpoint (200)
 *  T08 — ADMIN denied complaint endpoint (403)
 *  T09 — ADMIN denied Chamber messages endpoint (403)
 *  T10 — Guest (unauthenticated) denied staff endpoints (401)
 *  T11 — Reporter accesses only their own Chamber (via chamberComplaintId)
 *  T12 — Reporter (staff) blocked from reporter Chamber door
 *  T13 — Logout then protected API returns 401
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthSecurityIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired BCryptPasswordEncoder passwordEncoder;
    @Autowired ObjectMapper objectMapper;

    // ── Test users (created fresh before each test class run) ──────────────

    private static final String COMMITTEE_USER = "test.committee";
    private static final String HOD_USER       = "test.hod";
    private static final String ADMIN_USER     = "test.admin";
    private static final String INACTIVE_USER  = "test.inactive";
    private static final String PASSWORD       = "TestPass123!";

    @BeforeEach
    void ensureUsers() {
        createIfAbsent(COMMITTEE_USER, "COMMITTEE", true);
        createIfAbsent(HOD_USER,       "HOD",       true);
        createIfAbsent(ADMIN_USER,     "ADMIN",     true);
        createIfAbsent(INACTIVE_USER,  "COMMITTEE", false);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T01 — Valid login
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(1)
    void t01_validLogin_returns200AndRole() throws Exception {
        String body = loginJson(COMMITTEE_USER, PASSWORD, "COMMITTEE");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("COMMITTEE"))
                .andExpect(jsonPath("$.displayName").isNotEmpty());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T02 — Invalid password
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(2)
    void t02_invalidPassword_returns401() throws Exception {
        String body = loginJson(COMMITTEE_USER, "wrong-password", "COMMITTEE");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T03 — Inactive account
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(3)
    void t03_inactiveUser_returns401WithDisabledMessage() throws Exception {
        String body = loginJson(INACTIVE_USER, PASSWORD, "COMMITTEE");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value(
                        "Account is disabled. Contact the administrator."));
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T04 — Session persists across requests (SecurityContext restored)
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(4)
    void t04_sessionPersistsAcrossRequests() throws Exception {
        // Login and capture session
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(COMMITTEE_USER, PASSWORD, "COMMITTEE")))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        // Second request on the same session — /api/auth/me must return user info
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("COMMITTEE"));
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T05 — COMMITTEE can access committee endpoint
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(5)
    void t05_committee_canAccessCommitteeEndpoint() throws Exception {
        MockHttpSession session = loginSession(COMMITTEE_USER, PASSWORD, "COMMITTEE");

        mockMvc.perform(get("/api/committee/complaints").session(session))
                .andExpect(status().isOk());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T06 — HOD can access HOD endpoint
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(6)
    void t06_hod_canAccessHodEndpoint() throws Exception {
        MockHttpSession session = loginSession(HOD_USER, PASSWORD, "HOD");

        mockMvc.perform(get("/api/hod/complaints").session(session))
                .andExpect(status().isOk());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T07 — ADMIN can access admin endpoint
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(7)
    void t07_admin_canAccessAdminEndpoint() throws Exception {
        MockHttpSession session = loginSession(ADMIN_USER, PASSWORD, "ADMIN");

        mockMvc.perform(get("/api/admin/users").session(session))
                .andExpect(status().isOk());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T08 — ADMIN denied complaint endpoint
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(8)
    void t08_admin_deniedComplaintEndpoint() throws Exception {
        MockHttpSession session = loginSession(ADMIN_USER, PASSWORD, "ADMIN");

        // /api/committee/complaints requires COMMITTEE authority — ADMIN is denied
        mockMvc.perform(get("/api/committee/complaints").session(session))
                .andExpect(status().isForbidden());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T09 — ADMIN denied Chamber messages endpoint
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(9)
    void t09_admin_deniedChamberMessagesEndpoint() throws Exception {
        MockHttpSession session = loginSession(ADMIN_USER, PASSWORD, "ADMIN");

        // Reporter chamber messages — staff is blocked at the isStaff() guard
        mockMvc.perform(get("/api/chamber/messages").session(session))
                .andExpect(status().isForbidden());

        // Committee chamber messages — ADMIN lacks COMMITTEE authority
        mockMvc.perform(get("/api/chamber/committee/999/messages").session(session))
                .andExpect(status().isForbidden());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T10 — Unauthenticated guest denied staff endpoints
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(10)
    void t10_guest_deniedStaffEndpoints() throws Exception {
        mockMvc.perform(get("/api/committee/complaints"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/hod/complaints"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T11 — Reporter accesses only their authorized Chamber
    //       (chamberComplaintId set in session via /enter is accepted for /messages)
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(11)
    void t11_reporter_chamberMessagesRequiresChamberSession() throws Exception {
        // Without chamberComplaintId in session → 401
        MockHttpSession freshSession = new MockHttpSession();
        mockMvc.perform(get("/api/chamber/messages").session(freshSession))
                .andExpect(status().isUnauthorized());

        // With chamberComplaintId manually set (simulates successful /enter) → 200
        freshSession.setAttribute("chamberComplaintId", 1L);
        mockMvc.perform(get("/api/chamber/messages").session(freshSession))
                .andExpect(status().isOk());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T12 — Staff user blocked from reporter chamber door
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(12)
    void t12_staffUser_blockedFromReporterChamberDoor() throws Exception {
        MockHttpSession session = loginSession(COMMITTEE_USER, PASSWORD, "COMMITTEE");

        // POST /api/chamber/enter while carrying a staff Authentication → 403
        mockMvc.perform(post("/api/chamber/enter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"referenceNo\":\"X\",\"statusCode\":\"Y\",\"pin\":\"Z\"}")
                        .session(session))
                .andExpect(status().isForbidden());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // T13 — Logout then protected API access returns 401
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    @Order(13)
    void t13_afterLogout_protectedApiReturns401() throws Exception {
        MockHttpSession session = loginSession(COMMITTEE_USER, PASSWORD, "COMMITTEE");

        // Verify authenticated first
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk());

        // Logout
        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isOk());

        // Session is now invalid — /api/auth/me must return 401
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Helpers
    // ══════════════════════════════════════════════════════════════════════════

    private MockHttpSession loginSession(String loginId, String password, String role)
            throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(loginId, password, role)))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).as("Session must be created on login").isNotNull();
        return session;
    }

    private String loginJson(String loginId, String password, String roleCard) {
        return """
                {"loginId":"%s","password":"%s","roleCard":"%s"}
                """.formatted(loginId, password, roleCard).strip();
    }

    private void createIfAbsent(String username, String role, boolean active) {
        if (!userRepository.existsByUsername(username)) {
            User u = new User();
            u.setUsername(username);
            u.setPasswordHash(passwordEncoder.encode(PASSWORD));
            u.setRole(role);
            u.setDisplayName(username);
            u.setActive(active);
            userRepository.save(u);
        }
    }
}
