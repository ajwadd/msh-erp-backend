package com.moroccohospitality.booking.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {

    List<ReservationEntity> findByTenantIdAndPropertyId(UUID tenantId, UUID propertyId);

    Optional<ReservationEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<ReservationEntity> findByReferenceNumberAndTenantId(String referenceNumber, UUID tenantId);

    @Modifying
    @Query(value = """
        INSERT INTO reservation_items (id, tenant_id, reservation_id, room_id, stay, price, status, created_at)
        VALUES (:id, :tenantId, :reservationId, :roomId, daterange(:checkIn, :checkOut, '[)'), :price, :status, CURRENT_TIMESTAMP)
    """, nativeQuery = true)
    void insertReservationItem(
            @Param("id") UUID id,
            @Param("tenantId") UUID tenantId,
            @Param("reservationId") UUID reservationId,
            @Param("roomId") UUID roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("price") BigDecimal price,
            @Param("status") String status
    );

    @Query(value = """
        SELECT COUNT(*) FROM reservation_items
        WHERE room_id = :roomId
          AND status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN')
          AND stay && daterange(:checkIn, :checkOut, '[)')
    """, nativeQuery = true)
    long countOverlappingReservations(
            @Param("roomId") UUID roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut
    );
}
