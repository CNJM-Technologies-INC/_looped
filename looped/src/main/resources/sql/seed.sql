-- =====================================================================
-- LOOPED MARKETPLACE SEED DATA
-- =====================================================================

-- Genders
INSERT INTO genders (gender, description) VALUES
    ('male', 'Male'),
    ('female', 'Female'),
    ('other', 'Other or Non-Binary')
ON CONFLICT (gender) DO NOTHING;

-- Roles
INSERT INTO roles (role_name, description) VALUES
    ('admin', 'System Administrator'),
    ('seller', 'Marketplace Seller'),
    ('buyer', 'Marketplace Buyer')
ON CONFLICT (role_name) DO NOTHING;

-- Countries
INSERT INTO countries (country_code, name) VALUES
    ('KE', 'Kenya'),
    ('UG', 'Uganda'),
    ('TZ', 'Tanzania')
ON CONFLICT (country_code) DO NOTHING;

-- Currencies
INSERT INTO currencies (currency_code, name, symbol) VALUES
    ('KES', 'Kenyan Shilling', 'KSh'),
    ('USD', 'US Dollar', '$'),
    ('UGX', 'Ugandan Shilling', 'USh'),
    ('TZS', 'Tanzanian Shilling', 'TSh')
ON CONFLICT (currency_code) DO NOTHING;

-- Locations (Kenya)
INSERT INTO locations (name, parent_id, location_type) VALUES
    ('Nairobi', NULL, 'county'),
    ('Mombasa', NULL, 'county'),
    ('Kisumu', NULL, 'county'),
    ('Nakuru', NULL, 'county')
ON CONFLICT DO NOTHING;

-- Item Conditions
INSERT INTO item_conditions (condition_code, name, description) VALUES
    ('new', 'Brand New', 'Never used, in original packaging'),
    ('like_new', 'Like New', 'Barely used, excellent condition'),
    ('good', 'Good', 'Used but well maintained'),
    ('fair', 'Fair', 'Shows signs of wear but functional'),
    ('poor', 'Poor', 'Heavy wear, may need repairs')
ON CONFLICT (condition_code) DO NOTHING;

-- Categories
INSERT INTO categories (name, description, parent_id) VALUES
    ('Electronics', 'Electronic devices and gadgets', NULL),
    ('Fashion', 'Clothing, shoes, and accessories', NULL),
    ('Home & Garden', 'Furniture and home items', NULL),
    ('Vehicles', 'Cars, motorcycles, and parts', NULL),
    ('Books & Media', 'Books, movies, music', NULL)
ON CONFLICT (name) DO NOTHING;

-- Subcategories
INSERT INTO categories (name, description, parent_id) VALUES
    ('Mobile Phones', 'Smartphones and feature phones', (SELECT category_id FROM categories WHERE name = 'Electronics')),
    ('Laptops', 'Laptops and notebooks', (SELECT category_id FROM categories WHERE name = 'Electronics')),
    ('TVs', 'Televisions and displays', (SELECT category_id FROM categories WHERE name = 'Electronics')),
    ('Men''s Clothing', 'Clothing for men', (SELECT category_id FROM categories WHERE name = 'Fashion')),
    ('Women''s Clothing', 'Clothing for women', (SELECT category_id FROM categories WHERE name = 'Fashion'))
ON CONFLICT (name) DO NOTHING;

-- Settings
INSERT INTO settings (key, value, description) VALUES
    ('site_name', 'Looped', 'Marketplace name'),
    ('admin_email', 'admin@looped.co.ke', 'Admin contact email'),
    ('currency_default', 'KES', 'Default currency'),
    ('escrow_hold_days', '7', 'Days to hold payment in escrow'),
    ('max_images_per_item', '10', 'Maximum images per item listing'),
    ('min_item_price', '100', 'Minimum item price in KES'),
    ('max_item_price', '10000000', 'Maximum item price in KES')
ON CONFLICT (key) DO UPDATE SET value = EXCLUDED.value;

-- Create default admin user (password: admin123 - CHANGE IN PRODUCTION!)
-- Password hash for 'admin123' using BCrypt
INSERT INTO users (
    role_id, 
    first_name, 
    last_name, 
    username, 
    email, 
    password_hash,
    email_verified,
    is_active
) VALUES (
    (SELECT role_id FROM roles WHERE role_name = 'admin'),
    'System',
    'Administrator',
    'admin',
    'admin@looped.co.ke',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    TRUE,
    TRUE
)
ON CONFLICT (email) DO NOTHING;
