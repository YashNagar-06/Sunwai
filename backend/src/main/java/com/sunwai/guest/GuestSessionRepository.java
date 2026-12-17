package com.sunwai.guest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;

@Repository
public interface GuestSessionRepository extends JpaRepository<GuestSession, String> {
    void deleteByExpiresAtBefore(Instant now);
}
