package com.moroccohospitality.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<MembershipEntity, UUID> {
    List<MembershipEntity> findByUserId(UUID userId);

    @Query("SELECT m FROM MembershipEntity m JOIN FETCH m.tenant WHERE m.user.id = :userId")
    List<MembershipEntity> findByUserIdWithTenant(@Param("userId") UUID userId);

    Optional<MembershipEntity> findByTenantIdAndUserId(UUID tenantId, UUID userId);
}
