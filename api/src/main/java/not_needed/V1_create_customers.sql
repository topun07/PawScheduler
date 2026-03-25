CREATE TABLE customers (
                           id UUID PRIMARY KEY,
                           first_name VARCHAR(80) NOT NULL,
                           last_name  VARCHAR(80) NOT NULL,
                           phone      VARCHAR(32),
                           email      VARCHAR(255) NOT NULL,
                           first_time BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                           CONSTRAINT uk_customer_email UNIQUE (email)
);
