CREATE TABLE plans (
    id varchar(24) PRIMARY KEY,
    name varchar(255) NOT NULL,
    plan_code varchar(64) NOT NULL UNIQUE,
    monthly_price numeric(12,2) NOT NULL,
    included_data numeric(12,2) NOT NULL,
    included_sms numeric(12,2) NOT NULL,
    call_policy varchar(255),
    data_overage_rate numeric(12,2),
    sms_overage_rate numeric(12,2),
    speed varchar(255),
    description text,
    status varchar(20) NOT NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);

CREATE TABLE subscriptions (
    id varchar(24) PRIMARY KEY,
    customer_id varchar(24) NOT NULL,
    plan_id varchar(24) NOT NULL,
    start_date timestamptz,
    end_date timestamptz,
    status varchar(20) NOT NULL,
    billing_cycle_day integer,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
CREATE INDEX idx_sub_customer ON subscriptions (customer_id);
CREATE INDEX idx_sub_status ON subscriptions (status);
