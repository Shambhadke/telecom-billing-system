CREATE TABLE usage_records (
    id varchar(24) PRIMARY KEY,
    customer_id varchar(24) NOT NULL,
    type varchar(20) NOT NULL,
    quantity numeric(14,4) NOT NULL,
    unit varchar(10) NOT NULL,
    usage_date timestamptz NOT NULL,
    charge numeric(14,2) NOT NULL DEFAULT 0,
    billing_period varchar(10) NOT NULL,
    is_billed boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
CREATE INDEX idx_usage_customer_date ON usage_records (customer_id, usage_date DESC);
CREATE INDEX idx_usage_customer_period ON usage_records (customer_id, billing_period);
