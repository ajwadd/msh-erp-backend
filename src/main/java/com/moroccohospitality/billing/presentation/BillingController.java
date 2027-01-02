package com.moroccohospitality.billing.presentation;

import com.moroccohospitality.billing.application.BillingService;
import com.moroccohospitality.billing.infrastructure.persistence.InvoiceEntity;
import com.moroccohospitality.billing.infrastructure.persistence.PaymentEntity;
import com.moroccohospitality.billing.presentation.dto.CreateInvoiceRequest;
import com.moroccohospitality.billing.presentation.dto.ProcessPaymentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing")
@Tag(name = "Billing & Payments", description = "Gestion des factures, TVA marocaine 10%, taxes de séjour et paiements idempotents")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/invoices")
    @Operation(summary = "Émettre une facture pour une réservation (TVA 10% + Taxe de séjour TPT)")
    public ResponseEntity<InvoiceEntity> createInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billingService.createInvoice(request));
    }

    @GetMapping("/invoices")
    @Operation(summary = "Lister les factures d'un établissement")
    public ResponseEntity<List<InvoiceEntity>> getInvoices(@RequestParam UUID propertyId) {
        return ResponseEntity.ok(billingService.getInvoices(propertyId));
    }

    @GetMapping("/invoices/{id}")
    @Operation(summary = "Consulter le détail d'une facture")
    public ResponseEntity<InvoiceEntity> getInvoice(@PathVariable UUID id) {
        return ResponseEntity.ok(billingService.getInvoice(id));
    }

    @PostMapping("/payments")
    @Operation(summary = "Enregistrer un paiement avec protection d'idempotence stricte (Anti-double débit)")
    public ResponseEntity<PaymentEntity> processPayment(@Valid @RequestBody ProcessPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billingService.processPayment(request));
    }
}
