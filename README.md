# JuiceBiz Management System

A web-based business management system for fresh juice production, event equipment rental, and event services (juice stand setup, decoration, buffet). Built with **Java Spring Boot**, **MySQL**, and vanilla **HTML/CSS/JavaScript**.

## Features

- **Authentication**: Register (customer), login, session-based auth, role-based redirect (Admin / Customer)
- **Juice**: Catalog (flavors, container types with price), place multi-item orders, 50% minimum payment, status flow (PENDING → PARTIAL_PAID → IN_PRODUCTION → READY → DELIVERED), cancel from PENDING/PARTIAL_PAID
- **Rentals**: Catalog (products with daily rate and quantity), check availability by date range, place rental orders, cancel from PENDING/CONFIRMED, record damages and penalties (admin)
- **Services**: Catalog (services with base price), admin-managed calendar of available dates, book a service for a date, cancel from PENDING/CONFIRMED
- **Payments**: Make payment against juice/rental/service orders (Cash, Mobile Money, Bank Transfer, Card), 50% minimum to confirm, payment history
- **Dashboards**: Customer (pending count, outstanding balance, recent orders); Admin (orders today, revenue today, pending payments, active rentals, recent orders)
- **Admin**: Manage juice flavors & containers, rental products, services, service calendar; update order/booking status; record rental damages; view payments and reports

## Tech stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA, Spring Security (BCrypt + session)
- **Database**: MySQL 8
- **Frontend**: HTML, CSS, JavaScript (no frameworks), static files served from `/static`

## Prerequisites

- **JDK 17+**
- **Maven 3.6+**
- **MySQL 8** (running on `localhost:3306`)

**New to this stack?** See **[SETUP.md](SETUP.md)** for step-by-step environment setup on **Mac** and **Windows** (installing Java, Maven, MySQL and running the app).

## Setup

1. **MySQL**: Create a database (optional; app can create it if allowed):
   ```bash
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS juicebiz;"
   ```

2. **Configuration**: Edit `src/main/resources/application.properties` if needed:
   - `spring.datasource.url` – JDBC URL (default: `jdbc:mysql://localhost:3306/juicebiz?createDatabaseIfNotExist=true&...`)
   - `spring.datasource.username` / `spring.datasource.password` – your MySQL user/password
   - `server.port` – default 8080

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Open in browser**: `http://localhost:8080`
   - First run seeds an **admin** user and sample catalog (see below).
   - **Admin**: `admin@juicebiz.com` / `admin123`
   - **Customer**: `customer@test.com` / `test123`

## Project structure

```
src/main/java/com/juicebiz/
├── JuiceBizApplication.java
├── config/          # Security, session filter, CORS, data loader
├── controller/      # Auth, juice, rental, service, payment, dashboard
├── controller/admin/  # Admin CRUD and order/booking management
├── dto/             # Request/response DTOs
├── entity/          # JPA entities and enums
├── repository/      # JPA repositories
└── service/         # Business logic
src/main/resources/
├── application.properties
├── schema.sql       # Optional reference schema
├── data.sql         # Optional reference data (actual seed via DataLoader)
└── static/          # Frontend: index.html, login.html, customer/*, admin/*, css/, js/
```

## API overview

- **Auth**: `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/logout`, `GET /api/auth/profile`
- **Juice**: `GET /api/juices/flavors`, `GET /api/juices/containers`, `POST /api/juices/orders`, `GET /api/juices/orders`, `GET /api/juices/orders/{id}`, `PUT /api/juices/orders/{id}/cancel`
- **Rental**: `GET /api/rentals`, `GET /api/rentals/{id}/availability`, `POST /api/rentals/orders`, `GET /api/rentals/orders`, `GET /api/rentals/orders/{id}`, `PUT /api/rentals/orders/{id}/cancel`
- **Service**: `GET /api/services`, `GET /api/services/{id}/available-dates`, `POST /api/services/bookings`, `GET /api/services/bookings`, `GET /api/services/bookings/{id}`, `PUT /api/services/bookings/{id}/cancel`
- **Payment**: `POST /api/payments`, `GET /api/payments/my-payments`
- **Dashboard**: `GET /api/dashboard/customer`
- **Admin**: `/api/admin/juices/flavors`, `/api/admin/juices/containers`, `/api/admin/juice-orders`, `/api/admin/rentals`, `/api/admin/rental-orders`, `/api/admin/services`, `/api/admin/services/{id}/calendar`, `/api/admin/service-bookings`, `/api/admin/payments`, `/api/admin/dashboard`, `/api/admin/reports/sales`, etc.

Protected routes require a valid session; `/api/admin/*` requires role `ADMIN`.

## Sample data (seeded on first run)

- **Users**: admin@juicebiz.com (admin123), customer@test.com (test123)
- **Juice flavors**: Mango, Orange, Pineapple, Mixed Fruit, Apple, Watermelon
- **Containers**: Pouch 250ml GHS 3, Small Bottle 350ml GHS 5, Medium 500ml GHS 7.50, Large 1000ml GHS 12
- **Rentals**: e.g. Artificial Grass 10x10ft GHS 50/day, Canopy Tent GHS 100/day, etc.
- **Services**: Juice Stand Setup GHS 200, Event Decoration GHS 300, Buffet GHS 500, Full Event Package GHS 900
- **Service calendar**: Next 30 days marked available for each service (for demo)

## License

Internal use / as required by your organization.
