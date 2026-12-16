# Storefront & Admin Component Inventory

This reference catalogs the Vue 3 components and views in `frontend/src/`.

## 1. Layout & Navigation Components

| Component | Responsibility |
|---|---|
| `components/AppHeader.vue` | Primary desktop navigation, mega-menu categories, search trigger, cart badge |
| `components/MobileNav.vue` | Responsive off-canvas drawer bound to `stores/ui.js` (`navOpen`) |
| `components/AppFooter.vue` | Storefront footer links, hotline (`1900 6868`), and policy links |
| `components/Breadcrumb.vue` | Hierarchical breadcrumb navigation |
| `components/CommandPalette.vue` | Keyboard-accessible quick search across products and routes |
| `components/BackToTop.vue` | Smooth scroll-to-top button |
| `components/SiteBackground.vue` | Global background image, overlay opacity, and blur renderer (`stores/theme.js`) |
| `components/ThemeSwitch.vue` | Light/dark mode and theme variant toggle |
| `components/A11yPanel.vue` | Accessibility controls for font scale, contrast, and density |
| `components/DisplayPopover.vue` | Quick display preferences popover |
| `components/Toasts.vue` | Global toast notification stack consuming `stores/prefs.js` (`toasts`) |

---

## 2. Catalog, Product & Comparison Components

| Component | Responsibility |
|---|---|
| `components/HeroV2.vue` | Storefront hero banner showcase |
| `components/ProductCard.vue` | Product tile with flash badge, wishlist/compare actions, and quick-view |
| `components/ProductImage.vue` | Optimized product thumbnail with fallback handling |
| `components/ImageInspector.vue` | Zoomable product image gallery modal |
| `components/Viewer360.vue` | 3D / VRM interactive model viewer powered by Three.js |
| `components/CompareBar.vue` | Sticky bottom comparison tray (up to 3 same-group items) |
| `components/CompatibilityMatcher.vue` | RC part / battery / accessory compatibility helper |
| `components/PriceHistoryChart.vue` | Historical product price trend chart |
| `components/ScaleGuide.vue` | Visual guide for `1:64`, `1:24`, `1:18`, and `1:10` model scales |
| `components/Stars.vue` | Star rating display and selector |
| `components/ListTools.vue` | List sorting and search toolbar |
| `components/Pager.vue` | Pagination controls |
| `components/Skeleton.vue` | Loading placeholder cards |

---

## 3. Cart, Checkout, Auctions & Support Components

| Component | Responsibility |
|---|---|
| `components/MiniCart.vue` | Slide-over cart drawer bound to `cartOpen` |
| `components/BuyNowButton.vue` | Direct single-item checkout action |
| `components/OrderLaunch.vue` | Order confirmation summary panel |
| `components/PaymentChannelPicker.vue` | VNPay / gateway sub-channel selector |
| `components/AddressPicker.vue` | Saved and custom Vietnam province/district/ward address selector |
| `components/ReturnWizard.vue` | Guided 7-day return & refund submission flow |
| `components/RoadProgress.vue` | Visual order fulfillment timeline stepper |
| `components/Countdown.vue` | Generic countdown timer |
| `components/FlashCountdownV1.vue` | Flash-sale countdown using `flash-countdown.js` |
| `components/AuctionCountdownV1.vue` | Auction phase countdown |
| `components/AutoBidBox.vue` | Proxy/auto-bidding control panel |
| `components/BidChart.vue` | Auction bid progression visualization |
| `components/ChatWidget.vue` | Live-chat polling widget (`/api/chat/{session}`) |
| `components/CannedReplies.vue` | Quick reply templates for support agents |
| `components/Attachments.vue` | Image attachment uploader & preview |
| `components/MsgFiles.vue` | Ticket/chat attachment renderer |
| `components/RecentBuyers.vue` | Recent purchase social proof ticker |
| `components/Gauge.vue`, `components/Speedometer.vue`, `components/CountUp.vue` | Animated numeric & dashboard visualizers |
| `components/AuthShell.vue`, `components/SocialLogin.vue` | Shared authentication layout and OAuth provider buttons |
| `components/admin/AdminLoader.vue` | Admin section loading state indicator |

---

## 4. Storefront & Admin Views

### Storefront (`frontend/src/views/`)

- **Discovery**: `Home.vue`, `About.vue`, `Products.vue`, `ProductDetail.vue`, `Promotions.vue`, `Compare.vue`, `Wishlist.vue`, `Faq.vue`
- **Auctions**: `Auctions.vue`, `AuctionDetail.vue`
- **Checkout & Orders**: `Cart.vue`, `Checkout.vue`, `OrderDetail.vue`, `Invoice.vue`, `Track.vue`
- **Account & Auth**: `Account.vue`, `Notifications.vue`, `Login.vue`, `Register.vue`, `ForgotPassword.vue`, `OAuthCallback.vue`
- **Support & Fallback**: `Support.vue`, `TicketDetail.vue`, `NotFound.vue`

### Admin Console (`frontend/src/views/admin/`)

- `AdminLayout.vue` (navigation shell & permission filtering)
- `Dashboard.vue` & `AdminAnalytics.vue`
- `AdminProducts.vue`, `AdminCatalog.vue`, `AdminInventory.vue`, `AdminPromotions.vue`
- `AdminOrders.vue`, `AdminReturns.vue`, `AdminCustomers.vue`
- `AdminAuctions.vue`, `AdminTickets.vue`, `AdminBots.vue`
