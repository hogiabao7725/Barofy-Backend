-- ==============================================================================
-- V6: CREATE ADDRESSES TABLE
-- ==============================================================================

CREATE TABLE IF NOT EXISTS addresses (
    id              UUID PRIMARY KEY,
    user_id         UUID NOT NULL,
    label           VARCHAR(50) NOT NULL,
    full_name       VARCHAR(100) NOT NULL,
    phone_number    VARCHAR(20) NOT NULL,
    street_address  VARCHAR(255) NOT NULL,
    ward            VARCHAR(100) NOT NULL,
    state           VARCHAR(100) NOT NULL,
    city            VARCHAR(100) NOT NULL,
    zip_code        VARCHAR(20),
    is_default      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_addresses_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_addresses_user_id
    ON addresses (user_id, is_default DESC, created_at DESC);

CREATE UNIQUE INDEX IF NOT EXISTS uq_addresses_default
    ON addresses (user_id)
    WHERE is_default = TRUE;
