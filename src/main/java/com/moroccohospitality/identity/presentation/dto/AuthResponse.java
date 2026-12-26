package com.moroccohospitality.identity.presentation.dto;

import java.util.UUID;

public record AuthResponse(
        String token,
        UUID userId,
        String email,
        String fullName,
        UUID tenantId,
        String tenantName,
        String role
) {}
