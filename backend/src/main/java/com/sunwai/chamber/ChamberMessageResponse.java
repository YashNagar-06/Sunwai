package com.sunwai.chamber;

import java.time.Instant;

public record ChamberMessageResponse(Long id, String sender, String body, Instant createdAt) {}
