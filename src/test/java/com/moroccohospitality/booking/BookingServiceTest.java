package com.moroccohospitality.booking;

import com.moroccohospitality.booking.application.BookingService;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationRepository;
import com.moroccohospitality.booking.presentation.dto.CreateReservationRequest;
import com.moroccohospitality.guest.api.GuestFacade;
import com.moroccohospitality.property.api.PropertyFacade;
import com.moroccohospitality.shared.error.BusinessException;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private PropertyFacade propertyFacade;

    @Mock
    private GuestFacade guestFacade;

    @InjectMocks
    private BookingService bookingService;

    private UUID tenantId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        TenantContext.setTenantId(tenantId);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("Devrait lever une exception si la date d'arrivée est postérieure ou égale au départ")
    void shouldRejectInvalidDateRange() {
        LocalDate checkIn = LocalDate.of(2026, 11, 10);
        LocalDate checkOut = LocalDate.of(2026, 11, 5); // Invalide : avant l'arrivée

        CreateReservationRequest request = new CreateReservationRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                checkIn,
                checkOut,
                "Test invalid dates"
        );

        assertThrows(BusinessException.class, () -> bookingService.createReservation(request));
    }
}
