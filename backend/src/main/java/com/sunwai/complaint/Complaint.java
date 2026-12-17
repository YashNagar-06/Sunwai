package com.sunwai.complaint;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "complaints")
public class Complaint {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "institution_id")
    private Long institutionId;

    @Column(name = "reference_no", nullable = false, unique = true)
    private String referenceNo;

    @Column(nullable = false)
    private String kind;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String location;

    @Column(name = "incident_at")
    private Instant incidentAt;

    @Column(name = "severity_suggestion")
    private String severitySuggestion;

    @Column(name = "severity_reason")
    private String severityReason;

    @Column(nullable = false)
    private String status = "RECEIVED";

    @Column(name = "hod_visible", nullable = false)
    private boolean hodVisible = false;

    @Column(name = "consent_at")
    private Instant consentAt;

    @Column(name = "status_code_hash", nullable = false)
    private String statusCodeHash;

    @Column(name = "pin_hash", nullable = false)
    private String pinHash;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "backup_to")
    private Long backupTo;

    @Column(name = "enc_description")
    private String encDescription;

    @Column(name = "enc_accused")
    private String encAccused;

    @Column(name = "enc_victim")
    private String encVictim;

    @Column(name = "enc_scholar_id")
    private String encScholarId;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() { this.updatedAt = Instant.now(); }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getInstitutionId() { return institutionId; }
    public void setInstitutionId(Long institutionId) { this.institutionId = institutionId; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Instant getIncidentAt() { return incidentAt; }
    public void setIncidentAt(Instant incidentAt) { this.incidentAt = incidentAt; }
    public String getSeveritySuggestion() { return severitySuggestion; }
    public void setSeveritySuggestion(String s) { this.severitySuggestion = s; }
    public String getSeverityReason() { return severityReason; }
    public void setSeverityReason(String s) { this.severityReason = s; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isHodVisible() { return hodVisible; }
    public void setHodVisible(boolean hodVisible) { this.hodVisible = hodVisible; }
    public Instant getConsentAt() { return consentAt; }
    public void setConsentAt(Instant consentAt) { this.consentAt = consentAt; }
    public String getStatusCodeHash() { return statusCodeHash; }
    public void setStatusCodeHash(String h) { this.statusCodeHash = h; }
    public String getPinHash() { return pinHash; }
    public void setPinHash(String h) { this.pinHash = h; }
    public Long getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Long assignedTo) { this.assignedTo = assignedTo; }
    public Long getBackupTo() { return backupTo; }
    public void setBackupTo(Long backupTo) { this.backupTo = backupTo; }
    public String getEncDescription() { return encDescription; }
    public void setEncDescription(String e) { this.encDescription = e; }
    public String getEncAccused() { return encAccused; }
    public void setEncAccused(String e) { this.encAccused = e; }
    public String getEncVictim() { return encVictim; }
    public void setEncVictim(String e) { this.encVictim = e; }
    public String getEncScholarId() { return encScholarId; }
    public void setEncScholarId(String e) { this.encScholarId = e; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
