-- Sample data for JuiceBiz (optional - can be loaded after first run)
-- Passwords: admin123 and test123 (BCrypt hashed)

INSERT IGNORE INTO users (email, password, full_name, phone, role) VALUES
('admin@juicebiz.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin User', '0244123456', 'ADMIN'),
('customer@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Test Customer', '0244765432', 'CUSTOMER');

INSERT IGNORE INTO juice_flavors (name, description, is_active) VALUES
('Mango', 'Fresh mango juice', 1),
('Orange', 'Fresh orange juice', 1),
('Pineapple', 'Fresh pineapple juice', 1),
('Mixed Fruit', 'Mixed fruit blend', 1),
('Apple', 'Fresh apple juice', 1),
('Watermelon', 'Fresh watermelon juice', 1);

INSERT IGNORE INTO container_types (name, capacity_ml, price, is_active) VALUES
('Pouch', 250, 3.00, 1),
('Small Bottle', 350, 5.00, 1),
('Medium Bottle', 500, 7.50, 1),
('Large Bottle', 1000, 12.00, 1);

INSERT IGNORE INTO rental_products (name, description, daily_rate, quantity_total, quantity_available, is_active) VALUES
('Artificial Grass 10x10ft', 'Event artificial grass 10x10 feet', 50.00, 10, 10, 1),
('Artificial Grass 20x20ft', 'Event artificial grass 20x20 feet', 80.00, 5, 5, 1),
('Folding Chairs (pack of 10)', 'Pack of 10 folding chairs', 30.00, 20, 20, 1),
('Tables (6-seater)', '6-seater table', 40.00, 15, 15, 1),
('Canopy Tent', 'Outdoor canopy tent', 100.00, 8, 8, 1);

INSERT IGNORE INTO services (name, description, base_price, is_active) VALUES
('Juice Stand Setup', 'Full juice stand setup for events', 200.00, 1),
('Event Decoration', 'Event decoration service', 300.00, 1),
('Buffet Service', 'Buffet catering service', 500.00, 1),
('Full Event Package', 'Complete event package', 900.00, 1);
