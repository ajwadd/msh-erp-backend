package com.moroccohospitality.guest.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateGuestRequest(
        @NotBlank(message = "Le prénom est requis")
        String firstName,

        @NotBlank(message = "Le nom est requis")
        String lastName,

        String email,
        String phone,
        String nationality,
        String passportOrCin,
        String preferences,
        Boolean marketingConsent,
        Boolean dataProcessingConsent
) {}
