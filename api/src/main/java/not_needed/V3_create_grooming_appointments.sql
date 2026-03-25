CREATE TABLE grooming_appointments (
                                       id UUID PRIMARY KEY,
                                       pet_id UUID NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                                       customer_id UUID NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                                       groomer_id UUID,
                                       service VARCHAR(40) NOT NULL,             -- e.g. 'full_groom', 'bath', etc.
                                       scheduled_at TIMESTAMPTZ NOT NULL,        -- appointment start date/time
                                       desired_minutes INT NOT NULL,
                                       status VARCHAR(20) NOT NULL DEFAULT 'scheduled', -- scheduled|in_progress|done|canceled
                                       notes TEXT,
                                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Helpful indexes
CREATE INDEX idx_appts_pet ON grooming_appointments(pet_id);
CREATE INDEX idx_appts_customer ON grooming_appointments(customer_id);
CREATE INDEX idx_appts_scheduled_at ON grooming_appointments(scheduled_at);
