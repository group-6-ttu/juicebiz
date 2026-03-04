# JuiceBiz – Learning guide for junior developers

This document explains how the project is structured, how a request flows, and what each part does. We use **layman scenarios** (real-world examples) so you can relate the tech to everyday situations. Use it to navigate the codebase and onboard the rest of the team.

---

## Table of contents

1. [What the app does (simplified)](#what-the-app-does-simplified)
2. [Layman scenarios: how it feels to use JuiceBiz](#layman-scenarios-how-it-feels-to-use-juicebiz)
3. [Project structure (backend)](#project-structure-backend)
4. [How a request flows (step by step)](#how-a-request-flows-step-by-step)
5. [Important concepts (explained simply)](#important-concepts-explained-simply)
6. [Order status flow (juice)](#order-status-flow-juice)
7. [Emails: when we send what](#emails-when-we-send-what)
8. [Frontend (static pages and JS)](#frontend-static-pages-and-js)
9. [Where to start reading code](#where-to-start-reading-code)
10. [Glossary](#glossary)

---

## What the app does (simplified)

- **Guests** can open the **shop** (no login), see flavors and container sizes/prices, add items to a **cart** (stored in the browser). When they click **Place order**, they go to **checkout** where we ask for email, name, phone, password, and delivery date. We then create their account (or log them in if the email already exists) and create the order. So customers see the value of the system before signing up.
- **Logged-in customers** can use the dashboard, place orders from “Place order”, see “My orders”, and make payments.
- **Admins** can manage the catalog (add/edit juice flavors and container types), see all juice orders, update order status (e.g. PENDING → IN_PRODUCTION → DELIVERED), and see payments.

There is **only one order type**: juice orders. Rentals and services were removed to keep the project simple.

---

## Layman scenarios: how it feels to use JuiceBiz

Think of these as short stories that match what the app does.

### Scenario 1: Kofi visits the shop for the first time (guest)

- Kofi opens the website. He is **not logged in** (guest).
- He sees the **shop**: list of juice flavors (Mango, Orange, etc.) and container sizes (Pouch, Small Bottle, etc.) with prices.
- He adds “10 × Mango in Small Bottle” and “5 × Orange in Pouch” to his **cart**. The cart lives in his browser (like a shopping list on his phone) until he places the order.
- He clicks **Place order** and is taken to **checkout**. There we ask: email, full name, phone, password, delivery date.
- He fills the form and submits. The system:
  - **Registers** him (creates an account with that email and password) or **logs him in** if that email already exists.
  - **Creates the order** (saves his cart as a real order in the database).
  - Sends him a **welcome email** (if first-time) and an **order confirmation** email saying “pay at least 50% before we start work”.
- Kofi can now log in later and see “My orders” and make payments. The **response** comes back quickly; emails are sent in the **background** so the page doesn’t wait for the mail server.

**Tech takeaway:** Public paths (e.g. flavors, containers, register, login) don’t require a session. Checkout calls register/login then create order; the session is created at login so later requests know “this is Kofi”.

---

### Scenario 2: Ama logs in and pays half (customer)

- Ama already has an account. She goes to **Login**, enters email and password.
- The server checks the password (using **BCrypt**; we never store the raw password). If it matches, we put her **userId** and **role** (CUSTOMER) in the **session** and send back a success. The browser stores a **session cookie** (like a VIP pass) so every later request sends it.
- Ama opens **My orders**, clicks one order, and clicks **Pay**. She enters amount, payment method, and optional reference. She pays 50% of the order total.
- The server:
  - Saves the **payment** and updates the order’s **amount_paid**.
  - If this is the first time the order has reached **at least 50% paid**, the order status becomes **PARTIAL_PAID**.
  - Sends **emails**: to admins (“work should begin”) and to Ama (“we’ve received at least 50%, work will start soon”). The exact email text depends on the **order status** (e.g. if the order was already READY, we don’t say “work will start soon”).

**Tech takeaway:** SessionFilter runs before API calls: it checks the session for `userId` and, for `/api/admin/*`, for role ADMIN. Payment logic and email copy live in **services**; the **controller** only receives the request and returns the response.

---

### Scenario 3: Admin updates order status (admin)

- An admin (e.g. Admin User) logs in. The session stores **role = ADMIN**.
- In **Admin → Juice orders**, the admin sees all orders. She opens one order and changes status from **PARTIAL_PAID** to **IN_PRODUCTION** (we’re making the juice).
- The server:
  - Validates the transition (e.g. you can’t go to DELIVERED if not fully paid).
  - Saves the new status.
  - Sends the **customer** an email: “Your order #X is now in production.”
- Later she sets status to **READY**. The server sends the customer either “Your order is ready and is being delivered” (if fully paid) or “Your order is ready; please complete payment before delivery.”
- When the order is delivered, she sets status to **DELIVERED**. The customer gets a “Thank you” email.

**Tech takeaway:** Only **ADMIN** can call `/api/admin/*`. Status changes trigger **status-based emails**; payment-related emails (when customer pays) use **order status** to choose the right wording so we never say “work will start soon” for an order that’s already ready.

---

### Scenario 4: Why we send emails asynchronously

- When Kofi places an order, we want to show “Order placed!” quickly. Sending emails (welcome, order created) can take a few seconds (SMTP, network).
- So we send emails **asynchronously**: the request returns immediately, and the actual “send email” runs in a **background thread**. Kofi sees the success message right away; the emails arrive a bit later.

**Tech takeaway:** In the code, notification methods in **EmailService** are marked with **@Async**. Spring runs them in a separate thread so the HTTP response doesn’t wait for the mail server.

---

## Project structure (backend)

```
src/main/java/com/juicebiz/
├── JuiceBizApplication.java     ← Entry point; Spring Boot starts here. @EnableAsync turns on async email.
├── config/                      ← How the app behaves (security, session, CORS, seed data).
│   ├── DataLoader.java          ← Creates first admin + customer + catalog when DB is empty.
│   ├── SecurityConfig.java      ← BCrypt for passwords; allows all URLs (we use SessionFilter for auth).
│   ├── SessionFilter.java       ← Checks session before /api/* and admin role for /api/admin/*.
│   └── WebConfig.java           ← Registers SessionFilter and CORS so frontend can call API.
├── controller/                  ← HTTP endpoints (what the frontend calls).
│   ├── AuthController.java     ← POST register, login, logout; GET profile.
│   ├── JuiceController.java    ← GET flavors/containers; POST/GET orders; PUT cancel.
│   ├── PaymentController.java  ← POST payment; GET my-payments.
│   ├── DashboardController.java ← GET customer dashboard summary.
│   └── admin/                   ← Admin-only endpoints (SessionFilter checks role).
│       ├── AdminJuiceController.java      ← CRUD for flavors and containers.
│       ├── AdminJuiceOrderController.java ← List orders; update status.
│       ├── AdminDashboardController.java  ← Admin summary.
│       ├── AdminPaymentController.java   ← List all payments.
│       └── AdminReportsController.java   ← Sales report; order counts by status.
├── dto/                         ← Request/response shapes (what the frontend sends and receives).
├── entity/                      ← Database tables (one class ≈ one table).
├── repository/                  ← Access to database (find, save, custom queries).
└── service/                     ← Business logic (validation, calculations, emails).
    ├── AuthService.java
    ├── JuiceOrderService.java
    ├── PaymentService.java
    ├── DashboardService.java
    └── EmailService.java        ← All notification emails; methods are @Async.
```

---

## How a request flows (step by step)

### Example 1: Customer places a juice order

1. **Browser** sends `POST /api/juices/orders` with body `{ items: [...], deliveryDate: "2025-03-01" }` and the session cookie.
2. **CORS filter** runs first (allows the frontend origin and credentials).
3. **SessionFilter** runs: path is `/api/juices/orders`, not public → check session. No `userId` → 401. OK → continue.
4. **JuiceController** `createOrder()` runs: gets `userId` from session, calls `JuiceOrderService.create(userId, req)`.
5. **JuiceOrderService** validates each item (flavor and container exist and are active), computes total (container price × quantity per line), creates **JuiceOrder** and **JuiceOrderItem** entities, saves via repositories. Optionally triggers **AuthService** (welcome email) and **EmailService** (order-created emails); those run **async**.
6. **Controller** returns the saved order (JSON) to the frontend.

### Example 2: Login

1. **Browser** sends `POST /api/auth/login` with `{ email, password }`. This path is **public** (no session required).
2. **AuthController** calls `AuthService.login(req)`. AuthService loads user by email, checks password with BCrypt, returns user.
3. **AuthController** puts `userId` and `role` in the **session**, then returns `{ user, redirect: "..." }`.
4. Later requests send the session cookie so the backend knows who is logged in.

### Example 3: Admin updates order status

1. **Browser** sends `PUT /api/admin/juice-orders/123/status` with `{ "status": "IN_PRODUCTION" }` and session cookie.
2. **SessionFilter**: path is `/api/admin/*` → must have session and **role = ADMIN**. Otherwise 403.
3. **AdminJuiceOrderController** calls `JuiceOrderService.updateStatusForAdmin(orderId, newStatus)`.
4. **JuiceOrderService** validates (e.g. can’t set DELIVERED if not fully paid), updates order, then calls **EmailService** (e.g. `sendStatusInProduction`) — again **async**.
5. Controller returns the updated order (JSON).

---

## Important concepts (explained simply)

- **Entity** – A Java class that maps to a **database table** (e.g. `User`, `JuiceOrder`). We use JPA annotations: `@Entity`, `@Table`, `@Column`, `@ManyToOne`, etc. Think of it as “one row in a spreadsheet” described as a Java object.
- **Repository** – An **interface** that extends `JpaRepository<Entity, IdType>`. Spring implements it for us. Method names like `findByIsActiveTrue()` generate the SQL. We don’t write SQL by hand for simple lookups.
- **Service** – A class with `@Service` that contains **business logic** (rules, calculations, when to send emails). Controllers call services; services call repositories. This keeps controllers thin and logic in one place.
- **Controller** – A class with `@RestController` and `@RequestMapping`. Each method is an **endpoint** (e.g. `@GetMapping("/orders")`). It receives the HTTP request, gets `userId` from session if needed, calls a service, returns a response (usually JSON).
- **Session** – After login we store `userId` and `role` in the server **session**. The browser gets a cookie (JSESSIONID). Every later request sends that cookie so we know **who** is calling. Like a wristband at an event that says “this is Kofi, customer.”
- **DTO (Data Transfer Object)** – A simple class that describes **what the frontend sends or receives** (e.g. `LoginRequest`, `JuiceOrderResponse`). We don’t expose internal entities directly; we map to DTOs so the API contract is clear and we don’t leak sensitive fields.
- **Async** – A method marked with `@Async` runs in a **different thread**. The caller gets control back immediately. We use it for sending emails so the HTTP response doesn’t wait for the mail server.

---

## Order status flow (juice)

```
PENDING → PARTIAL_PAID → IN_PRODUCTION → READY → DELIVERED
   ↓            ↓
   └── CANCELLED (customer can cancel only in PENDING or PARTIAL_PAID)
```

- **PENDING** – Order just created; no or less than 50% paid.
- **PARTIAL_PAID** – At least 50% paid; we can start production.
- **IN_PRODUCTION** – Admin has marked that we’re making the juice.
- **READY** – Ready for delivery; customer may need to complete payment.
- **DELIVERED** – Done.
- **CANCELLED** – Only the customer can cancel, and only when status is PENDING or PARTIAL_PAID.

When the customer pays and reaches at least 50%, the system may set status to PARTIAL_PAID (if it was PENDING). Only the customer can cancel; the admin updates the other statuses.

---

## Emails: when we send what

- **Welcome** – When a new account is created (e.g. at checkout). Async.
- **Order created** – Customer: “Pay at least 50% before we start.” Admins: “New order #X” (CC). Async.
- **Payment received (50%+)** – Copy depends on **order status**:
  - **PENDING / PARTIAL_PAID**: Customer: “We’ve received at least 50%, work will start soon.” Admins: “Work should begin.”
  - **IN_PRODUCTION**: Customer: “Payment received; order is in production.” Admins: “Payment received; order in production.”
  - **READY / DELIVERED**: Customer: “Thank you for your payment; your order is ready” or similar. Admins: “Payment received; order ready/delivered.”
- **Status: IN_PRODUCTION** – Customer: “Your order is now in production.”
- **Status: READY** – Customer: either “Ready and being delivered” (if paid in full) or “Ready; please complete payment before delivery.”
- **Status: DELIVERED** – Customer: “Thank you, delivered.”

All notification methods in **EmailService** are **@Async** so the API responds quickly.

---

## Frontend (static)

- **Location**: `src/main/resources/static/`
- **index.html** – If logged in → dashboard. If guest → **shop.html**.
- **shop.html** – Public: lists flavors and containers. Cart in **localStorage** (js/cart.js). “Place order” → checkout.
- **cart.html** – View/edit cart, then “Place order” → checkout.
- **checkout.html** – Asks for email, name, phone, password, delivery date. Submits: register (or login if email exists), then create order, then clear cart and show success.
- **login.html, register.html** – For existing users or classic sign-up.
- **customer/** – Dashboard, place order, my orders, order detail (pay button), payments.
- **admin/** – Dashboard, juice orders (update status), catalog (flavors + containers), payments list.
- **js/api.js** – Helpers: `get()`, `post()`, `put()`, `ensureAuth()`, `ensureAdmin()`. All API calls use `credentials: 'include'` so the session cookie is sent.
- **js/cart.js** – Cart in localStorage: `cartGet()`, `cartAdd()`, `cartRemove()`, `cartToOrderItems()`, `renderCart()`.

---

## Where to start reading code

1. **Auth**: `AuthController` → `AuthService` → `UserRepository`, and `User` entity.
2. **Place order**: `JuiceController.createOrder()` → `JuiceOrderService.create()` → `JuiceOrder` + `JuiceOrderItem` entities and repositories.
3. **Session**: `SessionFilter.doFilterInternal()` to see how we allow or block requests.
4. **Seed data**: `DataLoader.loadData()` to see how the first admin, customer, and catalog are created.
5. **Emails**: `EmailService` – each public method is one notification type; all are `@Async`. Callers are AuthService, JuiceOrderService, PaymentService.

If something is unclear, search for the endpoint (e.g. `POST /api/juices/orders`) in the controllers, then follow the service and repository calls.

---

## Glossary

| Term        | Meaning |
|------------|--------|
| **API**    | Endpoints the frontend calls (e.g. POST /api/auth/login). Returns JSON. |
| **Session**| Server-side storage for “who is this user?” after login. Browser gets a cookie that references it. |
| **Cookie** | Small piece of data the browser sends with every request to the same site (e.g. JSESSIONID). |
| **BCrypt** | Algorithm to hash passwords. We never store the real password; we only check “does this input match the hash?” |
| **CORS**   | Rules that allow the frontend (e.g. http://localhost:8080) to call the API. Without it, the browser blocks the request. |
| **Filter** | Code that runs **before** the controller for every request. We use it for session and admin checks. |
| **Async**  | Run in the background; the caller doesn’t wait. We use it for sending emails. |
| **Entity** | Java class = database table. |
| **Repository** | Interface to read/write entities (Spring generates implementation). |
| **Service** | Class that holds business logic; called by controllers. |
| **DTO**    | Object that describes request or response data (e.g. LoginRequest, JuiceOrderResponse). |

---

*End of Learning guide. For environment setup (Java, Maven, MySQL, Gmail), see **SETUP.md**.*
