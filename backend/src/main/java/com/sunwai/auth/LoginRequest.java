package com.sunwai.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank String loginId,
    @NotBlank String password,
    @NotBlank String roleCard
) {}
