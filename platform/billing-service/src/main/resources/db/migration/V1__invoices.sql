CREATE TABLE invoices (
    id varchar(24) PRIMARY KEY,
    invoice_number varchar(32) NOT NULL UNIQUE,
    customer_id varchar(24) NOT NULL,
    billing_period varchar(10) NOT NULL,
    base_amount numeric(14,2) NOT NULL,
    usage_amount numeric(14,2) NOT NULL DEFAULT 0,
    data_charge numeric(14,2) NOT NULL DEFAULT 0,
    sms_charge numeric(14,2) NOT NULL DEFAULT 0,
    discount numeric(14,2) NOT NULL DEFAULT 0,
    tax numeric(14,2) NOT NULL DEFAULT 0,
    total_amount numeric(14,2) NOT NULL,
    status varchar(20) NOT NULL,
    due_date timestamptz NOT NULL,
    generated_date timestamptz,
    details jsonb,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
CREATE INDEX idx_invoice_customer_period ON invoices (customer_id, billing_period);
CREATE INDEX idx_invoice_status ON invoices (status);
