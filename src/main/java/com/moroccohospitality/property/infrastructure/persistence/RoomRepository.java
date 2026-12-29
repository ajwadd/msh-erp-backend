package com.moroccohospitality.property.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<RoomEntity, UUID> {
    List<RoomEntity> findByPropertyIdAndTenantId(UUID propertyId, UUID tenantId);
    Optional<RoomEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    // Recherche de chambres disponibles pour un intervalle de dates
    @Query(value = """
        SELECT r.* FROM rooms r
        WHERE r.property_id = :propertyId
          AND r.tenant_id = :tenantId
          AND r.id NOT IN (
              SELECT ri.room_id FROM reservation_items ri
              WHERE ri.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN')
                AND ri.stay && daterange(:checkIn, :checkOut, '[)')
          )
    """, nativeQuery = true)
    List<RoomEntity> findAvailableRooms(
            @Param("propertyId") UUID propertyId,
            @Param("tenantId") UUID tenantId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut
    );
}
