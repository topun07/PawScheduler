/* === Constraints & indexes === */

/* Customers: unique email */
DO $$ BEGIN
ALTER TABLE customers ADD CONSTRAINT uk_customers_email UNIQUE (email);
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

/* Grooming appointments: useful indexes */
CREATE INDEX IF NOT EXISTS idx_ga_groomer_id_scheduled_at
    ON grooming_appointments (groomer_id, scheduled_at);

CREATE INDEX IF NOT EXISTS idx_ga_customer_id_scheduled_at
    ON grooming_appointments (customer_id, scheduled_at);

CREATE INDEX IF NOT EXISTS idx_ga_pet_id_scheduled_at
    ON grooming_appointments (pet_id, scheduled_at);

/* Optional: check constraint for positive durations (skip if you allow null) */
DO $$ BEGIN
ALTER TABLE grooming_appointments
    ADD CONSTRAINT ck_ga_desired_minutes_positive CHECK (desired_minutes IS NULL OR desired_minutes > 0);
EXCEPTION WHEN duplicate_object THEN NULL; END $$;
