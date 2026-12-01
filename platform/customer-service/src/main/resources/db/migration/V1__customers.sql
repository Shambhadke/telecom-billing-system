CREATE TABLE customers (
    id varchar(24) PRIMARY KEY,
    user_id varchar(24) NOT NULL UNIQUE,
    customer_code varchar(32) NOT NULL UNIQUE,
    phone varchar(64) NOT NULL,
    address jsonb,
    account_status varchar(20) NOT NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
CREATE INDEX idx_customers_status ON customers (account_status);
CREATE INDEX idx_customers_code ON customers (customer_code);
