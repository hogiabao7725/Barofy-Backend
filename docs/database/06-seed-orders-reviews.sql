BEGIN;

-- 9. Orders & Order Items
INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', 'ORD-2026-1001', 'DELIVERED', 'STRIPE', 'PAID',
        26190000, 0, 1833300, 28023300,
        'Alex Nguyen', '0901234567', 'Số 123 Đường Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', '70000',
        CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP - INTERVAL '13 days', CURRENT_TIMESTAMP - INTERVAL '11 days', NULL, CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP - INTERVAL '14 days', 2, 'Apple MacBook Air 13-inch M2', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000009', 'Apple MacBook Air 13-inch M2', 23900000, 1, 23900000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '14 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000127', 'Logitech MX Master 3S Wireless Mouse', 2290000, 1, 2290000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '14 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002', 'ORD-2026-1002', 'DELIVERED', 'STRIPE', 'PAID',
        1870000, 15000, 130900, 2015900,
        'Alex Nguyen', '0901234567', 'Số 123 Đường Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', '70000',
        CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '6 days', CURRENT_TIMESTAMP - INTERVAL '4 days', NULL, CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '7 days', 3, 'Baseus Blade 100W Power Bank', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000152', 'Baseus Blade 100W Power Bank', 1290000, 1, 1290000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '7 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000004', '40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000153', 'Anker 543 USB-C to USB-C Bio-Braided Cable 140W', 290000, 2, 580000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '7 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002', 'ORD-2026-1003', 'SHIPPED', 'COD', 'PENDING',
        9490000, 0, 664300, 10154300,
        'Alex Nguyen', '0901234567', 'Số 123 Đường Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', '70000',
        CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '6 hours', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '1 day', 1, 'Apple Watch Series 9 GPS 41mm', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000005', '40000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000076', 'Apple Watch Series 9 GPS 41mm', 9490000, 1, 9490000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '1 day')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000002', 'ORD-2026-1004', 'CONFIRMED', 'STRIPE', 'PAID',
        4990000, 0, 349300, 5339300,
        'Alex Nguyen', '0901234567', 'Công viên phần mềm Quang Trung', 'Phường Tân Chánh Hiệp', 'Quận 12', 'TP. Hồ Chí Minh', '70000',
        CURRENT_TIMESTAMP - INTERVAL '3 hours', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '3 hours', 1, 'Razer BlackWidow V4 Pro Mechanical Keyboard', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000006', '40000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000130', 'Razer BlackWidow V4 Pro Mechanical Keyboard', 4990000, 1, 4990000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '3 hours')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000002', 'ORD-2026-1005', 'CANCELLED', 'COD', 'CANCELLED',
        3490000, 0, 244300, 3734300,
        'Alex Nguyen', '0901234567', 'Số 123 Đường Nguyễn Huệ', 'Phường Bến Nghé', 'Quận 1', 'TP. Hồ Chí Minh', '70000',
        NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '20 days', CURRENT_TIMESTAMP - INTERVAL '21 days', CURRENT_TIMESTAMP - INTERVAL '21 days', 1, 'Sony LinkBuds S Noise Canceling Earbuds', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000007', '40000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000105', 'Sony LinkBuds S Noise Canceling Earbuds', 3490000, 1, 3490000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '21 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000006', '00000000-0000-0000-0000-000000000003', 'ORD-2026-1006', 'DELIVERED', 'STRIPE', 'PAID',
        19880000, 0, 1391600, 21271600,
        'Sarah Tran', '0912345678', 'Số 456 Đường Cầu Giấy', 'Phường Dịch Vọng', 'Quận Cầu Giấy', 'Hà Nội', '10000',
        CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '9 days', CURRENT_TIMESTAMP - INTERVAL '7 days', NULL, CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '10 days', 2, 'Apple iPad Air 11-inch M2 128GB', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000008', '40000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000051', 'Apple iPad Air 11-inch M2 128GB', 16990000, 1, 16990000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '10 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000009', '40000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000197', 'Apple Pencil (2nd Generation)', 2890000, 1, 2890000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '10 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000007', '00000000-0000-0000-0000-000000000003', 'ORD-2026-1007', 'SHIPPED', 'STRIPE', 'PAID',
        2190000, 0, 153300, 2343300,
        'Sarah Tran', '0912345678', 'Số 456 Đường Cầu Giấy', 'Phường Dịch Vọng', 'Quận Cầu Giấy', 'Hà Nội', '10000',
        CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '1 day', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days', 1, 'Tomtoc Voyage-T50 Tech Backpack 16"', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000010', '40000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000192', 'Tomtoc Voyage-T50 Tech Backpack 16"', 2190000, 1, 2190000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '2 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000008', '00000000-0000-0000-0000-000000000004', 'ORD-2026-1008', 'DELIVERED', 'COD', 'PAID',
        4490000, 0, 314300, 4804300,
        'David Le', '0987654321', 'Số 789 Đường Nguyễn Văn Linh', 'Phường Hải Châu 1', 'Quận Hải Châu', 'Đà Nẵng', '55000',
        CURRENT_TIMESTAMP - INTERVAL '8 days', CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '5 days', NULL, CURRENT_TIMESTAMP - INTERVAL '8 days', CURRENT_TIMESTAMP - INTERVAL '8 days', 1, 'Xiaomi Redmi Note 13 8GB/128GB', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000011', '40000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000027', 'Xiaomi Redmi Note 13 8GB/128GB', 4490000, 1, 4490000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '8 days')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000009', '00000000-0000-0000-0000-000000000004', 'ORD-2026-1009', 'PENDING', 'STRIPE', 'PENDING',
        1890000, 15000, 132300, 2037300,
        'David Le', '0987654321', 'Số 789 Đường Nguyễn Văn Linh', 'Phường Hải Châu 1', 'Quận Hải Châu', 'Đà Nẵng', '55000',
        NULL, NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '30 minutes', CURRENT_TIMESTAMP - INTERVAL '30 minutes', 1, 'Soundcore Space One ANC Headphones', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000012', '40000000-0000-0000-0000-000000000009', '10000000-0000-0000-0000-000000000108', 'Soundcore Space One ANC Headphones', 1890000, 1, 1890000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '30 minutes')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000010', '00000000-0000-0000-0000-000000000005', 'ORD-2026-1010', 'CONFIRMED', 'COD', 'PENDING',
        1100000, 15000, 77000, 1192000,
        'Michael Pham', '0933445566', 'Số 12 Đại lộ Võ Văn Kiệt', 'Phường Nguyễn Thái Bình', 'Quận 1', 'TP. Hồ Chí Minh', '70000',
        CURRENT_TIMESTAMP - INTERVAL '1 hour', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '1 hour', 2, 'Samsung Galaxy SmartTag2 Bluetooth Tracker', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000013', '40000000-0000-0000-0000-000000000010', '10000000-0000-0000-0000-000000000177', 'Samsung Galaxy SmartTag2 Bluetooth Tracker', 550000, 2, 1100000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '1 hour')
ON CONFLICT (id) DO NOTHING;

-- 10. Reviews
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000009', 5, 'Hiệu năng tuyệt vời và thời lượng pin dùng thoải mái cả ngày. Màu Midnight nhìn sang trọng và tinh tế. Máy nguyên seal 100% chính hãng từ Barofy.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000127', 4, 'Thiết kế công thái học ôm tay, phím bấm êm không gây ồn phù hợp cho văn phòng. Con lăn SmartWheel cuộn rất nhạy và êm.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000152', 4, 'Cáp bọc dù chắc chắn, đầu nối nhôm hoàn thiện tỉ mỉ. Sạc chuẩn công suất 100W PD cho laptop rất ổn định, dây hơi cứng một chút khi cuộn cất đi.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000153', 5, 'Cáp bọc dù sinh học mềm mại, uốn gập thoải mái. Hỗ trợ sạc siêu nhanh 140W cực kỳ mát máy và bền bỉ.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000051', 5, 'Màn hình Liquid Retina hiển thị màu sắc chuẩn xác cho thiết kế đồ họa. Chip M2 xử lý mượt mà file Procreate nhiều layer mà không hề bị giật lag.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000006', '00000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000197', 5, 'Hít nam châm sạc không dây cực kỳ tiện lợi. Độ trễ gần như bằng 0, cảm ứng lực nhấn chuẩn xác phục vụ ghi chú và vẽ số.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000007', '00000000-0000-0000-0000-000000000004', '40000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000027', 4, 'Chiếc smartphone tầm trung xuất sắc với màn hình AMOLED 120Hz mượt mà và pin 5000mAh trâu bò. Khung viền nhựa nhưng độ hoàn thiện rất tốt trong tầm giá.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000008', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', 3, 'Xử lý mượt các tác vụ văn phòng và lướt web hàng ngày. Màn hình độ sáng vừa phải, quạt tản nhiệt êm ái khi làm việc nhẹ nhàng.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000009', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000007', 4, 'Màn hình 2.5K sắc nét và chip Intel Core i7 gen 13 biên dịch code rất nhanh. Hiệu năng mạnh mẽ cho lập trình viên.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000010', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000010', 5, 'Màu Space Gray quá đẹp. Chip M3 xử lý đồ họa mượt mà, máy chạy êm ru không một tiếng ồn nhờ thiết kế tản nhiệt thụ động không quạt.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000011', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000012', 5, 'Màn hình Liquid Retina XDR với tần số quét 120Hz ProMotion đỉnh cao. Loa không gian chất lượng phòng thu và thời lượng pin vượt trội.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000012', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000034', 4, 'Khung viền kim loại cầm đầm tay sang trọng như Galaxy S24. Camera chụp đêm sắc nét, sạc 25W vừa đủ dùng.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000013', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000037', 5, 'Màu sắc thanh lịch, Dynamic Island rất tiện dụng. Cổng sạc Type-C mới giúp đi du lịch chỉ cần mang một sợi cáp duy nhất.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000014', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000040', 5, 'Khung viền Titanium giúp máy nhẹ hơn rõ rệt khi cầm trên tay. Ống kính zoom quang 5x chụp chân dung tuyệt đẹp với hiệu ứng xóa phông tự nhiên.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000015', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000101', 4, 'Chất âm trầm ấm, pin trâu dùng cả ngày. Thiết kế đệm tai êm ái cách âm thụ động khá tốt trên xe bus/tàu điện.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000016', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000102', 5, 'Khả năng chống ồn chủ động và chế độ xuyên âm đỉnh cao. Âm thanh không gian Spatial Audio theo dõi chuyển động đầu xem phim cực kỳ sống động.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000017', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000126', 5, 'Thiết kế công thái học cầm vừa vặn cho cả kiểu cầm claw và palm grip. Trọng lượng siêu nhẹ 63g giúp vẩy chuột trong game FPS cực kỳ chuẩn xác.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000018', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000151', 3, 'Dây sạc phụ kiện tiện lợi hàng ngày. Cáp mềm dẻo, sạc ổn định cho các thiết bị di động.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000019', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000176', 5, 'Định vị siêu chuẩn xác với băng tần siêu rộng Ultra Wideband và mạng lưới Apple Find My. Phụ kiện không thể thiếu khi gắn vào vali và balo du lịch.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000184', 5, 'Triệt tiêu hoàn toàn bóng lóa trên màn hình, giảm mỏi mắt rõ rệt khi thức đêm code. Núm xoay điều khiển không dây cảm ứng xoay rất mượt và cao cấp.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;

COMMIT;
