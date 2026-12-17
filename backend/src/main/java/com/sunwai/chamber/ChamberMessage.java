package com.sunwai.chamber;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chamber_messages")
public class ChamberMessage {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "complaint_id", nullable = false)
    private Long complaintId;

    @Column(nullable = false)
    private String sender; // REPORTER or STAFF

    @Column(name = "staff_user_id")
    private Long staffUserId;

    @Column(name = "enc_body", nullable = false, columnDefinition = "TEXT")
    private String encBody;

    @Column(name = "attachment_evidence_id")
    private Long attachmentEvidenceId;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getComplaintId() { return complaintId; }
    public void setComplaintId(Long complaintId) { this.complaintId = complaintId; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public Long getStaffUserId() { return staffUserId; }
    public void setStaffUserId(Long staffUserId) { this.staffUserId = staffUserId; }
    public String getEncBody() { return encBody; }
    public void setEncBody(String encBody) { this.encBody = encBody; }
    public Long getAttachmentEvidenceId() { return attachmentEvidenceId; }
    public void setAttachmentEvidenceId(Long id) { this.attachmentEvidenceId = id; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
