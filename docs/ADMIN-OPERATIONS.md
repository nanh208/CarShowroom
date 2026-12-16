# Admin & Staff Operations Guide

This guide covers role-based access, order lifecycle controls, inventory alerts, search prefixes, and scheduled maintenance in the ARES Toys backend.

---

## 1. Role Hierarchy & Staff Permissions (`SecurityConfig`, `StaffPermissionInterceptor`)

| Role | Scope |
|---|---|
| `USER` | Storefront browsing, cart, checkout, personal orders, addresses, tickets, auctions |
| `STAFF` | Operational `/api/admin/**` routes permitted by `StaffPermissionInterceptor` |
| `ADMIN` | Full access including `/api/admin/staff/**`, `/api/admin/permissions/**`, `/api/admin/jobs/**`, `/api/admin/appearance/**`, `/api/admin/reports/**`, `/api/admin/audit`, `/api/admin/bots/**` |

Default staff permission sections configured in `AdminController`:
`orders`, `products`, `promotions`, `customers`, `auctions`, `inventory`, `returns`, `tickets`, `analytics`, `catalog`, `bots`.

---

## 2. Unified Admin Search (`AdminSearchController`)

Endpoint: `GET /api/admin/search?q=<query>`

### Prefix Shortcuts

| Prefix | Target | Behavior |
|---|---|---|
| `#<code>` | Orders | Limits to orders matching `code`, `buyerName`, `phone`, or `email` |
| `@<query>` | Customers | Limits to `USER` accounts matching `fullName`, `email`, or `phone` |
| `SKU:<term>` | Products | Limits to products matching `name`, `sku`, or `brand.name` |
| `HT<term>` | Tickets | Limits to support tickets matching `code` or `subject` |
| *(no prefix)* | All groups | Searches orders, products, customers, tickets, and auctions (up to 5 each) |

Empty queries return empty lists for all five result keys without querying repositories.

---

## 3. Order Status Workflow (`AdminController.FLOW`)

Allowed transitions enforced by `PATCH /api/admin/orders/{id}/status`:

```
PENDING ──▶ CONFIRMED ──▶ SHIPPING ──▶ COMPLETED
   │            │             │
   └────────────┴─────────────┴──────▶ CANCELLED
```

- `COMPLETED` and `CANCELLED` and `RETURNED` are terminal states in `FLOW`.
- Transitioning an online-payment order (non-`COD`) to `COMPLETED` triggers `GatewayReconciliationService.reconcileIfPending(o)` (when enabled) and rejects the transition with `400 Bad Request` if `paymentStatus != PAID`.
- Transitioning to `CANCELLED` invokes `OrderService.cancel(o, reason)` and publishes `OrderEvents.OrderStatusChanged`.

---

## 4. Automated Stock & Price Alerts (`AlertService`)

`AlertService.scan()` runs on a fixed delay (`30_000` ms, initial delay `20_000` ms) and performs three checks:

1. **Back-in-stock notifications (`StockNotifyRepo`)**: Sends notifications for unsent requests when stock becomes available.
2. **Watch alerts (`WatchAlert`)**:
   - `PRICE`: Fires when `product.price < watch.basePrice`.
   - `STOCK`: Fires when `product.stock > 0`.
   - Publishes `OrderEvents.CustomerWatchAlert` and in-app `Notification`.
3. **Low-stock threshold (`LOW_STOCK = 5`)**:
   - On first run (`!primed`), records currently low-stock products in `lowNotified` to avoid startup alert storms.
   - On subsequent runs, notifies `STAFF` and `ADMIN` users (plus `OmnichannelDispatcher.notifyLowStock` and `MailService` for `ADMIN`) when a product newly drops to `<= 5` units.

---

## 5. Scheduled Jobs Console (`JobService`, `PlatformController`)

Admins can inspect recent runs via `GET /api/admin/jobs` and trigger any registered job via `POST /api/admin/jobs/{name}/run`. Unknown job names return `404 Not Found`.

---

## 6. Global Appearance Controls (`AppearanceController`)

- `GET /api/public/appearance`: Returns active theme `mode`, `fontScale`, `density`, `bgImage`, `bgOverlay`, `bgBlur`, `holiday`, and computed `effectiveHoliday`.
- `DELETE /api/admin/appearance`: Restricted to `ADMIN`; deletes custom `appearance` setting, evicts `public:appearance` cache prefix, and returns defaults.
- Background image URLs must start with `/uploads/`, `/images/`, or `https://` and be `<= 500` characters; `bgOverlay` is clamped to `[0.3, 0.95]` and `bgBlur` to `[0, 20]`.
