-- Demo seed data (Postgres). Safe to re-run.

-- Customers (fixed UUID + no id update on conflict)
INSERT INTO customers (id, first_name, last_name, email, phone, first_time)
VALUES ('11111111-1111-1111-1111-111111111111'::uuid, 'Alex', 'Kim', 'alex@example.com', '555-1111', true)
    ON CONFLICT (email) DO UPDATE
                               SET first_name = EXCLUDED.first_name,
                               last_name  = EXCLUDED.last_name,
                               phone      = EXCLUDED.phone,
                               first_time = EXCLUDED.first_time;


-- 2) Groomers (must include display_name; hours & breaks included)
insert into groomers (id, name, display_name, max_concurrent, break_between_min, work_start_hour, work_end_hour, active)
values ('GR_DEMO','Taylor','Taylor',1,15,9,17,true)
on conflict (id) do update
  set name = excluded.name,
      display_name = excluded.display_name,
      max_concurrent = excluded.max_concurrent,
      break_between_min = excluded.break_between_min,
      work_start_hour = excluded.work_start_hour,
      work_end_hour = excluded.work_end_hour,
      active = excluded.active;

-- 3) Pets — PK/unique is pet_id (keep id too if your code uses it)
insert into pets (id, customer_id, name, breed, size, weight_lbs)
values ('11111111-1111-1111-1111-111111111111'::uuid,'11111111-1111-1111-1111-111111111111'::uuid,'CUST_Name','BorderCollie','M', 55.0)
on conflict (id) do update
  set id          = excluded.id,
      customer_id = excluded.customer_id,
      name        = excluded.name,
      breed     = excluded.breed,
      size        = excluded.size,
      weight_lbs  = excluded.weight_lbs;

-- 4) Vaccine records (FK to pets.pet_id)
insert into vaccine_records (id, pet_id, vaccine_type, administered_on, expires_on, clinic, notes)
values ('11111111-1111-1111-1111-111111111111'::uuid,'11111111-1111-1111-1111-111111111111'::uuid,'RABIES','2025-08-01','2026-08-01','manual','seed row')
on conflict (id) do update
  set pet_id     = excluded.pet_id,
      vaccine_type    = excluded.vaccine_type,
        administered_on = excluded.administered_on,
      expires_on= excluded.expires_on,
      clinic     = excluded.clinic,
      notes      = excluded.notes;

-- Customers
INSERT INTO customers (id, first_name, last_name, email, phone, first_time)
VALUES ('11111111-1111-1111-1111-111111111111'::uuid, 'Alex', 'Kim', 'alex@example.com', '555-1111', true)
    ON CONFLICT (email) DO UPDATE
                               SET first_name = EXCLUDED.first_name,
                               last_name  = EXCLUDED.last_name,
                               phone      = EXCLUDED.phone,
                               first_time = EXCLUDED.first_time;

-- (Optional) Match pets and appointments to the same customer with valid UUIDs
-- INSERT INTO pets (..., id, customer_id, name, ...) VALUES
--   ('22222222-2222-2222-2222-222222222222'::uuid, '11111111-1111-1111-1111-111111111111'::uuid, 'Buddy', ... )
-- ON CONFLICT (id) DO NOTHING;

-- INSERT INTO grooming_appointments (..., id, customer_id, pet_id, scheduled_at, desired_minutes, service, status, notes, created_at) VALUES
--   ('33333333-3333-3333-3333-333333333333'::uuid, '11111111-1111-1111-1111-111111111111'::uuid, '22222222-2222-2222-2222-222222222222'::uuid,
--    now() + interval '1 day', 90, 'full_groom', 'scheduled', 'seed appt', now())
-- ON CONFLICT (id) DO NOTHING;
