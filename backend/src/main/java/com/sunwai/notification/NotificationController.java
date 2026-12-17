package com.sunwai.notification;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationService notificationService,
                                   NotificationRepository notificationRepository) {
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
    }

    /** SSE stream — COMMITTEE role only. */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(HttpSession session) {
        String username = (String) session.getAttribute("displayName");
        return notificationService.subscribe(username != null ? username : "unknown");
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
