# Troubleshooting & Operations FAQ

Common diagnostic checks for local development, CI, authentication, and payment webhooks.

---

## 1. Frontend Issues

### 401 Redirect Loop on `/login`
- **Cause**: Expired or revoked `token` in `localStorage`.
- **Behavior (`api.js`)**: Any `401` response removes `token`; if not already on `/login`, it clears `user` and navigates to `/login?expired=1`.
- **Fix**: Clear `localStorage.removeItem('token')` and sign in again. Note that changing password (`PUT /api/account/password`) or calling `POST /api/auth/logout` increments `User.tokenVersion`, intentionally invalidating older JWTs.

### Stale Public Catalog Data After Admin Edits
- **Cause**: `api.js` caches public `GET` routes in `MEM_CACHE` and `sessionStorage` (`ares_swr_*`) for `20s`.
- **Fix**: Non-`GET` calls automatically invoke `invalidateApiCache()` and broadcast `'invalidate'` via `BroadcastChannel('ares-api-sync')`. Pass `{ cache: false }` to `api.get(...)` when forcing a fresh fetch.

### Vitest Fails with `document is not defined` or `localStorage is not defined`
- **Cause**: Vitest runs in `node` environment without `jsdom`.
- **Fix**: Mock `globalThis.localStorage`, `globalThis.sessionStorage`, `globalThis.document`, `globalThis.window`, and `globalThis.location` in `beforeEach` before dynamically importing modules (`await import('../src/...')`).

---

## 2. Backend & Security Issues

### CORS Errors from Vite Dev Server
- **Cause**: Frontend running on an unlisted port.
- **Check (`SecurityConfig`)**: When `app.frontend-url` is `http://localhost:5173`, `SecurityConfig` automatically allows `4173`, `5174`, `5176`, `5177` on both `localhost` and `127.0.0.1`. Add any custom origin to `app.frontend-origins`.

### `403 Forbidden` on `/api/admin/**`
- **Cause**: Account has `USER` role, or a `STAFF` user accesses an `ADMIN`-only route (`/api/admin/jobs/**`, `/api/admin/appearance/**`, `/api/admin/bots/**`, `/api/admin/staff/**`, `/api/admin/audit`).
- **Fix**: Verify the user's `role` in `User` and staff section grants in `StaffPermissionInterceptor`.

### `OrderCodes.next` Throws `IllegalArgumentException`
- **Cause**: Prefix passed to `OrderCodes.next(prefix, exists)` was not `"TS"` or `"AU"`.
- **Fix**: Storefront orders must use `"TS"` and auction orders must use `"AU"`.

---

## 3. Payment & Webhook Verification

### VietQR Image URL Is Empty
- **Check (`PaymentProps.bankConfigured()`)**: Ensure `app.payment.bank.enabled=true`, `bankBin`, and `bankAccountNo` are all non-blank.

### Webhook Returns `DUPLICATE` or `UNDERPAID`
- **`DUPLICATE`**: Expected idempotency guard in `PaymentConfirmationService` when `(provider, externalId)` was already processed.
- **`UNDERPAID`**: Received transfer amount was less than `PaymentConfirmationService.amountDue(order)`.

### Switching Payment Method Rejected
- **Check (`OrderController.switchPaymentMethod`)**: Switching is blocked if `paymentStatus == PAID`, `paidAmount > 0`, `status` is beyond `CONFIRMED`, or the order uses `INSTALLMENT`.
