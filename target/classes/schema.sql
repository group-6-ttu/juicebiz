-- JuiceBiz Management System - Database Schema
-- Run this only if not using JPA ddl-auto=update

CREATE DATABASE IF NOT EXISTS juicebiz;
USE juicebiz;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS juice_flavors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS container_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    capacity_ml INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS rental_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    daily_rate DECIMAL(10,2) NOT NULL,
    quantity_total INT NOT NULL,
    quantity_available INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    base_price DECIMAL(10,2) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS service_calendar (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_id BIGINT NOT NULL,
    available_date DATE NOT NULL,
    is_booked BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (service_id) REFERENCES services(id),
    UNIQUE KEY uk_service_date (service_id, available_date)
);

CREATE TABLE IF NOT EXISTS juice_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    amount_paid DECIMAL(12,2) DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    delivery_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS juice_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    juice_order_id BIGINT NOT NULL,
    juice_flavor_id BIGINT NOT NULL,
    container_type_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (juice_order_id) REFERENCES juice_orders(id),
    FOREIGN KEY (juice_flavor_id) REFERENCES juice_flavors(id),
    FOREIGN KEY (container_type_id) REFERENCES container_types(id)
);

CREATE TABLE IF NOT EXISTS rental_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    rental_product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    daily_rate DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    amount_paid DECIMAL(12,2) DEFAULT 0,
    penalty_amount DECIMAL(12,2) DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (rental_product_id) REFERENCES rental_products(id)
);

CREATE TABLE IF NOT EXISTS service_bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    service_calendar_id BIGINT,
    event_date DATE NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    amount_paid DECIMAL(12,2) DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    location_address VARCHAR(500),
    special_requests TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (service_id) REFERENCES services(id),
    FOREIGN KEY (service_calendar_id) REFERENCES service_calendar(id)
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_type VARCHAR(20) NOT NULL,
    order_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    transaction_reference VARCHAR(255),
    FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS rental_damages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rental_order_id BIGINT NOT NULL,
    description TEXT NOT NULL,
    penalty_amount DECIMAL(10,2) NOT NULL,
    recorded_by BIGINT NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (rental_order_id) REFERENCES rental_orders(id),
    FOREIGN KEY (recorded_by) REFERENCES users(id)
);

CREATE INDEX idx_juice_orders_customer ON juice_orders(customer_id);
CREATE INDEX idx_juice_orders_status ON juice_orders(status);
CREATE INDEX idx_rental_orders_customer ON rental_orders(customer_id);
CREATE INDEX idx_rental_orders_dates ON rental_orders(start_date, end_date);
CREATE INDEX idx_service_calendar_service_date ON service_calendar(service_id, available_date);
CREATE INDEX idx_payments_order ON payments(order_type, order_id);
