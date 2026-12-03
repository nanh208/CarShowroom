package com.ares.controller;

import com.ares.service.I18nService;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class I18nApiController {
    private final I18nService i18n;
    private final SessionAuth auth;

    public I18nApiController(I18nService i18n, SessionAuth auth) {
        this.i18n = i18n;
        this.auth = auth;
    }

    @GetMapping("/api/public/i18n/{lang}")
    public Map<String, String> publicDict(@PathVariable String lang) {
        return i18n.dictionary(lang);
    }

    @GetMapping("/api/admin/i18n")
    public Map<String, Object> adminDicts(HttpSession session) {
        auth.requireStaff(session);
        return Map.of("vi", i18n.dictionary("vi"), "en", i18n.dictionary("en"));
    }

    @PutMapping("/api/admin/i18n/{lang}")
    public Map<String, String> saveDict(@PathVariable String lang, @RequestBody Map<String, String> entries, HttpSession session) {
        auth.requireStaff(session);
        i18n.saveOverrides(lang, entries);
        return i18n.dictionary(lang);
    }
}
