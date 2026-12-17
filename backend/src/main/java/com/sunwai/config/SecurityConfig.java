package com.sunwai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((req, res, e) -> {
                    res.setStatus(403);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"error\":\"Forbidden\"}");
                })
            )
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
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
                // Role-specific endpoints
                .requestMatchers("/api/committee/**").hasAuthority("COMMITTEE")
                .requestMatchers("/api/hod/**").hasAuthority("HOD")
                .requestMatchers("/api/admin/**").hasAuthority("ADMIN")
                // Chamber — authenticated session required
                .requestMatchers("/api/chamber/**").authenticated()
                .requestMatchers("/api/notifications/**").hasAuthority("COMMITTEE")
                .requestMatchers("/api/me").authenticated()
                // Everything else denied
                .anyRequest().denyAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED)
            );

        return http.build();
    }
}
