# Payment Gateways, Webhooks & Carrier Shipping

## 1. Payment Configuration (`PaymentProps`)

`com.ares.shop.service.payment.PaymentProps` reads all payment settings from `application.properties` / environment variables:

| Channel | Config Prefix | Readiness Check |
|---|---|---|
| VietQR Bank Transfer | `app.payment.bank.*` | `bankConfigured()`: `bankQrEnabled && !isBlank(bankBin) && !isBlank(bankAccountNo)` |
| SePay Webhook | `app.payment.sepay.*` | `sepayEnabled` + `sepayApiKey` |
| payOS | `app.payment.payos.*` | `payosReady()`: `payosEnabled` + `clientId`, `apiKey`, `checksumKey` |
| Casso Webhook | `app.payment.casso.*` | `cassoEnabled` + `checksumKey` / `secureToken` + `maxAgeSeconds` (default `300`) |
| MoMo | `app.payment.momo.*` | `momoReady()`: `momoEnabled` + `partnerCode`, `accessKey`, `secretKey` |
| VNPay | `app.payment.vnpay.*` | `vnpayReady()`: `vnpayEnabled` + `tmnCode`, `hashSecret` |

### VietQR Generation

When `bankConfigured()` is true, `PaymentProps.vietQrUrl(orderCode, amount)` builds:

```
https://img.vietqr.io/image/<bankBin>-<bankAccountNo>-<qrTemplate>.png?amount=<amount>&addInfo=<orderCode>&accountName=<bankAccountName>
```

`PaymentProps.bankInfo(orderCode, amount)` returns a map containing `configured`, `bank` (defaults to `"VietinBank"`), `bin`, `account`, `holder`, `content`, `amount`, `qr`, and `autoConfirm` (`anyBankWebhook()`).

---

## 2. Cryptographic Verification (`Hmac`)

`com.ares.shop.service.payment.Hmac` provides shared signature utilities:

- `sha256Hex(key, data)` — Computes lowercase hex `HmacSHA256` (used by MoMo, payOS, Casso).
- `sha512Hex(key, data)` — Computes lowercase hex `HmacSHA512` (used by VNPay).
- `equalsHex(expected, actual)` — Constant-time `MessageDigest.isEqual` comparison, case-insensitive and trimming `actual`.
- `equalsSecret(expected, actual)` — Constant-time secret/API-key comparison; rejects `null` or blank `expected`.

---

## 3. Idempotent Payment Confirmation (`PaymentConfirmationService`)

All verified webhooks and IPNs delegate to `PaymentConfirmationService`:

- **Order Code Pattern**: `ORDER_CODE = Pattern.compile("(TS|AU)\\d{14}|POS\\d{12}")`
- **Order Code Generation (`OrderCodes.next`)**: Produces thread-safe `TS` (storefront) or `AU` (auction) + 14-digit codes (`yyMMddHHmmss` + 2-digit sequence), retrying against `exists` predicate.
- **Confirmation Outcomes (`Result`)**:
  - `APPLIED` — Payment recorded and order transitioned to `PAID`.
  - `DUPLICATE` — `(provider, externalId)` already exists (enforced by unique DB constraint).
  - `UNDERPAID` — Transfer amount is below `amountDue(order)`.
  - `ALREADY_PAID` / `ORDER_CANCELLED` / `NO_ORDER` / `AMOUNT_MISMATCH` / `IGNORED`.

### Switching Payment Methods

`OrderController.switchPaymentMethod` allows switching methods when:
1. Order has not been paid (`paymentStatus != PAID && paidAmount == 0`).
2. Order status is `PENDING` or `CONFIRMED`.
3. Existing and target methods are not `INSTALLMENT`.
4. Target gateway readiness check passes (`bankConfigured`, `momoReady`, `vnpayReady`, etc.).

---

## 4. Distance-Based Carrier Shipping (`CarrierShippingService`)

`com.ares.shop.service.CarrierShippingService` estimates delivery fees and ETAs across **GHN**, **GHTK**, **Viettel Post**, and **AhaMove** (intra-city express).

- **Origin Hub**: `Showroom & Tổng kho ARES Hoàng Huy Commerce` (`Võ Nguyên Giáp, P. Kênh Dương, Q. Lê Chân, TP. Hải Phòng`, coordinates `20.8285, 106.6925`).
- **Free Shipping Threshold**: `FREE_SHIP_THRESHOLD = OrderService.FREE_SHIP_FROM` (`500.000đ`).
- **Distance Tables**:
  - `HP_DISTRICT_DISTANCES`: Road distances (km) from Hoàng Huy Commerce across Hải Phòng districts (e.g. `le chan: 1.2 km`, `ngo quyen: 3.5 km`, `bach long vi: 130.0 km`).
  - `HCM_DISTRICT_DISTANCES`: Intra-city hub distances across TP.HCM districts.
  - `PROVINCE_DISTANCES`: Inter-province distances from Hải Phòng to 63 provinces/cities nationwide (e.g. `ha noi: 105 km`, `da nang: 810 km`, `ho chi minh: 1710 km`).
