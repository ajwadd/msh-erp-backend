package com.moroccohospitality.property.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository extends JpaRepository<PropertyEntity, UUID> {
    List<PropertyEntity> findByTenantId(UUID tenantId);
    Optional<PropertyEntity> findByIdAndTenantId(UUID id, UUID tenantId);
}
