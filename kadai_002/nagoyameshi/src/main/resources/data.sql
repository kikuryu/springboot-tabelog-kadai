-- Roles
INSERT IGNORE INTO roles (id, name) VALUES 
(1, 'ROLE_ADMIN'),
(2, 'ROLE_GENERAL'),
(3, 'ROLE_PAID');

-- Users (password: 'password')
INSERT IGNORE INTO users (id, name, furigana, postal_code, address, phone_number, email, password, role_id, enabled, stripe_customer_id) VALUES
(1, '管理者 太郎', 'カンリシャ タロウ', '460-0001', '愛知県名古屋市中区1-1-1', '090-0000-0001', 'admin@example.com', '$2a$10$jMJR8wCnbtOyrkwAFM03SOsmHNM7d/FKFTVBOK8Qlh2/0ZgbGLJG.', 1, true, NULL),
(2, '無料 会員', 'ムリョウ カイイン', '460-0002', '愛知県名古屋市中区2-2-2', '090-0000-0002', 'free@example.com', '$2a$10$jMJR8wCnbtOyrkwAFM03SOsmHNM7d/FKFTVBOK8Qlh2/0ZgbGLJG.', 2, true, NULL),
(3, '有料 会員', 'ユウリョウ カイイン', '460-0003', '愛知県名古屋市中区3-3-3', '090-0000-0003', 'paid@example.com', '$2a$10$jMJR8wCnbtOyrkwAFM03SOsmHNM7d/FKFTVBOK8Qlh2/0ZgbGLJG.', 3, true, 'cus_dummy_paid');

-- Categories
INSERT IGNORE INTO categories (id, name) VALUES
(1, 'ひつまぶし'),
(2, '手羽先'),
(3, '味噌カツ'),
(4, '味噌煮込みうどん'),
(5, '台湾ラーメン'),
(6, 'あんかけスパゲッティ'),
(7, '小倉トースト'),
(8, 'きしめん');

-- Restaurants
INSERT IGNORE INTO restaurants (id, name, image_name, description, lowest_price, highest_price, postal_code, address, opening_time, closing_time, seating_capacity, category_id) VALUES
(1, '名代 ひつまぶし 栄本店', 'restaurant01.jpg', '備長炭で香ばしく焼き上げた厳選うなぎと秘伝のタレが自慢の老舗ひつまぶし専門店です。', 3500, 6000, '460-0008', '愛知県名古屋市中区栄3-1-1', '11:00:00', '21:00:00', 40, 1),
(2, '元祖 名古屋手羽先 名駅中央店', 'restaurant02.jpg', 'パリッとした食感とスパイシーな特製スパイスが病みつきになる本場の名古屋手羽先です。', 2000, 4000, '450-0002', '愛知県名古屋市中村区名駅4-1-1', '16:00:00', '23:30:00', 60, 2),
(3, '極上 味噌カツ亭 大須店', 'restaurant03.jpg', 'じっくり熟成させた赤味噌ベースの濃厚な味噌ダレをサクサクのロースカツにたっぷりとかけた絶品味噌カツ。', 1200, 2500, '460-0011', '愛知県名古屋市中区大須2-10-5', '11:30:00', '20:30:00', 35, 3),
(4, '伝統 尾張味噌煮込み総本家', 'restaurant04.jpg', '毎朝引く天然出汁と特製ブレンド味噌、コシの強い手打ち生麺が絡み合う本格派の味噌煮込みうどん。', 1000, 2000, '460-0003', '愛知県名古屋市中区錦3-5-1', '11:00:00', '21:30:00', 45, 4),
(5, '元祖 激辛台湾ラーメン 錦店', 'restaurant05.jpg', 'たっぷりの粗挽きミンチとニンニク、唐辛子が織りなすパンチの効いた旨辛スープが特徴の名古屋名物ラーメン。', 800, 1800, '460-0003', '愛知県名古屋市中区錦3-12-8', '17:30:00', '02:00:00', 30, 5);

-- Reviews
INSERT IGNORE INTO reviews (id, restaurant_id, user_id, score, content) VALUES
(1, 1, 3, 5, 'お出汁をかけて食べる最後の一杯が最高でした！焼き加減も香ばしくて文句なしの美味しさです。'),
(2, 2, 3, 4, '手羽先のスパイシーさがビールによく合います。駅近でアクセスも抜群でした。');

-- Favorites
INSERT IGNORE INTO favorites (id, restaurant_id, user_id) VALUES
(1, 1, 3);

