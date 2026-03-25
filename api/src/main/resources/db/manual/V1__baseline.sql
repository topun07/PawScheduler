-- Core schema for Paws
CREATE TABLE IF NOT EXISTS customers (
  customer_id   UUID PRIMARY KEY,
  first_name    VARCHAR(100) NOT NULL,
  last_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(255) UNIQUE,
  phone         VARCHAR(40),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pets (
  pet_id        UUID PRIMARY KEY,
  customer_id   UUID NOT NULL REFERENCES customers(customer_id) ON DELETE CASCADE,
  name          VARCHAR(120) NOT NULL,
  species       VARCHAR(40)  NOT NULL,
  breed         VARCHAR(120),
  weight_lbs    NUMERIC(6,2),
  birthdate     DATE,
  notes         TEXT,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS groomers (
  groomer_id    UUID PRIMARY KEY,
  display_name  VARCHAR(120) NOT NULL,
  email         VARCHAR(255) UNIQUE,
  active        BOOLEAN NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'service_type') THEN
    CREATE TYPE service_type AS ENUM ('bath', 'full_groom', 'nails', 'teeth', 'other');
  END IF;
END$$;

CREATE TABLE IF NOT EXISTS grooming_appointments (
  appointment_id   UUID PRIMARY KEY,
  pet_id           UUID NOT NULL REFERENCES pets(pet_id) ON DELETE CASCADE,
  customer_id      UUID NOT NULL REFERENCES customers(customer_id) ON DELETE CASCADE,
  groomer_id       UUID REFERENCES groomers(groomer_id),
  appt_date        TIMESTAMPTZ NOT NULL,
  desired_minutes  INT NOT NULL,
  service          service_type NOT NULL,
  status           VARCHAR(30) NOT NULL DEFAULT 'scheduled',
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
