package com.moroccohospitality.guest.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GuestRepository extends JpaRepository<GuestEntity, UUID> {

    List<GuestEntity> findByTenantId(UUID tenantId);

    Optional<GuestEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<GuestEntity> findByEmailAndTenantId(String email, UUID tenantId);

    Optional<GuestEntity> findByPhoneAndTenantId(String phone, UUID tenantId);

    Optional<GuestEntity> findByPassportOrCinAndTenantId(String passportOrCin, UUID tenantId);

    @Query("""
        SELECT g FROM GuestEntity g
        WHERE g.tenantId = :tenantId
          AND (
            LOWER(g.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR
            LOWER(g.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR
            LOWER(g.email) LIKE LOWER(CONCAT('%', :query, '%')) OR
            g.phone LIKE CONCAT('%', :query, '%') OR
            LOWER(g.passportOrCin) LIKE LOWER(CONCAT('%', :query, '%'))
          )
    """)
    List<GuestEntity> searchGuests(@Param("tenantId") UUID tenantId, @Param("query") String query);
}
