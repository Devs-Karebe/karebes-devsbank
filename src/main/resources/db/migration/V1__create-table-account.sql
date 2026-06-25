CREATE TABLE account (
                         id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         name        VARCHAR(100) NOT NULL,
                         account_balance NUMERIC(15, 2) NOT NULL CHECK (account_balance >= 0),
                         country     VARCHAR(60) NOT NULL,
                         created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);