package com.moroccohospitality.workforce.infrastructure.persistence;

import com.moroccohospitality.workforce.domain.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<TaskEntity, UUID> {
    List<TaskEntity> findByTenantIdAndPropertyId(UUID tenantId, UUID propertyId);
    List<TaskEntity> findByTenantIdAndAssignedTo(UUID tenantId, UUID assignedTo);
    List<TaskEntity> findByTenantIdAndPropertyIdAndStatus(UUID tenantId, UUID propertyId, TaskStatus status);
    Optional<TaskEntity> findByIdAndTenantId(UUID id, UUID tenantId);
}
