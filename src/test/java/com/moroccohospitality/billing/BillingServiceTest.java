package com.moroccohospitality.billing;

import com.moroccohospitality.billing.application.BillingService;
import com.moroccohospitality.billing.domain.PaymentMethod;
import com.moroccohospitality.billing.infrastructure.persistence.InvoiceRepository;
import com.moroccohospitality.billing.infrastructure.persistence.PaymentEntity;
import com.moroccohospitality.billing.infrastructure.persistence.PaymentRepository;
import com.moroccohospitality.billing.presentation.dto.ProcessPaymentRequest;
import com.moroccohospitality.booking.api.BookingFacade;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BookingFacade bookingFacade;

    @InjectMocks
    private BillingService billingService;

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
    @DisplayName("Devrait retourner le paiement existant sans réinsérer si la clé d'idempotence a déjà été traitée")
    void shouldReturnExistingPaymentWhenIdempotencyKeyMatches() {
        String idempotencyKey = "PAY-KEY-12345";
        UUID invoiceId = UUID.randomUUID();

        PaymentEntity existingPayment = new PaymentEntity(
                tenantId,
                invoiceId,
                idempotencyKey,
                BigDecimal.valueOf(1500.00),
                PaymentMethod.CREDIT_CARD,
                "TXN-EXISTING"
        );

        when(paymentRepository.findByIdempotencyKeyAndTenantId(eq(idempotencyKey), eq(tenantId)))
                .thenReturn(Optional.of(existingPayment));

        ProcessPaymentRequest request = new ProcessPaymentRequest(
                invoiceId,
                idempotencyKey,
                BigDecimal.valueOf(1500.00),
                PaymentMethod.CREDIT_CARD,
                "TXN-NEW"
        );

        PaymentEntity result = billingService.processPayment(request);

        assertNotNull(result);
        assertEquals(idempotencyKey, result.getIdempotencyKey());
        assertEquals("TXN-EXISTING", result.getTransactionReference());

        // Vérifie qu'aucun nouvel enregistrement n'a été inséré (anti-double débit)
        verify(paymentRepository, never()).save(any());
    }
}
