package com.ares.shop.web;

import com.ares.shop.model.*;
import com.ares.shop.repo.*;
import com.ares.shop.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/** v14: cấu hình hiển thị đa tiền tệ. */
@RestController
public class V14Controller {
    private final SettingRepo settings;
    private final ObjectMapper json = new ObjectMapper();
    public V14Controller(SettingRepo settings) { this.settings = settings; }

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
