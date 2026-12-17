package com.sunwai.notification;

import com.sunwai.auth.SunwaiUserDetails;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasAuthority('COMMITTEE')")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationService notificationService,
                                   NotificationRepository notificationRepository) {
        this.notificationService    = notificationService;
        this.notificationRepository = notificationRepository;
    }

    /**
     * SSE stream — COMMITTEE role only.
     * Uses the authenticated username as emitter key so each member
     * gets their own independent SSE connection.
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(Authentication authentication) {
        SunwaiUserDetails ud = (SunwaiUserDetails) authentication.getPrincipal();
        // Key: userId ensures each committee member has a unique slot —
        // multiple logins for the same user replace the previous emitter,
        // but do not stomp on other users.
        return notificationService.subscribe(String.valueOf(ud.getUserId()));
    }

    /** Unread notifications for COMMITTEE. */
    @GetMapping
    public ResponseEntity<List<Notification>> unread() {
        return ResponseEntity.ok(
                notificationRepository.findByTargetRoleAndReadAtIsNullOrderByCreatedAtDesc("COMMITTEE"));
    }

    /** Mark a notification as read. */
    @PostMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setReadAt(Instant.now());
            notificationRepository.save(n);
        });
        return ResponseEntity.ok(Map.of("message", "Marked as read"));
    }
}
