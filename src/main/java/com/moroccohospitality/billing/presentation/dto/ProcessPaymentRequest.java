package com.moroccohospitality.billing.presentation.dto;

import com.moroccohospitality.billing.domain.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ProcessPaymentRequest(
        @NotNull(message = "La facture est requise")
        UUID invoiceId,

        @NotBlank(message = "La clé d'idempotence est obligatoire pour éviter les doubles débits")
        String idempotencyKey,

        @NotNull(message = "Le montant est requis")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à zéro")
        BigDecimal amount,

        @NotNull(message = "Le moyen de paiement est requis")
        PaymentMethod paymentMethod,

        String transactionReference
) {}
