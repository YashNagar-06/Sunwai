package com.sunwai.complaint;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintRepository complaintRepository;

    public ComplaintController(ComplaintService complaintService,
                               ComplaintRepository complaintRepository) {
        this.complaintService    = complaintService;
        this.complaintRepository = complaintRepository;
    }

    /** Submit complaint — public endpoint, no session required. */
    @PostMapping("/api/complaints")
    public ResponseEntity<?> submit(@Valid @RequestBody SubmitComplaintRequest req) {
        Long institutionId = 1L; // AITR default
        try {
            ComplaintReceiptResponse receipt = complaintService.submit(req, institutionId);
            return ResponseEntity.status(201).body(receipt);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Track a complaint — returns status and timestamp ONLY. Public endpoint. */
    @PostMapping("/api/track")
    public ResponseEntity<?> track(@Valid @RequestBody TrackRequest req) {
        try {
            TrackResponse response = complaintService.track(req.referenceNo(), req.statusCode());
            return ResponseEntity.ok(response);
        } catch (TrackException e) {
            return ResponseEntity.status(404).body(Map.of("error", "No case found"));
        }
    }

    /**
     * Committee complaint list — reference, category, status, date ONLY.
     * No encrypted content is ever returned here.
     * Enforced at two layers: SecurityConfig + @PreAuthorize.
     */
    @GetMapping("/api/committee/complaints")
    @PreAuthorize("hasAuthority('COMMITTEE')")
    public ResponseEntity<?> listComplaints() {
        List<Map<String, Object>> safe = complaintRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(c -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("id",         c.getId());
                    m.put("referenceNo",c.getReferenceNo());
                    m.put("kind",       c.getKind());
                    m.put("category",   c.getCategory());
                    m.put("status",     c.getStatus());
                    m.put("createdAt",  c.getCreatedAt().toString());
                    m.put("hodVisible", c.isHodVisible());
                    return m;
                })
                .toList();
        return ResponseEntity.ok(safe);
    }

    /**
     * HOD complaint list — escalated or hod_visible cases ONLY.
     * No encrypted content is ever returned here.
     * Enforced at two layers: SecurityConfig + @PreAuthorize.
     */
    @GetMapping("/api/hod/complaints")
    @PreAuthorize("hasAuthority('HOD')")
    public ResponseEntity<?> listHodComplaints() {
        List<Map<String, Object>> safe = complaintRepository
                .findEscalatedOrHodVisible()
                .stream()
                .map(c -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("id",        c.getId());
                    m.put("referenceNo",c.getReferenceNo());
                    m.put("category",  c.getCategory());
                    m.put("status",    c.getStatus());
                    m.put("createdAt", c.getCreatedAt().toString());
                    return m;
                })
                .toList();
        return ResponseEntity.ok(safe);
    }
}
