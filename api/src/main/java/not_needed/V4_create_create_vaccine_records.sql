CREATE TABLE vaccine_records (
                                 id UUID PRIMARY KEY,
                                 pet_id UUID NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                                 vaccine_type VARCHAR(80) NOT NULL,        -- e.g., Rabies, DHPP, Bordetella
                                 administered_on DATE NOT NULL,
                                 expires_on DATE,
                                 clinic VARCHAR(120),
                                 notes TEXT,
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Optional: prevent duplicate entries for same vaccine on same day for a pet
                                 CONSTRAINT uk_vaccine_unique UNIQUE (pet_id, vaccine_type, administered_on),

    -- Optional: sanity check on dates (expire after admin date)
                                 CONSTRAINT ck_vaccine_dates CHECK (
                                     expires_on IS NULL OR expires_on >= administered_on
                                     )
);

-- Helpful indexes
CREATE INDEX idx_vax_pet ON vaccine_records(pet_id);
CREATE INDEX idx_vax_type ON vaccine_records(vaccine_type);
CREATE INDEX idx_vax_admin_on ON vaccine_records(administered_on);
