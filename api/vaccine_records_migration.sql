-- Vaccine records: create/align table, columns, types, FK, and indexes.

-- A) Create the table if it doesn't exist (with the target schema)
CREATE TABLE IF NOT EXISTS public.vaccine_records (
  id              varchar(64) PRIMARY KEY,
  pet_id          varchar(64) NOT NULL,
  vaccine_name    varchar(120) NOT NULL,
  date_given      date,
  expires_on      date,
  vet_name        varchar(120),
  lot_number      varchar(64),
  source          varchar(120),
  notes           varchar(1000),
  created_at      timestamptz NOT NULL DEFAULT now()
);

-- B) Ensure all columns exist (safe if already present)
ALTER TABLE public.vaccine_records
  ADD COLUMN IF NOT EXISTS id              varchar(64),
  ADD COLUMN IF NOT EXISTS pet_id          varchar(64),
  ADD COLUMN IF NOT EXISTS vaccine_name    varchar(120),
  ADD COLUMN IF NOT EXISTS date_given      date,
  ADD COLUMN IF NOT EXISTS expires_on      date,
  ADD COLUMN IF NOT EXISTS vet_name        varchar(120),
  ADD COLUMN IF NOT EXISTS lot_number      varchar(64),
  ADD COLUMN IF NOT EXISTS source          varchar(120),
  ADD COLUMN IF NOT EXISTS notes           varchar(1000),
  ADD COLUMN IF NOT EXISTS created_at      timestamptz;

-- C) Align column types (no-ops if already the same)
ALTER TABLE public.vaccine_records
  ALTER COLUMN id           TYPE varchar(64)  USING id::text,
  ALTER COLUMN pet_id       TYPE varchar(64)  USING pet_id::text,
  ALTER COLUMN vaccine_name TYPE varchar(120) USING vaccine_name::text,
  ALTER COLUMN date_given   TYPE date         USING date_given::date,
  ALTER COLUMN expires_on   TYPE date         USING expires_on::date,
  ALTER COLUMN vet_name     TYPE varchar(120) USING vet_name::text,
  ALTER COLUMN lot_number   TYPE varchar(64)  USING lot_number::text,
  ALTER COLUMN source       TYPE varchar(120) USING source::text,
  ALTER COLUMN notes        TYPE varchar(1000) USING notes::text,
  ALTER COLUMN created_at   TYPE timestamptz  USING created_at::timestamptz;

-- D) Primary key guarantee on id (safe if already set)
ALTER TABLE public.vaccine_records
  DROP CONSTRAINT IF EXISTS vaccine_records_pkey;
ALTER TABLE public.vaccine_records
  ADD CONSTRAINT vaccine_records_pkey PRIMARY KEY (id);

-- E) Foreign key to pets(id)
-- (Make sure pets.id is a PK/UNIQUE varchar(64) — we aligned that earlier.)
ALTER TABLE public.vaccine_records
  DROP CONSTRAINT IF EXISTS vaccine_records_pet_id_fkey;
ALTER TABLE public.vaccine_records
  ADD CONSTRAINT vaccine_records_pet_id_fkey
  FOREIGN KEY (pet_id) REFERENCES public.pets(id) ON DELETE CASCADE;

-- F) Helpful indexes
CREATE INDEX IF NOT EXISTS idx_vax_pet     ON public.vaccine_records(pet_id);
CREATE INDEX IF NOT EXISTS idx_vax_expires ON public.vaccine_records(expires_on);

-- G) Optional uniqueness: one record per (pet, vaccine, day)
-- Comment out if your app expects multiple on the same day.
CREATE UNIQUE INDEX IF NOT EXISTS uq_vax_one_per_day
ON public.vaccine_records(pet_id, vaccine_name, date_given);
