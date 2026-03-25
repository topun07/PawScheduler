CREATE INDEX IF NOT EXISTS idx_pets_customer ON pets(customer_id);
CREATE INDEX IF NOT EXISTS idx_appts_pet ON grooming_appointments(pet_id);
CREATE INDEX IF NOT EXISTS idx_appts_date ON grooming_appointments(appt_date);
CREATE INDEX IF NOT EXISTS idx_appts_customer ON grooming_appointments(customer_id);
