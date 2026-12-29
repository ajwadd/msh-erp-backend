package com.moroccohospitality.property.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomTypeRepository extends JpaRepository<RoomTypeEntity, UUID> {
    List<RoomTypeEntity> findByPropertyIdAndTenantId(UUID propertyId, UUID tenantId);
    Optional<RoomTypeEntity> findByIdAndTenantId(UUID id, UUID tenantId);
}
