-- ===== Flyway V1 Baseline =====
-- Captures the current working schema for Paws (PostgreSQL)

-- Always work in public
SET search_path = public;

-- ----- Types
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'service_type') THEN
CREATE TYPE service_type AS ENUM ('bath', 'full_groom', 'nails', 'teeth', 'other');
END IF;
END$$;

-- ----- Core tables

CREATE TABLE IF NOT EXISTS customers (
                                         id           varchar(64) PRIMARY KEY,
    first_name   varchar(100) NOT NULL,
    last_name    varchar(100) NOT NULL,
    email        varchar(255),
    phone        varchar(40),
    created_at   timestamptz  NOT NULL DEFAULT now(),
    first_time   boolean      NOT NULL DEFAULT false
    );
-- unique email (as seen in prod)
DO $$ BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint WHERE conname = 'customers_email_key'
  ) THEN
ALTER TABLE customers ADD CONSTRAINT customers_email_key UNIQUE (email);
END IF;
END $$;

CREATE TABLE IF NOT EXISTS groomers (
                                        id                 varchar(64) PRIMARY KEY,
    name               varchar(120) NOT NULL,
    display_name       varchar(120) NOT NULL,
    email              varchar(255),
    active             boolean      NOT NULL DEFAULT true,
    created_at         timestamptz  NOT NULL DEFAULT now(),
    break_between_min  integer      NOT NULL DEFAULT 0,
    max_concurrent     integer      NOT NULL DEFAULT 1,
    work_start_hour    integer      NOT NULL DEFAULT 9,
    work_end_hour      integer      NOT NULL DEFAULT 17
    );
-- sanity checks on hours
ALTER TABLE groomers
    ADD CONSTRAINT IF NOT EXISTS chk_groomers_work_start_hour CHECK (work_start_hour BETWEEN 0 AND 23);
ALTER TABLE groomers
    ADD CONSTRAINT IF NOT EXISTS chk_groomers_work_end_hour   CHECK (work_end_hour   BETWEEN 0 AND 23);

-- NOTE: pets currently uses pet_id as the PK (your live DB shows that)
CREATE TABLE IF NOT EXISTS pets (
                                    pet_id                       varchar(64) PRIMARY KEY,
    id                           varchar(64),               -- optional app-level id you added
    customer_id                  varchar(64) NOT NULL,
    name                         varchar(120) NOT NULL,
    species                      varchar(40)  NOT NULL,
    breed                        varchar(120),
    coat_type                    varchar(255),
    weight_lbs                   double precision,
    birthdate                    date,
    notes                        text,
    created_at                   timestamptz  NOT NULL DEFAULT now(),
    last_grooming_appointment_id varchar(64),
    size                         varchar(20)               -- e.g. SMALL/MEDIUM/LARGE
    );

CREATE TABLE IF NOT EXISTS grooming_appointments (
                                                     id               varchar(64) PRIMARY KEY,  -- you renamed appointment_id -> id
    pet_id           varchar(64) NOT NULL,
    customer_id      varchar(64) NOT NULL,
    groomer_id       varchar(64),
    appt_date        timestamptz NOT NULL,
    desired_minutes  integer     NOT NULL,
    service          service_type NOT NULL,
    status           varchar(30) NOT NULL DEFAULT 'scheduled',
    cancel_reason    varchar(255),
    canceled_at      timestamptz,
    end_time         timestamptz,
    created_at       timestamptz NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS appointment_status_history (
                                                          id             varchar(64) PRIMARY KEY,  -- you added id (string) as PK
    history_id     uuid,                     -- kept as legacy, unique optional
    appointment_id varchar(64) NOT NULL,
    status         varchar(50) NOT NULL,
    note           varchar(1000),
    notes          text,
    changed_at     timestamptz NOT NULL DEFAULT now()
    );
-- speedups
CREATE INDEX IF NOT EXISTS idx_ash_appt      ON appointment_status_history(appointment_id);
CREATE INDEX IF NOT EXISTS idx_ash_changed_at ON appointment_status_history(changed_at);

CREATE TABLE IF NOT EXISTS boarding_reservations (
                                                     id            varchar(64) PRIMARY KEY,
    pet_id        varchar(64) NOT NULL,
    customer_id   varchar(64) NOT NULL,
    check_in      timestamptz,
    check_out     timestamptz,
    drop_off_date date,
    pick_up_date  date,
    status        varchar(30) NOT NULL DEFAULT 'reserved',
    note          varchar(1000),
    notes         varchar(1000),
    created_at    timestamptz NOT NULL DEFAULT now()
    );
CREATE INDEX IF NOT EXISTS idx_boarding_pet     ON boarding_reservations(pet_id);
CREATE INDEX IF NOT EXISTS idx_boarding_customer ON boarding_reservations(customer_id);
CREATE INDEX IF NOT EXISTS idx_boarding_dates   ON boarding_reservations(check_in, check_out);

CREATE TABLE IF NOT EXISTS vaccine_records (
                                               id           varchar(64) PRIMARY KEY,
    pet_id       varchar(64) NOT NULL,
    vaccine      varchar(120) NOT NULL,   -- your entity expects 'vaccine'
    vaccine_name varchar(120),            -- kept; you can drop later if unused
    date_given   date,
    expires_on   date,
    valid_until  date,
    vet_name     varchar(120),
    lot_number   varchar(64),
    source       varchar(120),
    notes        varchar(1000),
    created_at   timestamptz NOT NULL DEFAULT now()
    );
CREATE INDEX IF NOT EXISTS idx_vax_pet     ON vaccine_records(pet_id);
CREATE INDEX IF NOT EXISTS idx_vax_expires ON vaccine_records(expires_on);
CREATE UNIQUE INDEX IF NOT EXISTS uq_vax_one_per_day
    ON vaccine_records(pet_id, vaccine, date_given);

-- ----- Foreign keys (matching your current wiring)

-- pets: customer, last appt
ALTER TABLE pets
DROP CONSTRAINT IF EXISTS pets_customer_id_fkey,
  ADD  CONSTRAINT pets_customer_id_fkey
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE;

ALTER TABLE pets
DROP CONSTRAINT IF EXISTS pets_last_grooming_appointment_id_fkey,
  ADD  CONSTRAINT pets_last_grooming_appointment_id_fkey
    FOREIGN KEY (last_grooming_appointment_id) REFERENCES grooming_appointments(id) ON DELETE SET NULL;

-- appointments: customer, pet (to pets.pet_id), groomer
ALTER TABLE grooming_appointments
DROP CONSTRAINT IF EXISTS grooming_appointments_customer_id_fkey,
  ADD  CONSTRAINT grooming_appointments_customer_id_fkey
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE;

ALTER TABLE grooming_appointments
DROP CONSTRAINT IF EXISTS grooming_appointments_pet_id_fkey,
  ADD  CONSTRAINT grooming_appointments_pet_id_fkey
    FOREIGN KEY (pet_id) REFERENCES pets(pet_id) ON DELETE CASCADE;

ALTER TABLE grooming_appointments
DROP CONSTRAINT IF EXISTS grooming_appointments_groomer_id_fkey,
  ADD  CONSTRAINT grooming_appointments_groomer_id_fkey
    FOREIGN KEY (groomer_id) REFERENCES groomers(id) ON DELETE SET NULL;

-- history: appointment
ALTER TABLE appointment_status_history
DROP CONSTRAINT IF EXISTS fk_ash_appt,
  ADD  CONSTRAINT fk_ash_appt
    FOREIGN KEY (appointment_id) REFERENCES grooming_appointments(id) ON DELETE CASCADE;

-- vaccine_records: pet -> pets.pet_id
ALTER TABLE vaccine_records
DROP CONSTRAINT IF EXISTS vaccine_records_pet_id_fkey,
  ADD  CONSTRAINT vaccine_records_pet_id_fkey
    FOREIGN KEY (pet_id) REFERENCES pets(pet_id) ON DELETE CASCADE;

-- convenience indexes already above:
--   idx_appts_customer / idx_appts_pet / idx_appts_date, etc.
CREATE INDEX IF NOT EXISTS idx_appts_customer ON grooming_appointments(customer_id);
CREATE INDEX IF NOT EXISTS idx_appts_pet      ON grooming_appointments(pet_id);
CREATE INDEX IF NOT EXISTS idx_appts_date     ON grooming_appointments(appt_date);

-- also handy:
CREATE INDEX IF NOT EXISTS idx_pets_customer               ON pets(customer_id);
CREATE INDEX IF NOT EXISTS idx_pets_last_grooming_appt     ON pets(last_grooming_appointment_id);
