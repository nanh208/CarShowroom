package com.ares.controller;

import com.ares.model.ChatMessage;
import com.ares.model.User;
import com.ares.repository.ChatMessageRepository;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
public class ChatApiController {
    private final ChatMessageRepository chat;
    private final SessionAuth auth;

    public ChatApiController(ChatMessageRepository chat, SessionAuth auth) {
        this.chat = chat;
        this.auth = auth;
    }

    public record ChatMsgReq(String content, String customerName) {}

    @GetMapping("/api/chat/{session}")
    public List<ChatMessage> poll(@PathVariable String session, @RequestParam(defaultValue = "0") Long after) {
        return chat.findBySessionIdAndIdGreaterThanOrderByIdAsc(session, after);
    }

    @PostMapping("/api/chat/{session}")
    public ChatMessage send(@PathVariable String session, @RequestBody ChatMsgReq req, HttpSession httpSession) {
        if (req.content() == null || req.content().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tin nhắn trống");
        }
        boolean first = chat.findFirstBySessionIdOrderByIdDesc(session) == null;
        User u = auth.currentOrNull(httpSession);
        ChatMessage c = new ChatMessage();
        c.setSessionId(session);
        c.setContent(req.content().trim());
        c.setFromAdmin(false);
        c.setCustomerName(u != null ? (u.getFullName() != null ? u.getFullName() : u.getUsername())
            : (req.customerName() == null || req.customerName().isBlank() ? "Khách" : req.customerName().trim()));
        chat.save(c);
        if (first) {
            ChatMessage auto = new ChatMessage();
            auto.setSessionId(session);
            auto.setFromAdmin(true);
            auto.setCustomerName(c.getCustomerName());
            auto.setContent("Xin chào " + c.getCustomerName() + "! Cảm ơn bạn đã liên hệ ARES Toys. Tư vấn viên sẽ phản hồi trong giây lát.");
            chat.save(auto);
        }
        return c;
    }

    @GetMapping("/api/admin/chat/sessions")
    public List<Map<String, Object>> sessions(HttpSession httpSession) {
        auth.requireStaff(httpSession);
        List<Map<String, Object>> out = new ArrayList<>();
        for (String s : chat.distinctSessions()) {
            ChatMessage last = chat.findFirstBySessionIdOrderByIdDesc(s);
            if (last == null) continue;
            ChatMessage firstCus = chat.findFirstBySessionIdAndFromAdminFalseOrderByIdAsc(s);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("sessionId", s);
            m.put("customerName", firstCus != null ? firstCus.getCustomerName() : "Khách");
            m.put("lastMessage", last.getContent());
            m.put("lastAt", last.getCreatedAt());
            m.put("waiting", !last.isFromAdmin());
            out.add(m);
        }
        return out;
    }

    @PostMapping("/api/admin/chat/{session}")
    public ChatMessage reply(@PathVariable String session, @RequestBody ChatMsgReq req, HttpSession httpSession) {
        User staff = auth.requireStaff(httpSession);
        if (req.content() == null || req.content().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tin nhắn trống");
        }
        ChatMessage c = new ChatMessage();
        c.setSessionId(session);
        c.setFromAdmin(true);
        c.setContent(req.content().trim());
        c.setCustomerName(staff.getFullName() != null ? staff.getFullName() : staff.getUsername());
        return chat.save(c);
    }
}
