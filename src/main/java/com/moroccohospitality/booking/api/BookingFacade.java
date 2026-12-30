package com.moroccohospitality.booking.api;

import com.moroccohospitality.booking.api.dto.BookingDetailsDto;

import java.util.UUID;

public interface BookingFacade {
    BookingDetailsDto getBookingDetails(UUID reservationId, UUID tenantId);
}
