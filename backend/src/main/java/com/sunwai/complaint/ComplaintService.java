package com.sunwai.complaint;

import com.sunwai.crypto.EncryptionService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;
import java.util.Random;
import java.util.UUID;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusHistoryRepository historyRepository;
    private final EncryptionService encryptionService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final Random random = new Random();

    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintStatusHistoryRepository historyRepository,
                            EncryptionService encryptionService,
                            BCryptPasswordEncoder passwordEncoder) {
        this.complaintRepository = complaintRepository;
        this.historyRepository = historyRepository;
        this.encryptionService = encryptionService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ComplaintReceiptResponse submit(SubmitComplaintRequest req, Long institutionId) {
        // Validate Scholar ID format
        if (req.scholarId() != null && !req.scholarId().isBlank()) {
            if (!req.scholarId().toUpperCase().startsWith("AITR")) {
                throw new IllegalArgumentException("Scholar ID must start with AITR");
            }
        }

        // Generate reference number: SUN-YYYY-NNNN-XXX
        String year = String.valueOf(Year.now().getValue());
        long count = complaintRepository.count() + 1;
        String seq = String.format("%04d", count);
        String suffix = randomUppercase(3);
        String referenceNo = "SUN-" + year + "-" + seq + "-" + suffix;

        // Generate Status Code (long random, stored hashed, shown ONCE)
        String statusCode = UUID.randomUUID().toString().replace("-", "") + randomUppercase(8);

        // PIN from request (6+ digits) or generated
        String pin = (req.chamberPin() != null && req.chamberPin().length() >= 6)
                ? req.chamberPin()
                : String.format("%06d", random.nextInt(999999));

        // Build complaint — encrypt all sensitive fields
        Complaint complaint = new Complaint();
        complaint.setInstitutionId(institutionId);
        complaint.setReferenceNo(referenceNo);
        complaint.setKind(req.kind() != null ? req.kind() : "COMPLAINT");
        complaint.setCategory(req.category());
        complaint.setLocation(req.location());
        complaint.setStatus("RECEIVED");
        complaint.setHodVisible(req.hodVisible());
        complaint.setConsentAt(Instant.now());
        complaint.setStatusCodeHash(passwordEncoder.encode(statusCode));
        complaint.setPinHash(passwordEncoder.encode(pin));
        complaint.setEncDescription(encryptionService.encryptOrNull(req.description()));
        complaint.setEncAccused(encryptionService.encryptOrNull(req.accused()));
        complaint.setEncVictim(encryptionService.encryptOrNull(req.victim()));
        complaint.setEncScholarId(encryptionService.encryptOrNull(req.scholarId()));

        complaintRepository.save(complaint);

        // Write initial status history
        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaintId(complaint.getId());
        history.setFromStatus(null);
        history.setToStatus("RECEIVED");
        history.setActor("SYSTEM");
        history.setNote("Complaint submitted");
        historyRepository.save(history);

        // Return receipt — statusCode and pin shown ONCE, never stored in plaintext
        return new ComplaintReceiptResponse(referenceNo, statusCode, pin, "RECEIVED");
    }

    public TrackResponse track(String referenceNo, String statusCode) {
        Complaint complaint = complaintRepository.findByReferenceNo(referenceNo)
                .orElseThrow(() -> new TrackException("No case found"));

        if (!passwordEncoder.matches(statusCode, complaint.getStatusCodeHash())) {
            throw new TrackException("No case found");
        }

        // Return ONLY status and timestamp — never content, never identity
        return new TrackResponse(complaint.getStatus(), complaint.getUpdatedAt());
    }

    private String randomUppercase(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }
}
