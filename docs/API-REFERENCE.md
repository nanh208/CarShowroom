# ARES Toys REST API Reference

Base URL: `/api` (proxied by Vite during development or served by Spring Boot on port `8080`).
Protected endpoints require `Authorization: Bearer <jwt>` issued by `/api/auth/*`.

---

## 1. Authentication & Account

| Method | Path | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/login` | Public | Authenticate with email/password and receive JWT + user profile |
| `POST` | `/api/auth/register` | Public | Register customer account |
| `POST` | `/api/auth/logout` | Auth | Increment `tokenVersion` to revoke active JWTs |
| `GET` | `/api/account/orders` | Auth | List authenticated user's orders (reconciled if pending) |
| `PUT` | `/api/account/profile` | Auth | Update `fullName`, `phone`, `avatarUrl` |
| `PUT` | `/api/account/password` | Auth | Change password, increment `tokenVersion`, return fresh token |
| `GET` | `/api/account/addresses` | Auth | List saved shipping addresses |
| `POST` | `/api/account/addresses` | Auth | Create shipping address (first address defaults to `isDefault=true`) |
| `PUT` | `/api/account/addresses/{id}` | Auth | Update owned address |
| `DELETE` | `/api/account/addresses/{id}` | Auth | Delete owned address |
| `GET` | `/api/account/points` | Auth | Fetch loyalty tier, total spent, and point history |
| `GET` | `/api/account/prefs` | Auth | Load server-synced `compare`, `wishlist`, and `dashWidgets` |
| `PUT` | `/api/account/prefs/{key}` | Auth | Save `compare` (max 3 IDs), `wishlist` (max 50 IDs), or `dashWidgets` |
| `GET` | `/api/account/viewed` | Auth | List up to 20 recently viewed active products |
| `POST` | `/api/account/viewed/{productId}` | Auth | Record product view (caps stored history at 30 entries) |
| `DELETE` | `/api/account/viewed` | Auth | Clear recently viewed history |

---

## 2. Public Catalog, Appearance & Auctions

| Method | Path | Access | Description |
|---|---|---|---|
| `GET` | `/api/products` | Public | Paginated product listing with search, category, brand, scale, age, price filters |
| `GET` | `/api/products/{id}` | Public | Product detail, variants, flash-sale schedule |
| `GET` | `/api/categories` | Public | List active product categories |
| `GET` | `/api/brands` | Public | List active brands |
| `GET` | `/api/options` | Public | Catalog filter metadata (`scales`, `ages`, `cities`, thresholds) |
| `GET` | `/api/banners` | Public | Storefront hero and promotional banners |
| `GET` | `/api/promotions` | Public | Active voucher/promotion campaigns |
| `GET` | `/api/flash-sales` | Public | Active and upcoming flash-sale entries |
| `GET` | `/api/public/appearance` | Public | Global theme `mode`, `fontScale`, `density`, `bgImage`, `effectiveHoliday` |
| `GET` | `/api/auctions` | Public | List scheduled, live, and ended auctions |

---

## 3. Orders, Payments & Support

| Method | Path | Access | Description |
|---|---|---|---|
| `POST` | `/api/orders` | Auth | Place a new order (`OrderService.place`) |
| `GET` | `/api/orders/{code}` | Owner / Staff | Fetch order details, return requests, and `bankInfo` QR metadata |
| `POST` | `/api/orders/{code}/cancel` | Owner / Staff | Cancel eligible order with optional `reason` |
| `POST` | `/api/orders/{code}/payment-method` | Owner / Staff | Switch payment method on unpaid `PENDING`/`CONFIRMED` orders |
| `POST` | `/api/orders/{code}/returns` | Owner / Staff | Submit return/refund request within 7 days of `COMPLETED` |
| `GET` | `/api/tickets` | Auth | List current user's support tickets |
| `POST` | `/api/tickets` | Auth | Create support ticket (`HT...` code, subject + ≥10 char content) |
| `GET` | `/api/tickets/{code}` | Owner / Staff | Get ticket details and messages |
| `POST` | `/api/tickets/{code}/reply` | Owner / Staff | Customer reply or close ticket (`status: "CLOSED"`) |
| `GET` | `/api/chat/{session}` | Public | Poll live chat messages (`after` ID cursor) |
| `POST` | `/api/chat/{session}` | Public | Send customer chat message (auto-greets on first message) |

---

## 4. Admin & Staff Operations

All `/api/admin/**` routes require `STAFF` or `ADMIN` role; certain endpoints (jobs, appearance reset, bot management) are restricted to `ADMIN`.

| Method | Path | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/search?q=...` | Staff/Admin | Unified search across `#orders`, `@customers`, `SKU:products`, `HT` tickets, and auctions |
| `GET` | `/api/admin/orders/{id}` | Staff/Admin | Inspect order (with pending gateway reconciliation) |
| `PATCH` | `/api/admin/orders/{id}/status` | Staff/Admin | Advance workflow (`PENDING → CONFIRMED → SHIPPING → COMPLETED` or `CANCELLED`) |
| `GET` | `/api/admin/tickets` | Staff/Admin | List tickets filtered by optional `status` |
| `POST` | `/api/admin/tickets/{id}/reply` | Staff/Admin | Post staff reply (`CSKH ...`) and update ticket status |
| `GET` | `/api/admin/chat/sessions` | Staff/Admin | List customer live-chat sessions with waiting status |
| `POST` | `/api/admin/chat/{session}` | Staff/Admin | Reply to a live-chat session |
| `GET` | `/api/admin/jobs` | Admin | List scheduled job definitions and recent `JobRun` records |
| `POST` | `/api/admin/jobs/{name}/run` | Admin | Trigger a named background job manually |
| `DELETE` | `/api/admin/appearance` | Admin | Reset global appearance settings to defaults |

---

## 5. Error Format (`ErrorHandler` & `ApiException`)

Business validation errors throw `ApiException(HttpStatus, message)`, returning structured JSON with the HTTP status code and localized message (`bad` → `400`, `notFound` → `404`, `FORBIDDEN` → `403`, `GONE` → `410`).
