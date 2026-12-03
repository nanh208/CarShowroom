package com.ares.controller;

import com.ares.model.AppSetting;
import com.ares.repository.AppSettingRepository;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class AppearanceApiController {
    private final AppSettingRepository settings;
    private final SessionAuth auth;

    public AppearanceApiController(AppSettingRepository settings, SessionAuth auth) {
        this.settings = settings;
        this.auth = auth;
    }

    @GetMapping("/api/public/appearance")
    public Map<String, Object> getAppearance() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("brandName", settings.findById("brandName").map(AppSetting::getSettingValue).orElse("ARES Toys"));
        m.put("accentColor", settings.findById("accentColor").map(AppSetting::getSettingValue).orElse("#f05a1a"));
        m.put("hotline", settings.findById("hotline").map(AppSetting::getSettingValue).orElse("1900 6868"));
        return m;
    }

    @PutMapping("/api/admin/appearance")
    public Map<String, Object> saveAppearance(@RequestBody Map<String, String> body, HttpSession session) {
        auth.requireAdmin(session);
        body.forEach((k, v) -> {
            if (v != null && List.of("brandName", "accentColor", "hotline").contains(k)) {
                settings.save(new AppSetting(k, v));
            }
        });
        return getAppearance();
    }
}
