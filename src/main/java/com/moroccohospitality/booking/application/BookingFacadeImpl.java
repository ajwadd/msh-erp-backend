package com.moroccohospitality.booking.application;

import com.moroccohospitality.booking.api.BookingFacade;
import com.moroccohospitality.booking.api.dto.BookingDetailsDto;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationEntity;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationRepository;
import com.moroccohospitality.shared.error.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BookingFacadeImpl implements BookingFacade {

    private final ReservationRepository reservationRepository;

    public BookingFacadeImpl(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDetailsDto getBookingDetails(UUID reservationId, UUID tenantId) {
        ReservationEntity res = reservationRepository.findByIdAndTenantId(reservationId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable: " + reservationId));

        return new BookingDetailsDto(
                res.getId(),
                res.getPropertyId(),
                res.getGuestId(),
                res.getReferenceNumber(),
                res.getCheckIn(),
                res.getCheckOut(),
                res.getTotalAmount(),
                res.getStatus().name()
        );
    }
}
