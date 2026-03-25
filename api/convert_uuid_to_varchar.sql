-- Convert every UUID column in schema "public" to varchar(64) and preserve FKs.

-- 1) Capture FK definitions
DROP TABLE IF EXISTS tmp_fk_defs;
CREATE TEMP TABLE tmp_fk_defs (
  schema_name      text,
  table_name       text,
  constraint_name  text,
  condef           text
);

INSERT INTO tmp_fk_defs(schema_name,table_name,constraint_name,condef)
SELECT nsp.nspname AS schema_name,
       rel.relname AS table_name,
       c.conname   AS constraint_name,
       pg_get_constraintdef(c.oid) AS condef
FROM pg_constraint c
JOIN pg_class rel       ON rel.oid = c.conrelid
JOIN pg_namespace nsp   ON nsp.oid = rel.relnamespace
WHERE c.contype = 'f' AND nsp.nspname = 'public';

-- 2) Drop those FKs
DO $drop$
DECLARE r RECORD;
BEGIN
  FOR r IN
    SELECT schema_name, table_name, constraint_name FROM tmp_fk_defs
  LOOP
    EXECUTE 'ALTER TABLE '
            || quote_ident(r.schema_name) || '.' || quote_ident(r.table_name)
            || ' DROP CONSTRAINT IF EXISTS ' || quote_ident(r.constraint_name) || ';';
  END LOOP;
END
$drop$;

-- 3) Alter every UUID column to varchar(64)
DO $alter$
DECLARE r RECORD;
BEGIN
  FOR r IN
    SELECT table_schema, table_name, column_name
    FROM information_schema.columns
    WHERE table_schema = 'public' AND data_type = 'uuid'
  LOOP
    EXECUTE 'ALTER TABLE '
            || quote_ident(r.table_schema) || '.' || quote_ident(r.table_name)
            || ' ALTER COLUMN ' || quote_ident(r.column_name)
            || ' TYPE varchar(64) USING ' || quote_ident(r.column_name) || '::text;';
  END LOOP;
END
$alter$;

-- 4) Recreate FKs
DO $recreate$
DECLARE r RECORD;
BEGIN
  FOR r IN
    SELECT schema_name, table_name, constraint_name, condef FROM tmp_fk_defs
  LOOP
    EXECUTE 'ALTER TABLE '
            || quote_ident(r.schema_name) || '.' || quote_ident(r.table_name)
            || ' ADD CONSTRAINT ' || quote_ident(r.constraint_name)
            || ' ' || r.condef || ';';
  END LOOP;
END
$recreate$;
