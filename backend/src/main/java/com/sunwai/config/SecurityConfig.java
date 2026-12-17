package com.sunwai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Central Spring Security configuration.
 *
 * Authentication model: HttpSession + SecurityContext persistence.
 * After a successful login, AuthService writes a UsernamePasswordAuthenticationToken
 * into the SecurityContext and saves it via HttpSessionSecurityContextRepository.
 * On every subsequent request, SecurityContextPersistenceFilter restores it
 * from the session so hasAuthority() checks work correctly.
 *
 * Session fixation protection: CHANGE_SESSION_ID.
 * The session attributes are migrated to a new session ID on login.
 *
 * CSRF: Enabled with CookieCsrfTokenRepository (HttpOnly=false so the SPA can read it).
 * Login and logout are CSRF-exempt: login requires credentials and logout only
 * invalidates a session (a replayed logout just logs the user out again, harmless).
 * Anonymous endpoints (complaints, track) carry no session state worth forging.
 *
 * Chamber reporter paths: permitAll() — the controller validates chamberComplaintId.
 * Chamber committee paths: hasAuthority('COMMITTEE') + @PreAuthorize for defence-in-depth.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public HttpSessionSecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /**
     * Publishes HttpSession lifecycle events so Spring Security can clean up
     * expired sessions from the session registry.
     */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        CookieCsrfTokenRepository csrfRepo = CookieCsrfTokenRepository.withHttpOnlyFalse();
        // Spring Boot 3 / Security 6 requires this handler to prevent 403 on valid tokens.
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepo)
                .csrfTokenRequestHandler(csrfHandler)
                .ignoringRequestMatchers(
                    "/api/health",
                    "/actuator/health",
                    "/api/auth/login",
                    "/api/auth/logout",
                    "/api/auth/guest",
                    "/api/auth/guest/**",
                    "/api/complaints",
                    "/api/track",
                    "/api/chamber/enter",
                    "/api/chamber/messages"
                )
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((req, res, e) -> {
                    res.setStatus(403);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"error\":\"Forbidden\"}");
                })
            )
            .authorizeHttpRequests(auth -> auth
                // Fully public
                .requestMatchers(
                    "/api/health",
                    "/actuator/health",
                    "/api/auth/login",
                    "/api/auth/logout",
                    "/api/auth/guest",
                    "/api/auth/guest/**",
                    "/api/complaints",
                    "/api/track"
                ).permitAll()

                // Staff role-specific endpoints
                .requestMatchers("/api/committee/**").hasAuthority("COMMITTEE")
                .requestMatchers("/api/hod/**").hasAuthority("HOD")
                .requestMatchers("/api/admin/**").hasAuthority("ADMIN")

                // Notifications
                .requestMatchers("/api/notifications/**").hasAuthority("COMMITTEE")

                // /api/auth/me requires any Spring Security authentication
                .requestMatchers("/api/auth/me").authenticated()

                // Chamber: reporter paths are open (controller validates chamberComplaintId);
                // committee paths require COMMITTEE authority.
                .requestMatchers("/api/chamber/enter").permitAll()
                .requestMatchers("/api/chamber/messages").permitAll()
                .requestMatchers("/api/chamber/committee/**").hasAuthority("COMMITTEE")

                .anyRequest().denyAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(sf -> sf.changeSessionId())
                .maximumSessions(1)
            )
            .securityContext(sc -> sc
                .securityContextRepository(securityContextRepository())
                .requireExplicitSave(true)
            );

        return http.build();
    }
}
