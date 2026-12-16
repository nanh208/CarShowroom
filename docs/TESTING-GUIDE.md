# Testing & Quality Assurance Guide

This guide summarizes the automated test suites, lint checks, and CI gates configured for **ARES Model Car Shop**.

---

## 1. CI Pipeline (`.github/workflows/ci.yml`)

Every push or pull request targeting `main`, `master`, or `feature/*` triggers two parallel jobs:

1. **`backend`** (`ubuntu-latest`, Temurin JDK 21):
   - Runs `mvn -B test package` inside `backend/`.
   - Executes all JUnit 5 unit and Spring Boot `@SpringBootTest` + `MockMvc` integration tests under `backend/src/test/` with the `test` profile (`H2` in-memory database).
2. **`frontend`** (`ubuntu-latest`, Node.js 22):
   - Runs `npm ci` inside `frontend/`.
   - Executes `npm run lint` (`eslint src`), `npm test` (`vitest run`), and `npm run build` (`vite build`).

---

## 2. Frontend Test Suites (`frontend/tests/`)

| File | Scope |
|---|---|
| `frontend-core.test.js` | Core flash countdown, cart selection, saved cart restore, auth logout & `apiPending` |
| `format-and-cart.test.js` | Currency/date/place formatters, `FAQS` dataset, `addById` variant/flash logic, `useProductGallery`, countdown & saved-cart edge cases |
| `stores-and-router.test.js` | `usePrefs` wishlist/compare/recent/sync, `theme.js`, `ui.js`, `usePaged`, `api.js` SWR cache & 401 handling, `router.js` auth/admin guards |

### Running Locally

```bash
cd frontend
npm test
npm run lint
npm run build
npm run check:scripts
```

---

## 3. Backend Test Suites (`backend/src/test/java/com/ares/shop/`)

### Unit Tests (No Spring Context Required)

- `JwtServiceTest` — Token generation and claim parsing.
- `config/OrderCodesTest` & `service/OrderCodesAndCacheTest` — Order code uniqueness, prefix checks, `PublicCatalogCacheService` TTL/eviction, `ApiException` statuses.
- `payment/SignatureVerificationTest` & `payment/PaymentPropsAndHmacTest` — `Hmac` SHA-256/SHA-512 constant-time comparison and `PaymentProps` VietQR / gateway readiness flags.
- `service/CarrierShippingServiceTest` — Vietnamese address normalization, Hải Phòng/HCM/province distances, fee tiers, hazardous surcharges, and ETA bounds.
- `model/EnumsAndAuctionTest` — Domain enum counts and `Auction` status/next-minimum-bid logic.

### Integration Tests (`@SpringBootTest` + `MockMvc` + `test` Profile)

- `ShopApplicationTests` — Application context startup smoke test.
- `CatalogApiTest` & `web/CatalogAndAdminFilterTest` — Public `/api/products`, `/api/brands`, `/api/categories`, `/api/promotions/check`, and staff admin endpoints.
- `WhiteBoxSecurityAndBoundaryTest` — Input sanitization, malformed JSON handling, and boundary security checks.
- `web/PublicAndAuthEndpointsTest` — Public endpoints, `401 Unauthorized` enforcement, `403 Forbidden` role boundaries (`USER` vs `STAFF` vs `ADMIN`), and `/api/account/prefs`.
- `web/OrderAndSupportFlowTest` — Support ticket creation/isolation/staff reply/close, live-chat auto-greeting, and address creation.
- `payment/PaymentWebhookIntegrationTest`, `payment/SandboxGatewayIntegrationTest`, `payment/VnPayChannelTest` — Payment webhook & channel flows.
- `service/BotHubIntegrationTest`, `service/MailDeliveryTest`, `service/OAuthServiceTest` — Bot hub, mail, and OAuth integration coverage.
