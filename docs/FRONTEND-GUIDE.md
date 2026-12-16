# ARES Toys Frontend Guide

This document describes the Vue 3 + Vite + Pinia frontend architecture in `frontend/src/`.

## 1. Tech Stack & Scripts

| Tool / Library | Purpose | Configuration |
|---|---|---|
| Vue `3.5.12` | Composition & Options API components | `frontend/src/main.js` |
| Vue Router `4.4.5` | SPA routing & auth/staff/admin guards | `frontend/src/router.js` |
| Pinia `2.2.4` | Persistent cart, auth, and user preferences | `frontend/src/stores/` |
| Axios `1.7.7` | HTTP client with SWR cache & dedupe | `frontend/src/api.js` |
| Three.js / `@pixiv/three-vrm` | 3D/VRM showroom & model viewer | `frontend/src/components/Viewer360.vue` |
| `qrcode` | Client-side VietQR / payment QR rendering | `frontend/src/views/Checkout.vue` |
| Vitest `2.1.8` | Unit testing (`npm test`) | `frontend/tests/` |
| ESLint `9.15.0` | Lint checks (`npm run lint`) | `frontend/eslint.config.js` |

### NPM Commands

- `npm run dev` — Starts the Vite development server.
- `npm run build` — Produces the production bundle in `frontend/dist/`.
- `npm test` — Runs the Vitest suite (`frontend/tests/*.test.js`).
- `npm run lint` — Runs ESLint across `frontend/src/`.
- `npm run check:scripts` — Executes standalone sanity scripts in `frontend/scripts/`.

---

## 2. Routing & Navigation Guards (`frontend/src/router.js`)

All view components are lazy-loaded via dynamic `import()`.

### Route Metadata Flags

| Meta Flag | Behavior |
|---|---|
| `darkHero: true` | Used on `/` (`Home.vue`) for dark hero header styling |
| `auth: true` | Redirects unauthenticated visitors to `/login?redirect=<fullPath>` |
| `admin: true` | Requires `auth.isStaff`; non-staff users are redirected to `/` |
| `adminOnly: true` | Requires `auth.isAdmin`; non-admin staff are redirected to `/admin` |
| `bare: true` | Hides standard storefront chrome (auth pages, `/orders/:code/invoice`) |

### Customer Routes

| Path | View | Auth Required |
|---|---|---|
| `/` | `views/Home.vue` | No |
| `/about` | `views/About.vue` | No |
| `/products`, `/products/:id` | `views/Products.vue`, `views/ProductDetail.vue` | No |
| `/auctions`, `/auctions/:id` | `views/Auctions.vue`, `views/AuctionDetail.vue` | No |
| `/promotions` | `views/Promotions.vue` | No |
| `/support` | `views/Support.vue` | No |
| `/support/tickets/:code` | `views/TicketDetail.vue` | Yes (`auth: true`) |
| `/wishlist`, `/compare`, `/faq` | `Wishlist.vue`, `Compare.vue`, `Faq.vue` | No |
| `/cart`, `/checkout` | `views/Cart.vue`, `views/Checkout.vue` | No |
| `/track/:code?` | `views/Track.vue` | No |
| `/notifications` | `views/Notifications.vue` | Yes (`auth: true`) |
| `/orders/:code` | `views/OrderDetail.vue` | Yes (`auth: true`) |
| `/orders/:code/invoice` | `views/Invoice.vue` | Yes (`auth: true`, `bare: true`) |
| `/account` | `views/Account.vue` | Yes (`auth: true`) |
| `/login`, `/register`, `/forgot-password`, `/oauth-callback` | Auth views | No (`bare: true`) |

### Admin Routes (`/admin/*`)

All `/admin` routes use `views/admin/AdminLayout.vue` with `meta: { admin: true }`:

- `/admin` → `Dashboard.vue`
- `/admin/products` → `AdminProducts.vue`
- `/admin/orders` → `AdminOrders.vue`
- `/admin/customers` → `AdminCustomers.vue`
- `/admin/promotions` → `AdminPromotions.vue`
- `/admin/auctions` → `AdminAuctions.vue`
- `/admin/inventory` → `AdminInventory.vue`
- `/admin/returns` → `AdminReturns.vue`
- `/admin/catalog` → `AdminCatalog.vue`
- `/admin/tickets` → `AdminTickets.vue`
- `/admin/analytics` → `AdminAnalytics.vue`
- `/admin/bots` → `AdminBots.vue` (`meta: { adminOnly: true }`)

### Guard Execution Order

1. If `!auth.ready`, `router.beforeEach` awaits `auth.init()`.
2. Routes with `to.meta.auth || to.meta.admin` redirect to `/login` when `!auth.loggedIn`.
3. Routes with `to.meta.admin` redirect to `/` when `!auth.isStaff`.
4. Routes with `to.meta.adminOnly` redirect to `/admin` when `!auth.isAdmin`.
5. `router.afterEach` sets `document.title = 'ARES Toys — Xe mô hình & RC'`.

---

## 3. API Client & SWR Caching (`frontend/src/api.js`)

The Axios instance configures `baseURL = (import.meta.env.VITE_API_URL || '') + '/api'` and `timeout = 45000`.

### Interceptors

- **Request**: Increments `apiPending.value` and attaches `Authorization: Bearer <token>` from `localStorage.getItem('token')`.
- **Response (success)**: Decrements `apiPending.value`. Any non-`GET` request calls `invalidateApiCache()`, clearing `MEM_CACHE`, `sessionStorage` keys prefixed with `ares_swr_`, and posting `'invalidate'` over `BroadcastChannel('ares-api-sync')`.
- **Response (401)**: Removes `token` from `localStorage`; if not already on `/login` and either a token was present or the request/page involves `/admin`, clears `user` and navigates to `/login?expired=1`.

### Smart `api.get` Pipeline

1. **SWR Cache**: Public endpoints listed in `PUBLIC_SWR_PATHS` (such as `/products`, `/products/home`, `/categories`, `/brands`, `/options`, `/flash-sales`, `/banners`, `/promotions`, `/auctions`) are cached in memory (`MEM_CACHE`, max 60 entries) and `sessionStorage` with a default TTL of `20000` ms (`config.ttlMs`). Pass `{ cache: false }` to bypass.
2. **In-Flight Deduplication**: Concurrent identical `GET` requests share a single `IN_FLIGHT` promise unless `{ noDedupe: true }` is passed.
3. **Transient Retry**: Network errors or `5xx` responses automatically retry once after `320` ms.
4. **Error Normalization**: `errMsg(e)` extracts string payloads, `data.message`, `data.error`, `data.detail`, or `e.message`, falling back to `'Có lỗi xảy ra, vui lòng thử lại'`.
5. **Uploads**: `uploadImage(file, meta)` builds a `FormData` payload (`file`, optional `label`, `category`) and returns `url` from `POST /uploads`.

---

## 4. Pinia Stores & Reactive State

### `useAuth` (`frontend/src/stores/auth.js`)

- Manages `token`, `user`, and `ready`.
- `setSession(token, user)` persists session credentials; `logout()` calls `POST /auth/logout` to revoke the token server-side and clears local state.
- Role helpers: `loggedIn`, `isStaff` (`ADMIN` or `STAFF`), `isAdmin` (`ADMIN`).

### `useCart` (`frontend/src/stores/cart.js`)

- Separates active cart `items` from `saved` (save-for-later) items in `localStorage`.
- Supports per-line `selected` flags: `checkoutItems`, `checkoutCount`, and `checkoutSubtotal` reflect only checked items.
- `setSelected(key, val)`, `selectAll(val)`, and `clearCheckout()` preserve unselected and saved lines after checkout.
- `replaceFromSaved(lines)` and `undoRestore()` allow safe restoration of saved carts.

### `usePrefs` (`frontend/src/stores/prefs.js`)

- Persists `ares_wish`, `ares_compare`, and `ares_recent` in `localStorage` and synchronizes with `/api/account/prefs` and `/api/account/viewed` when authenticated.
- `toggleCompare(p)` enforces two constraints:
  1. All compared items must share the same `grp` (`VEHICLE` vs `ACCESSORY`).
  2. Maximum of **3** items in comparison.
- `viewed(p)` prepends a slim product snapshot and caps `recent` at **8** entries.
- Exports `toasts` + `toast(text, kind, ms)` and `ratings` + `loadRatings(force)`.

### `stores/theme.js` & `stores/ui.js`

- `theme.js` controls `mode` (`light`/`dark`), `fontScale` (`FONT_STEPS = [0.9, 1, 1.125, 1.25]`), `contrast`, `density`, and `bg` (`BG_DEFAULT`), syncing attributes (`data-mode`, `data-contrast`, `data-density`, `--fs`) onto `document.documentElement`.
- `loadAppearance()` fetches `/api/public/appearance` and applies server defaults via `applyAppearance(a)`.
- `ui.js` exports shared reactive refs `navOpen`, `isMobile`, `cartOpen`, and `quickViewId`.

---

## 5. Utilities & Composables

### `frontend/src/format.js`

- `vnd(n)` — Formats integer VND amounts with `'vi-VN'` locale and `'đ'` suffix.
- `k(n)` / `ty(n)` — Compact display (`'50K'`, `'1,5 tr'`).
- `dt(s)`, `d(s)`, `dateLong(s)`, `ago(s)` — Vietnamese date and relative time formatters.
- `stripPlace(s)` & `toShipCity(name, cities)` — Strips Vietnamese accents and `'Tỉnh'` / `'Thành phố'` / `'TP.'` prefixes to match shipping zones (falling back to `'Tỉnh khác'`).
- `loadCatalog(force)` — Loads `/categories`, `/brands`, and `/options` once and updates `TYPES` and `catalog`.
- Domain maps: `ORDER_STATUS`, `PAY_METHOD`, `PAY_STATUS`, `RETURN_STATUS`, `TICKET_STATUS`, `AUCTION_STATUS`, `VOUCHER_KIND`, `AGES`, and `HOTLINE = '1900 6868'`.

### `frontend/src/cartAdd.js`

- `addById(id, qty, variantId, bundleMeta)` fetches `/products/{id}`, skips inactive or zero-stock items, selects either the requested `variantId` or the cheapest active in-stock variant, applies matching flash-sale pricing, and clamps quantity to available stock.

### `frontend/src/flash-countdown.js`

- `saleTimestamp(value)` appends `+07:00` (Vietnam local time) when a schedule string lacks an explicit timezone offset.
- `flashPhase(entries, now)` selects the active (`live`), next (`upcoming`), or most recent (`ended`) schedule, returning `{ status, label, target }`.
- `countdownParts(target, now)` returns zero-padded `Giờ`, `Phút`, `Giây` segments.

### `frontend/src/saved-cart-restore.js`

- `prepareSavedCart(items, { getProduct, getBundles })` validates saved items and fixed bundles against live catalog state, preserving unavailable lines with localized `unavailableReason` messages and `warnings` without mutating the active cart until confirmed.

### `frontend/src/product-gallery.js`

- `useProductGallery(product, variants, variant, variantId, quantity)` deduplicates product and variant images, wraps `step(direction)`, syncs `view` when switching variants, and avoids overriding the active variant when clicking a photograph shared across multiple variants.

### `frontend/src/composables/usePaged.js`

- `usePaged(source, { size, fields, sorts, sort })` provides accent-insensitive Vietnamese search (`norm`), client-side sorting, pagination (`page`, `pages`, `items`, `total`), and automatic page reset when search terms or source lengths change.
