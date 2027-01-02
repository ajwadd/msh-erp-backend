-- ========================================================
-- Morocco Smart Hospitality — V2 Billing & Invoicing Schema
-- Moroccan hospitality VAT (10%), Tourist tax (TPT), Idempotency
-- ========================================================

CREATE TABLE invoices (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    property_id UUID NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    reservation_id UUID NOT NULL REFERENCES reservations(id) ON DELETE RESTRICT,
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    subtotal_ht DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    vat_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,        -- TVA 10%
    tourist_tax_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00, -- Taxe de séjour / TPT
    total_ttc DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(10) NOT NULL DEFAULT 'MAD',
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED',           -- DRAFT, ISSUED, PAID, CANCELLED
    pdf_url VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    invoice_id UUID NOT NULL REFERENCES invoices(id) ON DELETE RESTRICT,
    idempotency_key VARCHAR(100) NOT NULL UNIQUE,          -- Idempotence garantie
    amount DECIMAL(12, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'MAD',
    payment_method VARCHAR(40) NOT NULL,                   -- CREDIT_CARD, CMI, CASH, BANK_TRANSFER
    status VARCHAR(30) NOT NULL DEFAULT 'CAPTURED',        -- PENDING, CAPTURED, FAILED, REFUNDED
    transaction_reference VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_invoices_tenant_property ON invoices(tenant_id, property_id);
CREATE INDEX idx_invoices_reservation ON invoices(reservation_id);
CREATE INDEX idx_payments_idempotency ON payments(idempotency_key);
