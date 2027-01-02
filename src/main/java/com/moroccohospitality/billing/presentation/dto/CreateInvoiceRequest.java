package com.moroccohospitality.billing.presentation.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateInvoiceRequest(
        @NotNull(message = "L'établissement est requis")
        UUID propertyId,

        @NotNull(message = "La réservation est requise")
        UUID reservationId
) {}
