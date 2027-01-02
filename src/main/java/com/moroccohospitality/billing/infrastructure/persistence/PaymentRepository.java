package com.moroccohospitality.billing.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<PaymentEntity, UUID> {
    List<PaymentEntity> findByInvoiceIdAndTenantId(UUID invoiceId, UUID tenantId);
    Optional<PaymentEntity> findByIdempotencyKeyAndTenantId(String idempotencyKey, UUID tenantId);
    boolean existsByIdempotencyKeyAndTenantId(String idempotencyKey, UUID tenantId);
}
