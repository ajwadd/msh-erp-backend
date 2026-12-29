package com.moroccohospitality.property.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateRoomRequest(
        @NotNull(message = "L'identifiant du type de chambre est requis")
        UUID roomTypeId,

        @NotBlank(message = "Le numéro de chambre est requis")
        String roomNumber,

        Integer floor
) {}
