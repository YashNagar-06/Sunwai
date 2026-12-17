package com.sunwai.complaint;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintRepository complaintRepository;

    public ComplaintController(ComplaintService complaintService,
                               ComplaintRepository complaintRepository) {
        this.complaintService = complaintService;
        this.complaintRepository = complaintRepository;
    }

    /** Submit complaint — requires guest session. */
    @PostMapping("/api/complaints")
    public ResponseEntity<?> submit(@Valid @RequestBody SubmitComplaintRequest req,
                                    HttpSession session) {
        // Institution ID defaults to 1 (AITR) for now
        Long institutionId = 1L;
        try {
            ComplaintReceiptResponse receipt = complaintService.submit(req, institutionId);
            return ResponseEntity.status(201).body(receipt);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Track a complaint — returns status and timestamp ONLY. */
    @PostMapping("/api/track")
    public ResponseEntity<?> track(@Valid @RequestBody TrackRequest req) {
        try {
            TrackResponse response = complaintService.track(req.referenceNo(), req.statusCode());
            return ResponseEntity.ok(response);
        } catch (TrackException e) {
            return ResponseEntity.status(404).body(Map.of("error", "No case found"));
        }
    }

    /** Committee complaint list — reference, category, status, date ONLY. No encrypted content. */
    @GetMapping("/api/committee/complaints")
    public ResponseEntity<?> listComplaints() {
        List<Map<String, Object>> safe = complaintRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(c -> Map.of(
                "id",          c.getId(),
                "referenceNo", c.getReferenceNo(),
                "kind",        c.getKind(),
                "category",    c.getCategory(),
                "status",      c.getStatus(),
                "createdAt",   c.getCreatedAt().toString(),
                "hodVisible",  c.isHodVisible()
            ))
            .toList();
        return ResponseEntity.ok(safe);
    }

    /** HOD complaint list — escalated or hod_visible ONLY. No encrypted content. */
    @GetMapping("/api/hod/complaints")
    public ResponseEntity<?> listHodComplaints() {
        List<Map<String, Object>> safe = complaintRepository.findEscalatedOrHodVisible()
            .stream()
            .map(c -> Map.of(
                "id",          c.getId(),
                "referenceNo", c.getReferenceNo(),
                "category",    c.getCategory(),
                "status",      c.getStatus(),
                "createdAt",   c.getCreatedAt().toString()
            ))
            .toList();
        return ResponseEntity.ok(safe);
    }
}
