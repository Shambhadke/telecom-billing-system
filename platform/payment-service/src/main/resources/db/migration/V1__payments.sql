CREATE TABLE payments (
    id varchar(24) PRIMARY KEY,
    invoice_id varchar(24) NOT NULL,
    customer_id varchar(24) NOT NULL,
    amount numeric(14,2) NOT NULL,
    transaction_id varchar(64) NOT NULL UNIQUE,
    idempotency_key varchar(128) UNIQUE,
    payment_method varchar(32) NOT NULL,
    status varchar(20) NOT NULL,
    gateway_response jsonb,
    paid_at timestamptz,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
CREATE INDEX idx_payment_customer_created ON payments (customer_id, created_at DESC);
CREATE INDEX idx_payment_invoice ON payments (invoice_id);
