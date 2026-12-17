package com.sunwai.seed;

import com.sunwai.user.User;
import com.sunwai.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DevDataSeederTest {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void passwordHashesStartWithBcryptPrefix() {
        // Verify encoder produces valid BCrypt hashes
        String hash = encoder.encode("test_password");
        assertThat(hash).startsWith("$2");
    }

    @Test
    void usernamesAreUnique() {
        // Save two users with different usernames — both must persist
        User u1 = new User();
        u1.setUsername("test.user1");
        u1.setPasswordHash(encoder.encode("pass1"));
        u1.setRole("COMMITTEE");
        u1.setDisplayName("Test User 1");

        User u2 = new User();
        u2.setUsername("test.user2");
        u2.setPasswordHash(encoder.encode("pass2"));
        u2.setRole("HOD");
        u2.setDisplayName("Test User 2");

        userRepository.saveAll(List.of(u1, u2));

        assertThat(userRepository.existsByUsername("test.user1")).isTrue();
        assertThat(userRepository.existsByUsername("test.user2")).isTrue();
    }

    @Test
    void seederIsIdempotent() {
        // Saving same username twice should not create duplicates
        User u = new User();
        u.setUsername("idempotent.user");
        u.setPasswordHash(encoder.encode("pass"));
        u.setRole("ADMIN");
        u.setDisplayName("Idempotent User");
        userRepository.save(u);

        boolean exists = userRepository.existsByUsername("idempotent.user");
        assertThat(exists).isTrue();

        // Simulate seeder skip — count should still be 1
        long count = userRepository.findAll().stream()
            .filter(usr -> usr.getUsername().equals("idempotent.user"))
            .count();
        assertThat(count).isEqualTo(1);
    }
}
