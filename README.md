# JuiceBiz Management System

A **simplified** web-based system for managing fresh juice orders: customers place orders and pay; admins manage the catalog and order status. Built with **Java Spring Boot**, **MySQL**, and vanilla **HTML/CSS/JavaScript**. Suitable for **school projects** and **junior developers**.

## What’s in this project

- **Guest flow**: Anyone can open the **shop** (no login), see flavors and sizes/prices, add to **cart**, and click **Place order**. At checkout we ask for email, name, phone, password, and delivery date—then we create their account and the order. So customers see the value before signing up.
- **Authentication**: Register (customer), login, logout. Session-based; after login the server remembers who you are.
- **Juice orders**: Catalog (flavors + container types with price). Customer places an order (multiple lines: flavor, container, quantity), sees “My orders”, can cancel if still PENDING or PARTIAL_PAID, and make payments.
- **Payments**: Record payment against a juice order (Cash, Mobile Money, etc.). When 50% or more is paid, order can move to PARTIAL_PAID.
- **Admin**: Manage juice flavors and container types; list all juice orders and update status (e.g. IN_PRODUCTION → READY → DELIVERED); view payments and simple reports.

**Rentals and event services have been removed** to keep the project easy to follow. The codebase is commented so you can see what each part does.

## For learners

- **[LEARNING.md](LEARNING.md)** – Explains project structure, how a request flows (e.g. login → session → place order), and where to start reading the code.
- **Comments** – Java classes and important methods have comments; `application.properties` is commented too.

## Tech stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA, Spring Security (BCrypt for passwords)
- **Database**: MySQL 8
- **Frontend**: HTML, CSS, JavaScript (no frameworks), in `src/main/resources/static/`

## Prerequisites

- **JDK 17+**
- **Maven 3.6+**
- **MySQL 8** (running on `localhost:3306`)

**New to this stack?** See **[SETUP.md](SETUP.md)** for step-by-step setup on **Mac** and **Windows**.

## Quick start

1. **MySQL**: Ensure MySQL is running. Optionally create the database:
   ```bash
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS juicebiz;"
   ```

2. **Config**: Edit `src/main/resources/application.properties` and set your MySQL `username` and `password` if needed.

3. **Run**:
   ```bash
   mvn spring-boot:run
   ```

4. **Browser**: Open **http://localhost:8080**
   - **Admin**: `admin@juicebiz.com` / `admin123`
   - **Customer**: `customer@test.com` / `test123`

On first run, the app creates the tables and seeds one admin, one customer, and sample juice flavors and container types.

## Project structure (short)

- **config/** – Session filter (who can call which API), security (BCrypt), seed data (DataLoader).
- **controller/** – HTTP endpoints (auth, juice, payment, dashboard). **controller/admin/** – admin-only endpoints.
- **dto/** – Request/response shapes (e.g. RegisterRequest, JuiceOrderRequest).
- **entity/** – Database tables: User, JuiceFlavor, ContainerType, JuiceOrder, JuiceOrderItem, Payment.
- **repository/** – Database access (find, save). Spring implements these from the interface.
- **service/** – Business logic (AuthService, JuiceOrderService, PaymentService, DashboardService).

Details and request flow are in **[LEARNING.md](LEARNING.md)**.

## Main API endpoints

- **Auth**: `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/logout`, `GET /api/auth/profile`
- **Juice**: `GET /api/juices/flavors`, `GET /api/juices/containers`, `POST /api/juices/orders`, `GET /api/juices/orders`, `GET /api/juices/orders/{id}`, `PUT /api/juices/orders/{id}/cancel`
- **Payment**: `POST /api/payments`, `GET /api/payments/my-payments`
- **Dashboard**: `GET /api/dashboard/customer`
- **Admin**: `GET|POST|PUT|DELETE /api/admin/juices/flavors`, same for `/containers`; `GET /api/admin/juice-orders`, `PUT /api/admin/juice-orders/{id}/status`; `/api/admin/dashboard`, `/api/admin/payments`, `/api/admin/reports/sales`

Protected routes need a valid session; `/api/admin/*` needs role **ADMIN**.

## Sample data (first run)

- **Users**: admin@juicebiz.com (admin123), customer@test.com (test123)
- **Juice flavors**: Mango, Orange, Pineapple, Mixed Fruit, Apple, Watermelon
- **Containers**: Pouch 250ml GHS 3, Small Bottle 350ml GHS 5, Medium 500ml GHS 7.50, Large 1000ml GHS 12
