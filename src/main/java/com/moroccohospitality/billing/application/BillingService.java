package com.moroccohospitality.billing.application;

import com.moroccohospitality.billing.domain.InvoiceStatus;
import com.moroccohospitality.billing.infrastructure.persistence.InvoiceEntity;
import com.moroccohospitality.billing.infrastructure.persistence.InvoiceRepository;
import com.moroccohospitality.billing.infrastructure.persistence.PaymentEntity;
import com.moroccohospitality.billing.infrastructure.persistence.PaymentRepository;
import com.moroccohospitality.billing.presentation.dto.CreateInvoiceRequest;
import com.moroccohospitality.billing.presentation.dto.ProcessPaymentRequest;
import com.moroccohospitality.booking.api.BookingFacade;
import com.moroccohospitality.booking.api.dto.BookingDetailsDto;
import com.moroccohospitality.shared.error.BusinessException;
import com.moroccohospitality.shared.error.ResourceNotFoundException;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final BookingFacade bookingFacade;

    public BillingService(
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            BookingFacade bookingFacade
    ) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.bookingFacade = bookingFacade;
    }

    @Transactional
    public InvoiceEntity createInvoice(CreateInvoiceRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();

        // Vérifier si une facture existe déjà pour cette réservation
        Optional<InvoiceEntity> existing = invoiceRepository.findByReservationIdAndTenantId(request.reservationId(), tenantId);
        if (existing.isPresent()) {
            return existing.get();
        }

        BookingDetailsDto booking = bookingFacade.getBookingDetails(request.reservationId(), tenantId);

        // Calculs fiscaux hôtellerie marocaine :
        // TVA 10% sur l'hébergement
        // Taxe de Séjour / TPT forfaitaire (ex: 25 MAD par nuit)
        long nights = Math.max(1, ChronoUnit.DAYS.between(booking.checkIn(), booking.checkOut()));
        BigDecimal touristTax = BigDecimal.valueOf(25.00).multiply(BigDecimal.valueOf(nights));

        // Le montant réservation inclut la base
        BigDecimal totalTtc = booking.totalAmount().add(touristTax);
        // Base HT = Montant / 1.10
        BigDecimal subtotalHt = booking.totalAmount().divide(BigDecimal.valueOf(1.10), 2, RoundingMode.HALF_UP);
        BigDecimal vatAmount = booking.totalAmount().subtract(subtotalHt);

        String invoiceNumber = "FAC-" + System.currentTimeMillis() % 10000000;

        InvoiceEntity invoice = new InvoiceEntity(
                tenantId,
                request.propertyId(),
                request.reservationId(),
                invoiceNumber,
                subtotalHt,
                vatAmount,
                touristTax,
                totalTtc
        );

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public PaymentEntity processPayment(ProcessPaymentRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();

        // 1. Contrôle d'Idempotence stricte
        Optional<PaymentEntity> existingPayment = paymentRepository.findByIdempotencyKeyAndTenantId(
                request.idempotencyKey().trim(), tenantId);
        if (existingPayment.isPresent()) {
            return existingPayment.get(); // Retourne le paiement déjà capturé sans le refaire
        }

        InvoiceEntity invoice = invoiceRepository.findByIdAndTenantId(request.invoiceId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture introuvable: " + request.invoiceId()));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BusinessException("Cette facture est déjà intégralement réglée");
        }

        PaymentEntity payment = new PaymentEntity(
                tenantId,
                invoice.getId(),
                request.idempotencyKey().trim(),
                request.amount(),
                request.paymentMethod(),
                request.transactionReference() != null ? request.transactionReference() : "TXN-" + UUID.randomUUID().toString().substring(0, 8)
        );
        payment = paymentRepository.save(payment);

        // Mettre à jour la facture si le montant réglé couvre le total
        if (request.amount().compareTo(invoice.getTotalTtc()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
            invoiceRepository.save(invoice);
        }

        return payment;
    }

    @Transactional(readOnly = true)
    public List<InvoiceEntity> getInvoices(UUID propertyId) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return invoiceRepository.findByTenantIdAndPropertyId(tenantId, propertyId);
    }

    @Transactional(readOnly = true)
    public InvoiceEntity getInvoice(UUID id) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return invoiceRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture introuvable: " + id));
    }
}
