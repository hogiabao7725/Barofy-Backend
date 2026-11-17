BEGIN;

-- 1. Categories
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000001', 'Laptops', 'categories/category-default.png', 'Ultrabooks, workstations, business laptops & portable machines.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000002', 'Smartphones', 'categories/category-default.png', 'Flagship, mid-range & camera-centric 5G smartphones.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000003', 'Tablets', 'categories/category-default.png', 'Productivity iPads, digital art tablets & Android slates.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000004', 'Smartwatches', 'categories/category-default.png', 'Fitness trackers, luxury smartwatches & sport GPS wearables.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000005', 'Audio', 'categories/category-default.png', 'Active noise-cancelling headphones, earbuds & wireless speakers.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000006', 'Gaming', 'categories/category-default.png', 'Mechanical keyboards, gaming mice, headsets & ergonomic gear.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000007', 'Accessories', 'categories/category-default.png', 'Fast GaN chargers, high-capacity power banks & braided cables.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000008', 'Gadgets', 'categories/category-default.png', 'Smart home cameras, desk lamps, smart tags & tech backpacks.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

COMMIT;
