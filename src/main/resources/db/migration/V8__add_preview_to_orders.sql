-- ==============================================================================
-- V8: ADD PREVIEW SNAPSHOT COLUMNS TO ORDERS TABLE
-- ==============================================================================

ALTER TABLE orders
    ADD COLUMN total_items      INT NOT NULL DEFAULT 1,
    ADD COLUMN first_item_name  VARCHAR(255) NOT NULL DEFAULT '',
    ADD COLUMN first_item_image VARCHAR(500) NOT NULL DEFAULT '';
