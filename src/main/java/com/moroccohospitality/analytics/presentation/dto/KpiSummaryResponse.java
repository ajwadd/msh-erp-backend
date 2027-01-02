package com.moroccohospitality.analytics.presentation.dto;

import java.math.BigDecimal;

public record KpiSummaryResponse(
        long totalProperties,
        long totalRooms,
        long totalReservations,
        long totalGuests,
        BigDecimal totalRevenue,
        double occupancyRatePercentage,
        double averageLengthOfStayDays
) {}
