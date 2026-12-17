package com.sunwai.complaint;

import java.time.Instant;

public record TrackResponse(String status, Instant updatedAt) {}
