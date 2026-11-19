BEGIN;

-- 4. Users
INSERT INTO users (id, email, password_hash, name, image_key, role, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000001', 'admin@barofy.com', '$2a$10$9BuDHMdC8qSsQTK6.SDpq.55qEDThTdP4Ej.0Z2jjEsNYzmoyzDrS', 'Barofy Admin', 'default/avatar.svg', 'ROLE_ADMIN', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash, name = EXCLUDED.name, image_key = EXCLUDED.image_key, role = EXCLUDED.role, status = EXCLUDED.status;
INSERT INTO users (id, email, password_hash, name, image_key, role, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000002', 'customer1@barofy.com', '$2a$10$9BuDHMdC8qSsQTK6.SDpq.55qEDThTdP4Ej.0Z2jjEsNYzmoyzDrS', 'Alex Nguyen', 'default/avatar.svg', 'ROLE_CUSTOMER', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash, name = EXCLUDED.name, image_key = EXCLUDED.image_key, role = EXCLUDED.role, status = EXCLUDED.status;
INSERT INTO users (id, email, password_hash, name, image_key, role, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000003', 'customer2@barofy.com', '$2a$10$9BuDHMdC8qSsQTK6.SDpq.55qEDThTdP4Ej.0Z2jjEsNYzmoyzDrS', 'Sarah Tran', 'default/avatar.svg', 'ROLE_CUSTOMER', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash, name = EXCLUDED.name, image_key = EXCLUDED.image_key, role = EXCLUDED.role, status = EXCLUDED.status;
INSERT INTO users (id, email, password_hash, name, image_key, role, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000004', 'customer3@barofy.com', '$2a$10$9BuDHMdC8qSsQTK6.SDpq.55qEDThTdP4Ej.0Z2jjEsNYzmoyzDrS', 'David Le', 'default/avatar.svg', 'ROLE_CUSTOMER', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash, name = EXCLUDED.name, image_key = EXCLUDED.image_key, role = EXCLUDED.role, status = EXCLUDED.status;
INSERT INTO users (id, email, password_hash, name, image_key, role, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000005', 'customer4@barofy.com', '$2a$10$9BuDHMdC8qSsQTK6.SDpq.55qEDThTdP4Ej.0Z2jjEsNYzmoyzDrS', 'Michael Pham', 'default/avatar.svg', 'ROLE_CUSTOMER', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash, name = EXCLUDED.name, image_key = EXCLUDED.image_key, role = EXCLUDED.role, status = EXCLUDED.status;
INSERT INTO users (id, email, password_hash, name, image_key, role, status, created_at, updated_at)
VALUES ('00000000-0000-0000-0000-000000000006', 'newuser@barofy.com', '$2a$10$9BuDHMdC8qSsQTK6.SDpq.55qEDThTdP4Ej.0Z2jjEsNYzmoyzDrS', 'New Customer', 'default/avatar.svg', 'ROLE_CUSTOMER', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash, name = EXCLUDED.name, image_key = EXCLUDED.image_key, role = EXCLUDED.role, status = EXCLUDED.status;

-- 5. Addresses
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', 'Nhà riêng', 'Alex Nguyen', '0901234567', 'Số 123 Đường Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', '70000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002', 'Văn phòng', 'Alex Nguyen', '0901234567', 'Công viên phần mềm Quang Trung', 'Phường Tân Chánh Hiệp', 'Quận 12', 'TP. Hồ Chí Minh', '70000', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000003', 'Nhà riêng', 'Sarah Tran', '0912345678', 'Số 456 Đường Cầu Giấy', 'Phường Dịch Vọng', 'Quận Cầu Giấy', 'Hà Nội', '10000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000004', 'Nhà riêng', 'David Le', '0987654321', 'Số 789 Đường Nguyễn Văn Linh', 'Phường Hải Châu 1', 'Quận Hải Châu', 'Đà Nẵng', '55000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000005', 'Nhà riêng', 'Michael Pham', '0933445566', 'Số 12 Đại lộ Võ Văn Kiệt', 'Phường Nguyễn Thái Bình', 'Quận 1', 'TP. Hồ Chí Minh', '70000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET label = EXCLUDED.label, full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;

COMMIT;
