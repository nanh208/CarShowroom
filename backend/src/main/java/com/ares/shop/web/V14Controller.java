package com.ares.shop.web;

import com.ares.shop.model.*;
import com.ares.shop.repo.*;
import com.ares.shop.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/** v14: mua định kỳ, tiếp thị liên kết và đa tiền tệ. */
@RestController
public class V14Controller {
    private final AffiliateRepo affs; private final CommissionRepo coms; private final AffiliateService affService; private final UserRepo users;
    private final SettingRepo settings;
    private final ObjectMapper json = new ObjectMapper();
    public V14Controller(AffiliateRepo affs, CommissionRepo coms, AffiliateService affService, UserRepo users, SettingRepo settings) {
        this.affs = affs; this.coms = coms; this.affService = affService;
        this.users = users; this.settings = settings;
    }
    static boolean blank(String s) { return s == null || s.isBlank(); }

    // ================= Tiếp thị liên kết =================
    double defaultPct() { return settings.findById("affiliate.pct").map(s -> { try { return Double.parseDouble(s.v); } catch (Exception e) { return 5.0; } }).orElse(5.0); }
    Map<String, Object> affView(Affiliate a) {
        var list = coms.findByAffiliateIdOrderByIdDesc(a.id);
        Map<String, Long> sum = new LinkedHashMap<>(); for (String st : List.of("PENDING", "APPROVED", "PAID", "VOID")) sum.put(st, list.stream().filter(c -> c.status.equals(st)).mapToLong(c -> c.amount).sum());
        long orders = list.stream().filter(c -> !"VOID".equals(c.status)).count();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("affiliate", a); m.put("link", "/?aff=" + a.code); m.put("orders", orders); m.put("conversion", a.clicks == 0 ? 0 : Math.round(orders * 1000.0 / a.clicks) / 10.0);
        m.put("totals", sum); m.put("commissions", list.size() > 50 ? list.subList(0, 50) : list);
        m.put("userName", a.user == null ? null : a.user.fullName); m.put("email", a.user == null ? null : a.user.email);
        return m;
    }
    @GetMapping("/api/affiliate/me")
    public Map<String, Object> myAff() {
        var a = affs.findByUserId(Current.user().id).orElse(null);
        if (a == null) return Map.of("joined", false, "defaultPct", defaultPct());
        affService.sync(); var m = affView(a); m.put("joined", true); return m;
    }
    @PostMapping("/api/affiliate/join") @Transactional
    public Map<String, Object> joinAff() {
        User u = users.findById(Current.user().id).orElseThrow();
        if (affs.findByUserId(u.id).isPresent()) throw ApiException.bad("Bạn đã tham gia chương trình");
        String base = java.text.Normalizer.normalize(Optional.ofNullable(u.fullName).orElse("ARES"), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('đ', 'd').replace('Đ', 'D')
            .replaceAll("[^A-Za-z]", "").toUpperCase(); base = base.isEmpty() ? "ARES" : base.substring(0, Math.min(6, base.length()));
        String code; do { code = base + (100 + new Random().nextInt(900)); } while (affs.findByCodeIgnoreCase(code).isPresent());
        Affiliate a = new Affiliate(); a.user = u; a.code = code; a.commissionPct = defaultPct(); affs.save(a);
        var m = affView(a); m.put("joined", true); return m;
    }
    public record PayoutReq(String payoutInfo) {}
    @PutMapping("/api/affiliate/payout-info") @Transactional
    public Map<String, Object> payoutInfo(@RequestBody PayoutReq r) {
        Affiliate a = affs.findByUserId(Current.user().id).orElseThrow(() -> ApiException.bad("Bạn chưa tham gia chương trình"));
        if (r.payoutInfo() != null && r.payoutInfo().length() > 300) throw ApiException.bad("Thông tin nhận tiền tối đa 300 ký tự");
        a.payoutInfo = r.payoutInfo(); affs.save(a); var m = affView(a); m.put("joined", true); return m;
    }
    /** Ghi nhận lượt nhấp liên kết (frontend gọi 1 lần khi thấy ?aff=). */
    @PostMapping("/api/public/aff/{code}/click") @Transactional
    public Map<String, Object> click(@PathVariable String code) {
        Affiliate a = affs.findByCodeIgnoreCase(code).filter(x -> "ACTIVE".equals(x.status)).orElseThrow(() -> ApiException.notFound("Mã giới thiệu không tồn tại"));
        a.clicks++; affs.save(a); return Map.of("ok", true, "code", a.code, "days", 30);
    }
    @GetMapping("/api/admin/affiliates")
    public List<Map<String, Object>> allAffs() {
        affService.sync();
        return affs.findAll().stream().sorted(Comparator.comparing((Affiliate a) -> a.id).reversed()).map(a -> { var m = affView(a); m.remove("commissions"); return m; }).toList();
    }
    @GetMapping("/api/admin/affiliate-commissions")
    public List<AffiliateCommission> allComs() { affService.sync(); return coms.findAllByOrderByIdDesc(); }
    public record AffPatch(Double commissionPct, String status) {}
    @PatchMapping("/api/admin/affiliates/{id}") @Transactional
    public Map<String, Object> patchAff(@PathVariable Long id, @RequestBody AffPatch r) {
        Affiliate a = affs.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy đối tác"));
        if (r.commissionPct() != null) { if (r.commissionPct() < 0 || r.commissionPct() > 30) throw ApiException.bad("Hoa hồng từ 0 đến 30%"); a.commissionPct = r.commissionPct(); }
        if (r.status() != null) { if (!List.of("ACTIVE", "SUSPENDED").contains(r.status())) throw ApiException.bad("Trạng thái không hợp lệ"); a.status = r.status(); }
        affs.save(a); return affView(a);
    }
    @PostMapping("/api/admin/affiliates/{id}/payout") @Transactional
    public Map<String, Object> payout(@PathVariable Long id) {
        Affiliate a = affs.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy đối tác"));
        affService.sync(); long total = 0; int n = 0;
        for (var c : coms.findByAffiliateIdOrderByIdDesc(a.id)) if ("APPROVED".equals(c.status)) { c.status = "PAID"; c.paidAt = LocalDateTime.now(); coms.save(c); total += c.amount; n++; }
        if (n == 0) throw ApiException.bad("Không có hoa hồng đã duyệt để chi trả");
        return Map.of("paid", total, "count", n);
    }
    @PutMapping("/api/admin/affiliates/settings")
    public Map<String, Object> affSettings(@RequestBody Map<String, Object> r) {
        double pct = r.get("defaultPct") instanceof Number n ? n.doubleValue() : -1; if (pct < 0 || pct > 30) throw ApiException.bad("Hoa hồng từ 0 đến 30%");
        AppSetting s = new AppSetting(); s.k = "affiliate.pct"; s.v = String.valueOf(pct); settings.save(s); return Map.of("defaultPct", pct);
    }

    // ================= Đa tiền tệ (chỉ hiển thị; thanh toán luôn bằng VND) =================
    public static final List<String> CURRENCIES = List.of("VND", "USD");
    @SuppressWarnings("unchecked")
    @GetMapping("/api/public/currency")
    public Map<String, Object> currency() {
        Map<String, Object> rates = new LinkedHashMap<>(); rates.put("VND", 1); rates.put("USD", 25400);
        String at = null;
        var st = settings.findById("currency.rates").orElse(null);
        if (st != null) try { Map<String, Object> m = json.readValue(st.v, Map.class); ((Map<String, Object>) m.getOrDefault("rates", Map.of())).forEach(rates::put); at = (String) m.get("updatedAt"); } catch (Exception ignored) {}
        rates.put("VND", 1);
        return Map.of("base", "VND", "currencies", CURRENCIES, "rates", rates, "updatedAt", at == null ? "" : at, "note", "Giá quy đổi chỉ để tham khảo; thanh toán bằng VND.");
    }
    @PutMapping("/api/admin/currency")
    public Map<String, Object> setCurrency(@RequestBody Map<String, Object> r) throws Exception {
        if (!(r.get("rates") instanceof Map<?, ?> in)) throw ApiException.bad("Thiếu bảng tỷ giá");
        Map<String, Object> rates = new LinkedHashMap<>();
        for (var e : in.entrySet()) {
            String c = String.valueOf(e.getKey()).toUpperCase(); if (!CURRENCIES.contains(c) || c.equals("VND")) continue;
            if (!(e.getValue() instanceof Number n) || n.doubleValue() < 1000 || n.doubleValue() > 100000) throw ApiException.bad("Tỷ giá " + c + " phải trong khoảng 1.000 – 100.000 VND");
            rates.put(c, n.doubleValue());
        }
        if (rates.isEmpty()) throw ApiException.bad("Thiếu bảng tỷ giá");
        AppSetting s = new AppSetting(); s.k = "currency.rates"; s.v = json.writeValueAsString(Map.of("rates", rates, "updatedAt", LocalDateTime.now().withNano(0).toString(), "by", Current.user().email)); settings.save(s);
        return currency();
    }

}
