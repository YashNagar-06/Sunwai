package com.sunwai.seed;

import com.sunwai.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Dev-profile-only seeder. Runs on startup, creates the 10 seed staff accounts
 * if they do not already exist. Reads passwords from SEED_* environment variables.
 * Never logs passwords. Fails fast if any SEED_* variable is missing.
 */
@Component
@Profile("dev")
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DevDataSeeder(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("DevDataSeeder: checking seed accounts...");
        seedUser("arc.member1", "COMMITTEE", "Committee Member 1", requireEnv("SEED_ARC1"));
        seedUser("arc.member2", "COMMITTEE", "Committee Member 2", requireEnv("SEED_ARC2"));
        seedUser("arc.member3", "COMMITTEE", "Committee Member 3", requireEnv("SEED_ARC3"));
        seedUser("arc.member4", "COMMITTEE", "Committee Member 4", requireEnv("SEED_ARC4"));
        seedUser("arc.member5", "COMMITTEE", "Committee Member 5", requireEnv("SEED_ARC5"));
        seedUser("hod.member1", "HOD",       "HOD Member 1",       requireEnv("SEED_HOD1"));
        seedUser("hod.member2", "HOD",       "HOD Member 2",       requireEnv("SEED_HOD2"));
        seedUser("hod.member3", "HOD",       "HOD Member 3",       requireEnv("SEED_HOD3"));
        seedUser("hod.member4", "HOD",       "HOD Member 4",       requireEnv("SEED_HOD4"));
        seedUser("admin",       "ADMIN",     "Administrator",      requireEnv("SEED_ADMIN"));
        log.info("DevDataSeeder: done.");
    }

    private void seedUser(String username, String role, String displayName, String plainPassword) {
        if (userRepository.existsByUsername(username)) {
            log.info("DevDataSeeder: skipping {} (already exists)", username);
            return;
        }
        com.sunwai.user.User user = new com.sunwai.user.User();
        user.setUsername(username);
        user.setRole(role);
        user.setDisplayName(displayName);
        user.setPasswordHash(passwordEncoder.encode(plainPassword));
        user.setActive(true);
        user.setFailedAttempts(0);
        userRepository.save(user);
        log.info("DevDataSeeder: created {} ({})", username, role);
        // plainPassword is intentionally not logged
    }

    private String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Missing required environment variable for dev seeder: " + name +
                ". Set it in your .env file.");
        }
        return value;
    }
}
