package com.moroccohospitality.property.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateRoomTypeRequest(
        @NotBlank(message = "Le nom du type de chambre est requis")
        String name,

        String description,

        @Min(value = 1, message = "La capacité minimale est 1")
        int capacity,

        @NotNull(message = "Le tarif de base est requis")
        @DecimalMin(value = "0.0", inclusive = false, message = "Le tarif doit être supérieur à zéro")
        BigDecimal basePrice
) {}
