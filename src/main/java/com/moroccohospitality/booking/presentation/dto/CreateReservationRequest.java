package com.moroccohospitality.booking.presentation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateReservationRequest(
        @NotNull(message = "L'établissement est requis")
        UUID propertyId,

        @NotNull(message = "Le client est requis")
        UUID guestId,

        @NotNull(message = "La chambre est requise")
        UUID roomId,

        @NotNull(message = "La date d'arrivée est requise")
        LocalDate checkIn,

        @NotNull(message = "La date de départ est requise")
        LocalDate checkOut,

        String notes
) {}
