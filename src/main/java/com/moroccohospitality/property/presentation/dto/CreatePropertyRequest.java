package com.moroccohospitality.property.presentation.dto;

import com.moroccohospitality.property.domain.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePropertyRequest(
        @NotBlank(message = "Le nom de l'établissement est requis")
        String name,

        @NotNull(message = "Le type d'établissement est requis")
        PropertyType propertyType,

        @NotBlank(message = "L'adresse est requise")
        String address,

        @NotBlank(message = "La ville est requise")
        String city,

        String email,
        String phone
) {}
