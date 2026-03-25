-- Adjust column names/types later if your entity differs
CREATE TABLE IF NOT EXISTS appointment_status_history (
  history_id      UUID PRIMARY KEY,
  appointment_id  UUID NOT NULL,
  status          VARCHAR(50) NOT NULL,
  notes           TEXT,
  changed_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT fk_ash_appt
    FOREIGN KEY (appointment_id)
    REFERENCES grooming_appointments(appointment_id)
    ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_ash_appt ON appointment_status_history(appointment_id);
CREATE INDEX IF NOT EXISTS idx_ash_changed_at ON appointment_status_history(changed_at);
