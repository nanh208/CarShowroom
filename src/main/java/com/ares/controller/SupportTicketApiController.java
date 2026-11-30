package com.ares.controller;

import com.ares.model.*;
import com.ares.repository.SupportTicketRepository;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@RestController
public class SupportTicketApiController {
    private final SupportTicketRepository tickets;
    private final SessionAuth auth;

    public SupportTicketApiController(SupportTicketRepository tickets, SessionAuth auth) {
        this.tickets = tickets;
        this.auth = auth;
    }

    public record NewTicketReq(String subject, String category, String orderCode, String content, List<String> attachments) {}
    public record ReplyReq(String content, String status, List<String> attachments) {}

    @GetMapping("/api/tickets")
    public List<Map<String, Object>> myTickets(HttpSession session) {
        User u = auth.requireUser(session);
        return tickets.findByUserIdOrderByUpdatedAtDesc(u.getId()).stream().map(SupportTicketApiController::summary).toList();
    }

    @PostMapping("/api/tickets")
    @Transactional
    public Map<String, Object> create(@RequestBody NewTicketReq req, HttpSession session) {
        User u = auth.requireUser(session);
        if (req.subject() == null || req.subject().isBlank() || req.content() == null || req.content().trim().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tiêu đề và nội dung tối thiểu 6 ký tự");
        }
        SupportTicket t = new SupportTicket();
        t.setUser(u);
        t.setSubject(req.subject().trim());
        t.setCategory(req.category() == null || req.category().isBlank() ? "Khác" : req.category().trim());
        t.setOrderCode(req.orderCode());
        t.setCode("HT" + String.valueOf(System.currentTimeMillis()).substring(5));
        addMessage(t, false, displayName(u), req.content().trim(), req.attachments());
        return detail(tickets.save(t));
    }

    @GetMapping("/api/tickets/{code}")
    public Map<String, Object> getOne(@PathVariable String code, HttpSession session) {
        User u = auth.requireUser(session);
        return detail(findOwned(code, u));
    }

    @PostMapping("/api/tickets/{code}/reply")
    @Transactional
    public Map<String, Object> reply(@PathVariable String code, @RequestBody ReplyReq req, HttpSession session) {
        User u = auth.requireUser(session);
        SupportTicket t = findOwned(code, u);
        if ("CLOSED".equalsIgnoreCase(req.status())) {
            t.setStatus("CLOSED");
            t.setUpdatedAt(LocalDateTime.now());
            return detail(tickets.save(t));
        }
        if (req.content() == null || req.content().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nội dung phản hồi không được trống");
        }
        addMessage(t, false, displayName(u), req.content().trim(), req.attachments());
        t.setStatus("OPEN");
        return detail(tickets.save(t));
    }

    @GetMapping("/api/admin/tickets")
    public List<Map<String, Object>> adminList(@RequestParam(required = false) String status, HttpSession session) {
        auth.requireStaff(session);
        return tickets.findAllByOrderByUpdatedAtDesc().stream()
            .filter(t -> status == null || status.isBlank() || status.equalsIgnoreCase(t.getStatus()))
            .map(SupportTicketApiController::detail)
            .toList();
    }

    @PostMapping("/api/admin/tickets/{id}/reply")
    @Transactional
    public Map<String, Object> staffReply(@PathVariable Long id, @RequestBody ReplyReq req, HttpSession session) {
        User staff = auth.requireStaff(session);
        SupportTicket t = tickets.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu"));
        if (req.content() != null && !req.content().isBlank()) {
            addMessage(t, true, "CSKH " + displayName(staff), req.content().trim(), req.attachments());
            t.setStatus("ANSWERED");
        }
        if (req.status() != null && !req.status().isBlank()) {
            t.setStatus(req.status().toUpperCase());
        }
        return detail(tickets.save(t));
    }

    private SupportTicket findOwned(String code, User u) {
        return tickets.findByCode(code)
            .filter(t -> u.getRole() != UserRole.USER || (t.getUser() != null && t.getUser().getId().equals(u.getId())))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu hỗ trợ"));
    }

    private static void addMessage(SupportTicket t, boolean fromStaff, String author, String content, List<String> files) {
        TicketMessage m = new TicketMessage();
        m.setTicket(t);
        m.setFromStaff(fromStaff);
        m.setAuthor(author);
        m.setContent(content);
        if (files != null && !files.isEmpty()) {
            m.setAttachments(String.join(",", files.stream().filter(Objects::nonNull).limit(5).toList()));
        }
        t.getMessages().add(m);
        t.setUpdatedAt(LocalDateTime.now());
    }

    private static String displayName(User u) {
        return u.getFullName() != null && !u.getFullName().isBlank() ? u.getFullName() : u.getUsername();
    }

    private static Map<String, Object> summary(SupportTicket t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("code", t.getCode());
        m.put("subject", t.getSubject());
        m.put("category", t.getCategory());
        m.put("orderCode", t.getOrderCode());
        m.put("status", t.getStatus());
        m.put("updatedAt", t.getUpdatedAt());
        return m;
    }

    private static Map<String, Object> detail(SupportTicket t) {
        Map<String, Object> m = summary(t);
        m.put("createdAt", t.getCreatedAt());
        m.put("messages", t.getMessages());
        return m;
    }
}
