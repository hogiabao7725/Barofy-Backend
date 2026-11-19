BEGIN;

-- 1. Categories
INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000001', 'Laptop', 'categories/category-default.png', 'Máy tính xách tay, ultrabook văn phòng mỏng nhẹ, laptop gaming và máy trạm đồ họa chính hãng.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000002', 'Điện thoại', 'categories/category-default.png', 'Điện thoại thông minh (Smartphones), thiết bị di động 5G flagship cao cấp và tầm trung chính hãng.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000003', 'Tablet', 'categories/category-default.png', 'Máy tính bảng, iPad và tablet Android phục vụ học tập, vẽ kỹ thuật số và văn phòng.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000004', 'Smartwatch', 'categories/category-default.png', 'Đồng hồ thông minh, thiết bị đeo theo dõi sức khỏe, đo nhịp tim, GPS thể thao và thời trang.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000005', 'Âm thanh', 'categories/category-default.png', 'Thiết bị âm thanh, tai nghe không dây chống ồn chủ động (ANC), tai nghe True Wireless và loa Bluetooth.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000006', 'Gaming', 'categories/category-default.png', 'Gaming gear, bàn phím cơ, chuột gaming siêu nhẹ, tai nghe esports và phụ kiện chơi game chuyên nghiệp.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000007', 'Phụ kiện', 'categories/category-default.png', 'Phụ kiện sạc cáp, củ sạc nhanh công nghệ GaN, pin sạc dự phòng dung lượng cao và cáp sạc Type-C.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

INSERT INTO categories (id, name, image_key, description, is_active, created_at, updated_at)
VALUES ('c0000000-0000-0000-0000-000000000008', 'Tiện ích', 'categories/category-default.png', 'Thiết bị định vị thông minh, đèn treo màn hình bảo vệ mắt, webcam và đồ chơi công nghệ số.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, image_key = EXCLUDED.image_key;

COMMIT;
