package com.sunwai.complaint;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitComplaintRequest(
    String kind,
    @NotBlank String category,
    @NotBlank String location,
    String incidentAt,
    @NotBlank @Size(min = 50, message = "Please describe the incident in at least 50 characters")
    String description,
    String accused,
    String victim,
    String scholarId,
    String chamberPin,
    boolean hodVisible,
    @AssertTrue(message = "Consent is required to submit a complaint")
    boolean consentGiven
) {}
