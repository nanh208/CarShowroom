package com.ares.service;

import com.ares.model.AppSetting;
import com.ares.repository.AppSettingRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class I18nService {
    public static final List<String> LANGS = List.of("vi", "en");
    private final AppSettingRepository settings;

    public I18nService(AppSettingRepository settings) {
        this.settings = settings;
    }

    public Map<String, String> dictionary(String lang) {
        Map<String, String> base = new LinkedHashMap<>();
        if ("en".equalsIgnoreCase(lang)) {
            base.put("Trang chủ", "Home");
            base.put("Sản phẩm", "Products");
            base.put("Đấu giá", "Auctions");
            base.put("Khuyến mãi", "Promotions");
            base.put("Hỗ trợ", "Support");
            base.put("Giỏ hàng", "Cart");
            base.put("Thanh toán", "Checkout");
            base.put("Tài khoản", "Account");
        }
        settings.findById("i18n_" + lang).ifPresent(s -> {
            for (String line : Optional.ofNullable(s.getSettingValue()).orElse("").split("\n")) {
                int idx = line.indexOf('=');
                if (idx > 0) base.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
            }
        });
        return base;
    }

    public void saveOverrides(String lang, Map<String, String> entries) {
        StringBuilder sb = new StringBuilder();
        entries.forEach((k, v) -> sb.append(k).append('=').append(v).append('\n'));
        settings.save(new AppSetting("i18n_" + lang, sb.toString()));
    }
}
