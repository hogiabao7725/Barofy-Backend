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
VALUES ('20000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', 'Home', 'Alex Nguyen', '0901234567', '123 Nguyen Hue Boulevard', 'Ben Nghe Ward', 'District 1', 'Ho Chi Minh City', '70000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002', 'Office', 'Alex Nguyen', '0901234567', 'Quang Trung Software City', 'Tan Chanh Hiep Ward', 'District 12', 'Ho Chi Minh City', '70000', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000003', 'Home', 'Sarah Tran', '0912345678', '456 Cau Giay Street', 'Dich Vong Ward', 'Cau Giay District', 'Hanoi', '10000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000004', 'Home', 'David Le', '0987654321', '789 Nguyen Van Linh Street', 'Hai Chau 1 Ward', 'Hai Chau District', 'Da Nang', '55000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;
INSERT INTO addresses (id, user_id, label, full_name, phone_number, street_address, ward, state, city, zip_code, is_default, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000005', 'Home', 'Michael Pham', '0933445566', '12 Vo Van Kiet Boulevard', 'Nguyen Thai Binh Ward', 'District 1', 'Ho Chi Minh City', '70000', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO UPDATE SET full_name = EXCLUDED.full_name, street_address = EXCLUDED.street_address, ward = EXCLUDED.ward, state = EXCLUDED.state, city = EXCLUDED.city, phone_number = EXCLUDED.phone_number;

COMMIT;
