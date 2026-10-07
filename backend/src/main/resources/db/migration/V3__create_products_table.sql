-- ==============================================================================
-- V3: CREATE PRODUCTS AND PRODUCT_IMAGES TABLES
-- ==============================================================================

-- 1. Product
CREATE TABLE IF NOT EXISTS products (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id         UUID NOT NULL,
    name                VARCHAR(150) NOT NULL,
    description         TEXT NOT NULL,
    price               NUMERIC(15, 0) NOT NULL,
    stock               INT NOT NULL DEFAULT 0,
    thumbnail_key       VARCHAR(500) NOT NULL,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    average_rating      NUMERIC(3, 2) NOT NULL DEFAULT 0.0,
    total_reviews       INT NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_products_price CHECK (price >= 0),
    CONSTRAINT chk_products_stock CHECK (stock >= 0),
    CONSTRAINT chk_products_average_rating CHECK (average_rating >= 0.0 AND average_rating <= 5.0),
    CONSTRAINT chk_products_total_reviews CHECK (total_reviews >= 0),

    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON DELETE RESTRICT
);

-- 2. Product Image
CREATE TABLE IF NOT EXISTS product_images (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id          UUID NOT NULL,
    image_key           VARCHAR(500) NOT NULL,
    position            INT NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_product_images_position CHECK (position >= 0),
    CONSTRAINT uq_product_images_product_position 
        UNIQUE (product_id, position) 
        DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT fk_product_images_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON DELETE CASCADE
);

-- 3. Indexes for products
CREATE INDEX IF NOT EXISTS idx_products_category_active ON products(category_id, is_active);
CREATE INDEX IF NOT EXISTS idx_products_active_created_at ON products(created_at DESC) WHERE is_active = TRUE;
CREATE INDEX IF NOT EXISTS idx_products_updated_at ON products(updated_at DESC);