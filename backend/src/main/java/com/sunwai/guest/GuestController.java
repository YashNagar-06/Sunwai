package com.sunwai.guest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @PostMapping("/guest")
    public ResponseEntity<?> createGuest() {
        String sessionId = guestService.createGuestSession();
        return ResponseEntity.ok(Map.of("sessionId", sessionId));
    }

    @DeleteMapping("/guest/{id}")
    public ResponseEntity<?> endGuest(@PathVariable String id) {
        guestService.endGuestSession(id);
        return ResponseEntity.ok(Map.of("message", "Session ended"));
    }
}
