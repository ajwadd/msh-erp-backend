package com.moroccohospitality.property.api;

import com.moroccohospitality.property.api.dto.RoomDetailsDto;

import java.util.UUID;

public interface PropertyFacade {
    boolean propertyExists(UUID propertyId, UUID tenantId);
    RoomDetailsDto getRoomDetails(UUID roomId, UUID tenantId);
}
