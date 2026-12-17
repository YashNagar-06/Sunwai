package com.sunwai.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final ConcurrentHashMap<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public SseEmitter subscribe(String username) {
        SseEmitter emitter = new SseEmitter(300_000L);
        emitters.put(username, emitter);
        emitter.onCompletion(() -> emitters.remove(username));
        emitter.onTimeout(() -> emitters.remove(username));
        emitter.onError(e -> emitters.remove(username));
        return emitter;
    }

    /**
     * Notify all Committee members. Payload contains ONLY ref and type —
     * never identity, never content.
     */
    public void notifyCommittee(String complaintRef, String type) {
        // Persist notification
        Notification n = new Notification();
        n.setTargetRole("COMMITTEE");
        n.setComplaintRef(complaintRef);
        n.setType(type);
        n.setCreatedAt(Instant.now());
        notificationRepository.save(n);

        // Push to live SSE subscribers
        Map<String, Object> payload = Map.of("ref", complaintRef, "type", type);
        emitters.forEach((username, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("notification").data(payload));
            } catch (Exception e) {
                log.debug("SSE send failed for {}, removing emitter", username);
                emitters.remove(username);
            }
        });
    }
}
