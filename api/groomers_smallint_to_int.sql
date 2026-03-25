DO $$
DECLARE r RECORD;
BEGIN
  FOR r IN
    SELECT column_name
    FROM information_schema.columns
    WHERE table_schema='public'
      AND table_name='groomers'
      AND data_type='smallint'
  LOOP
    RAISE NOTICE 'Altering groomers.% from smallint to integer', r.column_name;
    EXECUTE 'ALTER TABLE public.groomers ALTER COLUMN '
            || quote_ident(r.column_name)
            || ' TYPE integer USING '
            || quote_ident(r.column_name) || '::integer;';
  END LOOP;
END$$;
