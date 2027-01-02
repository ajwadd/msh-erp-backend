package com.moroccohospitality.analytics.application;

import com.moroccohospitality.analytics.presentation.dto.KpiSummaryResponse;
import com.moroccohospitality.booking.domain.ReservationStatus;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationEntity;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationRepository;
import com.moroccohospitality.guest.infrastructure.persistence.GuestRepository;
import com.moroccohospitality.property.infrastructure.persistence.PropertyRepository;
import com.moroccohospitality.property.infrastructure.persistence.RoomRepository;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class AnalyticsService {

    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;

    public AnalyticsService(
            PropertyRepository propertyRepository,
            RoomRepository roomRepository,
            ReservationRepository reservationRepository,
            GuestRepository guestRepository
    ) {
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
    }

    @Transactional(readOnly = true)
    public KpiSummaryResponse getKpiSummary(UUID propertyId) {
        UUID tenantId = TenantContext.getRequiredTenantId();

        long totalProperties = propertyRepository.findByTenantId(tenantId).size();
        long totalRooms = propertyId != null ? roomRepository.findByPropertyIdAndTenantId(propertyId, tenantId).size() : 0;
        long totalGuests = guestRepository.findByTenantId(tenantId).size();

        List<ReservationEntity> reservations = propertyId != null
                ? reservationRepository.findByTenantIdAndPropertyId(tenantId, propertyId)
                : List.of();

        BigDecimal revenue = BigDecimal.ZERO;
        long totalNights = 0;
        long validReservationsCount = 0;

        for (ReservationEntity res : reservations) {
            if (res.getStatus() != ReservationStatus.CANCELLED) {
                revenue = revenue.add(res.getTotalAmount());
                long nights = ChronoUnit.DAYS.between(res.getCheckIn(), res.getCheckOut());
                totalNights += Math.max(nights, 1);
                validReservationsCount++;
            }
        }

        double avgStay = validReservationsCount > 0 ? (double) totalNights / validReservationsCount : 0.0;
        double occupancyRate = totalRooms > 0 && validReservationsCount > 0
                ? Math.min(100.0, ((double) totalNights / (totalRooms * 30.0)) * 100.0)
                : 0.0;

        return new KpiSummaryResponse(
                totalProperties,
                totalRooms,
                reservations.size(),
                totalGuests,
                revenue,
                Math.round(occupancyRate * 10.0) / 10.0,
                Math.round(avgStay * 10.0) / 10.0
        );
    }
}
