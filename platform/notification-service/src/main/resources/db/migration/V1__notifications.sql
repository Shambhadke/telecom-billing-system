CREATE TABLE notifications (
    id varchar(24) PRIMARY KEY,
    customer_id varchar(24),
    user_id varchar(24),
    type varchar(40) NOT NULL,
    title varchar(255) NOT NULL,
    message text NOT NULL,
    channel varchar(20) NOT NULL,
    read boolean NOT NULL DEFAULT false,
    metadata jsonb,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
CREATE INDEX idx_notification_customer_created ON notifications (customer_id, created_at DESC);
