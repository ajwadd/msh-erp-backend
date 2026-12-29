package com.moroccohospitality.property.application;

import com.moroccohospitality.property.api.PropertyFacade;
import com.moroccohospitality.property.api.dto.RoomDetailsDto;
import com.moroccohospitality.property.infrastructure.persistence.PropertyRepository;
import com.moroccohospitality.property.infrastructure.persistence.RoomEntity;
import com.moroccohospitality.property.infrastructure.persistence.RoomRepository;
import com.moroccohospitality.shared.error.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PropertyFacadeImpl implements PropertyFacade {

    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;

    public PropertyFacadeImpl(PropertyRepository propertyRepository, RoomRepository roomRepository) {
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean propertyExists(UUID propertyId, UUID tenantId) {
        return propertyRepository.findByIdAndTenantId(propertyId, tenantId).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDetailsDto getRoomDetails(UUID roomId, UUID tenantId) {
        RoomEntity room = roomRepository.findByIdAndTenantId(roomId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Chambre introuvable: " + roomId));

        return new RoomDetailsDto(
                room.getId(),
                room.getPropertyId(),
                room.getRoomNumber(),
                room.getRoomType().getName(),
                room.getRoomType().getBasePrice()
        );
    }
}
