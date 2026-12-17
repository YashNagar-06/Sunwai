package com.sunwai.chamber;

import com.sunwai.auth.SunwaiUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Reporter Chamber — confidential messaging between a reporter and the Committee.
 *
 * Access model:
 *  - Reporter paths (/enter, /messages): require a valid chamberComplaintId in
 *    the session (set after entering with correct credentials).  Any authenticated
 *    staff user is explicitly DENIED — the session cannot have both a staff
 *    Authentication AND reporter chamber access simultaneously.
 *
 *  - Committee paths (/committee/**): COMMITTEE authority required (enforced both
 *    here with @PreAuthorize and in SecurityConfig for defence-in-depth).
 *
 *  - ADMIN is never permitted — ADMIN must NOT read complaint contents or Chamber
 *    messages.  The denyAdmin() check on reporter endpoints blocks an ADMIN who
 *    somehow has a chamberComplaintId in their session.
 */
@RestController
@RequestMapping("/api/chamber")
public class ChamberController {

    private final ChamberService chamberService;

    public ChamberController(ChamberService chamberService) {
        this.chamberService = chamberService;
    }

    // ── Reporter endpoints ───────────────────────────────────────────────────

    /**
     * Enter the Chamber with complaint credentials.
     * Sets chamberComplaintId in the session on success.
     * Staff members who are logged in with Spring Security must NOT be allowed —
     * they must use the committee path instead.
     */
    @PostMapping("/enter")
    public ResponseEntity<?> enter(@RequestBody Map<String, String> body,
                                   HttpSession session,
                                   Authentication authentication) {
        // Logged-in staff must not enter via the reporter door
        if (isStaff(authentication)) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Staff must use committee endpoints"));
        }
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

    /** Reporter: list messages for their complaint. */
    @GetMapping("/messages")
    public ResponseEntity<?> getMessages(HttpSession session,
                                         Authentication authentication) {
        if (isStaff(authentication)) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Staff must use committee endpoints"));
        }
        Long complaintId = (Long) session.getAttribute("chamberComplaintId");
        if (complaintId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(chamberService.getMessages(complaintId));
    }

    /** Reporter: send a message. */
    @PostMapping("/messages")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, String> body,
                                         HttpSession session,
                                         Authentication authentication) {
        if (isStaff(authentication)) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Staff must use committee endpoints"));
        }
        Long complaintId = (Long) session.getAttribute("chamberComplaintId");
        if (complaintId == null) return ResponseEntity.status(401).build();
        String text = body.get("body");
        if (text == null || text.isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        return ResponseEntity.ok(
                chamberService.sendMessage(complaintId, text, "REPORTER", null));
    }

    // ── Committee endpoints ──────────────────────────────────────────────────

    /** Committee: read all messages for a specific case. COMMITTEE only. */
    @GetMapping("/committee/{complaintId}/messages")
    @PreAuthorize("hasAuthority('COMMITTEE')")
    public ResponseEntity<List<ChamberMessageResponse>> committeeRead(
            @PathVariable Long complaintId) {
        return ResponseEntity.ok(chamberService.getMessages(complaintId));
    }

    /** Committee: send a message in a specific case. COMMITTEE only. */
    @PostMapping("/committee/{complaintId}/messages")
    @PreAuthorize("hasAuthority('COMMITTEE')")
    public ResponseEntity<?> committeeReply(@PathVariable Long complaintId,
                                             @RequestBody Map<String, String> body,
                                             Authentication authentication) {
        SunwaiUserDetails ud = (SunwaiUserDetails) authentication.getPrincipal();
        String text = body.get("body");
        if (text == null || text.isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        return ResponseEntity.ok(
                chamberService.sendMessage(complaintId, text, "STAFF", ud.getUserId()));
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    /**
     * Returns true if the request carries an active Spring Security
     * Authentication (i.e. the caller is a logged-in staff member, not an
     * anonymous reporter).
     */
    private boolean isStaff(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof SunwaiUserDetails;
    }
}
