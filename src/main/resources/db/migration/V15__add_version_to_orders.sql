-- ==============================================================================
-- V13: ADD OPTIMISTIC LOCKING VERSION COLUMN TO ORDERS TABLE
-- ==============================================================================

ALTER TABLE orders
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
