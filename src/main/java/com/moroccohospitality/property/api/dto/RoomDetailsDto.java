package com.moroccohospitality.property.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RoomDetailsDto(
        UUID roomId,
        UUID propertyId,
        String roomNumber,
        String roomTypeName,
        BigDecimal basePrice
) {}
