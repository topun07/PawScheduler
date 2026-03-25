CREATE TABLE pets (
                      id UUID PRIMARY KEY,
                      customer_id UUID NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
                      name VARCHAR(80) NOT NULL,
                      breed VARCHAR(80),
                      weight_lbs NUMERIC(6,2),
                      birthdate DATE,
                      notes TEXT,
                      created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Helpful index for fast lookups
CREATE INDEX idx_pets_customer ON pets(customer_id);
