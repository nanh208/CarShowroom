# Database, Environment & Deployment Configuration

## 1. Database Profiles

The Spring Boot backend supports three database targets configured in `backend/pom.xml` and `backend/src/main/resources/application.properties`:

| Environment | Driver / Dependency | Notes |
|---|---|---|
| Local / CI Tests (`test` profile) | `com.h2database:h2` (`test` scope) | In-memory H2 configured in `backend/src/test/resources/application-test.properties` |
| MySQL | `com.mysql:mysql-connector-j` | Standard relational storage for local/Docker setups |
| Microsoft SQL Server | `com.microsoft.sqlserver:mssql-jdbc` | Supported via `.env.mssql.example` |

`DataSeeder` populates initial users (`admin@ares.vn`, `staff@ares.vn`, `khach@ares.vn`, `tran.binh@ares.vn`), categories, products, promotions, flash sales, banners, auctions, reviews, and sample orders when the corresponding tables are empty.

---

## 2. Core Environment Variables

Reference templates at the repository root:

- `.env.mssql.example` — SQL Server JDBC URL, username, and password variables.
- `.env.payment.sandbox.example` — Payment gateway sandbox flags and keys (`MOMO_*`, `VNPAY_*`, `PAYOS_*`, `SEPAY_*`, `CASSO_*`, VietQR bank BIN/account).
- `.env.integrations.example` — External OAuth, SMTP mail, and bot integration tokens.

### Key Application Properties

| Property | Purpose |
|---|---|
| `app.frontend-url` | Primary frontend origin for CORS and payment return redirects |
| `app.frontend-origins` | Comma-separated additional allowed CORS origins |
| `app.jwt.secret` | HMAC-SHA signing secret (≥ 32 characters) |
| `app.jwt.expiration-ms` | Token lifetime in milliseconds |
| `app.cache.public.enabled` | Enables/disables `PublicCatalogCacheService` (default `true`) |
| `app.payment.public-base-url` | Public backend base URL used in gateway IPN callbacks |

---

## 3. Local Development Scripts

Root Windows batch helpers:

- `RUN_BACKEND.bat` — Starts the Spring Boot API server.
- `RUN_FRONTEND.bat` — Starts the Vite frontend development server.
- `RUN_ALL.bat` — Launches both backend and frontend concurrently.

Manual verification commands:

```bash
# Backend tests & package
cd backend
mvn -B test package

# Frontend lint, unit tests & production build
cd frontend
npm ci
npm run lint
npm test
npm run build
```

---

## 4. Docker & Multi-Service Compose (`docker-compose.yml`)

The repository includes `backend/Dockerfile`, `frontend/Dockerfile`, and `docker-compose.yml` to build and run the API, SPA, and supporting services together. Static assets in `frontend/dist/` are served alongside `/api` proxying to the Spring Boot backend on port `8080`.
