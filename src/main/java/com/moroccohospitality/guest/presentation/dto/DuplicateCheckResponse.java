package com.moroccohospitality.guest.presentation.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record DuplicateCheckResponse(
        boolean hasDuplicate,
        UUID existingGuestId,
        String matchedBy,
        String guestFullName
) {}
