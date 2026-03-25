/* === V3__add_enums.sql : add enum types & swap columns safely === */

-- 1) Create enum types (idempotent)
DO $$ BEGIN
CREATE TYPE grooming_service AS ENUM (
    'full_groom','bath_and_brush','nails','bath','teeth','ears'
  );
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
CREATE TYPE appointment_status AS ENUM (
    'scheduled','in_progress','done','canceled'
  );
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- 2) Normalize existing text values to enum labels (defensive)
UPDATE grooming_appointments
SET service = LOWER(REPLACE(service, '-', '_'))
WHERE service IS NOT NULL;

UPDATE grooming_appointments
SET status = LOWER(REPLACE(status, '-', '_'))
WHERE status IS NOT NULL;

-- 3) Add new enum columns (with safe defaults)
ALTER TABLE grooming_appointments
    ADD COLUMN service_e  grooming_service,
  ADD COLUMN status_e   appointment_status NOT NULL DEFAULT 'scheduled';

-- 4) Copy data with explicit casts (NULLs become 'scheduled')
UPDATE grooming_appointments
SET
    service_e = CASE WHEN service IS NULL THEN NULL ELSE service::grooming_service END,
    status_e  = COALESCE(status::appointment_status, 'scheduled'::appointment_status);

-- 5) Drop the old text columns (drops their defaults automatically)
ALTER TABLE grooming_appointments
DROP COLUMN service,
  DROP COLUMN status;

-- 6) Rename the new enum columns into place
ALTER TABLE grooming_appointments
    RENAME COLUMN service_e TO service;

ALTER TABLE grooming_appointments
    RENAME COLUMN status_e  TO status;

-- 7) Ensure column definitions are tight
ALTER TABLE grooming_appointments
    ALTER COLUMN service SET NOT NULL,
ALTER COLUMN status  SET NOT NULL,
  ALTER COLUMN status  SET DEFAULT 'scheduled'::appointment_status;
