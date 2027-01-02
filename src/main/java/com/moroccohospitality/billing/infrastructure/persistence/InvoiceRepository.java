package com.moroccohospitality.billing.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, UUID> {
    List<InvoiceEntity> findByTenantIdAndPropertyId(UUID tenantId, UUID propertyId);
    Optional<InvoiceEntity> findByIdAndTenantId(UUID id, UUID tenantId);
    Optional<InvoiceEntity> findByReservationIdAndTenantId(UUID reservationId, UUID tenantId);
    Optional<InvoiceEntity> findByInvoiceNumberAndTenantId(String invoiceNumber, UUID tenantId);
}
