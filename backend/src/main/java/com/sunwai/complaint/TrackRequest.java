package com.sunwai.complaint;

import jakarta.validation.constraints.NotBlank;

public record TrackRequest(@NotBlank String referenceNo, @NotBlank String statusCode) {}
