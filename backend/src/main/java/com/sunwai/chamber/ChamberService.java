package com.sunwai.chamber;

import com.sunwai.complaint.ComplaintRepository;
import com.sunwai.crypto.EncryptionService;
import com.sunwai.notification.NotificationService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ChamberService {

    private final ComplaintRepository complaintRepository;
    private final ChamberMessageRepository messageRepository;
    private final EncryptionService encryptionService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public ChamberService(ComplaintRepository complaintRepository,
                          ChamberMessageRepository messageRepository,
                          EncryptionService encryptionService,
                          BCryptPasswordEncoder passwordEncoder,
                          NotificationService notificationService) {
        this.complaintRepository = complaintRepository;
        this.messageRepository = messageRepository;
        this.encryptionService = encryptionService;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    /** Verify codes and return complaintId. Never reveals which code was wrong. */
    public Long enterChamber(String referenceNo, String statusCode, String pin) {
        var complaint = complaintRepository.findByReferenceNo(referenceNo)
                .orElseThrow(() -> new ChamberException("Invalid codes"));

        // Reject closed/resolved cases — reporter cannot re-enter after closure
        String status = complaint.getStatus();
        if ("CLOSED".equals(status) || "RESOLVED".equals(status)) {
            throw new ChamberException("Invalid codes");
        }

        if (!passwordEncoder.matches(statusCode, complaint.getStatusCodeHash())) {
            throw new ChamberException("Invalid codes");
        }
        if (!passwordEncoder.matches(pin, complaint.getPinHash())) {
            throw new ChamberException("Invalid codes");
        }

        // Notify Committee — reference only, no identity or content
        notificationService.notifyCommittee(referenceNo, "REPORTER_WAITING");

        return complaint.getId();
    }

    public List<ChamberMessageResponse> getMessages(Long complaintId) {
        return messageRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId)
                .stream()
                .map(m -> new ChamberMessageResponse(
                        m.getId(),
                        m.getSender(),
                        encryptionService.decrypt(m.getEncBody()),
                        m.getCreatedAt()))
                .toList();
    }

    public ChamberMessageResponse sendMessage(Long complaintId, String body,
                                               String sender, Long staffUserId) {
        ChamberMessage msg = new ChamberMessage();
        msg.setComplaintId(complaintId);
        msg.setSender(sender);
        msg.setStaffUserId(staffUserId);
        msg.setEncBody(encryptionService.encrypt(body));
        msg.setCreatedAt(Instant.now());
        messageRepository.save(msg);
        return new ChamberMessageResponse(msg.getId(), sender, body, msg.getCreatedAt());
    }
}
