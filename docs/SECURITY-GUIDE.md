# Security & Access Control Guide

This guide documents authentication, authorization, rate limiting, and input sanitization in **ARES Model Car Shop**.

---

## 1. Stateless JWT Architecture (`JwtService`, `JwtFilter`)

- **Signing Algorithm**: HMAC-SHA (`Keys.hmacShaKeyFor`) configured with `app.jwt.secret` (minimum 32 bytes) and `app.jwt.expiration-ms`.
- **Claims Embedded in Every Token**:
  - `sub`: User's email address
  - `uid`: Numeric `User.id`
  - `role`: `USER`, `STAFF`, or `ADMIN`
  - `tv`: `JwtService.tokenVersion(user)` (defaults to `0` when `null`)
- **Immediate Revocation**:
  - `POST /api/auth/logout` and `PUT /api/account/password` increment `User.tokenVersion`.
  - `JwtFilter` compares the token's `tv` claim against the user's current `tokenVersion` in the database, rejecting older tokens even before `exp` elapses.

---

## 2. Endpoint Authorization Matrix (`SecurityConfig`)

`SecurityConfig.chain(...)` configures stateless sessions (`SessionCreationPolicy.STATELESS`), disables CSRF for header-borne JWTs, and returns `401 Unauthorized` via `HttpStatusEntryPoint` for unauthenticated requests to protected routes.

| Route Pattern | Access Rule |
|---|---|
| `/api/auth/refresh`, `/api/auth/verify-email/**` | `authenticated()` |
| `/api/auth/**`, `/api/public/**`, `/api/chat/**`, `/api/newsletter` | `permitAll()` |
| `GET /api/products/**`, `/api/auctions/**`, `/api/brands/**`, `/api/promotions/**`, `/api/options`, `/api/categories`, `/api/flash-sales`, `/api/banners`, `/api/shipping/**`, `/api/warranty` | `permitAll()` |
| `POST /api/promotions/check` | `permitAll()` |
| `/api/payment/webhook/**`, `/api/payment/momo/ipn`, `/api/payment/vnpay/ipn`, `/api/payment/*/return`, `/api/payment/status/**`, `/api/payment/config` | `permitAll()` (verified by HMAC/API key) |
| `/api/admin/hr/manage/**`, `/api/admin/permissions/**`, `/api/admin/jobs/**`, `/api/admin/appearance/**`, `/api/admin/media-layout/**`, `/api/admin/staff/**`, `/api/admin/reports/**`, `/api/admin/audit`, `/api/admin/bots/**` | `hasRole("ADMIN")` |
| `/api/admin/**` | `hasAnyRole("ADMIN", "STAFF")` |
| All other `/api/**` routes | `authenticated()` |

---

## 3. Rate Limiting & Staff Permission Interceptor

- **`AuthRateLimitFilter`**: Throttles repeated authentication attempts to mitigate credential stuffing and brute-force attacks.
- **`StaffPermissionInterceptor`**: Enforces granular per-section access for `STAFF` accounts across `/api/admin/**` modules (`orders`, `products`, `promotions`, `customers`, `auctions`, `inventory`, `returns`, `tickets`, `analytics`, `catalog`, `bots`).

---

## 4. CORS & Browser Security Headers

- **Frame Options**: `sameOrigin()`
- **Referrer Policy**: `STRICT_ORIGIN_WHEN_CROSS_ORIGIN`
- **CORS Origins**: Allows `app.frontend-url` (plus local Vite ports `4173`, `5173`, `5174`, `5176`, `5177` when running on `http://localhost:5173`) and explicit origins in `app.frontend-origins` (wildcard `*` entries are ignored).

---

## 5. Input Sanitization & Error Handling (`ErrorHandler`)

- Malformed JSON payloads and invalid enum values return `400 Bad Request` without leaking internal Jackson or Java class names (`WhiteBoxSecurityAndBoundaryTest`).
- Ownership checks in `OrderController` (`own(code)`), `AccountController` (`own(id)`), and `SupportController` (`own(code)`) restrict `USER` accounts to their own records while permitting `STAFF`/`ADMIN` access.
- Upload URLs and appearance background URLs are validated to allow only `/uploads/`, `/images/`, or `https://` URLs up to `500` characters.
