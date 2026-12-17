package com.sunwai.chamber;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chamber")
public class ChamberController {

    private final ChamberService chamberService;

    public ChamberController(ChamberService chamberService) {
        this.chamberService = chamberService;
    }

    /** Enter the chamber — rate limiting is a TODO for production. */
    @PostMapping("/enter")
    public ResponseEntity<?> enter(@RequestBody Map<String, String> body, HttpSession session) {
        try {
            Long complaintId = chamberService.enterChamber(
                    body.get("referenceNo"),
                    body.get("statusCode"),
                    body.get("pin"));
            session.setAttribute("chamberComplaintId", complaintId);
            return ResponseEntity.ok(Map.of("complaintId", complaintId));
        } catch (ChamberException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    /** Get messages — requires valid chamber session. */
    @GetMapping("/messages")
    public ResponseEntity<List<ChamberMessageResponse>> getMessages(HttpSession session) {
        Long complaintId = (Long) session.getAttribute("chamberComplaintId");
        if (complaintId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(chamberService.getMessages(complaintId));
    }

    /** Send message as reporter. */
    @PostMapping("/messages")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, String> body, HttpSession session) {
        Long complaintId = (Long) session.getAttribute("chamberComplaintId");
        if (complaintId == null) return ResponseEntity.status(401).build();
        String text = body.get("body");
        if (text == null || text.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        return ResponseEntity.ok(chamberService.sendMessage(complaintId, text, "REPORTER", null));
    }

    /** Committee reads messages for a specific case. */
    @GetMapping("/committee/{complaintId}/messages")
    public ResponseEntity<List<ChamberMessageResponse>> committeeRead(@PathVariable Long complaintId) {
        return ResponseEntity.ok(chamberService.getMessages(complaintId));
    }

    /** Committee sends a message. */
    @PostMapping("/committee/{complaintId}/messages")
    public ResponseEntity<?> committeeReply(@PathVariable Long complaintId,
                                            @RequestBody Map<String, String> body,
                                            HttpSession session) {
        Long staffId = (Long) session.getAttribute("userId");
        String text = body.get("body");
        if (text == null || text.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        return ResponseEntity.ok(chamberService.sendMessage(complaintId, text, "STAFF", staffId));
    }
}
