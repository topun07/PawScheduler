-- Customers
CREATE TABLE IF NOT EXISTS customers (
                                         id          uuid PRIMARY KEY,
                                         first_name  varchar(255) NOT NULL,
    last_name   varchar(255) NOT NULL,
    email       varchar(255) NOT NULL UNIQUE,
    phone       varchar(64),
    first_time  boolean NOT NULL DEFAULT true
    );

-- Pets
CREATE TABLE IF NOT EXISTS pets (
                                    id           uuid PRIMARY KEY,
                                    customer_id  uuid NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    name         varchar(255) NOT NULL,
    breed        varchar(255),
    weight_lbs   double precision,
    birthdate    date,
    notes        varchar(500),
    created_at   timestamptz NOT NULL DEFAULT now()
    );

CREATE INDEX IF NOT EXISTS idx_pets_customer_id ON pets(customer_id);

-- Grooming Appointments
CREATE TABLE IF NOT EXISTS grooming_appointments (
                                                     id              uuid PRIMARY KEY,
                                                     customer_id     uuid NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    pet_id          uuid NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
    groomer_id      uuid,
    scheduled_at    timestamptz NOT NULL,
    desired_minutes integer,
    service         varchar(32) NOT NULL,
    status          varchar(32) NOT NULL DEFAULT 'scheduled',
    notes           varchar(200),
    created_at      timestamptz NOT NULL DEFAULT now()
    );

CREATE INDEX IF NOT EXISTS idx_ga_customer_id      ON grooming_appointments(customer_id);
CREATE INDEX IF NOT EXISTS idx_ga_pet_id           ON grooming_appointments(pet_id);
CREATE INDEX IF NOT EXISTS idx_ga_groomer_id       ON grooming_appointments(groomer_id);
CREATE INDEX IF NOT EXISTS idx_ga_scheduled_at     ON grooming_appointments(scheduled_at);
