package com.ares.controller;

import com.ares.model.*;
import com.ares.repository.*;
import com.ares.service.AuditService;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminOpsApiController {
    private static final List<String> SECTIONS = List.of(
        "products", "orders", "customers", "inventory", "returns", "promotions",
        "flash-sales", "banners", "catalog", "auctions", "questions", "reviews",
        "tickets", "chat", "purchasing", "bundles", "analytics", "chatbot", "preorders", "collections"
    );

    private final UserRepository users;
    private final AuditLogRepository audits;
    private final AppSettingRepository settings;
    private final SessionAuth auth;
    private final AuditService auditService;

    public AdminOpsApiController(UserRepository users, AuditLogRepository audits,
                                 AppSettingRepository settings, SessionAuth auth, AuditService auditService) {
        this.users = users;
        this.audits = audits;
        this.settings = settings;
        this.auth = auth;
        this.auditService = auditService;
    }

    @GetMapping("/audit")
    public List<AuditLog> auditLogs(HttpSession session) {
        auth.requireAdmin(session);
        return audits.findTop200ByOrderByIdDesc();
    }

    @GetMapping("/permissions")
    public Map<String, Object> permissions(HttpSession session) {
        auth.requireStaff(session);
        String raw = settings.findById("staffPerms").map(AppSetting::getSettingValue).orElse("");
        List<String> allowed = raw.isBlank() ? SECTIONS : Arrays.stream(raw.split(",")).map(String::trim).filter(SECTIONS::contains).toList();
        return Map.of("sections", SECTIONS, "staff", allowed);
    }

    @PutMapping("/permissions")
    public Map<String, Object> savePermissions(@RequestBody Map<String, List<String>> body, HttpSession session) {
        User admin = auth.requireAdmin(session);
        List<String> requested = Optional.ofNullable(body.get("staff")).orElse(List.of());
        List<String> clean = requested.stream().filter(SECTIONS::contains).distinct().toList();
        settings.save(new AppSetting("staffPerms", String.join(",", clean)));
        auditService.record(admin.getUsername(), "UPDATE_PERMS", "PERMISSION", "staff", String.join(",", clean));
        return Map.of("sections", SECTIONS, "staff", clean);
    }

    @GetMapping("/customers")
    public List<Map<String, Object>> customers(@RequestParam(required = false) String q, HttpSession session) {
        auth.requireStaff(session);
        String kw = q == null ? "" : q.trim().toLowerCase();
        return users.findAll().stream()
            .filter(u -> kw.isEmpty() || contains(u.getUsername(), kw) || contains(u.getFullName(), kw) || contains(u.getEmail(), kw) || contains(u.getPhone(), kw))
            .map(AdminOpsApiController::toCustomerView)
            .toList();
    }

    @PatchMapping("/customers/{id}")
    @Transactional
    public Map<String, Object> updateCustomer(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        User actor = auth.requireStaff(session);
        User target = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));
        if (body.get("locked") instanceof Boolean lock) {
            target.setLocked(lock);
            auditService.record(actor.getUsername(), lock ? "LOCK_USER" : "UNLOCK_USER", "USER", id, target.getUsername());
        }
        if (body.get("pointsDelta") instanceof Number n) {
            target.setPoints(Math.max(0L, target.getPoints() + n.longValue()));
            auditService.record(actor.getUsername(), "ADJUST_POINTS", "USER", id, "delta=" + n.longValue());
        }
        return toCustomerView(users.save(target));
    }

    @PatchMapping("/staff/{id}/role")
    @Transactional
    public Map<String, Object> updateRole(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        User admin = auth.requireAdmin(session);
        User target = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        UserRole next = UserRole.valueOf(Optional.ofNullable(body.get("role")).orElse("USER").toUpperCase());
        target.setRole(next);
        auditService.record(admin.getUsername(), "CHANGE_ROLE", "USER", id, "role=" + next);
        return toCustomerView(users.save(target));
    }

    @GetMapping("/customers/{id}/crm")
    public Map<String, Object> getCrm(@PathVariable Long id, HttpSession session) {
        auth.requireStaff(session);
        User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));
        return Map.of("note", Optional.ofNullable(u.getStaffNote()).orElse(""), "tags", parseTags(u.getCrmTags()));
    }

    @PutMapping("/customers/{id}/crm")
    @Transactional
    public Map<String, Object> saveCrm(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        User actor = auth.requireStaff(session);
        User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));
        if (body.get("note") instanceof String note) {
            u.setStaffNote(note.length() > 1000 ? note.substring(0, 1000) : note);
        }
        if (body.get("tags") instanceof List<?> list) {
            List<String> tags = list.stream().map(String::valueOf).map(String::trim).filter(s -> !s.isBlank()).distinct().limit(10).toList();
            u.setCrmTags(String.join(",", tags));
        }
        users.save(u);
        auditService.record(actor.getUsername(), "UPDATE_CRM", "USER", id, "Updated CRM tags/note");
        return Map.of("note", Optional.ofNullable(u.getStaffNote()).orElse(""), "tags", parseTags(u.getCrmTags()));
    }

    @GetMapping("/customer-tags")
    public Map<Long, List<String>> allTags(HttpSession session) {
        auth.requireStaff(session);
        Map<Long, List<String>> out = new LinkedHashMap<>();
        users.findAll().forEach(u -> {
            List<String> t = parseTags(u.getCrmTags());
            if (!t.isEmpty()) out.put(u.getId(), t);
        });
        return out;
    }

    private static List<String> parseTags(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isBlank()).toList();
    }

    private static boolean contains(String val, String kw) {
        return val != null && val.toLowerCase().contains(kw);
    }

    private static Map<String, Object> toCustomerView(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("fullName", u.getFullName());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("role", u.getRole().name());
        m.put("locked", u.isLocked());
        m.put("points", u.getPoints());
        m.put("tags", parseTags(u.getCrmTags()));
        m.put("createdAt", u.getCreatedAt());
        return m;
    }
}
