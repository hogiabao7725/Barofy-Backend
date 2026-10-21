-- ==============================================================================
-- V7: CREATE ORDERS AND ORDER_ITEMS TABLES
-- ==============================================================================

-- 1. Orders
CREATE TABLE IF NOT EXISTS orders (
    id                      UUID PRIMARY KEY,
    user_id                 UUID NOT NULL,
    order_number            VARCHAR(32) NOT NULL UNIQUE,
    status                  VARCHAR(30) NOT NULL DEFAULT 'CONFIRMED',
    payment_method          VARCHAR(30) NOT NULL DEFAULT 'STRIPE',
    payment_status          VARCHAR(30) NOT NULL DEFAULT 'PAID',
    payment_intent_id       VARCHAR(100),
    
    subtotal_amount         NUMERIC(15, 0) NOT NULL,
    shipping_fee            NUMERIC(15, 0) NOT NULL DEFAULT 0,
    tax_amount              NUMERIC(15, 0) NOT NULL DEFAULT 0,
    total_amount            NUMERIC(15, 0) NOT NULL,

    -- Snapshot address
    shipping_full_name      VARCHAR(100) NOT NULL,
    shipping_phone_number   VARCHAR(20) NOT NULL,
    shipping_street_address VARCHAR(255) NOT NULL,
    shipping_ward           VARCHAR(100) NOT NULL,
    shipping_state          VARCHAR(100) NOT NULL,
    shipping_city           VARCHAR(100) NOT NULL,
    shipping_zip_code       VARCHAR(20),

    confirmed_at            TIMESTAMP WITH TIME ZONE,
    shipped_at              TIMESTAMP WITH TIME ZONE,
    delivered_at            TIMESTAMP WITH TIME ZONE,
    cancelled_at            TIMESTAMP WITH TIME ZONE,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE RESTRICT
);

-- 2. Order Items
CREATE TABLE IF NOT EXISTS order_items (
    id                      UUID PRIMARY KEY,
    order_id                UUID NOT NULL,
    product_id              UUID,
    
    -- Snapshot info product
    product_name            VARCHAR(255) NOT NULL,
    price                   NUMERIC(15, 0) NOT NULL,
    quantity                INT NOT NULL CHECK (quantity > 0),
    subtotal                NUMERIC(15, 0) NOT NULL,
    product_image           VARCHAR(500) NOT NULL,
    
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
        REFERENCES orders (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id)
        REFERENCES products (id)
        ON DELETE SET NULL
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_orders_user_id_created_at ON orders (user_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_orders_status_created_at ON orders (status, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items (order_id);
