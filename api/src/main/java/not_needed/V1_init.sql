-- Customers
CREATE TABLE customers (
                           id UUID PRIMARY KEY,
                           first_name VARCHAR(80) NOT NULL,
                           last_name  VARCHAR(80) NOT NULL,
                           phone      VARCHAR(32),
                           email      VARCHAR(120),
                           created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Pets
CREATE TABLE pets (
                      id UUID PRIMARY KEY,
                      customer_id UUID NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                      name VARCHAR(80) NOT NULL,
                      breed VARCHAR(80),
                      weight_lbs NUMERIC(6,2),
                      birthdate DATE,
                      notes TEXT,
                      created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Vaccine Records
CREATE TABLE vaccine_records (
                                 id UUID PRIMARY KEY,
                                 pet_id UUID NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                                 vaccine_type VARCHAR(80) NOT NULL,
                                 administered_on DATE NOT NULL,
                                 expires_on DATE,
                                 clinic VARCHAR(120),
                                 notes TEXT
);

-- Grooming Appointments
CREATE TABLE grooming_appointments (
                                       id UUID PRIMARY KEY,
                                       pet_id UUID NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                                       customer_id UUID NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                                       groomer_id UUID,
                                       service VARCHAR(40) NOT NULL,             -- e.g. 'full_groom', 'bath', etc.
                                       scheduled_at TIMESTAMPTZ NOT NULL,        -- start datetime
                                       desired_minutes INT NOT NULL,
                                       status VARCHAR(20) NOT NULL DEFAULT 'scheduled', -- scheduled|in_progress|done|canceled
                                       notes TEXT,
                                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Helpful indexes
CREATE INDEX idx_pets_customer ON pets(customer_id);
CREATE INDEX idx_appts_pet ON grooming_appointments(pet_id);
CREATE INDEX idx_appts_customer ON grooming_appointments(customer_id);
CREATE INDEX idx_appts_scheduled_at ON grooming_appointments(scheduled_at);
