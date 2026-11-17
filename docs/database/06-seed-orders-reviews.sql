BEGIN;

-- 9. Orders & Order Items
INSERT INTO orders (id, user_id, order_number, status, payment_method, payment_status, subtotal_amount, shipping_fee, tax_amount, total_amount,
                   shipping_full_name, shipping_phone_number, shipping_street_address, shipping_ward, shipping_state, shipping_city, shipping_zip_code,
                   confirmed_at, shipped_at, delivered_at, cancelled_at, created_at, updated_at, total_items, first_item_name, first_item_image)
VALUES ('40000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', 'ORD-2026-1001', 'DELIVERED', 'STRIPE', 'PAID',
        26190000, 0, 1833300, 28023300,
        'Alex Nguyen', '0901234567', '123 Nguyen Hue Boulevard', 'Ben Nghe Ward', 'District 1', 'Ho Chi Minh City', '70000',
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
        'Alex Nguyen', '0901234567', '123 Nguyen Hue Boulevard', 'Ben Nghe Ward', 'District 1', 'Ho Chi Minh City', '70000',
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
        'Alex Nguyen', '0901234567', '123 Nguyen Hue Boulevard', 'Ben Nghe Ward', 'District 1', 'Ho Chi Minh City', '70000',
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
        'Alex Nguyen', '0901234567', 'Quang Trung Software City', 'Tan Chanh Hiep Ward', 'District 12', 'Ho Chi Minh City', '70000',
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
        'Alex Nguyen', '0901234567', '123 Nguyen Hue Boulevard', 'Ben Nghe Ward', 'District 1', 'Ho Chi Minh City', '70000',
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
        'Sarah Tran', '0912345678', '456 Cau Giay Street', 'Dich Vong Ward', 'Cau Giay District', 'Hanoi', '10000',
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
        'Sarah Tran', '0912345678', '456 Cau Giay Street', 'Dich Vong Ward', 'Cau Giay District', 'Hanoi', '10000',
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
        'David Le', '0987654321', '789 Nguyen Van Linh Street', 'Hai Chau 1 Ward', 'Hai Chau District', 'Da Nang', '55000',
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
        'David Le', '0987654321', '789 Nguyen Van Linh Street', 'Hai Chau 1 Ward', 'Hai Chau District', 'Da Nang', '55000',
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
        'Michael Pham', '0933445566', '12 Vo Van Kiet Boulevard', 'Nguyen Thai Binh Ward', 'District 1', 'Ho Chi Minh City', '70000',
        CURRENT_TIMESTAMP - INTERVAL '1 hour', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '1 hour', 2, 'Samsung Galaxy SmartTag2 Bluetooth Tracker', 'products/product-default.png')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, payment_status = EXCLUDED.payment_status;
INSERT INTO order_items (id, order_id, product_id, product_name, price, quantity, subtotal, product_image, created_at)
VALUES ('50000000-0000-0000-0000-000000000013', '40000000-0000-0000-0000-000000000010', '10000000-0000-0000-0000-000000000177', 'Samsung Galaxy SmartTag2 Bluetooth Tracker', 550000, 2, 1100000, 'products/product-default.png', CURRENT_TIMESTAMP - INTERVAL '1 hour')
ON CONFLICT (id) DO NOTHING;

-- 10. Reviews
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000009', 5, 'Incredible performance and battery life that easily lasts all day. Midnight finish looks stunning and sleek. 100% authentic sealed unit from Barofy.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000127', 4, 'Comfortable contoured grip and quiet clicks make it great for office work. SmartWheel scrolling is snappy, though it lacks the hyper-scroll inertia wheel found on the MX Master series.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000152', 4, 'Durable braided jacket and solid aluminum connectors. Delivers true 100W PD charging for my laptop, though the cable is slightly stiff when coiling up for travel.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000153', 5, 'Durable bio-braided cable with a soft, flexible feel. Handles 140W fast charging effortlessly with cool connectors.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000051', 5, 'Liquid Retina display has superb color accuracy for design workflows. M2 chip handles complex multi-layer Procreate files without lag.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000006', '00000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000197', 5, 'Magnetic snap-to-charge is seamless. Near-zero latency with pixel-perfect pressure sensitivity for digital sketching and note-taking.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000007', '00000000-0000-0000-0000-000000000004', '40000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000027', 4, 'Outstanding budget smartphone with a buttery smooth 120Hz AMOLED display and solid 5000mAh battery. The plastic frame feels a bit basic, but overall great value for money.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000008', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', 3, 'Handles everyday office spreadsheets and browsing reliably. However, the screen brightness is only 250 nits which washes out near sunny windows, and the cooling fan whines during heavy multitasking.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000009', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000007', 4, 'Sharp 2.5K display and fast 13th Gen Intel Core i7 for compiling code. Performance is great, but the built-in webcam is merely average in dim office lighting.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000010', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000010', 5, 'Space Gray finish is gorgeous. M3 chip delivers noticeable GPU rendering improvements while staying dead silent with its fanless design.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000011', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000012', 5, 'Liquid Retina XDR display with 120Hz ProMotion is unmatched. Studio-quality spatial audio speakers and extraordinary battery longevity.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000012', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000034', 4, 'Premium metal frame feels like a flagship Galaxy S24. Nightography camera captures sharp low-light shots, though charging is limited to 25W which feels somewhat slow.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000013', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000037', 5, 'Pastel finish looks elegant. Dynamic Island is super useful, and USB-C transition makes traveling with one charger effortless.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000014', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000040', 5, 'Titanium frame makes it noticeably lighter in hand. 5x optical telephoto zoom captures stunning portrait photography with natural bokeh.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000015', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000101', 4, 'Punchy acoustic profile with great everyday battery life. Does not have active noise cancellation, but the snug in-ear seal provides decent passive isolation on trains.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000016', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000102', 5, 'Next-level active noise cancellation and transparency mode. Spatial Audio with dynamic head tracking makes movie streaming immersive.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000017', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000126', 5, 'Flawless ergonomic shape for claw and palm grips. Ultra-lightweight 63g chassis makes flicking and tracking in tactical shooters effortless.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000018', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000151', 3, 'Charges accessories and basic devices fine. However, the rubberized exterior is somewhat thin and easily kinks around the connector collars under frequent bending.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000019', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000176', 5, 'Pinpoint accuracy with Ultra Wideband and Apple Find My network. Essential gadget for tracking luggage and travel backpacks.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;
INSERT INTO reviews (id, user_id, order_id, product_id, rating, comment, created_at, updated_at)
VALUES ('70000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000184', 5, 'Eliminates screen glare completely and reduces eye fatigue during late-night coding sessions. Wireless rotary puck controller is super premium.', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;

COMMIT;
