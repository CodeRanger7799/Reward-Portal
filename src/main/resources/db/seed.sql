-- ============================================================
-- Reward Redemption Portal - Seed Data
-- ============================================================
-- Passwords are BCrypt-hashed at strength 12.
-- Plain-text password for both test users: Password1!
-- Hash generated with: BCrypt.hashpw("Password1!", BCrypt.gensalt(12))
-- The hash below is a valid BCrypt hash for "Password1!" at cost 12.

-- Test Bank System
INSERT INTO bank_systems (name, api_key, active, ip_whitelist, created_at)
VALUES ('Test Bank', 'test-api-key-001', TRUE, NULL, NOW())
ON CONFLICT (name) DO NOTHING;

-- Active test user  (username: testuser  / password: Password1!)
INSERT INTO users (username, password_hash, bank_id, reward_points, account_locked, lock_until, created_at)
VALUES (
    'testuser',
    '$2a$12$sq/QtS3NCtUSJFg.oZ.bXe5GoIQefw4/Prl1RrJ6ycX6AcmpVWrR.',
    (SELECT id FROM bank_systems WHERE name = 'Test Bank'),
    5000.00,
    FALSE,
    NULL,
    NOW()
)
ON CONFLICT (username) DO NOTHING;

-- Locked test user  (username: lockeduser / password: Password1!)
INSERT INTO users (username, password_hash, bank_id, reward_points, account_locked, lock_until, created_at)
VALUES (
    'lockeduser',
    '$2a$12$sq/QtS3NCtUSJFg.oZ.bXe5GoIQefw4/Prl1RrJ6ycX6AcmpVWrR.',
    (SELECT id FROM bank_systems WHERE name = 'Test Bank'),
    1000.00,
    TRUE,
    NOW() + INTERVAL '30 minutes',
    NOW()
)
ON CONFLICT (username) DO NOTHING;

-- ============================================================
-- Requirement 4: Catalog seed data
-- ============================================================

-- Categories
INSERT INTO categories (name, description, display_order)
VALUES
    ('Shopping Voucher', 'Gift cards and vouchers for popular retail stores and online shops.', 1),
    ('Lifestyle',        'Dining, entertainment, travel, and wellness experiences.',             2),
    ('Electronics',     'Gadgets, accessories, and tech products from leading brands.',         3)
ON CONFLICT (name) DO NOTHING;

-- Shopping Voucher items
INSERT INTO items (category_id, name, description, image_url, points_required, available, created_at)
VALUES
    (
        (SELECT id FROM categories WHERE name = 'Shopping Voucher'),
        'Amazon $50 Gift Card',
        'Redeem your points for a $50 Amazon gift card. Use it to shop millions of products on Amazon.com. The gift card code will be delivered via email within 24 hours of redemption. Valid for 12 months from issue date. Non-refundable and non-transferable.',
        'https://placehold.co/400x280/e8f0fe/0066CC?text=Amazon+%2450+Gift+Card',
        5000.00,
        TRUE,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE name = 'Shopping Voucher'),
        'Target $25 Gift Card',
        'A $25 Target gift card redeemable in-store or online at Target.com. Perfect for everyday essentials, clothing, electronics, and more. Delivered digitally within 24 hours.',
        'https://placehold.co/400x280/e8f0fe/0066CC?text=Target+%2425+Gift+Card',
        2500.00,
        TRUE,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE name = 'Shopping Voucher'),
        'Walmart $100 Gift Card',
        'Shop everything from groceries to electronics with this $100 Walmart gift card. Usable in-store and online at Walmart.com. No expiry date.',
        'https://placehold.co/400x280/e8f0fe/0066CC?text=Walmart+%24100+Gift+Card',
        9500.00,
        TRUE,
        NOW()
    )
ON CONFLICT DO NOTHING;

-- Lifestyle items
INSERT INTO items (category_id, name, description, image_url, points_required, available, created_at)
VALUES
    (
        (SELECT id FROM categories WHERE name = 'Lifestyle'),
        'Starbucks $25 Voucher',
        'Enjoy your favourite Starbucks beverages and food with this $25 voucher. Redeemable at any participating Starbucks location. Valid for 6 months from issue date.',
        'https://placehold.co/400x280/e8f5e9/28A745?text=Starbucks+%2425+Voucher',
        2500.00,
        TRUE,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE name = 'Lifestyle'),
        'Movie Theater 2-Pass Bundle',
        'Two general admission tickets to any movie at participating theaters nationwide. Includes standard 2D screenings. Valid for 3 months from issue date. Booking required in advance.',
        'https://placehold.co/400x280/e8f5e9/28A745?text=Movie+Theater+Pass',
        3000.00,
        TRUE,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE name = 'Lifestyle'),
        'Spa & Wellness Day Pass',
        'Treat yourself to a full day at a premium spa and wellness center. Includes access to pools, sauna, and steam rooms. Valid at participating locations. Advance booking required.',
        'https://placehold.co/400x280/e8f5e9/28A745?text=Spa+%26+Wellness+Pass',
        7500.00,
        TRUE,
        NOW()
    )
ON CONFLICT DO NOTHING;

-- Electronics items
INSERT INTO items (category_id, name, description, image_url, points_required, available, created_at)
VALUES
    (
        (SELECT id FROM categories WHERE name = 'Electronics'),
        'Wireless Earbuds',
        'Premium true-wireless earbuds with active noise cancellation, 24-hour battery life, and IPX4 water resistance. Compatible with iOS and Android. Includes charging case.',
        'https://placehold.co/400x280/fff8e1/FFC107?text=Wireless+Earbuds',
        8000.00,
        TRUE,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE name = 'Electronics'),
        'Portable Power Bank 20000mAh',
        'High-capacity 20000mAh portable charger with dual USB-A and USB-C ports. Supports fast charging up to 18W. Compact design with LED battery indicator. Charges most smartphones 4-5 times.',
        'https://placehold.co/400x280/fff8e1/FFC107?text=Power+Bank+20000mAh',
        4500.00,
        TRUE,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE name = 'Electronics'),
        'Smart Home Speaker',
        'Voice-controlled smart speaker with built-in virtual assistant. Streams music, answers questions, controls smart home devices, and more. 360-degree sound with deep bass. Wi-Fi and Bluetooth enabled.',
        'https://placehold.co/400x280/fff8e1/FFC107?text=Smart+Home+Speaker',
        9000.00,
        TRUE,
        NOW()
    )
ON CONFLICT DO NOTHING;
