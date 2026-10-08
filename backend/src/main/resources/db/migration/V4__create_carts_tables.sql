-- ==============================================================================
-- V4: CREATE CARTS AND CART_ITEMS TABLES
-- ==============================================================================

-- 1. Carts
CREATE TABLE IF NOT EXISTS carts (
    id                  UUID PRIMARY KEY,
    user_id             UUID NOT NULL UNIQUE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_carts_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- 2. Cart Items
CREATE TABLE IF NOT EXISTS cart_items (
    id                  UUID PRIMARY KEY,
    cart_id             UUID NOT NULL,
    product_id          UUID NOT NULL,
    quantity            INT NOT NULL DEFAULT 1,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_cart_items_quantity CHECK (quantity >= 1 AND quantity <= 99),
    CONSTRAINT uq_cart_items_cart_product UNIQUE (cart_id, product_id),
    CONSTRAINT fk_cart_items_cart
        FOREIGN KEY (cart_id)
        REFERENCES carts(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_cart_items_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON DELETE CASCADE
);

-- Index
CREATE INDEX IF NOT EXISTS idx_cart_items_product_id ON cart_items(product_id);
