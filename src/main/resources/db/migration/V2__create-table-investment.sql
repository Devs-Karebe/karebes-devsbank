CREATE TABLE investment (
                            id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            account_id      UUID NOT NULL REFERENCES account(id),
                            type_operation   VARCHAR(20) NOT NULL CHECK (type_operation IN ('INVESTMENT', 'REDEMPTION')),
                            source_currency VARCHAR(3) NOT NULL,
                            target_currency VARCHAR(3) NOT NULL,
                            source_value    NUMERIC(15, 4) NOT NULL CHECK (source_value > 0),
                            target_value    NUMERIC(15, 4) NOT NULL CHECK (target_value > 0),
                            applied_rate    NUMERIC(10, 6) NOT NULL,
                            source_rate     VARCHAR(10) NOT NULL CHECK (source_rate IN ('API', 'FALLBACK')),
                            held_on         TIMESTAMP NOT NULL DEFAULT NOW()
);