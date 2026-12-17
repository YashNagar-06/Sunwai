package com.sunwai.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Logs a single line on startup confirming the DB connection.
 * Never prints the password or connection URL with credentials.
 */
@Component
public class DatabaseHealthLogger {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthLogger.class);

    private final JdbcTemplate jdbcTemplate;
    private final AppProperties appProperties;

    public DatabaseHealthLogger(JdbcTemplate jdbcTemplate, AppProperties appProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.appProperties = appProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logDatabaseConnection() {
        try {
            String version = jdbcTemplate.queryForObject("SELECT version()", String.class);
            log.info("Database connection OK — {}", version != null ? version.split(",")[0] : "PostgreSQL");
        } catch (Exception ex) {
            // Log the error type and message but never the password
            log.error("Database connection FAILED — {} : {}", ex.getClass().getSimpleName(), ex.getMessage());
        }
    }
}
