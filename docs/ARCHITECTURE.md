# ARES Model Car Shop — System Architecture

ARES Model Car Shop is a full-stack e-commerce and omnichannel platform for diecast model cars, RC vehicles, accessories, and rare-item auctions.

## 1. Repository Layout

```
CarShowroom/
├── backend/                  # Spring Boot 3.3.5 (Java 21) REST API & services
│   ├── src/main/java/com/ares/shop/
│   │   ├── config/           # DataSeeder, WebConfig, OpenApiConfig, interceptors
│   │   ├── model/            # JPA entities & domain enums
│   │   ├── repo/             # Spring Data JPA repositories
│   │   ├── security/         # JWT, rate limiting, Spring Security config
│   │   ├── service/          # Core business logic, mail, OAuth, shipping, AI
│   │   │   ├── bot/          # Omnichannel router, dispatcher, Telegram/Discord/Zalo
│   │   │   └── payment/      # VietQR, MoMo, VNPay, payOS, SePay, Casso, sandboxes
│   │   └── web/              # REST controllers & global exception handler
│   ├── src/main/resources/   # application.properties
│   └── src/test/             # JUnit 5 & MockMvc integration tests
├── frontend/                 # Vue 3 + Vite + Pinia SPA
│   ├── public/images/        # Product & showroom media assets
│   ├── src/
│   │   ├── components/       # Reusable UI & admin components
│   │   ├── composables/      # Client pagination/filtering helpers
│   │   ├── stores/           # Auth, cart, preferences, theme, UI state
│   │   └── views/            # Storefront, checkout, account & admin pages
│   └── tests/                # Vitest unit tests
├── zalo-qr-bridge/           # Node.js QR bridge server for Zalo personal/OA
├── docs/                     # Architecture, API, payment & bot hub documentation
└── database/                 # Database setup notes & scripts
```

---

## 2. Backend Architecture (`com.ares.shop`)

### 2.1 Security & Authentication (`com.ares.shop.security`, `AuthController`, `OAuthService`)

- **Stateless JWT**: `JwtService` signs HMAC-SHA tokens (`jjwt 0.12.6`) embedding `sub` (email), `uid` (user ID), `role`, and `tv` (`tokenVersion`).
- **Token Revocation**: `User.tokenVersion` increments on logout or password change, invalidating previously issued tokens in `JwtFilter`.
- **Rate Limiting**: `AuthRateLimitFilter` protects authentication endpoints from brute-force attempts.
- **Role-Based Access Control**:
  - `USER`: Customer storefront, cart, checkout, personal orders, tickets, auctions.
  - `STAFF`: Store operations and permitted `/api/admin/**` sections via `StaffPermissionInterceptor`.
  - `ADMIN`: Full platform control including staff permissions, appearance reset, background jobs, and bot configuration.
- **OAuth2**: `OAuthService` handles external OAuth callbacks and maps verified users to local JWT sessions.

### 2.2 Domain Entities (`com.ares.shop.model`)

Core entities persisted via Spring Data JPA (MySQL, SQL Server, or H2 in tests):

- **Catalog**: `Product`, `ProductVariant`, `Category`, `Brand`, `FlashSale`, `Banner`, `Promotion`, `Bundle`, `PriceHistory`, `Review`, `Question`, `Lookbook`.
- **Orders & Fulfillment**: `CustomerOrder`, `OrderItem`, `OrderRiskReview`, `ReturnRequest`, `PaymentTransaction`, `WarehouseStock`, `StockNotify`.
- **Customers & Engagement**: `User`, `Address`, `PointTransaction`, `Notification`, `WatchAlert`, `AbandonedCart`, `PreOrder`, `GiftCard`, `MissionClaim`, `UserPref`, `ProductView`, `PasswordResetToken`.
- **Auctions & Support**: `Auction`, `Bid`, `AuctionProxyBid`, `Ticket`, `TicketMessage`, `ChatMessage`, `ChatIntent`, `TradeOffer`, `RcCustomBuild`.
- **Operations & Bots**: `AppSetting`, `AuditLog`, `EmailLog`, `JobRun`, `BotChannelLink`, `BotLog`, `BotMessageLog`, `BotOutboxJob`.

### 2.3 Caching & Read Performance (`PublicCatalogCacheService`)

- `PublicCatalogCacheService` provides an in-memory TTL cache (`ConcurrentHashMap`, bounded at 500 entries) checked **before** opening a read-only `TransactionTemplate`.
- Used by public endpoints (catalog, brands, categories, banners, appearance) to avoid unnecessary database round-trips.
- Mutations in admin controllers call `evictPrefix(...)` or `evictAll()` to keep cached responses fresh.

### 2.4 Asynchronous & Scheduled Services

- `AlertService`: Periodically checks stock/price `WatchAlert` records, `StockNotify` requests, and low-stock thresholds (`LOW_STOCK = 5`).
- `JobService`: Exposes background maintenance tasks (`JOBS`) executable manually by admins via `/api/admin/jobs/{name}/run`.
- `OrderEvents` & `MailService`: Publishes order placement, status transitions, return requests, and ticket updates to trigger email notifications and omnichannel alerts.

### 2.5 Omnichannel Bot Hub (`com.ares.shop.service.bot`, `zalo-qr-bridge/`)

- `BotCommandRouter` processes customer commands and delegates product consultation to `AiConsultantService`.
- `OmnichannelDispatcher` routes outbound order, auction, and low-stock notifications to `TelegramBotClient`, `DiscordBotClient`, and `ZaloBotClient`.
- `zalo-qr-bridge/server.mjs` provides a standalone bridge for QR-based Zalo sessions.

---

## 3. Data Flow Examples

### Checkout & Payment Confirmation

1. Customer selects cart lines in `Checkout.vue` and submits `POST /api/orders`.
2. `OrderService` validates stock, applies promotions/vouchers/gift cards/points, calculates shipping via `CarrierShippingService`, generates a unique `TS` + 14-digit code via `OrderCodes.next(...)`, and persists `CustomerOrder`.
3. For online methods (VietQR, MoMo, VNPay, payOS, ZaloPay, OnePAY), the client initiates payment through `PaymentController`.
4. `PaymentConfirmationService` enforces idempotent `(provider, externalId)` processing after HMAC/API-key verification in `Hmac` and marks the order `PAID` only when `amountReceived >= amountDue(o)`.

### Customer Support & Returns

1. Authenticated customers create tickets via `POST /api/tickets` (`HT...` code) or submit return/refund requests via `POST /api/orders/{code}/returns` within 7 days of `COMPLETED`.
2. Staff reply through `/api/admin/tickets/{id}/reply`, triggering in-app `Notification` records and `OrderEvents.TicketReplied`.

---

## 4. Build, CI & Deployment

- **CI Pipeline (`.github/workflows/ci.yml`)**:
  - `backend` job: Temurin JDK 21 + `mvn -B test package`
  - `frontend` job: Node.js 22 + `npm ci`, `npm run lint`, `npm test`, `npm run build`
- **Containerization**: `backend/Dockerfile`, `frontend/Dockerfile`, and `docker-compose.yml` coordinate multi-service startup alongside `.env.mssql.example`, `.env.payment.sandbox.example`, and `.env.integrations.example`.
