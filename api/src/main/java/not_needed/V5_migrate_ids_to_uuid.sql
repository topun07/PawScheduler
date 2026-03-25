-- Ensure UUID helpers are available
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Convert primary keys from varchar -> uuid
ALTER TABLE customers
    ALTER COLUMN id DROP DEFAULT,
ALTER COLUMN id TYPE uuid USING (id::uuid),
  ALTER COLUMN id SET NOT NULL;

ALTER TABLE pets
    ALTER COLUMN id DROP DEFAULT,
ALTER COLUMN id TYPE uuid USING (id::uuid),
  ALTER COLUMN id SET NOT NULL;

ALTER TABLE grooming_appointments
    ALTER COLUMN id DROP DEFAULT,
ALTER COLUMN id TYPE uuid USING (id::uuid),
  ALTER COLUMN id SET NOT NULL;

-- Convert foreign keys from varchar -> uuid
ALTER TABLE pets
ALTER COLUMN customer_id TYPE uuid USING (customer_id::uuid);

ALTER TABLE grooming_appointments
ALTER COLUMN customer_id TYPE uuid USING (customer_id::uuid),
  ALTER COLUMN pet_id      TYPE uuid USING (pet_id::uuid);

-- If you have vaccine_records, convert those too
DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_name='vaccine_records' AND column_name='id' AND data_type='character varying'
  ) THEN
ALTER TABLE vaccine_records
    ALTER COLUMN id DROP DEFAULT,
ALTER COLUMN id TYPE uuid USING (id::uuid),
      ALTER COLUMN id SET NOT NULL;
END IF;

  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_name='vaccine_records' AND column_name='pet_id' AND data_type='character varying'
  ) THEN
ALTER TABLE vaccine_records
ALTER COLUMN pet_id TYPE uuid USING (pet_id::uuid);
END IF;
END$$;
