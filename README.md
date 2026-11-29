# ARES Toys — Cửa hàng Xe Mô Hình & RC Đa Kênh

Website thương mại điện tử và điều hành bán lẻ **xe đồ chơi**: xe mô hình die-cast, xe RC, xe trưng bày, bộ kit và phụ kiện RC (pin, tay khiển, bánh xe), kèm **đấu giá hàng hiếm**, **cổng thanh toán đối soát thật**, **đăng nhập Google/Facebook**, **thông báo Gmail SMTP**, và **Bot Đa Kênh (Zalo cá nhân QR · Telegram · Discord)**.

---

## 1. Cấu trúc dự án

| Thư mục | Công nghệ | Vai trò |
|---|---|---|
| `backend/` | Java 21, Spring Boot 3.3, Spring Security + JWT, Spring Data JPA, H2 / MySQL / SQL Server | REST API, thanh toán, OAuth2, Gmail SMTP, cache catalog, Bot Hub (`BotCommandRouter` + `OmnichannelDispatcher`) |
| `frontend/` | Vue 3, Vite, Vue Router, Pinia, Axios | Giao diện cửa hàng (v1/v2 + chủ đề lễ hội) và khu quản trị `/admin` (`ADMIN` / `STAFF`) |
| `zalo-qr-bridge/` | Node 18+, `zca-js` | Cầu nối đăng nhập Zalo cá nhân bằng mã QR (`127.0.0.1:8787`) cho Bot Hub |
| `database/` | SQL Server (`05_schema_mssql.sql`, `06_seed_mssql.sql`) | Schema & dữ liệu seed cho SQL Server |
| `docs/` | Markdown | Tài liệu chi tiết thanh toán, OAuth/Gmail và Bot Đa Kênh |

---

## 2. Chạy nhanh trên máy local

Yêu cầu: **JDK 21**, **Maven 3.9+**, **Node 18+**.

```bash
# 1. Backend (http://localhost:8080)
cd backend
mvn spring-boot:run

# 2. Frontend (http://localhost:5173) — Vite proxy /api và /uploads -> 8080
cd frontend
npm install
npm run dev

# 3. Zalo QR Bridge (tuỳ chọn, chỉ cần nếu dùng Bot Zalo tài khoản cá nhân QR tại 127.0.0.1:8787)
cd zalo-qr-bridge
npm install
npm start
```

> Lưu ý: Mặc định backend dùng H2 khi chạy test (`application-test.properties`), hoặc dùng SQL Server / MySQL qua biến môi trường hoặc file `.env.mssql` / `.env.integrations` / `.env.payment.sandbox` (các file `.env.*` đều đã được `.gitignore`).

### Tài khoản & Voucher mặc định (dữ liệu seed)

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin | `admin@ares.vn` | `admin123` |
| Nhân viên (`STAFF`) | `staff@ares.vn` | `staff123` |
| Khách hàng (có điểm & đơn mẫu) | `khach@ares.vn` | `123456` |
| Khách hàng 2 | `tran.binh@ares.vn` | `123456` |

Voucher mẫu: `CHAOBAN` (giảm 10%, tối đa 100k), `GIAM50K` (giảm 50k đơn từ 500k), `FREESHIP` (miễn phí vận chuyển), `RCFAN` (ưu đãi xe RC).

---

## 3. Tính năng chính

### Dành cho Khách hàng
- **Tài khoản & Bảo mật**: Đăng ký/đăng nhập Email, **Google OAuth2 (PKCE)**, **Facebook Login**, xác thực 2 bước TOTP, sổ địa chỉ, thu hồi JWT theo `tokenVersion`, giới hạn tốc độ đăng nhập/quên mật khẩu (`AuthRateLimitFilter`).
- **Mua sắm & Tìm kiếm**: Lọc đa tiêu chí (danh mục, hãng, tỷ lệ, độ tuổi, khoảng giá, đánh giá, tồn kho), sắp xếp, phân trang, biến thể sản phẩm, gợi ý tìm kiếm, so sánh xe, yêu thích, đã xem gần đây.
- **Ưu đãi & Săn hàng**: Flash Sale đếm ngược, Combo, Thẻ quà tặng, Đặt trước (`PreOrder`), cảnh báo giảm giá / có hàng lại (`WatchAlert`, `StockNotify`), điểm thưởng & thẻ hạng VIP (`Đồng`, `Bạc`, `Vàng`, `Titan`).
- **Đấu giá & Cộng đồng**: Đấu giá hàng hiếm theo thời gian thực (chống bắn tỉa, tự chốt phiên, proxy bid), Garage sưu tầm & Kệ trưng bày ảo (`/garage`, `/shelf-studio`), Sàn giao lưu & ký gửi (`/trade`), Lắp ráp RC (`/rc-builder`), Xưởng dịch vụ (`/workshop`), Tạp chí ARES (`/journal`), Nhiệm vụ cộng đồng (`/community`).
- **Thanh toán đa cổng**: COD, VietQR (SePay / payOS / Casso), ZaloPay Sandbox, OnePAY Sandbox, MoMo, VNPay, Trả góp 0% (3/6/12 tháng cho đơn từ 3 triệu), tự động đối soát server-to-server (`GatewayReconciliationService`).
- **Trợ lý AI & Theo dõi đơn**: Chat AI tư vấn xe (`BotController`, `AiConsultantService`), tra cứu đơn hàng timeline (`/track`), đổi trả/hoàn tiền 7 ngày, in hoá đơn, **thông báo Email HTML qua Gmail SMTP** và **Bot Đa Kênh (Zalo · Telegram · Discord)**.

### Dành cho Quản trị (`/admin`)
- **Tổng quan & Phân tích**: Doanh thu, biểu đồ, sản lượng Online & POS tại quầy (`/admin/pos`, `/admin/sales-channels`), dự báo & rủi ro COD (`/admin/intelligence`).
- **Vận hành & Kho**: Sản phẩm, biến thể, thư viện media, danh mục & hãng, đa kho & nhập hàng gợi ý (`AdminPurchasing`), đơn hàng (`PENDING → CONFIRMED → SHIPPING → COMPLETED`, đánh dấu thu tiền, in phiếu đóng gói & nhãn vận chuyển), đổi trả/hoàn tiền.
- **Chăm sóc & Cộng đồng**: Kiểm duyệt đánh giá, hỏi đáp, phiếu hỗ trợ, Live Chat, Trợ lý ảo (`AdminChatbot`), **Hộp thư đi & test Gmail (`AdminEmails`)**, **Bot Đa Kênh Zalo QR · Telegram · Discord (`AdminBots`)**.
- **Hệ thống**: Nhân sự, công nợ/hoa hồng, phân quyền chi tiết `STAFF`, nhật ký thao tác (`AdminAudit`), tác vụ nền (`AdminJobs`), tuỳ biến giao diện v1/v2 & chủ đề lễ hội (`AdminAppearance`, `AdminMediaLayout`).

### Tối ưu & Tích hợp thực tế
- **Cache công khai (`PublicCatalogCacheService`)**: Cache TTL cho sản phẩm, danh mục, banner, bộ sưu tập, giao diện trang chủ và tự xoá cache khi admin sửa dữ liệu hoặc khi có đơn mới, giúp giảm tải độ trễ khi kết nối SQL Server từ xa.
- **Hộp thư Gmail SMTP (`MailService`)**: Gửi HTML `MimeMessage` bất đồng bộ khi tạo đơn (`INVOICE`), xác nhận thanh toán (`PAYMENT_CONFIRMED`), đổi trạng thái/huỷ đơn (`ORDER_STATUS`), hoàn tiền và nút gửi mail test tại `/admin/emails`.
- **Bot Đa Kênh 2 vai trò (`BotHubController`)**: Một bộ xử lý chung cho **Zalo cá nhân QR / Zalo Bot**, **Telegram**, **Discord** — khách tra đơn (`/tra`), hỏi xe AI, nhận tiến độ sau `/link`; Admin nhận thông báo đơn mới/thanh toán và duyệt đơn trực tiếp (`/duyet`, `/giao`, `/paid`, `/huy`, `/stats` hoặc bấm nút inline).

---

## 4. Biến môi trường & Tài liệu hướng dẫn

| Nhóm biến | Mặc định | Ý nghĩa |
|---|---|---|
| `MSSQL_URL`, `MSSQL_USERNAME`, `MSSQL_PASSWORD` | H2 (profile `test`) | Kết nối SQL Server (hoặc dùng `-Dspring-boot.run.profiles=mysql` với `DB_URL`, `DB_USER`, `DB_PASS`) |
| `JWT_SECRET` | chuỗi dev | Khoá ký JWT (≥ 32 ký tự) — **bắt buộc đổi khi triển khai** |
| `FRONTEND_URL`, `FRONTEND_ORIGINS` | `http://localhost:5173` | CORS & URL frontend sau đăng nhập OAuth |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | trống | Google OAuth2 Web Client |
| `FACEBOOK_CLIENT_ID`, `FACEBOOK_CLIENT_SECRET`, `FACEBOOK_GRAPH_VERSION` | trống / `v19.0` | Facebook Login OAuth2 (local dev dùng `v27.0`) |
| `OAUTH_REDIRECT_BASE` | `http://localhost:8080` | Gốc URL callback OAuth & cổng thanh toán |
| `ARES_SMTP_HOST`, `ARES_SMTP_PORT`, `ARES_SMTP_USERNAME`, `ARES_SMTP_PASSWORD`, `ARES_MAIL_FROM` | trống / `587` | Gmail SMTP + App Password 16 ký tự |
| `BOT_TELEGRAM_*`, `BOT_DISCORD_*`, `BOT_ZALO_*`, `BOT_ZALO_BRIDGE_URL`, `BOT_ZALO_BRIDGE_SECRET` | `false` / `8787` | Cấu hình Bot Đa Kênh (cũng có thể cấu hình trên `/admin/bots`) |
| `PAYMENT_*`, `BANK_*`, `VNPAY_*`, `MOMO_*`, `PAYOS_*`, `SEPAY_*`, `CASSO_*` | sandbox/trống | Cấu hình cổng thanh toán & VietQR webhook |
| `VITE_API_URL` (frontend) | trống | API domain khác khi deploy tách frontend |

Tài liệu chi tiết theo từng mảng:
- **Thanh toán & Đối soát Webhook / Sandbox**: [docs/PAYMENT-SANDBOX-SETUP.md](./docs/PAYMENT-SANDBOX-SETUP.md) & [docs/PAYMENT-SANDBOX.md](./docs/PAYMENT-SANDBOX.md)
- **Đăng nhập Google / Facebook & Email Gmail SMTP**: [docs/SOCIAL-LOGIN-AND-EMAIL.md](./docs/SOCIAL-LOGIN-AND-EMAIL.md)
- **Bot Đa Kênh (Zalo cá nhân QR · Telegram · Discord)**: [docs/OMNICHANNEL-BOT-HUB.md](./docs/OMNICHANNEL-BOT-HUB.md)

---

## 5. Nhóm API chính

| Nhóm endpoint | Đường dẫn tiêu biểu | Quyền |
|---|---|---|
| Xác thực & OAuth2 | `/api/auth/register`, `/api/auth/login`, `/api/auth/me`, `/api/auth/oauth/{provider}/start\|callback\|exchange` | Public / User |
| Danh mục & Trang chủ | `/api/products/**`, `/api/categories`, `/api/brands`, `/api/banners`, `/api/flash-sales`, `/api/public/**` | Public |
| Đơn hàng & Thanh toán | `/api/orders/**`, `/api/payment/**` (ZaloPay/OnePAY/VNPay/MoMo/VietQR webhook & return) | User / Public IPN |
| Tài khoản & Liên kết Bot | `/api/account/profile`, `/addresses`, `/orders`, `/wallet`, `/points`, `/bot-links/**` | Authenticated |
| Đấu giá & Cộng đồng | `/api/auctions/**`, `/api/garage/**`, `/api/trade/**`, `/api/workshop/**`, `/api/journal/**` | Public / User |
| Trợ lý AI & Bot Webhook | `/api/public/bot/{session}`, `/api/public/bots/{telegram\|zalo}/webhook`, `/zalo/personal-event` | Public / Secret header |
| Quản trị & Giám sát | `/api/admin/**`, `/api/admin/bots/**`, `/api/admin/emails/**`, `/actuator/health`, `/swagger-ui.html` | `ADMIN` / `STAFF` |

---

## 6. Kiểm thử

```bash
# Backend (JUnit 5 + Spring Boot Test trên H2)
cd backend
mvn test

# Frontend (Vite production build + Vitest)
cd frontend
npm run build
npm test
```
