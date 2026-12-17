package com.sunwai.guest;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class GuestService {

    private final GuestSessionRepository guestSessionRepository;

    public GuestService(GuestSessionRepository guestSessionRepository) {
        this.guestSessionRepository = guestSessionRepository;
    }

    public String createGuestSession() {
        GuestSession session = new GuestSession();
        session.setId(UUID.randomUUID().toString());
        session.setCreatedAt(Instant.now());
        session.setExpiresAt(Instant.now().plusSeconds(7200)); // 2 hours
        guestSessionRepository.save(session);
        return session.getId();
    }

    public void endGuestSession(String id) {
        guestSessionRepository.deleteById(id);
    }

    public boolean isValidSession(String id) {
        return guestSessionRepository.findById(id)
                .map(s -> s.getExpiresAt().isAfter(Instant.now()))
                .orElse(false);
    }

    @Scheduled(fixedRate = 3600000)
    public void cleanExpiredSessions() {
        guestSessionRepository.deleteByExpiresAtBefore(Instant.now());
    }
}
