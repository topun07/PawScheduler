CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Convert customers.id from varchar -> uuid
ALTER TABLE customers
    ALTER COLUMN id DROP DEFAULT,
ALTER COLUMN id TYPE uuid USING (id::uuid),
  ALTER COLUMN id SET NOT NULL;

-- Convert any FK columns still varchar -> uuid (if needed)
DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_name='pets' AND column_name='customer_id' AND data_type='character varying'
  ) THEN
ALTER TABLE pets
ALTER COLUMN customer_id TYPE uuid USING (customer_id::uuid);
END IF;
END$$;

DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_name='grooming_appointments' AND column_name='customer_id' AND data_type='character varying'
  ) THEN
ALTER TABLE grooming_appointments
ALTER COLUMN customer_id TYPE uuid USING (customer_id::uuid);
END IF;
END$$;
