package com.moroccohospitality.booking.application;

import com.moroccohospitality.booking.domain.ReservationStatus;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationEntity;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationRepository;
import com.moroccohospitality.booking.presentation.dto.CreateReservationRequest;
import com.moroccohospitality.guest.api.GuestFacade;
import com.moroccohospitality.property.api.PropertyFacade;
import com.moroccohospitality.property.api.dto.RoomDetailsDto;
import com.moroccohospitality.shared.error.BusinessException;
import com.moroccohospitality.shared.error.DoubleBookingException;
import com.moroccohospitality.shared.error.ResourceNotFoundException;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final ReservationRepository reservationRepository;
    private final PropertyFacade propertyFacade;
    private final GuestFacade guestFacade;

    public BookingService(
            ReservationRepository reservationRepository,
            PropertyFacade propertyFacade,
            GuestFacade guestFacade
    ) {
        this.reservationRepository = reservationRepository;
        this.propertyFacade = propertyFacade;
        this.guestFacade = guestFacade;
    }

    @Transactional
    public ReservationEntity createReservation(CreateReservationRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();

        if (!request.checkIn().isBefore(request.checkOut())) {
            throw new BusinessException("La date d'arrivée doit être antérieure à la date de départ");
        }

        if (!propertyFacade.propertyExists(request.propertyId(), tenantId)) {
            throw new ResourceNotFoundException("Établissement introuvable");
        }

        if (!guestFacade.guestExists(request.guestId(), tenantId)) {
            throw new ResourceNotFoundException("Client introuvable");
        }

        RoomDetailsDto room = propertyFacade.getRoomDetails(request.roomId(), tenantId);

        // 1. Contrôle applicatif
        long overlaps = reservationRepository.countOverlappingReservations(room.roomId(), request.checkIn(), request.checkOut());
        if (overlaps > 0) {
            throw new DoubleBookingException("La chambre " + room.roomNumber() + " est déjà réservée sur cette période");
        }

        // Calcul du séjour
        long nights = ChronoUnit.DAYS.between(request.checkIn(), request.checkOut());
        BigDecimal totalAmount = room.basePrice().multiply(BigDecimal.valueOf(nights));

        String reference = "MSH-" + System.currentTimeMillis() % 1000000;

        ReservationEntity reservation = new ReservationEntity(
                tenantId,
                request.propertyId(),
                request.guestId(),
                reference,
                request.checkIn(),
                request.checkOut(),
                totalAmount,
                request.notes()
        );
        reservation = reservationRepository.save(reservation);

        // 2. Insertion dans reservation_items (Contrainte PostgreSQL btree_gist)
        reservationRepository.insertReservationItem(
                UUID.randomUUID(),
                tenantId,
                reservation.getId(),
                room.roomId(),
                request.checkIn(),
                request.checkOut(),
                totalAmount,
                ReservationStatus.CONFIRMED.name()
        );

        return reservation;
    }

    @Transactional(readOnly = true)
    public List<ReservationEntity> getReservations(UUID propertyId) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return reservationRepository.findByTenantIdAndPropertyId(tenantId, propertyId);
    }

    @Transactional(readOnly = true)
    public ReservationEntity getReservation(UUID id) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return reservationRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable: " + id));
    }

    @Transactional
    public ReservationEntity cancelReservation(UUID id) {
        ReservationEntity reservation = getReservation(id);
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Cette réservation est déjà annulée");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }
}
