/* === V2__seed.sql : UUID-safe dev seed ================================== */
/* Customers (use fixed UUIDs; upsert by unique email without touching id) */
INSERT INTO customers (id, first_name, last_name, email, phone, first_time)
VALUES
    ('11111111-1111-1111-1111-111111111111'::uuid, 'Alex',  'Kim',     'alex@example.com',  '555-1111', true),
    ('22222222-2222-2222-2222-222222222222'::uuid, 'Jamie', 'Rivera',  'jamie@example.com', '555-2222', true),
    ('33333333-3333-3333-3333-333333333333'::uuid, 'Taylor','Morgan',  'taylor@example.com','555-3333', true)
    ON CONFLICT (email) DO UPDATE
                               SET first_name = EXCLUDED.first_name,
                               last_name  = EXCLUDED.last_name,
                               phone      = EXCLUDED.phone,
                               first_time = EXCLUDED.first_time;

/* Pets (owner via customer_id) */
INSERT INTO pets (id, customer_id, name, breed, weight_lbs, birthdate, notes, created_at)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, '11111111-1111-1111-1111-111111111111'::uuid, 'Buddy', 'Labrador', 55.0, '2020-01-15', 'Friendly', now()),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111111'::uuid, 'Luna',  'Husky',    48.5, '2021-06-10', 'Shedder', now()),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, '22222222-2222-2222-2222-222222222222'::uuid, 'Max',   'Beagle',   30.2, '2019-03-22', 'Howls',   now())
    ON CONFLICT (id) DO NOTHING;

/* Grooming appointments (scheduled_at in UTC) */
INSERT INTO grooming_appointments
(id, customer_id, pet_id, groomer_id, scheduled_at, desired_minutes, service,  status,     notes,              created_at)
VALUES
    ('aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, '11111111-1111-1111-1111-111111111111'::uuid,
     'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, NULL, now() + interval '1 day',  90, 'full_groom', 'scheduled', 'seed appt 1', now()),

    ('bbbb2222-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, '11111111-1111-1111-1111-111111111111'::uuid,
     'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'::uuid, NULL, now() + interval '3 day',  60, 'bath_and_brush', 'scheduled', 'seed appt 2', now()),

    ('cccc3333-cccc-cccc-cccc-cccccccccccc'::uuid, '22222222-2222-2222-2222-222222222222'::uuid,
     'cccccccc-cccc-cccc-cccc-cccccccccccc'::uuid, NULL, now() - interval '5 day',  45, 'nails', 'done', 'completed last week', now())
    ON CONFLICT (id) DO NOTHING;

/* Optional: a third customer w/o pets yet (already inserted above) */
