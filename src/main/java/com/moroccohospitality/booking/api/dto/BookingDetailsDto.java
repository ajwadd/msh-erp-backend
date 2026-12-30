package com.moroccohospitality.booking.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record BookingDetailsDto(
        UUID reservationId,
        UUID propertyId,
        UUID guestId,
        String referenceNumber,
        LocalDate checkIn,
        LocalDate checkOut,
        BigDecimal totalAmount,
        String status
) {}
