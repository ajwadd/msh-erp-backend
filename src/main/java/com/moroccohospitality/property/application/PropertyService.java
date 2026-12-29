package com.moroccohospitality.property.application;

import com.moroccohospitality.property.infrastructure.persistence.*;
import com.moroccohospitality.property.presentation.dto.CreatePropertyRequest;
import com.moroccohospitality.property.presentation.dto.CreateRoomRequest;
import com.moroccohospitality.property.presentation.dto.CreateRoomTypeRequest;
import com.moroccohospitality.shared.error.ResourceNotFoundException;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;

    public PropertyService(
            PropertyRepository propertyRepository,
            RoomTypeRepository roomTypeRepository,
            RoomRepository roomRepository
    ) {
        this.propertyRepository = propertyRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public PropertyEntity createProperty(CreatePropertyRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        PropertyEntity property = new PropertyEntity(
                tenantId,
                request.name(),
                request.propertyType(),
                request.address(),
                request.city(),
                request.email(),
                request.phone()
        );
        return propertyRepository.save(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyEntity> getProperties() {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return propertyRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public PropertyEntity getProperty(UUID id) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return propertyRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Établissement introuvable: " + id));
    }

    @Transactional
    public RoomTypeEntity createRoomType(UUID propertyId, CreateRoomTypeRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        // Vérifie l'accès à la propriété
        getProperty(propertyId);

        RoomTypeEntity roomType = new RoomTypeEntity(
                tenantId,
                propertyId,
                request.name(),
                request.description(),
                request.capacity(),
                request.basePrice()
        );
        return roomTypeRepository.save(roomType);
    }

    @Transactional(readOnly = true)
    public List<RoomTypeEntity> getRoomTypes(UUID propertyId) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return roomTypeRepository.findByPropertyIdAndTenantId(propertyId, tenantId);
    }

    @Transactional
    public RoomEntity createRoom(UUID propertyId, CreateRoomRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        getProperty(propertyId);

        RoomTypeEntity roomType = roomTypeRepository.findByIdAndTenantId(request.roomTypeId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Type de chambre introuvable: " + request.roomTypeId()));

        RoomEntity room = new RoomEntity(
                tenantId,
                propertyId,
                roomType,
                request.roomNumber(),
                request.floor() != null ? request.floor() : 1
        );
        return roomRepository.save(room);
    }

    @Transactional(readOnly = true)
    public List<RoomEntity> getRooms(UUID propertyId) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return roomRepository.findByPropertyIdAndTenantId(propertyId, tenantId);
    }

    @Transactional(readOnly = true)
    public List<RoomEntity> getAvailableRooms(UUID propertyId, LocalDate checkIn, LocalDate checkOut) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return roomRepository.findAvailableRooms(propertyId, tenantId, checkIn, checkOut);
    }
}
